package me.ash.reader.ui.component.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density

/**
 * Justified text that can be selected. Android measures the selection, the handles and the finger
 * as though justified lines were not spread out, so they miss the letters. Here the lines are
 * spread by widening their spaces instead, which every measurement knows about.
 *
 * Text that is not justified comes back as it was.
 */
@Composable
fun rememberSpread(
    text: AnnotatedString,
    style: TextStyle,
    width: Int,
): Pair<AnnotatedString, TextStyle> {
    if (style.textAlign != TextAlign.Justify) return text to style
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val ragged = style.copy(textAlign = TextAlign.Start, lineBreak = LineBreak.Simple)
    return remember(text, ragged, width, density) {
        val layout =
            measurer.measure(text, ragged, constraints = Constraints(maxWidth = maxOf(width, 0)))
        val spacing = density.letterSpacingPx(ragged)
        val spread = AnnotatedString.Builder(text)
        // The last line of a paragraph is left as it is.
        for (line in 0 until layout.lineCount - 1) {
            val start = layout.getLineStart(line)
            var end = layout.getLineEnd(line)
            if (end <= start || text[end - 1] == '\n') continue
            while (end > start && text[end - 1].isWhitespace()) end--
            val spaces = (start until end).filter { text[it] == ' ' }
            if (spaces.isEmpty()) continue
            // A pixel short of the edge, so that rounding cannot push the last word down.
            val room = width - 1 - (layout.getLineRight(line) - layout.getLineLeft(line))
            if (room <= 0f) continue
            val widened = with(density) { (spacing + room / spaces.size).toSp() }
            spaces.forEach { spread.addStyle(SpanStyle(letterSpacing = widened), it, it + 1) }
        }
        spread.toAnnotatedString() to ragged
    }
}

private fun Density.letterSpacingPx(style: TextStyle): Float =
    when {
        style.letterSpacing.isSp -> style.letterSpacing.toPx()
        else -> 0f
    }
