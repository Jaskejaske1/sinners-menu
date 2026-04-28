package be.jaspersavels.sinnersmenu.ui.screens.week

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import be.jaspersavels.sinnersmenu.data.api.RetrofitClient
import be.jaspersavels.sinnersmenu.data.cache.MenuCache
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.data.repository.MenuRepositoryImpl
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekScreen(preferencesManager: PreferencesManager) {
    val repository = remember {
        MenuRepositoryImpl(
            RetrofitClient.createService(),
            MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: WeekViewModel = remember {
        WeekViewModel(
            repository,
            preferencesManager.location,
            preferencesManager.language
        )
    }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Deze Week") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error: ${uiState.error}",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadMenu(forceRefresh = true) }) {
                            Text("Retry")
                        }
                    }
                }
                uiState.menuWeek != null -> {
                    val menuWeek = uiState.menuWeek!!
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        menuWeek.categories.forEach { (categoryId, category) ->
                            val dayMenu = menuWeek.items[categoryId]
                            val catName = if (uiState.language == "nl") category.nameNL else category.nameEN
                            val isExpanded = categoryId in uiState.expandedCategories

                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { viewModel.toggleCategory(categoryId) },
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = catName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = if (isExpanded) "Collapse" else "Expand"
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = isExpanded && dayMenu != null) {
                                    Column(
                                        modifier = Modifier
                                            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                                    ) {
                                        WeekDayRow("Maandag", viewModel.getDayDescription(dayMenu, DayOfWeek.MONDAY))
                                        WeekDayRow("Dinsdag", viewModel.getDayDescription(dayMenu, DayOfWeek.TUESDAY))
                                        WeekDayRow("Woensdag", viewModel.getDayDescription(dayMenu, DayOfWeek.WEDNESDAY))
                                        WeekDayRow("Donderdag", viewModel.getDayDescription(dayMenu, DayOfWeek.THURSDAY))
                                        WeekDayRow("Vrijdag", viewModel.getDayDescription(dayMenu, DayOfWeek.FRIDAY))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeekDayRow(dayName: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = dayName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}