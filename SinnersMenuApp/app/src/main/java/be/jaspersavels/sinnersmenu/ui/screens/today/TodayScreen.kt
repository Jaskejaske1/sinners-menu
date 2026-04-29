package be.jaspersavels.sinnersmenu.ui.screens.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import be.jaspersavels.sinnersmenu.data.api.RetrofitClient
import be.jaspersavels.sinnersmenu.data.cache.MenuCache
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.data.repository.MenuRepositoryImpl

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun TodayScreen(preferencesManager: PreferencesManager) {
    val repository = remember(preferencesManager.location, preferencesManager.language) {
        MenuRepositoryImpl(
            RetrofitClient.createService(),
            MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: TodayViewModel = remember(preferencesManager.location, preferencesManager.language) {
        TodayViewModel(repository, preferencesManager.location, preferencesManager.language)
    }

    LaunchedEffect(preferencesManager.location, preferencesManager.language) {
        viewModel.loadMenu(forceRefresh = true)
    }

    val uiState by viewModel.uiState.collectAsState()

    val pullRefreshState = rememberPullRefreshState(
        refreshing = uiState.isLoading,
        onRefresh = { viewModel.loadMenu(forceRefresh = true) }
    )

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pullRefresh(pullRefreshState)
        ) {
            when {
                uiState.error != null -> {
                    val errorText = uiState.error!!.let { e ->
                        if (e.contains("|")) {
                            val parts = e.split("|")
                            if (preferencesManager.language == "nl") parts[0] else parts[1]
                        } else e
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadMenu(forceRefresh = true) }) {
                            Text("Retry")
                        }
                    }
                }
                uiState.menuWeek != null -> {
                    val items = viewModel.getTodayItems()
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        items(items) { (category, description) ->
                            TodayCategoryItem(category = category, description = description)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
                // else: show empty/loading state handled by PullRefreshIndicator
            }

            PullRefreshIndicator(
                refreshing = uiState.isLoading,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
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