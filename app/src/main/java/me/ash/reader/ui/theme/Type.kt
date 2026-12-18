@file:OptIn(ExperimentalTextApi::class)

package me.ash.reader.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import java.text.Bidi
import me.ash.reader.R

// TODO: Rename file to Typography.kt and add @Stable

/** Google Sans Flex "ROND" axis: 100 gives fully rounded terminals. */
private val RoundedAxis = FontVariation.Setting("ROND", 100f)

private val LabelSmallEmphasizedFont = FontFamily.SansSerif
private val LabelSmallEmphasizedLineHeight = 16.0.sp
private val LabelSmallEmphasizedSize = 11.sp
private val LabelSmallEmphasizedTracking = 0.5.sp
private val LabelSmallEmphasizedWeight = FontWeight.Bold

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val SystemTypography =
    Typography(
        bodySmallEmphasized =
            TextStyle.Default.copy(
                fontFamily = LabelSmallEmphasizedFont,
                fontSize = LabelSmallEmphasizedSize,
                fontWeight = LabelSmallEmphasizedWeight,
                letterSpacing = LabelSmallEmphasizedTracking,
                lineHeight = LabelSmallEmphasizedLineHeight,
            )
    )

internal fun TextStyle.applyTextDirection(textDirection: TextDirection = TextDirection.Content) =
    this.copy(textDirection = textDirection)

private val GoogleSansRegular =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.W400,
        variationSettings = FontVariation.Settings(
            RoundedAxis,
            FontVariation.weight(400)),
    )

private val GoogleSansMedium =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.W500,
        variationSettings = FontVariation.Settings(
            RoundedAxis,
            FontVariation.weight(500)),
    )

private val GoogleSansSemiBold =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.W600,
        variationSettings = FontVariation.Settings(
            RoundedAxis,
            FontVariation.weight(600)),
    )

private val GoogleSansBold =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.W700,
        variationSettings = FontVariation.Settings(
            RoundedAxis,
            FontVariation.weight(700)),
    )

private val GoogleSansItalic =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.W400,
        style = FontStyle.Italic,
        variationSettings =
            FontVariation.Settings(
            RoundedAxis,
            FontVariation.weight(400), FontVariation.italic(.5f)),
    )
private val GoogleSansMediumItalic =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.W500,
        style = FontStyle.Italic,
        variationSettings =
            FontVariation.Settings(
            RoundedAxis,
            FontVariation.weight(500), FontVariation.italic(.5f)),
    )
private val GoogleSansSemiBoldItalic =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.W600,
        style = FontStyle.Italic,
        variationSettings =
            FontVariation.Settings(
            RoundedAxis,
            FontVariation.weight(600), FontVariation.italic(.5f)),
    )
private val GoogleSansBoldItalic =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight.W700,
        style = FontStyle.Italic,
        variationSettings =
            FontVariation.Settings(
            RoundedAxis,
            FontVariation.weight(700), FontVariation.italic(.5f)),
    )
val GoogleSansFontFamily =
    FontFamily(
        Font(R.font.google_sans_flex),
        GoogleSansRegular,
        GoogleSansMedium,
        GoogleSansSemiBold,
        GoogleSansBold,
        // Add the new italic fonts here
        GoogleSansItalic,
        GoogleSansMediumItalic,
        GoogleSansSemiBoldItalic,
        GoogleSansBoldItalic,
    )

/**
 * Resolve the text to Rtl if the text requires BiDirectional
 *
 * @see [android.view.View.TEXT_DIRECTION_ANY_RTL]
 * @see [Bidi.requiresBidi]
 */
fun TextStyle.applyTextDirection(requiresBidi: Boolean) =
    this.applyTextDirection(
        textDirection = if (requiresBidi) TextDirection.Rtl else TextDirection.Ltr
    )

fun TextStyle.applyFontFamily(fontFamily: FontFamily) = this.merge(fontFamily = fontFamily)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun Typography.applyTextDirection() =
    this.copy(
        displayLarge = displayLarge.applyTextDirection(),
        displayMedium = displayMedium.applyTextDirection(),
        displaySmall = displaySmall.applyTextDirection(),
        headlineLarge = headlineLarge.applyTextDirection(),
        headlineMedium = headlineMedium.applyTextDirection(),
        headlineSmall = headlineSmall.applyTextDirection(),
        titleLarge = titleLarge.applyTextDirection(),
        titleMedium = titleMedium.applyTextDirection(),
        titleSmall = titleSmall.applyTextDirection(),
        bodyLarge = bodyLarge.applyTextDirection(),
        bodyMedium = bodyMedium.applyTextDirection(),
        bodySmall = bodySmall.applyTextDirection(),
        labelLarge = labelLarge.applyTextDirection(),
        labelMedium = labelMedium.applyTextDirection(),
        labelSmall = labelSmall.applyTextDirection(),
        bodyLargeEmphasized = bodyLargeEmphasized.applyTextDirection(),
        bodyMediumEmphasized = bodyMediumEmphasized.applyTextDirection(),
        bodySmallEmphasized = bodySmallEmphasized.applyTextDirection(),
        displayLargeEmphasized = displayLargeEmphasized.applyTextDirection(),
        displayMediumEmphasized = displayMediumEmphasized.applyTextDirection(),
        displaySmallEmphasized = displaySmallEmphasized.applyTextDirection(),
        headlineLargeEmphasized = headlineLargeEmphasized.applyTextDirection(),
        headlineMediumEmphasized = headlineMediumEmphasized.applyTextDirection(),
        headlineSmallEmphasized = headlineSmallEmphasized.applyTextDirection(),
        titleLargeEmphasized = titleLargeEmphasized.applyTextDirection(),
        titleMediumEmphasized = titleMediumEmphasized.applyTextDirection(),
        titleSmallEmphasized = titleSmallEmphasized.applyTextDirection(),
        labelLargeEmphasized = labelLargeEmphasized.applyTextDirection(),
        labelMediumEmphasized = labelMediumEmphasized.applyTextDirection(),
        labelSmallEmphasized = labelSmallEmphasized.applyTextDirection(),
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun Typography.applyFontFamily(fontFamily: FontFamily) =
    this.copy(
        displayLarge = displayLarge.applyFontFamily(fontFamily),
        displayMedium = displayMedium.applyFontFamily(fontFamily),
        displaySmall = displaySmall.applyFontFamily(fontFamily),
        headlineLarge = headlineLarge.applyFontFamily(fontFamily),
        headlineMedium = headlineMedium.applyFontFamily(fontFamily),
        headlineSmall = headlineSmall.applyFontFamily(fontFamily),
        titleLarge = titleLarge.applyFontFamily(fontFamily),
        titleMedium = titleMedium.applyFontFamily(fontFamily),
        titleSmall = titleSmall.applyFontFamily(fontFamily),
        bodyLarge = bodyLarge.applyFontFamily(fontFamily),
        bodyMedium = bodyMedium.applyFontFamily(fontFamily),
        bodySmall = bodySmall.applyFontFamily(fontFamily),
        labelLarge = labelLarge.applyFontFamily(fontFamily),
        labelMedium = labelMedium.applyFontFamily(fontFamily),
        labelSmall = labelSmall.applyFontFamily(fontFamily),
        bodyLargeEmphasized = bodyLargeEmphasized.applyFontFamily(fontFamily),
        bodyMediumEmphasized = bodyMediumEmphasized.applyFontFamily(fontFamily),
        bodySmallEmphasized = bodySmallEmphasized.applyFontFamily(fontFamily),
        displayLargeEmphasized = displayLargeEmphasized.applyFontFamily(fontFamily),
        displayMediumEmphasized = displayMediumEmphasized.applyFontFamily(fontFamily),
        displaySmallEmphasized = displaySmallEmphasized.applyFontFamily(fontFamily),
        headlineLargeEmphasized = headlineLargeEmphasized.applyFontFamily(fontFamily),
        headlineMediumEmphasized = headlineMediumEmphasized.applyFontFamily(fontFamily),
        headlineSmallEmphasized = headlineSmallEmphasized.applyFontFamily(fontFamily),
        titleLargeEmphasized = titleLargeEmphasized.applyFontFamily(fontFamily),
        titleMediumEmphasized = titleMediumEmphasized.applyFontFamily(fontFamily),
        titleSmallEmphasized = titleSmallEmphasized.applyFontFamily(fontFamily),
        labelLargeEmphasized = labelLargeEmphasized.applyFontFamily(fontFamily),
        labelMediumEmphasized = labelMediumEmphasized.applyFontFamily(fontFamily),
        labelSmallEmphasized = labelSmallEmphasized.applyFontFamily(fontFamily),
    )

private fun flex(weight: Int, width: Float, round: Float) =
    Font(
        R.font.google_sans_flex,
        weight = FontWeight(weight),
        variationSettings =
            FontVariation.Settings(
                FontVariation.weight(weight),
                FontVariation.width(width),
                FontVariation.Setting("ROND", round),
            ),
    )

/** A cut of the bundled variable font with its own width and roundness. */
private fun flexFamily(width: Float = 100f, round: Float = 0f) =
    FontFamily(listOf(400, 500, 600, 700, 800).map { flex(it, width, round) })

val RoundedFontFamily = flexFamily(round = 100f)

private val readingFamilies = mutableMapOf<Int, FontFamily>()

/** Google Sans for article text, with the "ROND" axis the reader picked (0..100). */
fun readingGoogleSans(round: Int): FontFamily =
    readingFamilies.getOrPut(round) {
        FontFamily(
            listOf(400, 500, 600, 700, 800).flatMap { weight ->
                listOf(FontStyle.Normal, FontStyle.Italic).map { style ->
                    Font(
                        R.font.google_sans_flex,
                        weight = FontWeight(weight),
                        style = style,
                        variationSettings =
                            FontVariation.Settings(
                                FontVariation.weight(weight),
                                FontVariation.Setting("ROND", round.toFloat()),
                                FontVariation.Setting(
                                    "slnt",
                                    if (style == FontStyle.Italic) -10f else 0f,
                                ),
                            ),
                    )
                }
            }
        )
    }
val WideFontFamily = flexFamily(width = 135f, round = 100f)
val CondensedFontFamily = flexFamily(width = 55f)
val SemiCondensedFontFamily = flexFamily(width = 85f)

/** Bolder headings for Material 3 Expressive, optionally in their own [family]. */
internal fun Typography.expressive(family: FontFamily?): Typography {
    fun TextStyle.heading(weight: FontWeight = FontWeight.W700) =
        copy(fontWeight = weight, fontFamily = family ?: fontFamily)
    return copy(
        displayLarge = displayLarge.heading(FontWeight.W800),
        displayMedium = displayMedium.heading(FontWeight.W800),
        displaySmall = displaySmall.heading(FontWeight.W800),
        headlineLarge = headlineLarge.heading(),
        headlineMedium = headlineMedium.heading(),
        headlineSmall = headlineSmall.heading(),
        titleLarge = titleLarge.heading(),
        titleMedium = titleMedium.heading(FontWeight.W600),
    )
}

/**
 * Heavy, condensed italic used for oversized titles. It is the same variable font as the rest of the
 * app, pushed to its narrow width and heavy weight axes.
 */
val HeroFontFamily =
    FontFamily(
        Font(
            R.font.google_sans_flex,
            weight = FontWeight.W500,
            style = FontStyle.Italic,
            variationSettings =
                FontVariation.Settings(
                    FontVariation.weight(480),
                    FontVariation.width(25f),
                    // Optical size follows the rendered size in Figma; pin it near the title size.
                    FontVariation.Setting("opsz", 48f),
                    FontVariation.Setting("ROND", 70f),
                    FontVariation.slant(-10f),
                ),
        )
    )

/** Light italic for small captions under hero titles (e.g. "14 unread items"). */
val HeroCaptionFontFamily =
    FontFamily(
        Font(
            R.font.google_sans_flex,
            weight = FontWeight.W300,
            style = FontStyle.Italic,
            variationSettings =
                FontVariation.Settings(
            RoundedAxis,
            
                    FontVariation.weight(300),
                    FontVariation.slant(-10f),
                ),
        )
    )
