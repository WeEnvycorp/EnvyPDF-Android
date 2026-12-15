package com.envycorp.envypdf.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import org.fossify.commons.compose.system_ui_controller.rememberSystemUiController
import org.fossify.commons.compose.theme.SimpleTheme
import com.envycorp.envypdf.extensions.config

/**
 * EnvyPDF theme surface.
 *
 * Deliberately does NOT use Commons' AppThemeSurface: that composable calls
 * OnContentDisplayed(), which hosts Commons' FakeVersionCheck — a guard that
 * shows a "fake/corrupt app, download the original" dialog on random launches
 * for any package not starting with "org.fossify.". EnvyPDF is a lawful GPL
 * fork/derivative (see NOTICE.md), so it must never accuse its own users.
 * Commons' Theme() builder is internal to the library module, so this wrapper
 * provides EnvyPDF's own Material3 schemes directly (SimpleTheme delegates to
 * MaterialTheme.colorScheme, so every screen picks these up).
 *
 * Light/dark follows the background-color preference (white by default —
 * EnvyPDF default theme is light), not the system night mode.
 */
@Composable
internal fun DocumentsAppThemeSurface(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val config = context.config
    // Theme decision: user mode wins. SYSTEM follows the phone's dark mode
    // (Android 10+; on older Android isSystemInDarkTheme() is false -> Light).
    // Default (unset) is LIGHT.
    val isLight = when (config.appThemeMode) {
        com.envycorp.envypdf.models.AppThemeMode.LIGHT -> true
        com.envycorp.envypdf.models.AppThemeMode.DARK -> false
        com.envycorp.envypdf.models.AppThemeMode.SYSTEM -> !androidx.compose.foundation.isSystemInDarkTheme()
    }

    // User's chosen primary color (Colours & theme) drives the scheme:
    // light mode uses it directly, dark mode uses a lightened tonal variant.
    val userPrimary = Color(config.primaryColor)
    val scheme = if (isLight) {
        EnvyLightScheme.copy(
            primary = userPrimary,
            onPrimary = if (userPrimary.luminance() < 0.5f) Color.White else Color.Black,
            primaryContainer = androidx.compose.ui.graphics.lerp(Color.White, userPrimary, 0.18f),
            onPrimaryContainer = Color(0xFF14181D),
        )
    } else {
        val darkPrimary = androidx.compose.ui.graphics.lerp(userPrimary, Color.White, 0.45f)
        EnvyDarkScheme.copy(
            primary = darkPrimary,
            onPrimary = if (darkPrimary.luminance() > 0.5f) Color(0xFF0A2E5C) else Color.White,
            primaryContainer = androidx.compose.ui.graphics.lerp(
                Color(0xFF0F1419),
                userPrimary,
                0.35f,
            ),
            onPrimaryContainer = Color(0xFFE3E9F0),
        )
    }

    MaterialTheme(colorScheme = scheme) {
        DocumentsSystemBars()
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

private val EnvyLightScheme = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4F7),
    onPrimaryContainer = Color(0xFF0A2E5C),
    secondary = Color(0xFF4A637D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E4EF),
    onSecondaryContainer = Color(0xFF12293F),
    tertiary = Color(0xFFE8910C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE8C2),
    onTertiaryContainer = Color(0xFF5A3700),
    background = Color.White,
    onBackground = Color(0xFF14181D),
    surface = Color.White,
    onSurface = Color(0xFF14181D),
    surfaceVariant = Color(0xFFE9EEF4),
    onSurfaceVariant = Color(0xFF3E4A58),
    outline = Color(0xFF7A8794),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

private val EnvyDarkScheme = darkColorScheme(
    primary = Color(0xFF9FC2F0),
    onPrimary = Color(0xFF0A2E5C),
    primaryContainer = Color(0xFF174A7C),
    onPrimaryContainer = Color(0xFFD6E4F7),
    secondary = Color(0xFFAAC3DC),
    onSecondary = Color(0xFF12293F),
    secondaryContainer = Color(0xFF2E4257),
    onSecondaryContainer = Color(0xFFD9E4EF),
    tertiary = Color(0xFFFFB84D),
    onTertiary = Color(0xFF5A3700),
    tertiaryContainer = Color(0xFF7A4A00),
    onTertiaryContainer = Color(0xFFFFE8C2),
    background = Color(0xFF0F1419),
    onBackground = Color(0xFFE3E9F0),
    surface = Color(0xFF0F1419),
    onSurface = Color(0xFFE3E9F0),
    surfaceVariant = Color(0xFF1D2630),
    onSurfaceVariant = Color(0xFFB9C4D1),
    outline = Color(0xFF7A8794),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

@Composable
private fun DocumentsSystemBars() {
    val controller = rememberSystemUiController()
    val darkIcons = SimpleTheme.colorScheme.surface.luminance() > DARK_ICON_LUMINANCE_THRESHOLD

    DisposableEffect(controller, darkIcons) {
        controller.setSystemBarsColor(
            color = Color.Transparent,
            darkIcons = darkIcons,
        )
        onDispose { }
    }
}

private const val DARK_ICON_LUMINANCE_THRESHOLD = 0.5f
