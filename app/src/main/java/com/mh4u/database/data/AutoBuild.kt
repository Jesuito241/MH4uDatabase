package com.mh4u.database.data

import com.mh4u.database.data.Repo.ref

/** Pieza candidata del constructor automático. [slot] = 0..4 (cabeza, pecho, brazos, cintura, piernas). */
class AbPiece(val ref: Ref, val slot: Int, val slots: Int, val def: Int, val maxDef: Int, val pts: Map<Long, Int>)

/** Joya candidata: [size] = ranuras que ocupa; [pts] = puntos por árbol de habilidad (pueden ser negativos). */
class AbDeco(val ref: Ref, val size: Int, val pts: Map<Long, Int>)

/** Habilidad que se puede pedir: [req] = puntos necesarios en su árbol [treeId]. */
class AbSkill(val id: Long, val treeId: Long, val treeName: String, val name: String, val req: Int)

/** Todo lo que puede usar la búsqueda para un rango/tipo de cazador/género. [pieces] tiene 5 listas (una por ranura). */
class AbPool(val pieces: List<List<AbPiece>>, val decos: List<AbDeco>)

/** Un set encontrado. [decos] tiene 6 listas: 0..4 = piezas de armadura y 5 = amuleto. [totals] = puntos de TODOS los árboles. */
class AbSolution(
    val pieces: List<AbPiece>,
    val decos: List<List<AbDeco>>,
    val totals: Map<Long, Int>,
    val def: Int,
    val maxDef: Int,
)

enum class AbStatus { OK, IMPOSSIBLE, TIMEOUT }

/** [complete] = true si la búsqueda revisó todas las combinaciones (los sets son los mejores posibles); false si se agotó el tiempo. */
class AbOutcome(val status: AbStatus, val solutions: List<AbSolution>, val complete: Boolean = true)

object AutoRepo {
    private val slotKeys = listOf("Head", "Body", "Arms", "Waist", "Legs")

    private fun pointsOf(ids: List<Long>): Map<Long, Map<Long, Int>> {
        if (ids.isEmpty()) return emptyMap()
        val out = HashMap<Long, HashMap<Long, Int>>()
        // En trozos para no escribir una consulta enorme.
        for (chunk in ids.chunked(500)) {
            Db.query(
                "SELECT item_id, skill_tree_id, point_value FROM item_to_skill_tree WHERE item_id IN (${chunk.joinToString(",")})"
            ) { c -> Triple(c.getLong(0), c.getLong(1), c.getInt(2)) }.forEach { (item, tree, pts) ->
                out.getOrPut(item) { HashMap() }[tree] = pts
            }
        }
        return out
    }

    /**
     * Piezas de armadura del rango [rank] ("LR", "HR" o "G"). [hunter]: 0 espadachín, 1 artillero.
     * [gender]: 0 hombre, 1 mujer (las piezas unisex, valor 2, entran siempre).
     */
    fun pool(rank: String, hunter: Int, gender: Int): AbPool {
        val rows = Db.query(
            "SELECT ${Repo.ref()}, a.slot, a.num_slots, a.defense, COALESCE(NULLIF(a.max_defense,''), a.defense) FROM armor a " +
                "JOIN items i ON i._id=a._id JOIN armor_families f ON f._id=a.family " +
                // El rango sale de la rareza de cada PIEZA (8 o más = G): algunas piezas G estaban dentro de familias de rango alto.
                "WHERE (CASE WHEN i.rarity >= 8 THEN 'G' ELSE f.rank END)=? AND a.hunter_type IN (?,2) AND a.gender IN (?,2)",
            rank, hunter, gender,
        ) { c -> arrayOf<Any>(c.ref(0), c.str(5), c.getInt(6), c.getInt(7), c.getInt(8)) }
        val decoRows = Db.query(
            "SELECT ${Repo.ref()}, d.num_slots FROM decorations d JOIN items i ON i._id=d._id"
        ) { c -> c.ref(0) to c.getInt(5) }
        val pts = pointsOf(rows.map { r -> (r[0] as Ref).id } + decoRows.map { r -> r.first.id })
        val bySlot = List(5) { ArrayList<AbPiece>() }
        for (r in rows) {
            val ref = r[0] as Ref
            val s = slotKeys.indexOf(r[1] as String)
            if (s < 0) continue
            bySlot[s].add(AbPiece(ref, s, r[2] as Int, r[3] as Int, r[4] as Int, pts[ref.id].orEmpty()))
        }
        val decos = decoRows.filter { d -> d.second in 1..3 }.map { d -> AbDeco(d.first, d.second, pts[d.first.id].orEmpty()) }
        return AbPool(bySlot, decos)
    }

    /** Todas las habilidades con puntos positivos, agrupadas por árbol (nombre de árbol + nivel). */
    fun skills(): List<AbSkill> = Db.query(
        "SELECT s._id, s.skill_tree_id, ${Db.loc("t.name")}, ${Db.loc("s.name")}, s.required_skill_tree_points " +
            "FROM skills s JOIN skill_trees t ON t._id=s.skill_tree_id WHERE s.required_skill_tree_points > 0 " +
            "ORDER BY 3, s.required_skill_tree_points"
    ) { c -> AbSkill(c.getLong(0), c.getLong(1), c.str(2), c.str(3), c.getInt(4)) }

    /** Árboles que suben (puntos > 0) con alguna pieza o joya del pool: solo esas habilidades se pueden pedir. */
    fun reachableTrees(pool: AbPool): Set<Long> {
        val out = HashSet<Long>()
        pool.pieces.forEach { l -> l.forEach { p -> p.pts.forEach { (t, v) -> if (v > 0) out.add(t) } } }
        pool.decos.forEach { d -> d.pts.forEach { (t, v) -> if (v > 0) out.add(t) } }
        return out
    }
}

/**
 * Buscador de sets. Entrada: puntos que necesita cada árbol ([need]), las piezas/joyas disponibles y las ranuras del amuleto.
 *
 * Cómo trabaja (v1.6.2):
 *  1. Descarta piezas y joyas dominadas (otra igual o mejor en puntos pedidos, ranuras, defensa y sin más penalizaciones).
 *  2. Recorre las combinaciones de 5 piezas con poda por viabilidad (¿llegan los puntos aunque se pongan las mejores
 *     joyas en todas las ranuras?) y por puntuación (cota superior de defensa menos el mínimo de joyas imprescindibles).
 *  3. Para cada combinación completa busca la colocación que GASTA MENOS RANURAS (profundización iterativa): se prefiere una joya
 *     pequeña que justo llegue al nivel antes que una grande que se pase, y las ranuras sobrantes quedan libres para otras habilidades.
 *  4. Guarda las [POOL_K] mejores por (defensa máxima − ranuras gastadas) y las reordena con criterios de sinergia:
 *     habilidades extra activas (+) y habilidades negativas activas (−). Devuelve [KEEP] sets distintos entre sí.
 */
object AutoSolver {
    private const val KEEP = 5
    private const val POOL_K = 60
    private const val W_DEF = 10L
    private const val W_SLOT = 250L
    private const val W_EXTRA = 900L
    private const val W_NEG = 6000L

    private class PC(val piece: AbPiece, val v: IntArray, val neg: Int)
    private class DC(val deco: AbDeco, val size: Int, val v: IntArray)
    private class Cand(val score: Long, val pieces: List<PC>, val placed: IntArray)

    /**
     * [skillMin]: puntos del primer nivel positivo de cada árbol (para contar las habilidades extra que quedan activas).
     * Si falta un árbol se supone 10.
     */
    fun solve(
        need: Map<Long, Int>,
        pool: AbPool,
        charmSlots: Int,
        timeoutMs: Long = 8000L,
        skillMin: Map<Long, Int> = emptyMap(),
        isActive: () -> Boolean = { true },
    ): AbOutcome {
        if (need.isEmpty()) return AbOutcome(AbStatus.IMPOSSIBLE, emptyList())
        val trees = need.keys.toList()
        val n = trees.size
        val index = HashMap<Long, Int>()
        trees.forEachIndexed { i, t -> index[t] = i }
        val needV = IntArray(n) { i -> need.getValue(trees[i]) }
        val charm = charmSlots.coerceIn(0, 3)

        fun vec(p: Map<Long, Int>): IntArray {
            val v = IntArray(n)
            for ((t, x) in p) {
                val i = index[t]
                if (i != null) v[i] = x
            }
            return v
        }

        /** Suma de puntos negativos en árboles que no se han pedido (0 o menos). */
        fun negOf(p: Map<Long, Int>): Int {
            var s = 0
            for ((t, x) in p) if (x < 0 && !index.containsKey(t)) s += x
            return s
        }

        fun dominates(b: IntArray, a: IntArray): Boolean {
            for (i in 0 until n) if (b[i] < a[i]) return false
            return true
        }

        // ---- Joyas: solo las que suben algún árbol pedido; se descartan las dominadas ----
        val all = pool.decos.map { d -> DC(d, d.size, vec(d.pts)) }.filter { d -> d.v.any { x -> x > 0 } }
        val decos = all.filterIndexed { ia, a ->
            all.withIndex().none { (ib, b) ->
                ib != ia && b.size <= a.size && dominates(b.v, a.v) &&
                    (b.size < a.size || !a.v.contentEquals(b.v) || ib < ia)
            }
        }
        val ratio = DoubleArray(n) { i -> decos.filter { d -> d.v[i] > 0 }.maxOfOrNull { d -> d.v[i].toDouble() / d.size } ?: 0.0 }
        // Máximo de puntos que da UNA sola joya en cada árbol: sirve para saber cuántas joyas hacen falta como mínimo.
        val byTree = List(n) { i ->
            decos.indices.filter { j -> decos[j].v[i] > 0 }
                .sortedWith(compareByDescending<Int> { j -> decos[j].v[i].toDouble() / decos[j].size }.thenByDescending { j -> decos[j].v[i] })
        }

        // ---- Piezas por ranura: solo las no dominadas (también por penalizaciones en otros árboles) ----
        val lists = ArrayList<List<PC>>(5)
        for (s in 0 until 5) {
            val c = pool.pieces[s].map { p -> PC(p, vec(p.pts), negOf(p.pts)) }
            val keep = c.filterIndexed { ia, a ->
                c.withIndex().none { (ib, b) ->
                    ib != ia && dominates(b.v, a.v) && b.piece.slots >= a.piece.slots && b.piece.maxDef >= a.piece.maxDef &&
                        b.neg >= a.neg &&
                        (!a.v.contentEquals(b.v) || b.piece.slots != a.piece.slots || b.piece.maxDef != a.piece.maxDef || b.neg != a.neg || ib < ia)
                }
            }
            lists.add(
                keep.sortedWith(
                    compareByDescending<PC> { p -> p.v.sumOf { x -> maxOf(x, 0) } }
                        .thenByDescending { p -> p.piece.slots }
                        .thenByDescending { p -> p.piece.maxDef },
                ),
            )
            if (keep.isEmpty()) return AbOutcome(AbStatus.IMPOSSIBLE, emptyList())
        }
        val sufV = Array(6) { IntArray(n) }
        val sufS = IntArray(6)
        val sufDef = IntArray(6)
        for (k in 4 downTo 0) {
            for (i in 0 until n) sufV[k][i] = sufV[k + 1][i] + maxOf(0, lists[k].maxOf { p -> p.v[i] })
            sufS[k] = sufS[k + 1] + lists[k].maxOf { p -> p.piece.slots }
            sufDef[k] = sufDef[k + 1] + lists[k].maxOf { p -> p.piece.maxDef }
        }

        val start = System.nanoTime()
        val limit = timeoutMs * 1_000_000L
        var timedOut = false
        var nodes = 0L
        val failed = HashSet<String>()
        val leafMemo = HashMap<String, IntArray?>()
        val stack = ArrayList<Int>() // pares (índice de joya, bin) de la colocación en curso

        fun keyOf(def: IntArray, bins: IntArray, limitSlots: Int, ordered: Boolean): String {
            val sb = StringBuilder()
            for (x in def) sb.append(x).append(',')
            sb.append('|')
            for (x in if (ordered) bins else bins.sortedArray()) sb.append(x)
            sb.append('|').append(limitSlots)
            return sb.toString()
        }

        /**
         * ¿Se pueden cubrir los puntos que faltan ([def]) gastando como máximo [limitSlots] ranuras en las ranuras [bins]?
         * Si sí, deja en [stack] la colocación (índice de joya, ranura) y devuelve true.
         */
        fun place(def: IntArray, bins: IntArray, limitSlots: Int): Boolean {
            var i = -1
            for (k in 0 until n) if (def[k] > 0) { i = k; break }
            if (i < 0) return true
            if (limitSlots <= 0) return false
            var cap = 0
            for (b in bins) cap += b
            if (ratio[i] <= 0.0 || def[i] / ratio[i] > minOf(cap, limitSlots) + 1e-9) return false
            val key = keyOf(def, bins, limitSlots, false)
            if (key in failed) return false
            for (j in byTree[i]) {
                val d = decos[j]
                var seen = 0
                for (b in bins.indices) {
                    val c = bins[b]
                    if (c < d.size || d.size > limitSlots || ((seen shr c) and 1) == 1) continue
                    seen = seen or (1 shl c)
                    for (k in 0 until n) def[k] -= d.v[k]
                    bins[b] -= d.size
                    stack.add(j); stack.add(b)
                    if (place(def, bins, limitSlots - d.size)) return true
                    stack.removeAt(stack.size - 1); stack.removeAt(stack.size - 1)
                    bins[b] += d.size
                    for (k in 0 until n) def[k] += d.v[k]
                }
            }
            if (failed.size > 1_500_000) failed.clear()
            failed.add(key)
            return false
        }

        val cands = ArrayList<Cand>() // ordenadas de mayor a menor puntuación
        val chosen = arrayOfNulls<PC>(5)
        val cur = IntArray(n)

        fun record(placed: IntArray, maxDef: Int) {
            var used = 0
            var q = 0
            while (q < placed.size) { used += decos[placed[q]].size; q += 2 }
            val score = maxDef * W_DEF - used * W_SLOT
            if (cands.size >= POOL_K && score <= cands.last().score) return
            cands.add(Cand(score, chosen.map { p -> p!! }, placed))
            cands.sortByDescending { f -> f.score }
            while (cands.size > POOL_K) cands.removeAt(cands.size - 1)
        }

        fun dfs(k: Int, curDef: Int) {
            if (timedOut) return
            nodes++
            if ((nodes and 255L) == 0L && (System.nanoTime() - start > limit || !isActive())) {
                timedOut = true
                return
            }
            var slotsNow = charm
            for (q in 0 until k) slotsNow += chosen[q]!!.piece.slots
            val capMax = slotsNow + sufS[k]
            var lbSlots = 0
            for (i in 0 until n) {
                val tot = cur[i] + sufV[k][i]
                if (tot < needV[i] && tot + ratio[i] * capMax < needV[i] - 1e-9) return
                val missing = needV[i] - tot
                if (missing > 0 && ratio[i] > 0.0) lbSlots = maxOf(lbSlots, Math.ceil(missing / ratio[i] - 1e-9).toInt())
            }
            // Cota superior de la puntuación: la mejor defensa posible menos las ranuras imprescindibles.
            val ub = (curDef + sufDef[k]) * W_DEF - lbSlots * W_SLOT
            if (cands.size >= POOL_K && ub <= cands.last().score) return
            if (k == 5) {
                val def = IntArray(n) { i -> needV[i] - cur[i] }
                val bins = IntArray(6) { b -> if (b < 5) chosen[b]!!.piece.slots else charm }
                val key = keyOf(def, bins, 0, true)
                val placed: IntArray? = if (key in leafMemo) {
                    leafMemo[key]
                } else {
                    var lb = 0
                    var feasible = true
                    for (i in 0 until n) {
                        if (def[i] > 0) {
                            if (ratio[i] <= 0.0) feasible = false else lb = maxOf(lb, Math.ceil(def[i] / ratio[i] - 1e-9).toInt())
                        }
                    }
                    var r: IntArray? = null
                    if (feasible) {
                        val maxL = bins.sum()
                        var l = lb
                        while (l <= maxL && r == null) {
                            stack.clear()
                            if (place(def.copyOf(), bins.copyOf(), l)) r = stack.toIntArray()
                            l++
                        }
                        stack.clear()
                    }
                    if (leafMemo.size > 300_000) leafMemo.clear()
                    leafMemo[key] = r
                    r
                }
                if (placed != null) record(placed, curDef)
                return
            }
            for (p in lists[k]) {
                chosen[k] = p
                for (i in 0 until n) cur[i] += p.v[i]
                dfs(k + 1, curDef + p.piece.maxDef)
                for (i in 0 until n) cur[i] -= p.v[i]
                if (timedOut) return
            }
        }
        dfs(0, 0)

        if (cands.isEmpty()) return AbOutcome(if (timedOut) AbStatus.TIMEOUT else AbStatus.IMPOSSIBLE, emptyList())

        // ---- Se construyen las soluciones completas y se reordenan con la sinergia ----
        class Full(val cand: Cand, val sol: AbSolution, val score: Long)
        val fulls = cands.map { f ->
            val decoLists = List(6) { ArrayList<AbDeco>() }
            var q = 0
            while (q < f.placed.size) {
                decoLists[f.placed[q + 1]].add(decos[f.placed[q]].deco)
                q += 2
            }
            val totals = HashMap<Long, Int>()
            f.pieces.forEach { p -> p.piece.pts.forEach { (t, v) -> totals[t] = (totals[t] ?: 0) + v } }
            decoLists.forEach { l -> l.forEach { d -> d.pts.forEach { (t, v) -> totals[t] = (totals[t] ?: 0) + v } } }
            var extra = 0
            var negative = 0
            for ((t, v) in totals) {
                if (v <= -10) negative++
                else if (!index.containsKey(t) && v >= (skillMin[t] ?: 10)) extra++
            }
            val sol = AbSolution(
                f.pieces.map { p -> p.piece }, decoLists, totals,
                f.pieces.sumOf { p -> p.piece.def }, f.pieces.sumOf { p -> p.piece.maxDef },
            )
            Full(f, sol, f.score + extra * W_EXTRA - negative * W_NEG)
        }.sortedByDescending { x -> x.score }

        // Sets distintos entre sí: cada uno cambia al menos 2 piezas respecto a los ya elegidos.
        val picked = ArrayList<Full>()
        for (x in fulls) {
            if (picked.size >= KEEP) break
            val same = picked.any { y -> x.sol.pieces.indices.count { i -> x.sol.pieces[i].ref.id == y.sol.pieces[i].ref.id } >= 4 }
            if (!same) picked.add(x)
        }
        for (x in fulls) {
            if (picked.size >= KEEP) break
            if (x !in picked) picked.add(x)
        }
        return AbOutcome(AbStatus.OK, picked.map { x -> x.sol }, !timedOut)
    }
}
