package me.ash.reader.ui.theme.palette

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Theme indices of the colorless themes. Pure is white in light mode and black in dark mode; grey
 * follows the mode as well.
 */
const val PURE_THEME_INDEX = 200
const val GREY_THEME_INDEX = 201

fun isNeutralTheme(themeIndex: Int) =
    themeIndex == PURE_THEME_INDEX || themeIndex == GREY_THEME_INDEX

/** Replaces every tinted role of a generated scheme with an exact white, grey or black. */
fun ColorScheme.neutral(themeIndex: Int, dark: Boolean): ColorScheme {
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

    return copy(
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
        background = grey(levels[0]),
        onBackground = content,
        surface = grey(levels[0]),
        onSurface = content,
        surfaceVariant = grey(levels[5]),
        onSurfaceVariant = muted,
        surfaceTint = content,
        inverseSurface = content,
        inverseOnSurface = inverse,
        outline = grey(if (dark) 0x90 else 0x70),
        outlineVariant = grey(if (dark) 0x48 else 0xC4),
        surfaceBright = grey(if (dark) levels[5] else levels[0]),
        surfaceDim = grey(if (dark) levels[0] else levels[5]),
        surfaceContainerLowest = grey(levels[1]),
        surfaceContainerLow = grey(levels[2]),
        surfaceContainer = grey(levels[3]),
        surfaceContainerHigh = grey(levels[4]),
        surfaceContainerHighest = grey(levels[5]),
    )
}
