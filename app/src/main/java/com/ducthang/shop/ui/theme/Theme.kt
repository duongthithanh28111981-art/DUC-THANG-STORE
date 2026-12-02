package com.ducthang.shop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = RedPrimary,
    onPrimary = White,
    secondary = RedDark,
    onSecondary = White,
    background = OffWhite,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    error = RedDark
)

@Composable
fun DucThangTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
