package com.mh4u.database.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Un crédito: nombre y, a la derecha, quién lo hizo o la licencia. */
private class Credit(val name: String, val who: String, val url: String)

private val CREDITS = listOf(
    Credit("Kiranico", "", "https://kiranico.com/es/mh4u/"),
    Credit("MH4U Database (original)", "kamegami13", "https://github.com/kamegami13/MonsterHunter4UDatabase"),
    Credit("Gathering Hall Studios", "", "https://github.com/gatheringhallstudios"),
    Credit("MH4U Wiki", "", "https://monsterhunter.fandom.com/es/wiki/Monster_Hunter_4_Ultimate"),
    Credit("The Calculating Palico", "mrmin123 · MIT", "https://github.com/mrmin123/the-calculating-palico"),
    Credit("MH4U Effective Power Calc", "Jordan Ranson · MIT", "https://github.com/jordanranson/mh4u-effective-power-calc"),
)

private fun versionName(ctx: Context): String = try {
    @Suppress("DEPRECATION")
    ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: ""
} catch (e: Exception) {
    ""
}

/** Pantalla "Acerca de": tarjeta con versión y descripción, y la lista de créditos con el icono de ticket. */
@Composable
fun AboutScreen(onMenu: () -> Unit) {
    val ctx = LocalContext.current
    val version = remember { versionName(ctx) }
    val uriHandler = LocalUriHandler.current
    val cs = MaterialTheme.colorScheme
    Page(tr("Acerca de", "About"), true, onMenu, showSearch = false) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "card") {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(cs.surfaceContainer).padding(20.dp)) {
                    Text("MH4U Database", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(16.dp))
                    Text(tr("Versión ", "Version ") + version, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .clickable { uriHandler.openUri("https://github.com/Jesuito241") }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Developer", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text("@Jesuito241", style = MaterialTheme.typography.bodyLarge, color = cs.primary)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        tr(
                            "MH4U Database es una aplicación de Android para Monster Hunter 4 Ultimate (MH4U): monstruos, armas, armaduras, objetos, misiones, camaradas y una calculadora de daño, todo sin conexión. Desarrollado por la Zaxproject community.",
                            "MH4U Database is an Android app for Monster Hunter 4 Ultimate (MH4U): monsters, weapons, armor, items, quests, palicoes and a damage calculator, all offline. Developed by the Zaxproject community.",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        tr(
                            "Un agradecimiento especial a Kiranico y a la MH4U Database original, cuyo trabajo y datos hicieron posible esta app. Está inspirada en las aplicaciones de Gathering Hall Studios. Gracias también a la MH4U Wiki.",
                            "Special thanks to Kiranico and to the original MH4U Database, whose work and data made this app possible. It is inspired by the apps from Gathering Hall Studios. Thanks also to the MH4U Wiki.",
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            item(key = "head") {
                Text(
                    tr("Créditos y recursos", "Credits and resources"),
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(cs.primaryContainer).padding(horizontal = 16.dp, vertical = 14.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onPrimaryContainer,
                )
            }
            items(CREDITS.size, key = { i -> "c_$i" }) { i ->
                val c = CREDITS[i]
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(cs.surfaceContainer)
                        .clickable { uriHandler.openUri(c.url) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DbIcon("icon_ticket", size = 36.dp, tint = cs.onSurface)
                    Spacer(Modifier.width(16.dp))
                    Text(c.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = cs.primary)
                    if (c.who.isNotEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        Text(c.who, textAlign = TextAlign.End, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
