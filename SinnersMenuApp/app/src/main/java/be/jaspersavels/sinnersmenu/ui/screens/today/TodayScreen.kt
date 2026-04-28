package be.jaspersavels.sinnersmenu.ui.screens.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(preferencesManager: PreferencesManager) {
    val repository = remember {
        MenuRepositoryImpl(
            RetrofitClient.createService(),
            MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: TodayViewModel = remember {
        TodayViewModel(
            repository,
            preferencesManager.location,
            preferencesManager.language
        )
    }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vandaag — ${uiState.dayName} ${uiState.dateStr}") },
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
                else -> {
                    val items = viewModel.getTodayItems()
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        items(items) { (category, description) ->
                            TodayCategoryItem(category = category, description = description)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TodayCategoryItem(category: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = category,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}