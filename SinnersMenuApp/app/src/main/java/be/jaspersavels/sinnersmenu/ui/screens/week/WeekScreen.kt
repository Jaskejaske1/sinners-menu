package be.jaspersavels.sinnersmenu.ui.screens.week

import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import be.jaspersavels.sinnersmenu.data.api.RetrofitClient
import be.jaspersavels.sinnersmenu.data.cache.MenuCache
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.data.repository.MenuRepositoryImpl
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun WeekScreen(preferencesManager: PreferencesManager) {
    val repository = remember(preferencesManager.location, preferencesManager.language) {
        MenuRepositoryImpl(
            RetrofitClient.createService(),
            MenuCache(preferencesManager),
            preferencesManager
        )
    }

    val viewModel: WeekViewModel = remember(preferencesManager.location, preferencesManager.language) {
        WeekViewModel(repository, preferencesManager.location, preferencesManager.language)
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
                title = { Text("Deze Week") },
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
                    val menuWeek = uiState.menuWeek!!
                    val days = listOf(
                        DayOfWeek.MONDAY to "Maandag",
                        DayOfWeek.TUESDAY to "Dinsdag",
                        DayOfWeek.WEDNESDAY to "Woensdag",
                        DayOfWeek.THURSDAY to "Donderdag",
                        DayOfWeek.FRIDAY to "Vrijdag"
                    )

                    val daysWithItems = days.filter { (day, _) ->
                        viewModel.getDayItems(menuWeek, day).isNotEmpty()
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(daysWithItems) { (day, dayName) ->
                            val dayItems = viewModel.getDayItems(menuWeek, day)
                            DayCard(
                                dayName = dayName,
                                items = dayItems,
                                isExpanded = true,
                                onToggle = {}
                            )
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = uiState.isLoading,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

data class DayItemEntry(
    val categoryName: String,
    val description: String
)

@Composable
private fun DayCard(
    dayName: String,
    items: List<DayItemEntry>,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dayName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (onToggle !== {}) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            items.forEach { entry ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Text(
                        text = entry.categoryName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = entry.description,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (entry !== items.last()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    )
                }
            }
        }
    }
}
