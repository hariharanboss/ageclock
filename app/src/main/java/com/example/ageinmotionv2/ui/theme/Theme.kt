package com.example.ageinmotionv2.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF26262B),
    onPrimaryContainer = Color(0xFFF5F5F7),
    secondary = Color(0xFFCCCCCC),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF242429),
    onSecondaryContainer = Color(0xFFF2F2F7),
    tertiary = Color(0xFFAAAAAA),
    onTertiary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF111114),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1C1C21),
    onSurfaceVariant = Color(0xFFD6D6DC),
    surfaceContainer = Color(0xFF111114),
    surfaceContainerHigh = Color(0xFF1B1B20),
    outline = Color(0xFF5A5A64),
    outlineVariant = Color(0xFF2C2C34)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF111113),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE6E5DF),
    onPrimaryContainer = Color(0xFF111113),
    secondary = Color(0xFF44444B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4E3DD),
    onSecondaryContainer = Color(0xFF111113),
    tertiary = Color(0xFF66666E),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F7F5),
    onBackground = Color(0xFF111113),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111113),
    surfaceVariant = Color(0xFFEBEAE4),
    onSurfaceVariant = Color(0xFF2A2A30),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF0EFEA),
    outline = Color(0xFF8E8E96),
    outlineVariant = Color(0xFFD2D0C8)
)

val LocalIsDarkTheme = compositionLocalOf { false }

data class DualColor(val dark: Color, val light: Color) {
    @Composable
    fun resolve(): Color = if (LocalIsDarkTheme.current) dark else light
}

@Composable
fun adaptiveAccent(darkColor: Color, lightColor: Color): Color =
    if (LocalIsDarkTheme.current) darkColor else lightColor

@Composable
fun AgeInMotionV2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}