package me.ash.reader.ui.component.reader

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.LocalReadingCustomBackground
import me.ash.reader.infrastructure.preference.LocalReadingCustomText
import me.ash.reader.infrastructure.preference.LocalReadingPalette

/**
 * Background and text colors of the article page, independent of the app theme.
 * [id] is what gets stored, so ids must stay stable.
 */
data class ReaderPalette(val id: Int, val nameRes: Int, val background: Color?, val text: Color?) {
    companion object {
        const val THEME = 0
        const val CUSTOM = 100

        val presets =
            listOf(
                ReaderPalette(THEME, R.string.palette_theme, null, null),
                ReaderPalette(1, R.string.palette_paper, Color(0xFFFBF8F1), Color(0xFF26231D)),
                ReaderPalette(2, R.string.palette_sepia, Color(0xFFF1E4C9), Color(0xFF4A3823)),
                ReaderPalette(3, R.string.palette_mint, Color(0xFFE3F0E4), Color(0xFF1E3325)),
                ReaderPalette(4, R.string.palette_slate, Color(0xFF2B2F36), Color(0xFFD8DCE3)),
                ReaderPalette(5, R.string.palette_night, Color(0xFF141821), Color(0xFFC9CFDB)),
                ReaderPalette(6, R.string.palette_black, Color(0xFF000000), Color(0xFFCFCFCF)),
            )
    }
}

fun parseHexColor(value: String): Color? {
    val hex = value.trim().removePrefix("#")
    if (hex.length != 6) return null
    return hex.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
}

fun Color.toHex(): String = "#%06X".format(0xFFFFFF and toArgb())

fun contrast(a: Color, b: Color): Float {
    val high = maxOf(a.luminance(), b.luminance())
    val low = minOf(a.luminance(), b.luminance())
    return (high + .05f) / (low + .05f)
}

/** Pulls [accent] towards [text] until it can be read on [background]. */
private fun legible(accent: Color, background: Color, text: Color): Color =
    (0..10)
        .map { lerp(accent, text, it / 10f) }
        .firstOrNull { contrast(it, background) >= 4.5f } ?: text

/** The colors the reader should use, or null when it follows the app theme. */
@Composable
fun readerColors(): Pair<Color, Color>? {
    val id = LocalReadingPalette.current
    if (id == ReaderPalette.CUSTOM) {
        val background = parseHexColor(LocalReadingCustomBackground.current) ?: return null
        val text = parseHexColor(LocalReadingCustomText.current) ?: return null
        return background to text
    }
    val preset = ReaderPalette.presets.firstOrNull { it.id == id } ?: return null
    return preset.background?.let { bg -> preset.text?.let { bg to it } }
}

/** Re-colors everything inside with the reader palette. */
@Composable
fun ReaderPaletteTheme(content: @Composable () -> Unit) {
    val base = MaterialTheme.colorScheme
    val colors = readerColors()
    val scheme =
        if (colors == null) base
        else {
            val (background, text) = colors
            fun tint(amount: Float) = lerp(background, text, amount)
            base.copy(
                secondary = text,
                onSecondary = background,
                background = background,
                onBackground = text,
                surface = background,
                onSurface = text,
                surfaceVariant = tint(.10f),
                onSurfaceVariant = legible(tint(.88f), background, text),
                surfaceTint = text,
                surfaceContainerLowest = background,
                surfaceContainerLow = tint(.04f),
                surfaceContainer = tint(.07f),
                surfaceContainerHigh = tint(.10f),
                surfaceContainerHighest = tint(.14f),
                inverseOnSurface = tint(.05f),
                // Everything that stands out is a shade of the palette itself, so no color of
                // the app theme shows up on a page that does not follow it.
                primary = text,
                onPrimary = background,
                primaryContainer = tint(.14f),
                onPrimaryContainer = text,
                secondaryContainer = tint(.12f),
                onSecondaryContainer = text,
                tertiary = text,
                onTertiary = background,
                tertiaryContainer = tint(.18f),
                onTertiaryContainer = text,
                outline = tint(.5f),
                outlineVariant = tint(.2f),
            )
        }
    MaterialTheme(colorScheme = scheme, content = content)
}
