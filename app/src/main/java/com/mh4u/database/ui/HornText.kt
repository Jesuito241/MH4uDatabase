package com.mh4u.database.ui

/**
 * Traducción al español de las melodías de cornamusa. La base solo trae el texto en inglés
 * (las columnas *_es son copia del inglés), así que se traduce aquí con el mismo estilo que usa MHGU.
 * Si aparece un texto sin traducir se enseña tal cual, sin romper nada.
 */
internal object HornText {
    private val effects = mapOf(
        "Abnormal Status Negated" to "Anula estados alterados",
        "Abnormal Status Negated Duration Bonus" to "Anula estados alterados (duración extra)",
        "All Wind Pressure Negated" to "Anula la presión del viento",
        "Attack & Defense Boost (S)" to "Potencia ataque y defensa (P)",
        "Attack Boost (L)" to "Potencia ataque (G)",
        "Attack Boost (S)" to "Potencia ataque (P)",
        "Attack Boost Bonus" to "Potencia ataque (extra)",
        "Attack Deflection Prevention" to "Evita que rechacen tus ataques",
        "Attack and Defense Boost Bonus" to "Potencia ataque y defensa (extra)",
        "Blight Resistance Boost" to "Resistencia a las plagas",
        "Blight Resistance Boost Bonus" to "Resistencia a las plagas (extra)",
        "Blights Negated" to "Anula las plagas",
        "Cold Cancel" to "Anula el frío",
        "Defense Boost (L)" to "Potencia defensa (G)",
        "Defense Boost (S)" to "Potencia defensa (P)",
        "Defense Boost Bonus" to "Potencia defensa (extra)",
        "Divine Protection" to "Protección divina",
        "Dragon Resistance Boost (L)" to "Resistencia al dragón (G)",
        "Dragon Resistance Boost (S)" to "Resistencia al dragón (P)",
        "Dragon Resistance Boost Bonus" to "Resistencia al dragón (extra)",
        "Elemental Attack Boost" to "Potencia elemental",
        "Elemental Attack Boost Bonus" to "Potencia elemental (extra)",
        "Fire Resistance Boost (L)" to "Resistencia al fuego (G)",
        "Fire Resistance Boost (S)" to "Resistencia al fuego (P)",
        "Fire Resistance Boost Bonus" to "Resistencia al fuego (extra)",
        "Health Boost (L)" to "Salud máxima (G)",
        "Health Boost (S)" to "Salud máxima (P)",
        "Health Rec (M) & Antidote" to "Recupera salud (M) y antídoto",
        "Health Rec (M) & Deodorant" to "Recupera salud (M) y desodorante",
        "Health Rec (S) & Affinity Boost" to "Recupera salud (P) y afinidad",
        "Health Rec (S) & Affinity Boost Bonus" to "Recupera salud (P) y afinidad (extra)",
        "Health Rec (S) & Antidote" to "Recupera salud (P) y antídoto",
        "Health Recovery (L)" to "Recupera salud (G)",
        "Health Recovery (S)" to "Recupera salud (P)",
        "Hearing Protection (L)" to "Protección auditiva (G)",
        "Hearing Protection (L) & All Wind Pressure Negated" to "Protección auditiva (G) y anula la presión del viento",
        "Hearing Protection (S)" to "Protección auditiva (P)",
        "Hearing Protection (S) & Wind Pressure Negated" to "Protección auditiva (P) y reduce la presión del viento",
        "Heat Cancel" to "Anula el calor",
        "Ice Resistance Boost (L)" to "Resistencia al hielo (G)",
        "Ice Resistance Boost (S)" to "Resistencia al hielo (P)",
        "Ice Resistance Boost Bonus" to "Resistencia al hielo (extra)",
        "Knockback Protection" to "Protección contra empujes",
        "Melody Durations Extended" to "Prolonga la duración de las melodías",
        "Movement Speed Up" to "Acelera el movimiento",
        "Negate Paralysis" to "Anula la parálisis",
        "Negate Stamina Duration Bonus" to "Anula el gasto de aguante (duración extra)",
        "Negate Stamina Use (L)" to "Anula el gasto de aguante (G)",
        "Negate Stamina Use (S)" to "Anula el gasto de aguante (P)",
        "Negate Stun" to "Anula el aturdimiento",
        "Psychic" to "Psíquica",
        "Recovery Speed Up (L)" to "Recuperación rápida (G)",
        "Recovery Speed Up (S)" to "Recuperación rápida (P)",
        "Snow/Mud Negated" to "Anula la nieve y el barro",
        "Sonic Waves" to "Ondas sónicas",
        "Status Attack Boost" to "Potencia de estados",
        "Status Attack Boost Bonus" to "Potencia de estados (extra)",
        "Thunder Resistance Boost (L)" to "Resistencia al rayo (G)",
        "Thunder Resistance Boost (S)" to "Resistencia al rayo (P)",
        "Thunder Resistance Boost Bonus" to "Resistencia al rayo (extra)",
        "Tremor Resistance" to "Resistencia a temblores",
        "Water Resistance Boost (L)" to "Resistencia al agua (G)",
        "Water Resistance Boost (S)" to "Resistencia al agua (P)",
        "Water Resistance Boost Bonus" to "Resistencia al agua (extra)",
        "Wind Pressure Negated" to "Reduce la presión del viento",
    )

    /** Nombres de melodía que en el juego no coinciden con el texto del efecto. */
    private val names = mapOf(
        "Movement Speed Up" to "Automejora",
        "Wind Pressure Negated" to "Reduce presión viento",
    )

    private fun clean(s: String) = if (s.isBlank() || s == "N/A") "" else s

    fun name(en: String): String = if (!com.mh4u.database.data.Db.isEs) en else names[en] ?: effects[en] ?: en

    /** Efecto en el idioma de la app; vacío si la base dice "N/A". */
    fun effect(en: String): String {
        val e = clean(en)
        return if (e.isEmpty() || !com.mh4u.database.data.Db.isEs) e else effects[e] ?: e
    }

    /** "180(240)" -> "180 (240)"; "N/A" -> "". */
    fun time(raw: String): String = clean(raw).replace(" (", "(").replace("(", " (")
}
