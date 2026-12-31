/*
 * Feeder: Android RSS reader app
 * https://gitlab.com/spacecowboy/Feeder
 *
 * Copyright (C) 2022  Jonas Kalderstam
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package me.ash.reader.ui.component.reader

import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ash.reader.infrastructure.preference.*
import me.ash.reader.ui.ext.alphaLN

val MediumContentWidth = 600.dp
val ExpandedContentWidth = 768.dp

val LocalTextContentWidth = compositionLocalOf { MediumContentWidth }
val LocalImageContentWidth = compositionLocalOf { MediumContentWidth }

@Stable
@Composable
@ReadOnlyComposable
fun imageHorizontalPadding(): Int = LocalReadingImageHorizontalPadding.current

@Stable
@Composable
@ReadOnlyComposable
fun imageShape(): SmoothCornerShape =
    SmoothCornerShape(LocalReadingImageRoundedCorners.current.dp)

@Stable
@Composable
@ReadOnlyComposable
fun onSurfaceColor(): Color = MaterialTheme.colorScheme.onSurface

@Stable
@Composable
@ReadOnlyComposable
fun onSurfaceVariantColor(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Stable
@Composable
@ReadOnlyComposable
fun textHorizontalPadding(): Int =
    if (isLandscape()) LocalReadingTextLandscapePadding.current
    else LocalReadingTextHorizontalPadding.current

@Composable
@ReadOnlyComposable
fun isLandscape(): Boolean =
    LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

/** A phone on its side, where pages lay themselves out across rather than down. */
@Composable
@ReadOnlyComposable
fun isPhoneLandscape(): Boolean =
    isLandscape() && LocalConfiguration.current.smallestScreenWidthDp < 600

@Stable @Composable @ReadOnlyComposable fun bodyForeground(): Color = onSurfaceVariantColor()

@Stable
@Composable
@ReadOnlyComposable
fun bodyStyle(): TextStyle =
    LocalTextStyle.current.merge(
        fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
        fontWeight =
            if (LocalReadingTextBold.current.value) FontWeight.SemiBold else FontWeight.Normal,
        fontSize = LocalReadingTextFontSize.current.sp,
        letterSpacing = LocalReadingTextLetterSpacing.current.sp,
        color = bodyForeground(),
        textAlign = LocalReadingTextAlign.current.toTextAlign(),
    )

@Stable
@Composable
@ReadOnlyComposable
fun h1Style(): TextStyle =
    MaterialTheme.typography.headlineMedium.merge(
        fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
        fontWeight =
            if (LocalReadingSubheadBold.current.value) FontWeight.SemiBold else FontWeight.Normal,
        letterSpacing = 0.sp,
        color = onSurfaceColor(),
        textAlign = LocalReadingSubheadAlign.current.toTextAlign(),
    )

@Stable
@Composable
@ReadOnlyComposable
fun h2Style(): TextStyle =
    MaterialTheme.typography.headlineMedium.merge(
        fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
        fontWeight =
            if (LocalReadingSubheadBold.current.value) FontWeight.SemiBold else FontWeight.Normal,
        letterSpacing = 0.sp,
        color = onSurfaceColor(),
        textAlign = LocalReadingSubheadAlign.current.toTextAlign(),
    )

@Stable
@Composable
@ReadOnlyComposable
fun h3Style(): TextStyle =
    MaterialTheme.typography.headlineSmall.merge(
        fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
        fontWeight =
            if (LocalReadingSubheadBold.current.value) FontWeight.SemiBold else FontWeight.Normal,
        letterSpacing = 0.sp,
        color = onSurfaceColor(),
        textAlign = LocalReadingSubheadAlign.current.toTextAlign(),
    )

@Stable
@Composable
@ReadOnlyComposable
fun h4Style(): TextStyle =
    MaterialTheme.typography.titleLarge.merge(
        fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
        fontWeight =
            if (LocalReadingSubheadBold.current.value) FontWeight.SemiBold else FontWeight.Normal,
        letterSpacing = 0.sp,
        color = onSurfaceColor(),
        textAlign = LocalReadingSubheadAlign.current.toTextAlign(),
    )

@Stable
@Composable
@ReadOnlyComposable
fun h5Style(): TextStyle =
    MaterialTheme.typography.titleLarge.merge(
        fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
        fontWeight =
            if (LocalReadingSubheadBold.current.value) FontWeight.SemiBold else FontWeight.Normal,
        letterSpacing = 0.sp,
        color = onSurfaceColor(),
        textAlign = LocalReadingSubheadAlign.current.toTextAlign(),
    )

@Stable
@Composable
@ReadOnlyComposable
fun h6Style(): TextStyle =
    MaterialTheme.typography.titleLarge.merge(
        TextStyle(
            fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
            fontWeight =
                if (LocalReadingSubheadBold.current.value) FontWeight.SemiBold
                else FontWeight.Normal,
            letterSpacing = 0.sp,
            color = onSurfaceColor(),
            textAlign = LocalReadingSubheadAlign.current.toTextAlign(),
        )
    )

@Stable
@Composable
@ReadOnlyComposable
fun captionStyle(): TextStyle =
    LocalTextStyle.current.merge(
        MaterialTheme.typography.bodySmall.merge(
            TextStyle(
                fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
                color = bodyForeground().copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
            )
        )
    )

@Stable
@Composable
@ReadOnlyComposable
fun linkTextStyle(): TextStyle =
    LocalTextStyle.current.merge(
        TextStyle(
            fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
            fontSize = LocalReadingTextFontSize.current.sp,
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
        )
    )

@Stable
@Composable
@ReadOnlyComposable
fun textLinkStyles(): TextLinkStyles {
    val color = MaterialTheme.colorScheme.primary
    val baseStyle =
        LocalTextStyle.current
            .merge(
                fontFamily = LocalReadingFonts.current.asFontFamily(LocalContext.current, LocalReadingTextRoundness.current),
                color = color,
                fontSize = LocalReadingTextFontSize.current.sp,
                textDecoration = TextDecoration.Underline,
            )
            .toSpanStyle()
    return TextLinkStyles(
        style = baseStyle,
        pressedStyle = baseStyle.copy(color = color.copy(alpha = .5f)),
    )
}

@Stable
@Composable
fun codeBlockStyle(): TextStyle =
    MaterialTheme.typography.titleSmall.merge(
        SpanStyle(color = bodyForeground(), fontFamily = FontFamily.Monospace)
    )

@Stable
@Composable
fun codeBlockBackground(): Color =
    MaterialTheme.colorScheme.secondary.copy(alpha = (0.dp).alphaLN(weight = 3.2f))

@Stable
@Composable
fun boldStyle(): TextStyle =
    bodyStyle().merge(SpanStyle(fontWeight = FontWeight.SemiBold, color = onSurfaceColor()))

@Stable
@Composable
fun codeInlineStyle(): TextStyle =
    MaterialTheme.typography.titleSmall.merge(
        color = bodyForeground(),
        fontFamily = FontFamily.Monospace,
    )
