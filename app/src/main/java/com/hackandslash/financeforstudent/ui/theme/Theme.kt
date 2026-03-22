package com.hackandslash.financeforstudent.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PlumPrimary,
    secondary = TealPrimary,
    tertiary = GoldPrimary,
    background = BackgroundDark,
    surface = CardBackgroundDark,
    onPrimary = TextWhite,
    onSecondary = TextWhite,
    onTertiary = TextWhite,
    onBackground = TextWhite,
    onSurface = TextWhite,
    surfaceVariant = Surface2Dark,
    onSurfaceVariant = TextGray,
    outline = BorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = PlumPrimary,
    secondary = TealPrimary,
    tertiary = GoldPrimary,
    background = BackgroundLight,
    surface = CardBackgroundLight,
    onPrimary = TextWhite,
    onSecondary = TextWhite,
    onTertiary = InkPrimary,
    onBackground = InkPrimary,
    onSurface = InkPrimary,
    surfaceVariant = Surface2Light,
    onSurfaceVariant = InkSecondary,
    outline = BorderLight

    /* Other default colors to override
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun FinanceForStudentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val financeColors = if (darkTheme) DarkFinanceColors else LightFinanceColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalFinanceColors provides financeColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}