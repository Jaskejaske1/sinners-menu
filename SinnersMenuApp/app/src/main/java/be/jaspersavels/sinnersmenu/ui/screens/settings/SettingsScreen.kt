package be.jaspersavels.sinnersmenu.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.widget.WidgetUpdateWorker
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferencesManager: PreferencesManager
) {
    val context = LocalContext.current
    var selectedLocation by remember { mutableStateOf(preferencesManager.location) }
    var selectedLanguage by remember { mutableStateOf(preferencesManager.language) }
    var locationExpanded by remember { mutableStateOf(false) }
    var languageExpanded by remember { mutableStateOf(false) }

    val locations = listOf(
        "Geel" to "Geel",
        "Turnhout" to "Turnhout",
        "Vorselaar" to "Vorselaar",
        "Lier" to "Lier",
        "Mechelen" to "Mechelen",
        "De%20Nayer" to "De Nayer",
        "Antwerpen" to "Antwerpen"
    )

    val languages = listOf("nl" to "Nederlands", "en" to "English")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Instellingen",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Campus:", style = MaterialTheme.typography.labelLarge)
        ExposedDropdownMenuBox(
            expanded = locationExpanded,
            onExpandedChange = { locationExpanded = !locationExpanded }
        ) {
            OutlinedTextField(
                value = locations.find { it.first == selectedLocation }?.second ?: "",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = locationExpanded,
                onDismissRequest = { locationExpanded = false }
            ) {
                locations.forEach { (value, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            selectedLocation = value
                            preferencesManager.location = value
                            WidgetUpdateWorker.requestWidgetRefresh(context)
                            locationExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Taal / Language:", style = MaterialTheme.typography.labelLarge)
        ExposedDropdownMenuBox(
            expanded = languageExpanded,
            onExpandedChange = { languageExpanded = !languageExpanded }
        ) {
            OutlinedTextField(
                value = languages.find { it.first == selectedLanguage }?.second ?: "",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = languageExpanded,
                onDismissRequest = { languageExpanded = false }
            ) {
                languages.forEach { (value, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            selectedLanguage = value
                            preferencesManager.language = value
                            WidgetUpdateWorker.requestWidgetRefresh(context)
                            languageExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Version 1.0.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}