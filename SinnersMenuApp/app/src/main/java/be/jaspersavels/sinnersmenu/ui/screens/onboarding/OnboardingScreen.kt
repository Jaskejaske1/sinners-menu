package be.jaspersavels.sinnersmenu.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    preferencesManager: be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager,
    onComplete: () -> Unit
) {
    var selectedLocation by remember { mutableStateOf(preferencesManager.location.ifEmpty { "De%20Nayer" }) }
    var selectedLanguage by remember { mutableStateOf(preferencesManager.language.ifEmpty { "nl" }) }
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
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Sinners Menu",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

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
                modifier = Modifier.menuAnchor()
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
                modifier = Modifier.menuAnchor()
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
                            languageExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                preferencesManager.location = selectedLocation
                preferencesManager.language = selectedLanguage
                preferencesManager.hasCompletedOnboarding = true
                onComplete()
            }
        ) {
            Text("Start")
        }
    }
}