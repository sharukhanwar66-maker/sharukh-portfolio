package com.sharukh.jarvis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JarvisDarkColors = darkColorScheme(
    primary = Color(0xFF35B8FF),
    secondary = Color(0xFF57E5F5),
    background = Color(0xFF05070D),
    surface = Color(0xFF0D1420),
    onPrimary = Color(0xFF00111B),
    onBackground = Color(0xFFF4F8FF),
    onSurface = Color(0xFFE9F1FA)
)

private val JarvisLightColors = lightColorScheme(
    primary = Color(0xFF087DBA),
    secondary = Color(0xFF007C8D),
    background = Color(0xFFF2F7FC),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onBackground = Color(0xFF101820),
    onSurface = Color(0xFF101820)
)

@Composable
fun JarvisTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) JarvisDarkColors else JarvisLightColors,
        content = content
    )
}
