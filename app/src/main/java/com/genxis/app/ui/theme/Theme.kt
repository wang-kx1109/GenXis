package com.genxis.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = GenXisDeep,
    onPrimary = Color.White,
    primaryContainer = GenXisBlue,
    onPrimaryContainer = Color.White,
    secondary = GenXisCyan,
    onSecondary = GenXisText,
    background = GenXisBg,
    onBackground = GenXisText,
    surface = Color.White,
    onSurface = GenXisText,
    surfaceVariant = Color(0xFFE6F4FF),
    onSurfaceVariant = GenXisMuted
)

@Composable
fun GenXisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = GenXisTypography,
        content = content
    )
}
