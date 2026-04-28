package be.jaspersavels.sinnersmenu.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Main : Screen("main")
    object Today : Screen("today")
    object Week : Screen("week")
    object Settings : Screen("settings")
}