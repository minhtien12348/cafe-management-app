package com.example.cafe_management_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorPalette = lightColors(
    primary = CoffeePrimary,
    primaryVariant = CoffeePrimaryDark,
    secondary = CoffeeSecondary,
    background = CreamBackground,
    surface = CreamSurface,
    onPrimary = Color.White,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val DarkColorPalette = darkColors(
    primary = CoffeeSecondary,
    primaryVariant = CoffeePrimary,
    secondary = CoffeeSecondary,
    background = Color(0xFF1E1612),
    surface = Color(0xFF2C211B),
    onPrimary = TextPrimary,
    onBackground = CreamBackground,
    onSurface = CreamBackground
)

@Composable
fun Cafe_Management_AppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorPalette else LightColorPalette

    MaterialTheme(
        colors = colors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
