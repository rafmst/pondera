@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package eu.rafms.pondera.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** Chooses the stronger of black and white for text on an opaque color. */
private fun readableInk(background: Color): Color =
    if (background.luminance() >= 0.179f) Color.Black else Color.White

/** Replaces black panel text with the strongest palette tint that meets 4.5:1 contrast. */
private fun panelInk(background: Color, seed: Color): Color {
    if (readableInk(background) == Color.White) return Color.White

    val maxInkLuminance = (background.luminance() + 0.05f) / 4.5f - 0.05f
    for (amount in listOf(0.48f, 0.36f, 0.24f, 0.12f, 0.06f)) {
        val tintedInk = lerp(Color.Black, seed, amount)
        if (tintedInk.luminance() <= maxInkLuminance) return tintedInk
    }
    return Color.Black
}

/** Builds vivid role colors and pairs each filled surface with contrasting text. */
private fun paletteScheme(palette: ThemePalette, isDark: Boolean): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    val seed = palette.swatch
    val neutral = if (isDark) Color(0xFF111015) else Color(0xFFFFFCFA)
    val original = palette == ThemePalette.Original
    val secondarySeed = palette.secondarySwatch
    val tertiarySeed = palette.tertiarySwatch

    val background = lerp(neutral, seed, if (isDark) 0.26f else 0.25f)
    val surfaceContainer = lerp(neutral, seed, if (isDark) 0.40f else 0.38f)
    val primaryContainer = seed
    val secondaryContainer = lerp(neutral, secondarySeed, if (isDark) 0.73f else 0.58f)
    val tertiaryBlend = when {
        !isDark -> 0.42f
        original -> 1f
        else -> 0.53f
    }
    val tertiaryContainer = lerp(neutral, tertiarySeed, tertiaryBlend)

    // Buttons keep the palette hue while remaining distinct from their surrounding surfaces.
    val accent = lerp(seed, if (isDark) Color.White else Color.Black, if (isDark) 0.48f else 0.55f)
    val surfaceInk = readableInk(background)

    return base.copy(
        primary = accent,
        onPrimary = readableInk(accent),
        primaryContainer = primaryContainer,
        onPrimaryContainer = panelInk(primaryContainer, seed),
        secondary = accent,
        onSecondary = readableInk(accent),
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = panelInk(secondaryContainer, if (original) seed else secondarySeed),
        tertiary = accent,
        onTertiary = readableInk(accent),
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = panelInk(tertiaryContainer, if (original) seed else tertiarySeed),
        background = background,
        onBackground = surfaceInk,
        surface = background,
        onSurface = surfaceInk,
        onSurfaceVariant = panelInk(surfaceContainer, seed),
        surfaceContainerLowest = lerp(neutral, seed, 0.16f),
        surfaceContainerLow = lerp(neutral, seed, 0.30f),
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = lerp(neutral, seed, 0.44f),
        surfaceContainerHighest = lerp(neutral, seed, 0.50f),
        surfaceTint = accent
    )
}

/** Applies the selected palette and Expressive motion using the system light or dark mode. */
@Composable
internal fun PonderaTheme(palette: ThemePalette, content: @Composable () -> Unit) {
    val isDark = isSystemInDarkTheme()
    val colors = remember(palette, isDark) { paletteScheme(palette, isDark) }
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}
