package com.albaniyzaria.audio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Champagne = Color(0xFFD6AD60)
val AntiqueGold = Color(0xFF9B6A16)
val Silver = Color(0xFFB8BEC5)
val Ivory = Color(0xFFFFFBF3)
val Charcoal = Color(0xFF292824)
val SoftGrey = Color(0xFFE7E5E0)

private val AlbaniyLightColors = lightColorScheme(
    primary = AntiqueGold,
    onPrimary = Color.White,
    secondary = Silver,
    onSecondary = Charcoal,
    background = Ivory,
    onBackground = Charcoal,
    surface = Color(0xFFFFFFFF),
    onSurface = Charcoal,
    surfaceVariant = Color(0xFFF1EDE4),
    onSurfaceVariant = Color(0xFF625D53)
)

@Composable
fun AlbaniyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AlbaniyLightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
