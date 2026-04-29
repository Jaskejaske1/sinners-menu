package be.jaspersavels.sinnersmenu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import be.jaspersavels.sinnersmenu.data.prefs.PreferencesManager
import be.jaspersavels.sinnersmenu.ui.navigation.Screen
import be.jaspersavels.sinnersmenu.widget.WidgetUpdateWorker
import be.jaspersavels.sinnersmenu.ui.screens.onboarding.OnboardingScreen
import be.jaspersavels.sinnersmenu.ui.screens.settings.SettingsScreen
import be.jaspersavels.sinnersmenu.ui.screens.today.TodayScreen
import be.jaspersavels.sinnersmenu.ui.screens.week.WeekScreen
import be.jaspersavels.sinnersmenu.ui.theme.SinnersMenuTheme

class MainActivity : ComponentActivity() {

    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        preferencesManager = PreferencesManager(this)
        WidgetUpdateWorker.scheduleAlarm(this)

        setContent {
            SinnersMenuTheme {
                var currentScreen by remember {
                    mutableStateOf(
                        if (preferencesManager.hasCompletedOnboarding) Screen.Main.route
                        else Screen.Onboarding.route
                    )
                }

                when (currentScreen) {
                    Screen.Onboarding.route -> {
                        OnboardingScreen(
                            preferencesManager = preferencesManager,
                            onComplete = { currentScreen = Screen.Today.route }
                        )
                    }
                    else -> MainScreen(
                        preferencesManager = preferencesManager,
                        currentRoute = currentScreen,
                        onNavigate = { currentScreen = it }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    preferencesManager: PreferencesManager,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Today, contentDescription = "Today") },
                    label = { Text("Vandaag") },
                    selected = currentRoute == Screen.Today.route,
                    onClick = { onNavigate(Screen.Today.route) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Week") },
                    label = { Text("Week") },
                    selected = currentRoute == Screen.Week.route,
                    onClick = { onNavigate(Screen.Week.route) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Instellingen") },
                    selected = currentRoute == Screen.Settings.route,
                    onClick = { onNavigate(Screen.Settings.route) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentRoute) {
                Screen.Today.route -> TodayScreen(preferencesManager)
                Screen.Week.route -> WeekScreen(preferencesManager)
                Screen.Settings.route -> SettingsScreen(preferencesManager)
                Screen.Main.route -> TodayScreen(preferencesManager)  // fallback
                else -> TodayScreen(preferencesManager)  // safety fallback
            }
        }
    }
}