package me.ash.reader.ui.theme.palette

import androidx.core.graphics.ColorUtils
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Theme indices of the themes without a generated palette. Pure is white in light mode and black in
 * dark mode; grey follows the mode as well. A shade is the user's own white, grey or near black,
 * taken exactly as picked.
 */
const val PURE_THEME_INDEX = 200
const val GREY_THEME_INDEX = 201
const val SHADE_THEME_INDEX = 202

fun isNeutralTheme(themeIndex: Int) =
    themeIndex == PURE_THEME_INDEX ||
        themeIndex == GREY_THEME_INDEX ||
        themeIndex == SHADE_THEME_INDEX

/** Whether light text reads better on [color] than dark text does. */
fun isDarkShade(color: Color) = color.luminance() < 0.18f

/** Every tinted role replaced by a step from [shade], which is the screen itself. */
private fun ColorScheme.shaded(shade: Color): ColorScheme {
    val content = if (isDarkShade(shade)) Color(0xFFF2F2F2) else Color(0xFF141414)
    val inverse = if (isDarkShade(shade)) Color(0xFF141414) else Color.White
    fun step(amount: Float) = lerp(shade, content, amount)
    return roles(
        screen = shade,
        containers = listOf(shade, step(.03f), step(.05f), step(.08f), step(.12f)),
        accentContainer = step(.2f),
        content = content,
        inverse = inverse,
        muted = lerp(content, shade, .2f),
        outline = step(.5f),
        outlineVariant = step(.25f),
        bright = if (isDarkShade(shade)) step(.12f) else shade,
        dim = if (isDarkShade(shade)) shade else step(.12f),
    )
}

/** [color] as light as it was dark, for the other mode than the one it was picked for. */
private fun mirrored(color: Color): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[2] = 1f - hsl[2]
    return Color(ColorUtils.HSLToColor(hsl))
}
/**
 * Replaces every tinted role of a generated scheme with an exact white, grey or black, or with
 * steps from the user's [shade].
 */
fun ColorScheme.neutral(themeIndex: Int, dark: Boolean, shade: Color): ColorScheme {
    if (themeIndex == SHADE_THEME_INDEX) {
        return shaded(if (isDarkShade(shade) == dark) shade else mirrored(shade))
    }
    val pure = themeIndex == PURE_THEME_INDEX
    fun grey(value: Int) = Color(value, value, value)

    // Screen, then containers from the faintest to the strongest.
    val levels =
        when {
            pure && dark -> intArrayOf(0x00, 0x00, 0x0F, 0x14, 0x1C, 0x26)
            pure -> intArrayOf(0xFF, 0xFF, 0xF6, 0xF2, 0xED, 0xE7)
            dark -> intArrayOf(0x2B, 0x24, 0x34, 0x39, 0x41, 0x4A)
            else -> intArrayOf(0xD6, 0xF2, 0xE2, 0xE6, 0xEC, 0xF5)
        }
    val content = grey(if (dark) 0xF2 else 0x14)
    val inverse = grey(if (dark) 0x14 else 0xFF)
    val muted = grey(if (dark) 0xC4 else 0x45)
    // Has to stand apart from every container level above.
    val accentContainer =
        grey(
            when {
                dark -> levels[5] + 0x14
                pure -> levels[5] - 0x14
                else -> 0xBE
            }
        )

    return roles(
        screen = grey(levels[0]),
        containers = levels.drop(1).map { grey(it) },
        accentContainer = accentContainer,
        content = content,
        inverse = inverse,
        muted = muted,
        outline = grey(if (dark) 0x90 else 0x70),
        outlineVariant = grey(if (dark) 0x48 else 0xC4),
        bright = grey(if (dark) levels[5] else levels[0]),
        dim = grey(if (dark) levels[0] else levels[5]),
    )
}

/** [containers] run from the faintest to the strongest. */
private fun ColorScheme.roles(
    screen: Color,
    containers: List<Color>,
    accentContainer: Color,
    content: Color,
    inverse: Color,
    muted: Color,
    outline: Color,
    outlineVariant: Color,
    bright: Color,
    dim: Color,
) =
    copy(
        primary = content,
        onPrimary = inverse,
        primaryContainer = accentContainer,
        onPrimaryContainer = content,
        inversePrimary = inverse,
        secondary = content,
        onSecondary = inverse,
        secondaryContainer = accentContainer,
        onSecondaryContainer = content,
        tertiary = muted,
        onTertiary = inverse,
        tertiaryContainer = accentContainer,
        onTertiaryContainer = content,
        background = screen,
        onBackground = content,
        surface = screen,
        onSurface = content,
        surfaceVariant = containers[4],
        onSurfaceVariant = muted,
        surfaceTint = content,
        inverseSurface = content,
        inverseOnSurface = inverse,
        outline = outline,
        outlineVariant = outlineVariant,
        surfaceBright = bright,
        surfaceDim = dim,
        surfaceContainerLowest = containers[0],
        surfaceContainerLow = containers[1],
        surfaceContainer = containers[2],
        surfaceContainerHigh = containers[3],
        surfaceContainerHighest = containers[4],
    )
