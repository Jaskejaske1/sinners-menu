package be.jaspersavels.sinnersmenu.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = SinnersOrange,
    onPrimary = SinnersOnPrimary,
    primaryContainer = SinnersOrangeLight,
    onPrimaryContainer = SinnersOnPrimary,
    secondary = SinnersOrange,
    onSecondary = SinnersOnPrimary,
    secondaryContainer = SinnersOrangeLight,
    onSecondaryContainer = SinnersOnPrimary,
    tertiary = SinnersOrange,
    onTertiary = SinnersOnPrimary,
    tertiaryContainer = SinnersOrangeLight,
    onTertiaryContainer = SinnersOnPrimary,
    background = SinnersBackground,
    onBackground = SinnersOnBackground,
    surface = SinnersSurface,
    onSurface = SinnersOnSurface,
    surfaceVariant = SinnersBackground,
    onSurfaceVariant = SinnersOnSurfaceVariant,
    error = SinnersError,
    onError = SinnersOnPrimary
)

@Composable
fun SinnersMenuTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
