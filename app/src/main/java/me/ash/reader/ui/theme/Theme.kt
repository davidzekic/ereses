package me.ash.reader.ui.theme

import me.ash.reader.infrastructure.preference.LocalCustomPrimaryColor
import me.ash.reader.ui.theme.palette.safeHexToColor
import me.ash.reader.ui.theme.palette.checkColorHex
import me.ash.reader.infrastructure.preference.LocalBouncyMotion
import me.ash.reader.infrastructure.preference.LocalColorfulBackground
import me.ash.reader.infrastructure.preference.LocalAmoledDarkTheme
import me.ash.reader.ui.theme.palette.vividColorScheme
import me.ash.reader.ui.theme.palette.dynamic.extraTonalPalettes
import me.ash.reader.ui.theme.palette.dynamic.EXTRA_THEME_OFFSET
import android.os.Build
import android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import me.ash.reader.infrastructure.preference.PaletteStylePreference
import me.ash.reader.ui.theme.palette.TonalPalettes.Companion.toTonalPalettes
import me.ash.reader.ui.theme.palette.isNeutralTheme
import me.ash.reader.ui.theme.palette.neutral
import androidx.compose.ui.platform.LocalView
import me.ash.reader.infrastructure.preference.LocalBasicFonts
import me.ash.reader.infrastructure.preference.LocalThemeIndex
import me.ash.reader.ui.theme.palette.LocalTonalPalettes
import me.ash.reader.ui.theme.palette.TonalPalettes
import me.ash.reader.ui.theme.palette.core.ProvideZcamViewingConditions
import me.ash.reader.ui.theme.palette.dynamic.extractTonalPalettesFromUserWallpaper
import me.ash.reader.ui.theme.palette.dynamicDarkColorScheme
import me.ash.reader.ui.theme.palette.dynamicLightColorScheme

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTheme(
    useDarkTheme: Boolean,
    wallpaperPalettes: List<TonalPalettes> = extractTonalPalettesFromUserWallpaper(),
    content: @Composable () -> Unit,
) {
    val view = LocalView.current

    LaunchedEffect(useDarkTheme) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (useDarkTheme) {
                view.windowInsetsController?.setSystemBarsAppearance(
                    0,
                    APPEARANCE_LIGHT_STATUS_BARS,
                )
            } else {
                view.windowInsetsController?.setSystemBarsAppearance(
                    APPEARANCE_LIGHT_STATUS_BARS,
                    APPEARANCE_LIGHT_STATUS_BARS,
                )
            }
        }
    }

    val themeIndex = LocalThemeIndex.current
    val shade =
        LocalCustomPrimaryColor.current.checkColorHex()?.safeHexToColor()?.copy(alpha = 1f)
            ?: Color.Gray

    val extraPalettes = extraTonalPalettes()
    val neutral = isNeutralTheme(themeIndex)
    val tonalPalettes =
        if (neutral) Color.Gray.toTonalPalettes(PaletteStylePreference.mono)
        else extraPalettes.getOrNull(themeIndex - EXTRA_THEME_OFFSET)
            ?: wallpaperPalettes[
            if (themeIndex >= wallpaperPalettes.size) {
                when {
                    wallpaperPalettes.size == 5 -> 0
                    wallpaperPalettes.size > 5 -> 5
                    else -> 0
                }
            } else {
                themeIndex
            }]

    ProvideZcamViewingConditions {
        CompositionLocalProvider(
            LocalTonalPalettes provides tonalPalettes.apply { Preparing() },
            LocalTextStyle provides LocalTextStyle.current.applyTextDirection(),
        ) {
            // AMOLED black wins over the colourful background.
            val colorful =
                !neutral &&
                    LocalColorfulBackground.current &&
                    !(useDarkTheme && LocalAmoledDarkTheme.current.value)
            MaterialExpressiveTheme(
                motionScheme =
                    if (LocalBouncyMotion.current) MotionScheme.expressive()
                    else MotionScheme.standard(),
                colorScheme =
                    when {
                        colorful -> vividColorScheme(useDarkTheme)
                        useDarkTheme -> dynamicDarkColorScheme()
                        else -> dynamicLightColorScheme()
                    }.let {
                        if (neutral) it.neutral(themeIndex, useDarkTheme, shade) else it
                    },
                typography =
                    LocalBasicFonts.current
                        .asTypography(LocalContext.current)
                        .expressive(LocalBasicFonts.current.headingFamily())
                        .applyTextDirection(),
                shapes = Shapes,
                content = content,
            )
        }
    }
}
