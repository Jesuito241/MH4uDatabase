package com.mh4u.database.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mh4u.database.data.AbDeco
import com.mh4u.database.data.AbOutcome
import com.mh4u.database.data.AbSkill
import com.mh4u.database.data.AbSolution
import com.mh4u.database.data.AbStatus
import com.mh4u.database.data.AutoRepo
import com.mh4u.database.data.AutoSolver
import com.mh4u.database.data.CharmRow
import com.mh4u.database.data.CustomWeaponRow
import com.mh4u.database.data.Repo
import com.mh4u.database.data.Repo2
import com.mh4u.database.data.SkillReq
import com.mh4u.database.data.UserDb
import com.mh4u.database.data.plain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val rankKeys = listOf("LR", "HR", "G")

/** Una línea de habilidad del resultado: árbol, puntos, habilidad activa y si fue pedida. */
private class SkillLine(val name: String, val pts: Int, val active: String?, val wanted: Boolean)

private class ShownSolution(val sol: AbSolution, val lines: List<SkillLine>)

/**
 * [charm] = ranuras del amuleto, [row] = amuleto completo (ranuras + habilidades fijas), [charmText] = sus habilidades en texto,
 * [weapon] = ranuras del arma vacía.
 */
private class ShownOutcome(
    val status: AbStatus,
    val sets: List<ShownSolution>,
    val charm: Int,
    val complete: Boolean = true,
    val row: CharmRow = CharmRow(),
    val charmText: String = "",
    val weapon: Int = 0,
)

/** Habilidad activa para unos puntos dados (positivos o negativos); null si no llega a ningún nivel. */
private fun activeSkillName(cands: List<SkillReq>, pts: Int): String? =
    if (pts > 0) {
        cands.filter { r -> r.req in 1..pts }.maxByOrNull { r -> r.req }?.name
    } else {
        cands.filter { r -> r.req in pts..-1 }.minByOrNull { r -> r.req }?.name
    }

/**
 * Constructor automático: se eligen las habilidades que se quieren, el rango, el tipo de cazador, el género, el amuleto
 * (ranuras y hasta dos habilidades fijas) y las ranuras del arma, y la app busca sets de armadura + joyas que las consigan.
 * Tiene en cuenta Torso+ (el pecho y sus joyas cuentan doble). Si no existe ninguna combinación, el resultado es "imposible".
 */
@Composable
fun AutoBuilderScreen(onMenu: () -> Unit, onItem: (Long) -> Unit, onOpenSet: (Long) -> Unit) {
    var rank by rememberSaveable { mutableIntStateOf(1) }
    var hunter by rememberSaveable { mutableIntStateOf(0) }
    var gender by rememberSaveable { mutableIntStateOf(0) }
    var charm by rememberSaveable { mutableIntStateOf(0) }
    var weapon by rememberSaveable { mutableIntStateOf(0) }
    var cs1 by rememberSaveable { mutableStateOf(0L) } // árbol de la habilidad 1 del amuleto (0 = ninguna)
    var cp1 by rememberSaveable { mutableIntStateOf(4) }
    var cs2 by rememberSaveable { mutableStateOf(0L) }
    var cp2 by rememberSaveable { mutableIntStateOf(4) }
    var picking by remember { mutableIntStateOf(0) } // 0 = ninguna, 1 o 2 = habilidad del amuleto que se está eligiendo
    var picked by rememberSaveable { mutableStateOf("") } // ids de habilidades separados por coma
    var dialog by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<ShownOutcome?>(null) }
    val scope = rememberCoroutineScope()

    Page(tr("Constructor automático", "Auto Set Builder"), true, onMenu) {
        val pool = rememberCached("AbPool", "${rankKeys[rank]}/$hunter/$gender") {
            AutoRepo.pool(rankKeys[rank], hunter, gender)
        }
        val allSkills = rememberCached("AbSkills", Unit) { AutoRepo.skills() }
        val trees = rememberCached("AsbCharmTrees", Unit) { Repo.skillTrees() }
        fun treeName(t: Long): String? = trees?.firstOrNull { x -> x.first == t }?.second
        val reachable = remember(pool) { pool?.let { p -> AutoRepo.reachableTrees(p) } }
        val pickedIds = remember(picked) { picked.split(",").mapNotNull { s -> s.toLongOrNull() } }
        val pickedSkills = remember(pickedIds, allSkills) {
            pickedIds.mapNotNull { id -> allSkills?.firstOrNull { s -> s.id == id } }
        }

        LazyColumn(Modifier.fillMaxSize()) {
            item(key = "h-rank") { Header(tr("Rango de la armadura", "Armor rank")) }
            item(key = "rank") {
                ChoiceRow(listOf(tr("Bajo", "Low"), tr("Alto", "High"), "G"), rank) { rank = it; outcome = null }
            }
            item(key = "h-hunter") { Header(tr("Cazador", "Hunter")) }
            item(key = "hunter") {
                ChoiceRow(listOf(tr("Espadachín", "Blademaster"), tr("Artillero", "Gunner")), hunter) { hunter = it; outcome = null }
            }
            item(key = "gender") {
                ChoiceRow(listOf(tr("Hombre", "Male"), tr("Mujer", "Female")), gender) { gender = it; outcome = null }
            }
            item(key = "h-charm") { Header(tr("Amuleto personalizado", "Custom charm")) }
            item(key = "charm-note") {
                Note(
                    tr(
                        "Ranuras en 0 = sin amuleto. Si ya tienes uno (por ejemplo +5 de Ataque), pon aquí sus ranuras y habilidades y la búsqueda cuenta con ellas.",
                        "Slots at 0 = no charm. If you already have one (for example +5 Attack), set its slots and skills here and the search will count them.",
                    ),
                )
            }
            item(key = "charm") { SlotChoices(charm) { charm = it; outcome = null } }
            item(key = "charm-s1") {
                ListRow(
                    if (cs1 > 0) treeName(cs1).orEmpty() else tr("Habilidad 1 del amuleto…", "Charm skill 1…"),
                    onClick = { picking = 1 },
                    trailing = {
                        if (cs1 > 0) IconButton(onClick = { cs1 = 0L; outcome = null }) { Icon(Icons.Filled.Close, contentDescription = null) }
                    },
                )
            }
            if (cs1 > 0) item(key = "charm-p1") { PointsStepper(cp1) { cp1 = it; outcome = null } }
            item(key = "charm-s2") {
                ListRow(
                    if (cs2 > 0) treeName(cs2).orEmpty() else tr("Habilidad 2 del amuleto…", "Charm skill 2…"),
                    onClick = { picking = 2 },
                    trailing = {
                        if (cs2 > 0) IconButton(onClick = { cs2 = 0L; outcome = null }) { Icon(Icons.Filled.Close, contentDescription = null) }
                    },
                )
            }
            if (cs2 > 0) item(key = "charm-p2") { PointsStepper(cp2) { cp2 = it; outcome = null } }
            item(key = "h-weapon") { Header(tr("Arma vacía (ranuras)", "Empty weapon (slots)")) }
            item(key = "weapon-note") {
                Note(
                    tr(
                        "Las ranuras del arma también llevan joyas. El set se guarda con un arma vacía de esas ranuras.",
                        "Weapon slots can hold jewels too. The set is saved with an empty weapon with those slots.",
                    ),
                )
            }
            item(key = "weapon") { SlotChoices(weapon) { weapon = it; outcome = null } }
            item(key = "h-skills") { Header(tr("Habilidades deseadas", "Wanted skills")) }
            if (pickedSkills.isEmpty()) {
                item(key = "no-skills") {
                    Note(tr("Añade las habilidades que quieres conseguir.", "Add the skills you want."))
                }
            }
            items(pickedSkills, key = { s -> "ps${s.id}" }) { s ->
                ListRow(
                    s.name,
                    subtitle = "${s.treeName} · ${s.req} " + tr("pts", "pts"),
                    trailing = {
                        IconButton(onClick = {
                            picked = pickedIds.filter { id -> id != s.id }.joinToString(",")
                            outcome = null
                        }) { Icon(Icons.Filled.Close, contentDescription = null) }
                    },
                )
            }
            item(key = "buttons") {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = { dialog = true }, enabled = allSkills != null && pool != null) {
                        Text(tr("Añadir habilidad", "Add skill"))
                    }
                    Button(
                        enabled = pickedSkills.isNotEmpty() && pool != null && !running,
                        onClick = {
                            val p = pool
                            if (p != null) {
                                // Si se piden dos niveles del mismo árbol, vale el más alto.
                                val need = HashMap<Long, Int>()
                                pickedSkills.forEach { s -> need[s.treeId] = maxOf(need[s.treeId] ?: 0, s.req) }
                                val wanted = need.keys.toSet()
                                val slots = charm
                                val wslots = weapon
                                // Habilidades fijas del amuleto: se suman a los puntos antes de buscar.
                                val fixed = HashMap<Long, Int>()
                                if (cs1 > 0 && cp1 != 0) fixed[cs1] = (fixed[cs1] ?: 0) + cp1
                                if (cs2 > 0 && cp2 != 0) fixed[cs2] = (fixed[cs2] ?: 0) + cp2
                                val charmRow = CharmRow(
                                    slots = slots,
                                    skill1 = if (cs1 > 0) cs1 else 0, pts1 = if (cs1 > 0) cp1 else 0,
                                    skill2 = if (cs2 > 0) cs2 else 0, pts2 = if (cs2 > 0) cp2 else 0,
                                )
                                // Puntos del primer nivel positivo de cada árbol: la búsqueda cuenta con ellos las habilidades extra activas.
                                val skillMin = allSkills.orEmpty().groupBy { s -> s.treeId }.mapValues { e -> e.value.minOf { s -> s.req } }
                                running = true
                                outcome = null
                                scope.launch {
                                    val shown = withContext(Dispatchers.Default) {
                                        val self = this
                                        val res: AbOutcome = AutoSolver.solve(
                                            need, p, slots, if (need.size >= 4) 20000L else 8000L, skillMin,
                                            weaponSlots = wslots, fixed = fixed,
                                        ) { self.isActive }
                                        describe(res, wanted, slots, charmRow, wslots)
                                    }
                                    outcome = shown
                                    running = false
                                }
                            }
                        },
                    ) { Text(tr("Buscar set", "Find set")) }
                }
            }
            if (running) {
                item(key = "running") {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(Modifier.width(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(tr("Buscando combinaciones…", "Searching combinations…"), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            val o = outcome
            if (o != null) {
                when (o.status) {
                    AbStatus.IMPOSSIBLE -> item(key = "impossible") {
                        Note(
                            tr(
                                "Imposible: no existe ningún set de este rango con esas habilidades, un amuleto de ${o.charm} ranuras y un arma de ${o.weapon} ranuras. " +
                                    "Prueba quitando alguna habilidad, con más ranuras en el amuleto o el arma, o con otro rango.",
                                "Impossible: no set of this rank reaches those skills with a ${o.charm}-slot charm and a ${o.weapon}-slot weapon. " +
                                    "Try removing a skill, using more charm or weapon slots, or another rank.",
                            ),
                        )
                    }
                    AbStatus.TIMEOUT -> item(key = "timeout") {
                        Note(
                            tr(
                                "No se encontró ningún set en el tiempo de búsqueda. Puede que no exista o que haya demasiadas combinaciones; " +
                                    "prueba con menos habilidades.",
                                "No set was found in the search time. It may not exist or there may be too many combinations; try fewer skills.",
                            ),
                        )
                    }
                    AbStatus.OK -> {
                        item(key = "h-results") { Header(tr("Resultados", "Results") + " (${o.sets.size})") }
                        item(key = "complete") {
                            Note(
                                if (o.complete) tr("Búsqueda completa: se revisaron todas las combinaciones, estos son los mejores sets posibles.", "Full search: every combination was checked, these are the best possible sets.")
                                else tr("Se agotó el tiempo: puede haber sets mejores. Prueba con menos habilidades.", "Time ran out: better sets may exist. Try fewer skills."),
                            )
                        }
                        items(o.sets.size, key = { i -> "res$i" }) { i ->
                            SolutionCard(i + 1, o.sets[i], onItem, o.charm, o.charmText, o.weapon, onSave = { name ->
                                scope.launch {
                                    val id = withContext(Dispatchers.IO) { saveSet(name, o.sets[i].sol, o.row, o.weapon) }
                                    onOpenSet(id)
                                }
                            })
                        }
                    }
                }
            }
        }

        if (picking != 0) {
            val which = picking
            SkillPickDialog(trees, onDismiss = { picking = 0 }) { treeId ->
                picking = 0
                if (which == 1) { if (cs1 != treeId) cp1 = 4; cs1 = treeId } else { if (cs2 != treeId) cp2 = 4; cs2 = treeId }
                outcome = null
            }
        }
        if (dialog && allSkills != null) {
            AbSkillDialog(
                skills = allSkills.filter { s -> reachable?.contains(s.treeId) != false },
                onDismiss = { dialog = false },
                onPick = { s ->
                    dialog = false
                    if (s.id !in pickedIds) picked = (pickedIds + s.id).joinToString(",")
                    outcome = null
                },
            )
        }
    }
}

/** Pasa el resultado del buscador a lo que se dibuja (nombres de árbol y habilidad activa), fuera del hilo principal. */
private fun describe(res: AbOutcome, wanted: Set<Long>, charm: Int, row: CharmRow, weapon: Int): ShownOutcome {
    val charmText = listOf(row.skill1 to row.pts1, row.skill2 to row.pts2)
        .filter { (t, p) -> t > 0 && p != 0 }
        .joinToString(", ") { (t, p) -> Repo.skillTreeName(t) + " " + (if (p > 0) "+$p" else p.toString()) }
    if (res.status != AbStatus.OK) return ShownOutcome(res.status, emptyList(), charm, true, row, charmText, weapon)
    val trees = res.solutions.flatMap { s -> s.totals.keys }.distinct()
    val reqs = Repo2.skillReqs(trees)
    val names = trees.associateWith { t -> Repo.skillTreeName(t) }
    val sets = res.solutions.map { sol ->
        val lines = sol.totals.entries
            .filter { e -> e.value != 0 }
            .sortedWith(compareByDescending<Map.Entry<Long, Int>> { e -> e.key in wanted }.thenByDescending { e -> e.value })
            .map { e ->
                SkillLine(names[e.key].orEmpty(), e.value, activeSkillName(reqs[e.key].orEmpty(), e.value), e.key in wanted)
            }
        ShownSolution(sol, lines)
    }
    return ShownOutcome(AbStatus.OK, sets, charm, res.complete, row, charmText, weapon)
}

/** Guarda el set encontrado en el Constructor de Sets (piezas, joyas, amuleto con sus habilidades y arma vacía con sus ranuras). */
private fun saveSet(name: String, sol: AbSolution, charm: CharmRow, weapon: Int): Long {
    val id = UserDb.createAsb(name)
    sol.pieces.forEach { p -> UserDb.setAsbPiece(id, p.slot, p.ref.id) }
    if (charm.slots > 0 || charm.skill1 > 0 || charm.skill2 > 0) UserDb.saveAsbCharm(id, charm)
    // El arma va antes que las joyas: al cambiar de arma se vacían las joyas del hueco del arma.
    if (weapon > 0) UserDb.setAsbWeapon(id, -emptyWeaponId(weapon))
    sol.decos.forEachIndexed { slot, list -> list.forEach { d -> UserDb.addAsbDeco(id, slot, d.ref.id) } }
    return id
}

/** Arma personalizada vacía con [slots] ranuras (la reutiliza si ya existe una igual para no llenar la lista). */
private fun emptyWeaponId(slots: Int): Long {
    val names = setOf("Arma vacía ($slots ranuras)", "Empty weapon ($slots slots)")
    val found = UserDb.customWeapons().firstOrNull { w -> w.name in names && w.slots == slots && w.attack == 0 }
    if (found != null) return found.id
    val label = tr("Arma vacía ($slots ranuras)", "Empty weapon ($slots slots)")
    return UserDb.saveCustomWeapon(CustomWeaponRow(0L, label, "Great Sword", 0, 0, "", 0, "", 0, "", slots))
}

@Composable
private fun ChoiceRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEachIndexed { i, label ->
            FilterChip(selected = i == selected, onClick = { onSelect(i) }, label = { Text(label) })
        }
    }
}

@Composable
private fun SolutionCard(n: Int, s: ShownSolution, onItem: (Long) -> Unit, charm: Int, charmText: String, weapon: Int, onSave: (String) -> Unit) {
    val sol = s.sol
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        val decoCount = sol.decos.sumOf { l -> l.size }
        val slotsUsed = sol.decos.sumOf { l -> l.sumOf { d -> d.size } }
        Group(
            tr("Set $n", "Set $n") + "  ·  " + tr("Defensa", "Defense") + " ${sol.def}~${sol.maxDef}  ·  " +
                (if (decoCount == 0) tr("sin joyas", "no decorations") else tr("$decoCount joyas ($slotsUsed ranuras)", "$decoCount decorations ($slotsUsed slots)")),
        )
        if (sol.torso) {
            Text(
                tr("Torso+ activo: la pieza de pecho y sus joyas cuentan doble.", "Torso Up active: the chest piece and its jewels count double."),
                Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = cs.primary,
            )
        }
        sol.pieces.forEachIndexed { i, p ->
            Row(
                Modifier.fillMaxWidth().clickable { onItem(p.ref.id) }.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ItemIcon(p.ref, 32.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.ref.name, style = MaterialTheme.typography.bodyLarge)
                    DecoLine(sol.decos[i], onItem)
                }
                // Ranuras rellenas según las joyas colocadas (igual que en Sets personalizados).
                if (p.slots > 0) SlotDots(p.slots, sol.decos[i].sumOf { d -> d.size }.coerceAtMost(p.slots))
                else Text(slotsText(0), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
        }
        if (charm > 0 || charmText.isNotEmpty() || sol.decos[5].isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Amuleto", "Charm"), style = MaterialTheme.typography.bodyLarge)
                    if (charmText.isNotEmpty()) Text(charmText, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    DecoLine(sol.decos[5], onItem)
                }
                if (charm > 0) SlotDots(charm, sol.decos[5].sumOf { d -> d.size }.coerceAtMost(charm))
            }
        }
        if (weapon > 0) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Arma vacía", "Empty weapon"), style = MaterialTheme.typography.bodyLarge)
                    DecoLine(sol.decos[6], onItem)
                }
                SlotDots(weapon, sol.decos[6].sumOf { d -> d.size }.coerceAtMost(weapon))
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 6.dp), color = cs.outlineVariant)
        s.lines.forEach { l ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    (if (l.wanted) "✔ " else "") + (l.active ?: l.name),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (l.wanted) cs.primary else cs.onSurface,
                )
                Text(
                    (if (l.pts > 0) "+" else "") + l.pts,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }
        TextButton(
            onClick = { onSave(tr("Set automático $n", "Auto set $n")) },
            modifier = Modifier.padding(horizontal = 8.dp),
        ) { Text(tr("Guardar en Constructor de Sets", "Save to Armor Set Builder")) }
    }
}

/** Joyas de una pieza agrupadas ("Joya ataque 1 ×2, Joya evasión 2"). Cada nombre abre su ficha. */
@Composable
private fun DecoLine(list: List<AbDeco>, onItem: (Long) -> Unit) {
    if (list.isEmpty()) return
    val groups = list.groupBy { d -> d.ref.id }
    Text(
        groups.values.joinToString(",  ") { g -> g.first().ref.name + if (g.size > 1) " ×${g.size}" else "" },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.clickable { onItem(list.first().ref.id) },
    )
}

@Composable
private fun AbSkillDialog(skills: List<AbSkill>, onDismiss: () -> Unit, onPick: (AbSkill) -> Unit) {
    var q by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Elegir habilidad", "Choose skill")) },
        text = {
            Column {
                OutlinedTextField(
                    value = q,
                    onValueChange = { q = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(tr("Filtrar…", "Filter…")) },
                )
                val needle = plain(q)
                val list = remember(skills, needle) {
                    if (needle.isBlank()) skills
                    else skills.filter { s -> plain(s.name).contains(needle) || plain(s.treeName).contains(needle) }
                }
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(list, key = { s -> s.id }) { s ->
                        ListRow(s.name, subtitle = "${s.treeName} · ${s.req} " + tr("pts", "pts"), onClick = { onPick(s) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Cerrar", "Close")) } },
    )
}
