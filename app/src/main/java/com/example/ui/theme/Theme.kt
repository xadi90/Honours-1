package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppThemeMode(val key: String, val label: String) {
    SYSTEM("system", "System Default"),
    LIGHT("light", "Light Mode"),
    DARK("dark", "Dark Mode");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

private val SolucionLightColorScheme = lightColorScheme(
    primary = SolucionPrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = SolucionLightBlue,
    onPrimaryContainer = SolucionTextPrimaryLight,
    secondary = SolucionTextPrimaryLight,
    onSecondary = Color.White,
    secondaryContainer = SolucionSecondaryBgLight,
    onSecondaryContainer = SolucionTextPrimaryLight,
    tertiary = Teal600,
    onTertiary = Color.White,
    tertiaryContainer = Teal100,
    onTertiaryContainer = Color(0xFF042F2E),
    background = SolucionCanvasLight,
    onBackground = SolucionTextPrimaryLight,
    surface = SolucionWhite,
    onSurface = SolucionTextPrimaryLight,
    surfaceVariant = SolucionSecondaryBgLight,
    onSurfaceVariant = SolucionTextSecondaryLight,
    outline = SolucionBorderLight,
    outlineVariant = SolucionBorderLight,
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val SolucionDarkColorScheme = darkColorScheme(
    primary = SolucionAccentBlueDark,
    onPrimary = SolucionDarkBg,
    primaryContainer = SolucionPrimaryContainerDark,
    onPrimaryContainer = SolucionTextPrimaryDark,
    secondary = SolucionAccentBlueDark,
    onSecondary = SolucionDarkBg,
    secondaryContainer = SolucionSecondaryBgDark,
    onSecondaryContainer = SolucionTextPrimaryDark,
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF115E59),
    onTertiaryContainer = Teal100,
    background = SolucionDarkBg,
    onBackground = SolucionTextPrimaryDark,
    surface = SolucionSecondaryBgDark,
    onSurface = SolucionTextPrimaryDark,
    surfaceVariant = Color(0xFF1D2432),
    onSurfaceVariant = SolucionTextSecondaryDark,
    outline = SolucionBorderDark,
    outlineVariant = SolucionBorderDark,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = CrimsonContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val SolucionShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val HonoursShapes = SolucionShapes

@Composable
fun SolucionTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SolucionDarkColorScheme
        else -> SolucionLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SolucionTypography,
        shapes = SolucionShapes,
        content = content
    )
}

@Composable
fun HonoursSolutionTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = SolucionTheme(themeMode = themeMode, dynamicColor = dynamicColor, content = content)
