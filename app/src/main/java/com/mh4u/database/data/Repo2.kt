package com.mh4u.database.data

import android.database.Cursor
import java.util.concurrent.ConcurrentHashMap
import com.mh4u.database.data.Repo.piece
import com.mh4u.database.data.Repo.ref

data class Weapon(
    val ref: Ref, val wtype: String, val parent: Long, val depth: Int, val attack: Int,
    val element: String, val elemAtk: String, val element2: String, val elem2Atk: String,
    val awaken: String, val awakenAtk: String, val defense: String, val sharp: String, val affinity: String,
    val slots: Int, val creation: String, val upgrade: String, val isFinal: Boolean,
    val extra: List<Pair<String, String>>,
    val family: Long = 0L,
    /** true si se puede fabricar directamente (tiene receta "Crear"): se marca con el martillito. */
    val craft: Boolean = false,
)
/**
 * Lo mínimo que pinta una fila de la lista de armas (sin costes, munición ni extras de ficha).
 * La ficha, la familia y los hijos siguen usando el modelo completo [Weapon].
 */
class WeaponListEntry(
    val ref: Ref, val parent: Long, val depth: Int, val attack: Int,
    val element: String, val elemAtk: String, val element2: String, val elem2Atk: String,
    val awaken: String, val awakenAtk: String, val defense: String, val sharp: String, val affinity: String,
    val slots: Int, val craft: Boolean,
    /** true si el arma no tiene mejoras posteriores (forma final de su rama). */
    val leaf: Boolean = false,
    /** Munición y disparo rápido / fuego en cuclillas (solo ballestas): texto crudo de la base, para poder filtrar la lista. */
    val ammo: String = "",
    val special: String = "",
    /**
     * Datos propios del tipo para la vista previa de la lista (texto crudo de la base):
     *  Cornamusa: x1 = notas · Hacha Espada / Hacha Cargada: x1 = vial · Lanza Pistola: x1 = tipo de disparo ·
     *  Arco: x1 = tipo de arco, x2 = revestimientos, x3 = cargas · Ballestas: x1 = recarga, x2 = retroceso, x3 = desviación (solo ligera).
     */
    val x1: String = "",
    val x2: String = "",
    val x3: String = "",
)
/** Una melodía de cornamusa: [song] = secuencia de notas, [duration]/[extension] tal como están en la base. */
class HornMelody(
    val song: String, val name: String, val effect1: String, val effect2: String,
    val duration: String, val extension: String,
)
data class QuestListRow(
    val id: Long, val name: String, val rank: String, val stars: Int, val goal: String,
    val goalType: Int, val hunterType: Int, val type: String,
)
/** Todo lo que necesita la ficha de un arma, cargado de una sola vez. */
class WeaponBundle(
    val w: Weapon, val family: FamilyView, val comps: List<Comp>, val desc: String,
    /** Melodías que puede tocar la cornamusa (vacío en cualquier otro tipo de arma). */
    val melodies: List<HornMelody> = emptyList(),
)

/**
 * Familia de un arma: [trunk] = línea principal (sin el arma final), [branches] = ramas que salen de la línea
 * principal con el nivel donde salen, [finals] = todas las armas finales (la de la línea principal primero).
 */
class FamilyView(val size: Int, val trunk: List<Weapon>, val branches: List<Pair<Int, Weapon>>, val finals: List<Weapon>)

data class UsedIn(val item: Ref, val itemType: String, val recipe: String, val qty: Int)
data class SetMaterial(val item: Ref, val qty: Int, val key: Boolean)
data class ArmorSetData(
    val family: Family,
    val pieces: List<Piece>,
    val skills: Map<Long, List<SkillPts>>,
    val compsByPiece: Map<Long, List<Comp>>,
    val materials: List<SetMaterial>,
)
/** Pieza de un set tal como se enseña en la lista de armaduras (nombre, icono y ranuras). */
data class CardPiece(val ref: Ref, val slots: Int)
data class SetCard(val family: Family, val pieces: List<CardPiece>, val def: Int, val maxDef: Int, val skills: List<SkillPts>)
private class ArmorRow(val family: Long, val slot: String, val slots: Int, val def: Int, val maxDef: Int, val ref: Ref)
/** Un set real de armadura: [main] es la fila que lo representa y [members] todas las filas de `armor_families` que lo forman. */
private class ArmorGroup(val main: Family, val members: List<Long>)
private class FamRow(val id: Long, val name: String, val rarity: Int, val rank: String)
private class FamPiece(val family: Long, val slot: String, val hunter: Int, val enName: String)
data class QuestFull(
    val id: Long, val name: String, val goal: String, val hub: String, val rank: String, val stars: Int,
    val location: String, val timeLimit: Int, val fee: Int, val reward: Int, val hrp: Int,
    val subGoal: String, val flavor: String, val subReward: Int, val subHrp: Int,
)
data class QMonster(val mon: Mon, val unstable: Boolean, val hyper: Boolean)
data class QReward(val slot: String, val ref: Ref, val pct: Int, val stack: Int)
data class LocRow(val id: Long, val name: String, val map: String)
data class LocMon(val mon: Mon, val start: Int, val move: String, val rest: Int)
data class GatherItem(val area: String, val site: String, val fixed: Boolean, val rare: Boolean, val ref: Ref, val qty: Int, val pct: Int)
data class DecoRow(val ref: Ref, val slots: Int)
data class SkillReq(val treeId: Long, val name: String, val req: Int)
data class CompFor(val createdId: Long, val type: String, val item: Ref, val qty: Int)

object Repo2 {
    // ---------- Weapons ----------
    private const val WEAPON_COLS =
        "w.wtype, w.parent_id, w.tree_depth, w.attack, w.element, w.element_attack, w.element_2, w.element_2_attack, " +
            "w.awaken, w.awaken_attack, w.defense, w.sharpness, w.affinity, w.num_slots, w.creation_cost, w.upgrade_cost, w.final, " +
            "w.horn_notes, w.shelling_type, w.phial, w.charges, w.coatings, w.recoil, w.reload_speed, w.rapid_fire, " +
            "w.deviation, w.ammo, w.special_ammo, w.family, " +
            "EXISTS(SELECT 1 FROM components c WHERE c.created_item_id=w._id AND c.type LIKE 'Create%')"

    private val extraKeys = listOf(
        "horn_notes", "shelling_type", "phial", "charges", "coatings", "recoil",
        "reload_speed", "rapid_fire", "deviation", "ammo", "special_ammo",
    )

    private fun Cursor.weapon(): Weapon {
        val o = 5
        fun s(i: Int) = getString(o + i) ?: ""
        return Weapon(
            ref(0), s(0), getLong(o + 1), getInt(o + 2), getInt(o + 3),
            s(4), s(5), s(6), s(7), s(8), s(9), s(10), s(11), s(12),
            getInt(o + 13), s(14), s(15), getInt(o + 16) == 1,
            extraKeys.withIndex().map { (i, k) -> k to s(17 + i) }.filter { p -> p.second.isNotBlank() },
            getLong(o + 28), getInt(o + 29) == 1,
        )
    }

    private fun weaponSql(where: String) =
        "SELECT ${Repo.ref()}, $WEAPON_COLS FROM weapons w JOIN items i ON i._id=w._id WHERE $where ORDER BY w._id"

    fun weaponsOfType(type: String): List<Weapon> = Db.query(weaponSql("w.wtype=?"), type) { it.weapon() }

    /**
     * Lista del árbol de un tipo: mismas columnas visibles que antes, pero sin icon_name/icon_color,
     * costes, munición ni la lista de extras. Mismo WHERE y mismo ORDER BY (w._id) que weaponsOfType.
     */
    fun weaponListOfType(type: String): List<WeaponListEntry> = Db.query(
        "SELECT ${Repo.ref()}, w.parent_id, w.tree_depth, w.attack, w.element, w.element_attack, " +
            "w.element_2, w.element_2_attack, w.awaken, w.awaken_attack, w.defense, w.sharpness, w.affinity, w.num_slots, " +
            "EXISTS(SELECT 1 FROM components c WHERE c.created_item_id=w._id AND c.type LIKE 'Create%'), " +
            "NOT EXISTS(SELECT 1 FROM weapons x WHERE x.parent_id=w._id), " +
            "CASE WHEN w.wtype IN ('Light Bowgun','Heavy Bowgun') THEN w.ammo ELSE '' END, " +
            "CASE WHEN w.wtype IN ('Light Bowgun','Heavy Bowgun') THEN w.special_ammo ELSE '' END, " +
            "CASE w.wtype WHEN 'Hunting Horn' THEN w.horn_notes WHEN 'Switch Axe' THEN w.phial WHEN 'Charge Blade' THEN w.phial " +
            "WHEN 'Gunlance' THEN w.shelling_type WHEN 'Bow' THEN w.recoil " +
            "WHEN 'Light Bowgun' THEN w.reload_speed WHEN 'Heavy Bowgun' THEN w.reload_speed ELSE '' END, " +
            "CASE w.wtype WHEN 'Bow' THEN w.coatings WHEN 'Light Bowgun' THEN w.recoil WHEN 'Heavy Bowgun' THEN w.recoil ELSE '' END, " +
            "CASE w.wtype WHEN 'Light Bowgun' THEN w.deviation WHEN 'Bow' THEN w.charges ELSE '' END " +
            "FROM weapons w JOIN items i ON i._id=w._id WHERE w.wtype=? ORDER BY w._id", type
    ) { c ->
        fun s(i: Int) = c.getString(5 + i) ?: ""
        WeaponListEntry(
            c.ref(0), c.getLong(5), c.getInt(6), c.getInt(7),
            s(3), s(4), s(5), s(6), s(7), s(8), s(9), s(10), s(11),
            c.getInt(17), c.getInt(18) == 1, c.getInt(19) == 1,
            c.getString(20) ?: "", c.getString(21) ?: "",
            c.getString(22) ?: "", c.getString(23) ?: "", c.getString(24) ?: "",
        )
    }

    /** Melodías de una cornamusa a partir de sus notas (p. ej. "WBR"), en el orden de la base. */
    fun hornMelodies(notes: String): List<HornMelody> = Db.query(
        "SELECT song, name, effect1, effect2, duration, extension FROM horn_melodies WHERE notes=? ORDER BY _id", notes,
    ) { c ->
        fun s(i: Int) = c.getString(i) ?: ""
        HornMelody(s(0), s(1), s(2), s(3), s(4), s(5))
    }

    fun weapon(id: Long): Weapon? = Db.query(weaponSql("w._id=?"), id) { it.weapon() }.firstOrNull()
    fun weaponChildren(id: Long): List<Weapon> = Db.query(weaponSql("w.parent_id=?"), id) { it.weapon() }

    /** Arma + su familia + materiales + descripción en una sola carga (la ficha no vuelve a consultar nada). */
    fun weaponBundle(id: Long): WeaponBundle? {
        val all = Db.query(
            weaponSql("w.family=(SELECT family FROM weapons WHERE _id=?)"), id,
        ) { it.weapon() }
        val w = all.firstOrNull { x -> x.ref.id == id } ?: weapon(id) ?: return null
        val fam = buildFamily(scopeToLine(w, if (all.isEmpty()) listOf(w) else all))
        val notes = w.extra.firstOrNull { p -> p.first == "horn_notes" }?.second.orEmpty()
        val melodies = if (w.wtype == "Hunting Horn" && notes.isNotBlank()) hornMelodies(notes) else emptyList()
        return WeaponBundle(w, fam, Repo.components(id), Repo.item(id)?.desc.orEmpty(), melodies)
    }

    /**
     * Recorta el árbol al que le corresponde a [w]:
     *  - arma primaria (raíz del árbol): se enseña la familia completa;
     *  - cualquier otra arma: solo su línea de mejoras, es decir, sus ancestros hasta la raíz, ella misma y todo lo que
     *    sale de ella (mejoras alternativas y ramas posteriores). Las ramas hermanas de otros ancestros no se incluyen.
     */
    private fun scopeToLine(w: Weapon, all: List<Weapon>): List<Weapon> {
        val byId = all.associateBy { x -> x.ref.id }
        if (w.parent <= 0L || w.ref.id == w.family || byId[w.parent] == null) return all
        val keep = LinkedHashSet<Long>()
        // Ancestros (con protección contra ciclos).
        var cur: Weapon? = w
        while (cur != null && keep.add(cur.ref.id)) cur = byId[cur.parent]
        // Descendientes.
        val kids = all.groupBy { x -> x.parent }
        val stack = ArrayDeque<Long>()
        stack.add(w.ref.id)
        while (stack.isNotEmpty()) {
            val id = stack.removeLast()
            kids[id]?.forEach { c -> if (keep.add(c.ref.id)) stack.add(c.ref.id) }
        }
        return all.filter { x -> x.ref.id in keep }
    }

    private fun buildFamily(all: List<Weapon>): FamilyView {
        val kids = all.groupBy { x -> x.parent }
        val root = all.firstOrNull { x -> x.ref.id == x.family } ?: all.firstOrNull { x -> x.parent <= 0L } ?: all.first()
        val trunk = ArrayList<Weapon>()
        val seen = HashSet<Long>()
        var cur: Weapon? = root
        while (cur != null && seen.add(cur.ref.id)) {
            trunk.add(cur)
            cur = kids[cur.ref.id]?.minByOrNull { x -> x.ref.id }
        }
        val trunkIds = trunk.map { x -> x.ref.id }.toSet()
        val branches = ArrayList<Pair<Int, Weapon>>()
        for (t in trunk) {
            kids[t.ref.id]?.sortedBy { x -> x.ref.id }?.forEach { c ->
                if (c.ref.id !in trunkIds) branches.add((t.depth + 1) to c)
            }
        }
        val leaves = all.filter { x -> kids[x.ref.id].isNullOrEmpty() }.sortedBy { x -> x.ref.id }
        val last = trunk.last()
        val finals = if (trunk.size <= 1) emptyList() else listOf(last) + leaves.filter { x -> x.ref.id != last.ref.id }
        val line = if (trunk.size <= 1) trunk else trunk.dropLast(1)
        return FamilyView(all.size, line, branches, finals)
    }

    // ---------- Quests ----------
    // Las misiones de evento sin nombre en ningún idioma (60 en la base actual, sin objetivo, monstruos ni recompensas)
    // son marcadores vacíos: no se listan. La base de datos no se modifica; solo se filtra la consulta.
    private const val QUEST_NOT_EMPTY = "TRIM(COALESCE(name,'')) <> ''"

    fun hubs(): List<String> = Db.query("SELECT DISTINCT hub FROM quests WHERE $QUEST_NOT_EMPTY") { it.str(0) }

    fun quests(hub: String): List<QuestListRow> = Db.query(
        "SELECT _id, ${Db.loc("name")}, rank, stars, ${Db.loc("goal")}, goal_type, hunter_type, type " +
            "FROM quests WHERE hub=? AND $QUEST_NOT_EMPTY ORDER BY sort_order", hub
    ) { QuestListRow(it.getLong(0), it.str(1), it.str(2), it.getInt(3), it.str(4), it.getInt(5), it.getInt(6), it.str(7)) }

    /** Misiones que desbloquean intercambios del Wyporium (sede virtual "Trades" de la lista de misiones). */
    fun tradeQuests(): List<QuestListRow> = Db.query(
        "SELECT _id, ${Db.loc("name")}, rank, stars, ${Db.loc("goal")}, goal_type, hunter_type, type " +
            "FROM quests WHERE _id IN (SELECT DISTINCT unlock_quest_id FROM wyporium_trade) AND $QUEST_NOT_EMPTY " +
            "ORDER BY stars, sort_order"
    ) { QuestListRow(it.getLong(0), it.str(1), it.str(2), it.getInt(3), it.str(4), it.getInt(5), it.getInt(6), it.str(7)) }

    fun quest(id: Long): QuestFull? = Db.query(
        "SELECT q._id, ${Db.loc("q.name")}, ${Db.loc("q.goal")}, q.hub, q.rank, q.stars, " +
            "COALESCE(${Db.loc("l.name")},''), q.time_limit, q.fee, q.reward, q.hrp, " +
            "${Db.loc("q.sub_goal")}, ${Db.loc("q.flavor")}, q.sub_reward, q.sub_hrp " +
            "FROM quests q LEFT JOIN locations l ON l._id=q.location_id WHERE q._id=?", id
    ) {
        QuestFull(
            it.getLong(0), it.str(1), it.str(2), it.str(3), it.str(4), it.getInt(5), it.str(6),
            it.getInt(7), it.getInt(8), it.getInt(9), it.getInt(10), it.str(11), it.str(12), it.getInt(13), it.getInt(14),
        )
    }.firstOrNull()

    fun questMonsters(id: Long): List<QMonster> = Db.query(
        "SELECT m._id, ${Db.loc("m.name")}, m.icon_name, m.class, mq.unstable, mq.hyper FROM monster_to_quest mq " +
            "JOIN monsters m ON m._id=mq.monster_id WHERE mq.quest_id=? ORDER BY mq._id", id
    ) {
        QMonster(Mon(it.getLong(0), it.str(1), it.str(2), it.str(3) == "1"), it.str(4) == "yes", it.getInt(5) == 1)
    }

    fun questRewards(id: Long): List<QReward> = Db.query(
        "SELECT r.reward_slot, ${Repo.ref()}, r.percentage, r.stack_size FROM quest_rewards r " +
            "JOIN items i ON i._id=r.item_id WHERE r.quest_id=? ORDER BY r.reward_slot, r.percentage DESC", id
    ) { QReward(it.str(0), it.ref(1), it.getInt(6), it.getInt(7)) }

    // ---------- Locations ----------
    fun locations(): List<LocRow> = Db.query(
        "SELECT _id, ${Db.loc("name")}, map FROM locations ORDER BY _id"
    ) { LocRow(it.getLong(0), it.str(1), it.str(2)) }

    fun location(id: Long): LocRow? = Db.query(
        "SELECT _id, ${Db.loc("name")}, map FROM locations WHERE _id=?", id
    ) { LocRow(it.getLong(0), it.str(1), it.str(2)) }.firstOrNull()

    fun locationMonsters(id: Long): List<LocMon> = Db.query(
        "SELECT m._id, ${Db.loc("m.name")}, m.icon_name, m.class, h.start_area, h.move_area, h.rest_area " +
            "FROM monster_habitat h JOIN monsters m ON m._id=h.monster_id WHERE h.location_id=? ORDER BY 2", id
    ) {
        LocMon(Mon(it.getLong(0), it.str(1), it.str(2), it.str(3) == "1"), it.getInt(4), it.str(5), it.getInt(6))
    }

    fun locationGathering(id: Long, rank: String): List<GatherItem> = Db.query(
        "SELECT g.area, g.site, g.fixed, g.rare, ${Repo.ref()}, g.quantity, g.percentage FROM gathering g " +
            "JOIN items i ON i._id=g.item_id WHERE g.location_id=? AND g.rank=? " +
            "ORDER BY g.area, g.site, g.fixed DESC, g.rare, g.group_num, g.percentage DESC", id, rank
    ) { GatherItem(it.str(0), it.str(1), it.getInt(2) == 1, it.getInt(3) == 1, it.ref(4), it.getInt(9), it.getInt(10)) }

    // ---------- Combining and decorations ----------
    fun allCombos(): List<Combo> = Db.query(Repo.comboSql("1=1", "c._id")) { c ->
        Combo(c.ref(0), c.getInt(5), c.getInt(6), c.ref(7), c.ref(12))
    }

    fun decorations(): List<DecoRow> = Db.query(
        "SELECT ${Repo.ref()}, d.num_slots FROM decorations d JOIN items i ON i._id=d._id ORDER BY 2"
    ) { DecoRow(it.ref(), it.getInt(5)) }

    // ---------- Helpers for wishlists and the set builder ----------
    fun refs(ids: List<Long>): Map<Long, Ref> {
        if (ids.isEmpty()) return emptyMap()
        return Db.query("SELECT ${Repo.ref()} FROM items i WHERE i._id IN (${ids.joinToString(",")})") { it.ref() }
            .associateBy { r -> r.id }
    }

    fun piecesByIds(ids: List<Long>): Map<Long, Piece> {
        if (ids.isEmpty()) return emptyMap()
        return Db.query(
            "SELECT ${Repo.ref()}, ${Repo.PIECE_COLS} FROM armor a JOIN items i ON i._id=a._id WHERE a._id IN (${ids.joinToString(",")})"
        ) { it.piece() }.associateBy { p -> p.ref.id }
    }

    /** Ranuras que ocupa cada joya (1 a 3). */
    fun decoSlotsOf(ids: List<Long>): Map<Long, Int> {
        if (ids.isEmpty()) return emptyMap()
        return Db.query("SELECT _id, num_slots FROM decorations WHERE _id IN (${ids.joinToString(",")})") {
            it.getLong(0) to it.getInt(1)
        }.toMap()
    }

    fun armorBySlot(slot: String): List<Piece> = Db.query(
        "SELECT ${Repo.ref()}, ${Repo.PIECE_COLS} FROM armor a JOIN items i ON i._id=a._id WHERE a.slot=? " +
            "ORDER BY i.rarity DESC, 2", slot
    ) { it.piece() }

    fun skillReqs(treeIds: List<Long>): Map<Long, List<SkillReq>> {
        if (treeIds.isEmpty()) return emptyMap()
        return Db.query(
            "SELECT skill_tree_id, ${Db.loc("name")}, required_skill_tree_points FROM skills " +
                "WHERE skill_tree_id IN (${treeIds.joinToString(",")})"
        ) { SkillReq(it.getLong(0), it.str(1), it.getInt(2)) }.groupBy { r -> r.treeId }
    }

    fun componentsFor(ids: List<Long>): List<CompFor> {
        if (ids.isEmpty()) return emptyList()
        return Db.query(
            "SELECT c.created_item_id, c.type, ${Repo.ref()}, c.quantity FROM components c " +
                "JOIN items i ON i._id=c.component_item_id WHERE c.created_item_id IN (${ids.joinToString(",")}) ORDER BY c._id"
        ) { CompFor(it.getLong(0), it.str(1), it.ref(2), it.getInt(7)) }
    }

    // ---------- Armor set cards (expandable list) ----------
    private val slotKeys = listOf("Head", "Body", "Arms", "Waist", "Legs")

    private val slotRank = slotKeys.withIndex().associate { (i, k) -> k to i }
    private val versionSuffixes = setOf("S", "U", "X", "Z", "EX")

    /**
     * Sets reales de una rareza. La base tiene dos defectos que se corrigen al leer:
     *  1. TODAS las filas de `armor_families` vienen marcadas como "ambos tipos" (hunter_type = 2), así que cada set de espadachín salía
     *     también en la pestaña de artillero y al revés. El tipo de cada set se saca ahora de sus piezas.
     *  2. Algunos sets están repartidos en varias filas (p. ej. Kirin: cuerno, chaqueta, brazos y piernas en una y la cintura en otra).
     *     Las filas incompletas (menos de 5 piezas) se unen si coinciden rango, tipo de cazador, nombre base del monstruo (primera palabra
     *     del nombre en inglés) y sufijo de versión (S, U, X, Z, EX), y sus piezas no se pisan. Si hay choque de ranuras no se une nada.
     */
    private fun armorGroups(rarity: Int): List<ArmorGroup> {
        val fams = Db.query(
            "SELECT _id, ${Db.loc("name")}, rarity, rank FROM armor_families WHERE rarity=? ORDER BY _id", rarity,
        ) { FamRow(it.getLong(0), it.str(1), it.getInt(2), it.str(3)) }
        if (fams.isEmpty()) return emptyList()
        val ids = fams.joinToString(",") { f -> f.id.toString() }
        val pieces = Db.query(
            "SELECT a.family, a.slot, a.hunter_type, i.name FROM armor a JOIN items i ON i._id=a._id WHERE a.family IN ($ids)",
        ) { FamPiece(it.getLong(0), it.str(1), it.getInt(2), it.str(3)) }.groupBy { p -> p.family }

        fun hunterOf(f: FamRow): Int {
            val types = pieces[f.id].orEmpty().map { p -> p.hunter }.toSet()
            return if (types.size == 1) types.first() else 2
        }
        fun topSlot(f: FamRow): Int = pieces[f.id].orEmpty().minOfOrNull { p -> slotRank[p.slot] ?: 9 } ?: 9
        fun group(members: List<FamRow>): ArmorGroup {
            val main = members.sortedWith(compareBy<FamRow>({ f -> topSlot(f) }, { f -> f.id })).first()
            return ArmorGroup(Family(main.id, main.name, main.rarity, hunterOf(main)), members.map { f -> f.id })
        }

        val result = ArrayList<ArmorGroup>()
        val partial = LinkedHashMap<List<Any>, MutableList<FamRow>>()
        for (f in fams) {
            val ps = pieces[f.id].orEmpty()
            if (ps.isEmpty()) continue
            if (ps.size >= 5) { result.add(group(listOf(f))); continue }
            val first = ps.sortedBy { p -> slotRank[p.slot] ?: 9 }.first()
            val toks = first.enName.split(" ")
            val key: List<Any> = listOf(f.rank, hunterOf(f), toks.first(), toks.drop(1).filter { t -> t in versionSuffixes })
            partial.getOrPut(key) { ArrayList() }.add(f)
        }
        for ((_, list) in partial) {
            val slots = list.flatMap { f -> pieces[f.id].orEmpty().map { p -> p.slot } }
            val canMerge = list.size > 1 && slots.toSet().size == slots.size && slots.size <= 5
            if (canMerge) result.add(group(list)) else list.forEach { f -> result.add(group(listOf(f))) }
        }
        return result
    }

    fun armorSetCards(rarity: Int, hunter: Int): List<SetCard> {
        val groups = armorGroups(rarity).filter { g -> g.main.hunter == hunter || g.main.hunter == 2 }.sortedBy { g -> g.main.name }
        if (groups.isEmpty()) return emptyList()
        val rows = Db.query(
            "SELECT a.family, a.slot, a.num_slots, a.defense, a.max_defense, ${Repo.ref()} FROM armor a JOIN items i ON i._id=a._id " +
                "WHERE a.family IN (${groups.flatMap { g -> g.members }.joinToString(",")})"
        ) { ArmorRow(it.getLong(0), it.str(1), it.getInt(2), it.getInt(3), it.getInt(4), it.ref(5)) }
        val skills = Repo.itemSkills(rows.map { r -> r.ref.id })
        // Group once instead of filtering the whole list for every family.
        val byFamily = rows.groupBy { r -> r.family }
        return groups.map { g ->
            val mine = g.members.flatMap { id -> byFamily[id].orEmpty() }
            val totals = mine.flatMap { r -> skills[r.ref.id].orEmpty() }.groupBy { s -> s.treeId }
                .map { (t, l) -> SkillPts(t, l.first().name, l.sumOf { s -> s.pts }) }
                .filter { s -> s.pts != 0 }.sortedByDescending { s -> s.pts }
            val pieces = slotKeys.mapNotNull { k -> mine.firstOrNull { r -> r.slot == k } }.map { r -> CardPiece(r.ref, r.slots) }
            SetCard(g.main, pieces, mine.sumOf { r -> r.def }, mine.sumOf { r -> r.maxDef }, totals)
        }
    }

    /** Everything the armor set screen needs, loaded once (pieces are read a single time). */
    fun armorSetData(familyId: Long): ArmorSetData? {
        val fam0 = Repo.family(familyId) ?: return null
        // Cualquier fila del set (por ejemplo la de una pieza suelta) abre el set completo.
        val group = armorGroups(fam0.rarity).firstOrNull { g -> familyId in g.members }
        val members = group?.members ?: listOf(familyId)
        val fam = group?.main ?: fam0
        val pieces = Repo.familyPieces(members)
        val skills = Repo.itemSkills(pieces.map { p -> p.ref.id })
        val comps = Repo.familyComponents(members)
        val byPiece = comps.groupBy({ c -> c.pieceId }, { c -> c.comp })
        val mats = comps.map { c -> c.comp }.groupBy { c -> c.item.id }
            .map { (_, l) -> SetMaterial(l.first().item, l.sumOf { c -> c.qty }, l.any { c -> c.key }) }
            .sortedWith(compareByDescending<SetMaterial> { m -> m.key }.thenByDescending { m -> m.qty })
        return ArmorSetData(fam, pieces, skills, byPiece, mats)
    }

    // ---------- Which tabs have data (empty tabs are hidden) ----------
    private fun counts(sql: String, n: Int, id: Long): List<Boolean> =
        Db.query(sql, *Array<Any>(n) { id }) { c -> (0 until c.columnCount).map { i -> c.getInt(i) > 0 } }.first()

    /** uses (combining or crafting), monsters, quests, gathering */
    fun itemAvail(id: Long) = counts(
        "SELECT (SELECT COUNT(*) FROM combining WHERE item_1_id=? OR item_2_id=?) + " +
            "(SELECT COUNT(*) FROM components WHERE component_item_id=?), " +
            "(SELECT COUNT(*) FROM hunting_rewards WHERE item_id=?), (SELECT COUNT(*) FROM quest_rewards WHERE item_id=?), " +
            "(SELECT COUNT(*) FROM gathering WHERE item_id=?)", 6, id
    )

    private val itemTypes = ConcurrentHashMap<Long, String>()

    fun itemType(id: Long): String = itemTypes.getOrPut(id) {
        Db.query("SELECT type FROM items WHERE _id=?", id) { it.str(0) }.firstOrNull() ?: ""
    }

    /** Armor, weapons and decorations that need this item as a material. */
    fun itemUsedIn(id: Long): List<UsedIn> = Db.query(
        "SELECT ${Repo.ref("i2")}, i2.type, c.type, c.quantity FROM components c " +
            "JOIN items i2 ON i2._id=c.created_item_id WHERE c.component_item_id=? " +
            "ORDER BY i2.type, i2.rarity, 2", id
    ) { UsedIn(it.ref(0), it.str(5), it.str(6), it.getInt(7)) }

    /** damage, LR, HR, G, quests */
    fun monsterAvail(id: Long) = counts(
        "SELECT (SELECT COUNT(*) FROM monster_damage WHERE monster_id=?), " +
            "(SELECT COUNT(*) FROM hunting_rewards WHERE monster_id=? AND rank='LR'), " +
            "(SELECT COUNT(*) FROM hunting_rewards WHERE monster_id=? AND rank='HR'), " +
            "(SELECT COUNT(*) FROM hunting_rewards WHERE monster_id=? AND rank='G'), " +
            "(SELECT COUNT(*) FROM monster_to_quest WHERE monster_id=?)", 5, id
    )

    /** crafting, children */
    fun weaponAvail(id: Long) = counts(
        "SELECT (SELECT COUNT(*) FROM components WHERE created_item_id=?), (SELECT COUNT(*) FROM weapons WHERE parent_id=?)", 2, id
    )

    /** monsters, rewards */
    fun questAvail(id: Long) = counts(
        "SELECT (SELECT COUNT(*) FROM monster_to_quest WHERE quest_id=?), (SELECT COUNT(*) FROM quest_rewards WHERE quest_id=?)", 2, id
    )

    /** monsters, LR, HR, G */
    fun locationAvail(id: Long) = counts(
        "SELECT (SELECT COUNT(*) FROM monster_habitat WHERE location_id=?), " +
            "(SELECT COUNT(*) FROM gathering WHERE location_id=? AND rank='LR'), " +
            "(SELECT COUNT(*) FROM gathering WHERE location_id=? AND rank='HR'), " +
            "(SELECT COUNT(*) FROM gathering WHERE location_id=? AND rank='G')", 4, id
    )

    /** decorations, then Head, Body, Arms, Waist, Legs */
    fun skillAvail(id: Long): List<Boolean> {
        val slots = slotKeys.joinToString(", ") { k ->
            "(SELECT COUNT(*) FROM item_to_skill_tree its JOIN armor a ON a._id=its.item_id WHERE its.skill_tree_id=? AND a.slot='$k')"
        }
        return counts(
            "SELECT (SELECT COUNT(*) FROM item_to_skill_tree its JOIN decorations d ON d._id=its.item_id WHERE its.skill_tree_id=?), $slots", 6, id
        )
    }
}
