package com.tanuh.phq9.presentation.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = DeepCalmBlue,
    secondary = SoothingYellow,
    tertiary = AccentBlue,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.White,
    onSecondary = Charcoal,
    onTertiary = Color.White,
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5),
    primaryContainer = Color(0xFF2A5580),
    secondaryContainer = Color(0xFFD4A928),
    tertiaryContainer = AccentBlue,
    error = SoftRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = DeepCalmBlue,
    secondary = SoothingYellow,
    tertiary = AccentBlue,
    background = OffWhite,
    surface = CloudGray,
    onPrimary = Color.White,
    onSecondary = Charcoal,
    onTertiary = Color.White,
    onBackground = Charcoal,
    onSurface = Charcoal,
    surfaceVariant = CloudGray,
    onSurfaceVariant = SlateGray,
    outline = LightGray,
    primaryContainer = Color(0xFFD4E6F7),
    secondaryContainer = Color(0xFFFFF9E6),
    tertiaryContainer = Color(0xFFE3F2FD),
    onPrimaryContainer = Color(0xFF1A3E5F),
    onSecondaryContainer = Color(0xFF5C4500),
    onTertiaryContainer = Color(0xFF1A3E5F),
    error = SoftRed,
    onError = Color.White,
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = Color(0xFF8C1D18)
)

@Composable
fun PHQ9AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
