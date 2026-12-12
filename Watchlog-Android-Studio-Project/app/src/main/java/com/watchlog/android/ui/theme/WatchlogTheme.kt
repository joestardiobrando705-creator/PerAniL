package com.watchlog.android.ui.theme

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette

val ObsidianBg = Color(0xFF0B0E14)
val ObsidianSurface = Color(0xFF111622)
val ObsidianSurfaceHigh = Color(0xFF151A24)
val ObsidianOutline = Color(0xFF262E3D)
val GoldPrestige = Color(0xFFFACC15)

fun extractPaletteAccent(bitmap: Bitmap?, fallback: Color = Color(0xFF3B82F6)): Color {
    if (bitmap == null) return fallback
    val palette = Palette.from(bitmap).maximumColorCount(16).generate()
    val swatch = palette.vibrantSwatch ?: palette.lightVibrantSwatch ?: palette.dominantSwatch
    return swatch?.let { Color(it.rgb) } ?: fallback
}

fun scoreTierColor(score100: Int): Color = when {
    score100 >= 100 -> Color(0xFFFEF9C3)
    score100 >= 90 -> Color(0xFFFDE047)
    score100 >= 80 -> Color(0xFFE2C6FF)
    score100 >= 70 -> Color(0xFF4ADE80)
    score100 >= 60 -> Color(0xFFFF944D)
    score100 > 0 -> Color(0xFFFF5C66)
    else -> Color(0xFF94A3B8)
}

@Composable
fun WatchlogTheme(
    dynamicAccent: Color = Color(0xFF3B82F6),
    content: @Composable () -> Unit
) {
    val animatedAccent by animateColorAsState(
        targetValue = dynamicAccent,
        animationSpec = tween(durationMillis = 850),
        label = "accentMorph"
    )
    val scheme = darkColorScheme(
        primary = animatedAccent,
        background = ObsidianBg,
        surface = ObsidianSurface,
        surfaceVariant = ObsidianSurfaceHigh,
        outline = ObsidianOutline,
        onBackground = Color(0xFFE6EDF3),
        onSurface = Color(0xFFE6EDF3)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
