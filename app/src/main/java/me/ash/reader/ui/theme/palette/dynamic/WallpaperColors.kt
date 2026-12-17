/**
 * Copyright (C) 2021 Kyant0
 *
 * @link https://github.com/Kyant0/MusicYou
 * @author Kyant0
 * @modifier Ashinch
 */

package me.ash.reader.ui.theme.palette.dynamic

import me.ash.reader.infrastructure.preference.LocalPaletteStyle
import me.ash.reader.infrastructure.preference.PaletteStylePreference
import android.app.WallpaperManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import me.ash.reader.infrastructure.preference.LocalCustomPrimaryColor
import me.ash.reader.ui.theme.palette.TonalPalettes
import me.ash.reader.ui.theme.palette.TonalPalettes.Companion.getSystemTonalPalettes
import me.ash.reader.ui.theme.palette.TonalPalettes.Companion.toTonalPalettes
import me.ash.reader.ui.theme.palette.safeHexToColor

object PresetColor {

    val blue = Color(0xFF80BBFF)
    val pink = Color(0xFFFFD8E4)
    val purple = Color(0xFF62539f)
    val yellow = Color(0xFFE9B666)
}

@Composable
@Stable
fun extractTonalPalettesFromUserWallpaper(): List<TonalPalettes> {
    val context = LocalContext.current
    val customPrimaryColor = LocalCustomPrimaryColor.current

    val style = LocalPaletteStyle.current

    val preset = mutableListOf(
        PresetColor.blue.toTonalPalettes(style),
        PresetColor.pink.toTonalPalettes(style),
        PresetColor.purple.toTonalPalettes(style),
        PresetColor.yellow.toTonalPalettes(style),
        customPrimaryColor.safeHexToColor().toTonalPalettes(style)
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 && !LocalView.current.isInEditMode) {
        val colors = WallpaperManager.getInstance(LocalContext.current)
            .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        val primary = colors?.primaryColor?.toArgb()
        val secondary = colors?.secondaryColor?.toArgb()
        val tertiary = colors?.tertiaryColor?.toArgb()
        if (primary != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                preset.add(
                    if (style == PaletteStylePreference.calm) context.getSystemTonalPalettes()
                    else
                        Color(context.getColor(android.R.color.system_accent1_500))
                            .toTonalPalettes(style)
                )
            } else {
                preset.add(Color(primary).toTonalPalettes(style))
            }
        }
        if (secondary != null) preset.add(Color(secondary).toTonalPalettes(style))
        if (tertiary != null) preset.add(Color(tertiary).toTonalPalettes(style))
    }
    return preset
}

/** Additional seed colours; selected with theme index [EXTRA_THEME_OFFSET] + position. */
const val EXTRA_THEME_OFFSET = 100

private val extraSeeds =
    listOf(
        Color(0xFF6750FF), // violet
        Color(0xFFD81B9C), // magenta
        Color(0xFFE53935), // red
        Color(0xFF1E6BFF), // blue
        Color(0xFFFF8A00), // orange
        Color(0xFFB5D900), // lime
        Color(0xFF2EAD4B), // green
        Color(0xFF00A8A0), // teal
    )

@Composable
fun extraTonalPalettes(): List<TonalPalettes> {
    val style = LocalPaletteStyle.current
    return extraSeeds.map { it.toTonalPalettes(style) }
}
