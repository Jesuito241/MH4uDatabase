package com.mh4u.database.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mh4u.database.AppRefresh
import com.mh4u.database.data.Db

/** Selector persistente de idioma de la aplicación. */
@Composable
fun LanguagesScreen(onMenu: () -> Unit) {
    val context = LocalContext.current
    var pendingLanguage by remember { mutableStateOf<String?>(null) }
    Page(tr("Lenguajes", "Languages"), true, onMenu) {
        Column(
            Modifier.fillMaxSize().padding(top = 8.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            Note(
                tr(
                    "Elige el idioma de MH4U Database. Esta selección se guarda y no depende del idioma del teléfono.",
                    "Choose the language for MH4U Database. Your choice is saved and does not depend on your phone language.",
                ),
            )
            ListRow(
                title = "Español",
                subtitle = tr("Idioma de la aplicación", "App language"),
                onClick = {
                    if (!Db.isEs) pendingLanguage = "es"
                },
                leading = { DbIcon("icon_book", size = 36.dp) },
                trailing = {
                    if (Db.isEs) Text("✓", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                },
            )
            ListRow(
                title = "English",
                subtitle = tr("Idioma de la aplicación", "App language"),
                onClick = {
                    if (!Db.isEn) pendingLanguage = "en"
                },
                leading = { DbIcon("icon_book", size = 36.dp) },
                trailing = {
                    if (Db.isEn) Text("✓", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                },
            )
        }
    }

    pendingLanguage?.let { selectedLanguage ->
        val isEnglish = selectedLanguage == "en"
        AlertDialog(
            onDismissRequest = { pendingLanguage = null },
            title = {
                Text(if (isEnglish) "Change language?" else "¿Cambiar el idioma?")
            },
            text = {
                Text(
                    if (isEnglish)
                        "The app will reload its screens in English without closing. You will return to the home screen."
                    else
                        "La aplicación recargará sus pantallas en español sin cerrarse. Volverás a la pantalla de inicio."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingLanguage = null
                    Db.setLanguage(context, selectedLanguage)
                    AppRefresh.reload()
                }) {
                    Text(if (isEnglish) "Change" else "Cambiar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingLanguage = null }) {
                    Text(if (isEnglish) "Cancel" else "Cancelar")
                }
            },
        )
    }
}
