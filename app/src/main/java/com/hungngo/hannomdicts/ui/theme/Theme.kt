package com.hungngo.hannomdicts.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ============================================================================
// Giấy Dó (paper) / Mực Tàu (ink) palette
// ============================================================================

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F4026),
    onPrimary = Color(0xFFFFFDF4),
    primaryContainer = Color(0xFFD6E2B4),
    onPrimaryContainer = Color(0xFF12200A),
    secondary = Color(0xFF9C5533),
    onSecondary = Color(0xFFFFFDF4),
    secondaryContainer = Color(0xFFFFDCC2),
    onSecondaryContainer = Color(0xFF3A1607),
    tertiary = Color(0xFF355C74),
    onTertiary = Color(0xFFFFFDF4),
    tertiaryContainer = Color(0xFFC6E4F6),
    onTertiaryContainer = Color(0xFF002332),
    background = Color(0xFFF7F1E1),
    onBackground = Color(0xFF1E2118),
    surface = Color(0xFFFFFBF0),
    onSurface = Color(0xFF1E2118),
    surfaceVariant = Color(0xFFE8E2CD),
    onSurfaceVariant = Color(0xFF4A4A3B),
    outline = Color(0xFF7A7A66),
    error = Color(0xFF9B2C24),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC3D296),
    onPrimary = Color(0xFF1D2B0C),
    primaryContainer = Color(0xFF33421C),
    onPrimaryContainer = Color(0xFFDDE9B8),
    secondary = Color(0xFFE7AA7C),
    onSecondary = Color(0xFF4A2310),
    secondaryContainer = Color(0xFF61381F),
    onSecondaryContainer = Color(0xFFFFDDC4),
    tertiary = Color(0xFF8FC6E2),
    onTertiary = Color(0xFF003247),
    tertiaryContainer = Color(0xFF1F4B61),
    onTertiaryContainer = Color(0xFFC6E4F6),
    background = Color(0xFF12150F),
    onBackground = Color(0xFFE8E9DA),
    surface = Color(0xFF1A1E16),
    onSurface = Color(0xFFE8E9DA),
    surfaceVariant = Color(0xFF2E3327),
    onSurfaceVariant = Color(0xFFC4C7B4),
    outline = Color(0xFF868B79),
    error = Color(0xFFFFB4AB),
)

private val AmoledColors = DarkColors.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceVariant = Color(0xFF121212),
)

/** Current theme mode: "light" | "dark" | "system" | "amoled". */
val LocalThemeMode = compositionLocalOf { "system" }

@Composable
fun HanNomTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        "dark", "amoled" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    // Deliberately use our own palette on every Android version: platform dynamic colors
    // would replace the paper/ink identity with generic wallpaper-derived colours.
    val colorScheme = when (themeMode) {
        "amoled" -> AmoledColors
        "dark" -> DarkColors
        "light" -> LightColors
        else -> if (isDark) DarkColors else LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                window.navigationBarColor = colorScheme.background.toArgb()
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HanNomTypography,
        content = content,
    )
}
