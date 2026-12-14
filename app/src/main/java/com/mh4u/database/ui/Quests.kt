package com.mh4u.database.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mh4u.database.data.QuestFull
import com.mh4u.database.data.QuestListRow
import com.mh4u.database.data.Repo2

private fun rankName(r: String) = when (r) {
    "LR" -> tr("Rango bajo", "Low rank")
    "HR" -> tr("Rango alto", "High rank")
    else -> tr("Rango G", "G rank")
}

/** Sede virtual (no existe en la tabla quests): las misiones de expedición vienen de las tablas expedition_*. */
private const val EXPEDITION_HUB = "Expedition"

/** Sede virtual: las misiones que desbloquean intercambios del Wyporium (tabla wyporium_trade). */
private const val TRADES_HUB = "Trades"

private fun questHubName(h: String) = when (h) {
    "Village" -> tr("Aldea", "Village")
    "Guild" -> tr("Gremio", "Guild")
    "Event" -> tr("Evento", "Event")
    "Permit" -> tr("Licencia", "Permit")
    EXPEDITION_HUB -> tr("Expedición", "Expedition")
    TRADES_HUB -> "Trades"
    else -> h
}

private fun questIcon(q: QuestListRow) = when {
    q.hunterType == 1 -> "quest_cat"
    q.goalType == 3 -> "quest_icon_green"
    q.goalType == 2 -> "quest_icon_grey"
    else -> "quest_icon_red"
}

/**
 * Lista de misiones: un chip desplegable elige la sede (solo aparecen las que tienen misiones en la base de datos)
 * y otro chip deja solo las misiones Clave/Urgentes.
 */
@Composable
fun QuestListScreen(onMenu: () -> Unit, onOpen: (Long) -> Unit) {
    val hubs = rememberCached("Quests1", Unit) { Repo2.hubs() }
    // Expedición siempre está disponible: sus datos están en la base y no dependen de la tabla quests.
    val available = listOf("Village", "Guild", "Event", "Permit").filter { h -> hubs?.contains(h) == true } + EXPEDITION_HUB + TRADES_HUB
    var picked by rememberSaveable { mutableStateOf("") }
    var onlyKey by rememberSaveable { mutableStateOf(false) }
    Page(tr("Misiones", "Quests"), true, onMenu) {
        if (hubs == null) {
            Loading()
        } else {
            val hub = if (picked in available) picked else available.first()
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DropdownChip(questHubName(hub), available.map { h -> h to questHubName(h) }) { h -> picked = h }
                    if (hub != EXPEDITION_HUB) {
                        ToggleChip(tr("Solo Clave/Urgente", "Key/Urgent only"), onlyKey) { onlyKey = !onlyKey }
                    }
                }
                if (hub == EXPEDITION_HUB) ExpeditionList(onOpen) else QuestList(hub, onlyKey, onOpen)
            }
        }
    }
}

@Composable
private fun QuestList(hub: String, onlyKey: Boolean, onOpen: (Long) -> Unit) {
    val rows = rememberCached("Quests2", hub) { if (hub == TRADES_HUB) Repo2.tradeQuests() else Repo2.quests(hub) }
    // Acordeón: 0 = todo cerrado (estado inicial); solo un grupo de estrellas abierto a la vez.
    var expanded by rememberSaveable(hub) { mutableIntStateOf(0) }
    if (rows == null) {
        Loading()
        return
    }
    val groups = remember(rows, onlyKey) {
        rows.filter { q -> !onlyKey || q.type == "1" || q.type == "2" }
            .groupBy { q -> q.stars }.toSortedMap().entries.toList()
    }
    if (groups.isEmpty()) {
        Note(tr("Sin misiones", "No quests"))
        return
    }
    val cs = MaterialTheme.colorScheme
    // Headers and quests are siblings in one LazyColumn, so only visible quests are composed.
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        groups.forEach { e ->
            val stars = e.key
            val isOpen = expanded == stars
            item(key = "s$stars") {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .background(if (isOpen) cs.secondaryContainer else cs.surfaceContainerHigh)
                        .clickable { expanded = if (isOpen) 0 else stars }
                        .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stars.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isOpen) cs.onSecondaryContainer else cs.onSurface,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("☆".repeat(stars), Modifier.weight(1f), color = cs.primary)
                    ExpandChevron(isOpen)
                }
            }
            if (isOpen) {
                items(e.value, key = { q -> "q${q.id}" }) { q ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(cs.surfaceContainer)
                            .clickable { onOpen(q.id) }.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconBox(44.dp) { DbIcon(questIcon(q), size = 34.dp) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(q.name, style = MaterialTheme.typography.bodyLarge)
                            if (q.goal.isNotBlank()) {
                                Text(q.goal, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        QuestBadge(q.type)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestBadge(type: String) {
    val label = when (type) {
        "1" -> tr("Clave", "Key")
        "2" -> tr("Urgente", "Urgent")
        else -> return
    }
    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(6.dp)) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

@Composable
fun QuestDetailScreen(id: Long, onBack: () -> Unit, onItem: (Long) -> Unit, onMonster: (Long) -> Unit) {
    val q = rememberCached("Quests3", id) { Repo2.quest(id) }
    val av = rememberCached("Quests4", id) { Repo2.questAvail(id) }
    val defs = if (q == null || av == null) emptyList<TabDef>() else buildList<TabDef> {
        add(TabDef(tr("Detalle", "Detail")) { QuestInfo(q) })
        if (av[0]) add(TabDef(tr("Monstruos", "Monsters")) { QuestMonsters(q, onMonster) })
        if (av[1]) add(TabDef(tr("Recompensas", "Rewards")) { QuestRewards(q, onItem) })
    }
    TabbedPage(q?.name ?: "", onBack, defs)
}

@Composable
private fun QuestInfo(q: QuestFull) {
    LazyColumn(Modifier.fillMaxSize()) {
        item { BigHeader(q.name, "${q.stars}★ · ${questHubName(q.hub)} · ${rankName(q.rank)}") }
        if (q.flavor.isNotBlank()) item { Note(q.flavor) }
        item { Header(tr("Objetivo", "Goal")) }
        item { Note(q.goal) }
        if (q.subGoal.isNotBlank() && q.subGoal != "None") {
            item { Header(tr("Objetivo secundario", "Sub-quest")) }
            item { Note(q.subGoal) }
        }
        item { Header(tr("Datos", "Data")) }
        if (q.location.isNotBlank()) item { ListRow(tr("Ubicación", "Location"), trailing = { Text(q.location) }) }
        item { ListRow(tr("Tiempo límite", "Time limit"), trailing = { Text("${q.timeLimit} min") }) }
        item { ListRow(tr("Tarifa", "Fee"), trailing = { Text("${q.fee}z") }) }
        item { ListRow(tr("Recompensa", "Reward"), trailing = { Text("${q.reward}z") }) }
        item { ListRow("HRP", trailing = { Text(q.hrp.toString()) }) }
        if (q.subReward > 0) item { ListRow(tr("Recompensa secundaria", "Sub reward"), trailing = { Text("${q.subReward}z") }) }
        if (q.subHrp > 0) item { ListRow(tr("HRP secundario", "Sub HRP"), trailing = { Text(q.subHrp.toString()) }) }
    }
}

@Composable
private fun QuestMonsters(q: QuestFull, onMonster: (Long) -> Unit) {
    val rows = rememberCached("Quests5", q.id) { Repo2.questMonsters(q.id) }
    if (rows == null) {
        Loading()
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(rows) { m ->
            val flags = listOfNotNull(
                if (m.unstable) tr("Inestable", "Unstable") else null,
                if (m.hyper) tr("Hiper", "Hyper") else null,
            ).joinToString(", ")
            ListRow(
                m.mon.name,
                subtitle = flags.ifBlank { null },
                onClick = { onMonster(m.mon.id) },
                leading = { DbIcon(m.mon.icon, size = 48.dp) },
            )
        }
    }
}

@Composable
private fun QuestRewards(q: QuestFull, onItem: (Long) -> Unit) {
    val rows = rememberCached("Quests6", q.id) { Repo2.questRewards(q.id) }
    if (rows == null) {
        Loading()
        return
    }
    val groups = remember(rows) { rows.groupBy { r -> r.slot } }
    LazyColumn(Modifier.fillMaxSize()) {
        groups.forEach { (slot, list) ->
            item { Group(tr("Recompensa ", "Reward ") + slot) }
            items(list) { r ->
                ListRow(
                    r.ref.name,
                    onClick = { onItem(r.ref.id) },
                    leading = { ItemIcon(r.ref, 36.dp) },
                    trailing = { Text("x${r.stack}   ${r.pct}%", style = MaterialTheme.typography.bodyMedium) },
                )
            }
        }
    }
}
