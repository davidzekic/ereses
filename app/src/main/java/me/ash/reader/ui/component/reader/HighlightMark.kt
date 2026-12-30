package me.ash.reader.ui.component.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import me.ash.reader.infrastructure.book.HighlightText
import me.ash.reader.infrastructure.book.TextRange
import me.ash.reader.ui.theme.SmoothCornerShape

/** The colors text can be picked out in. Highlights store the position in this list. */
val HighlightColors =
    listOf(Color(0xFFE0A82E), Color(0xFF35B89C), Color(0xFFE06B95), Color(0xFF9D86F0))

fun highlightColor(index: Int) = HighlightColors.getOrElse(index) { HighlightColors.first() }

/** A highlight as the text draws it. */
data class HighlightSpan(val id: Long, val range: TextRange, val color: Int, val noted: Boolean)

/** What the texts of one block need to know about its highlights. */
class BlockHighlights(
    val block: Int,
    val blockText: String,
    val spans: List<HighlightSpan>,
    val texts: DrawnTexts,
)

val LocalBlockHighlights = compositionLocalOf<BlockHighlights?> { null }

/** The texts on screen, to tell which place of the chapter a selection was made at. */
class DrawnTexts {
    class Drawn(var block: Int, var blockText: String, var text: String) {
        var layout: TextLayoutResult? = null
        var coordinates: LayoutCoordinates? = null
        var marks: List<Mark> = emptyList()
    }

    /** A stretch of one drawn text that belongs to a highlight. */
    class Mark(val id: Long, val range: IntRange, val color: Color)

    val all = mutableSetOf<Drawn>()

    /** The highlight painted at [point] of [host], if there is one. */
    fun at(point: Offset, host: LayoutCoordinates, density: Density): Long? {
        for (drawn in all) {
            val layout = drawn.layout ?: continue
            val coordinates = drawn.coordinates?.takeIf { it.isAttached } ?: continue
            val local = coordinates.localPositionOf(host, point)
            drawn.marks
                .find { mark -> density.markRects(layout, mark.range).any { local in it } }
                ?.let {
                    return it.id
                }
        }
        return null
    }

    /**
     * Of the places the selected words appear at, the one that starts closest to [corner], the top
     * left of the selection within [host].
     */
    fun closest(places: List<TextRange>, corner: Offset, host: LayoutCoordinates): TextRange? =
        places.minByOrNull { place ->
            all.filter { it.block == place.block }
                .minOfOrNull { drawn -> distance(drawn, place, corner, host) } ?: Float.MAX_VALUE
        }

    private fun distance(
        drawn: Drawn,
        place: TextRange,
        corner: Offset,
        host: LayoutCoordinates,
    ): Float {
        val layout = drawn.layout ?: return Float.MAX_VALUE
        val coordinates = drawn.coordinates?.takeIf { it.isAttached } ?: return Float.MAX_VALUE
        val index =
            HighlightText.indexIn(drawn.blockText, drawn.text, place.start)
                ?.takeIf { it < layout.layoutInput.text.length } ?: return Float.MAX_VALUE
        val box = layout.getBoundingBox(index)
        val at = host.localPositionOf(coordinates, box.topLeft)
        // The line matters first, and only then how far along it.
        val lines = (abs(at.y - corner.y) / box.height.coerceAtLeast(1f)).roundToInt()
        return lines * 100_000f + abs(at.x - corner.x)
    }
}

/** To be put on a text drawn with [marked], so that selections in it can be placed. */
class TrackedText(val modifier: Modifier, val onTextLayout: (TextLayoutResult) -> Unit)

@Composable
fun rememberTrackedText(text: String): TrackedText {
    val highlights = LocalBlockHighlights.current ?: return remember { TrackedText(Modifier, {}) }
    val drawn = remember { DrawnTexts.Drawn(highlights.block, highlights.blockText, text) }
    drawn.block = highlights.block
    drawn.blockText = highlights.blockText
    drawn.text = text
    DisposableEffect(highlights.texts) {
        highlights.texts.all.add(drawn)
        onDispose { highlights.texts.all.remove(drawn) }
    }
    val positioned = remember(drawn) { Modifier.onGloballyPositioned { drawn.coordinates = it } }
    val onTextLayout = remember(drawn) { { layout: TextLayoutResult -> drawn.layout = layout } }
    val marks =
        highlights.spans.flatMap { span ->
            HighlightText.inText(highlights.blockText, text, highlights.block, span.range).map {
                DrawnTexts.Mark(span.id, it, highlightColor(span.color))
            }
        }
    drawn.marks = marks
    val modifier =
        if (marks.isEmpty()) positioned
        else
            positioned.drawBehind {
                val layout = drawn.layout ?: return@drawBehind
                marks.forEach { drawMark(layout, it.range, it.color) }
            }
    return TrackedText(modifier, onTextLayout)
}

/**
 * A rounded patch behind each line of [range]. It is drawn by hand because the background of a
 * span has square corners and fills the whole height of the line.
 */
private fun DrawScope.drawMark(layout: TextLayoutResult, range: IntRange, color: Color) {
    val shape = SmoothCornerShape(MarkCorner)
    for (rect in markRects(layout, range)) {
        translate(rect.left, rect.top) {
            drawOutline(
                shape.createOutline(rect.size, layoutDirection, this),
                // See-through, so it sits on a light page and a dark one alike.
                color.copy(alpha = 0.4f),
            )
        }
    }
}

private fun Density.markRects(layout: TextLayoutResult, range: IntRange): List<Rect> {
    val text = layout.layoutInput.text
    if (range.first < 0 || range.last >= text.length) return emptyList()
    // Headings inside a block are larger than the style of the whole text.
    val size =
        text.spanStyles
            .filter { it.start <= range.last && it.end > range.first && it.item.fontSize.isSp }
            .maxOfOrNull { it.item.fontSize.toPx() } ?: layout.layoutInput.style.fontSize.toPx()
    val side = MarkPadding.toPx()
    val rects = mutableListOf<Rect>()

    for (line in layout.getLineForOffset(range.first)..layout.getLineForOffset(range.last)) {
        var first = maxOf(range.first, layout.getLineStart(line))
        var last = minOf(range.last, layout.getLineEnd(line) - 1)
        // Without the spaces the line was broken at.
        while (first <= last && text[first].isWhitespace()) first++
        while (last >= first && text[last].isWhitespace()) last--
        if (first > last) continue

        val start = layout.getBoundingBox(first)
        val end = layout.getBoundingBox(last)
        val left = minOf(start.left, end.left) - side
        val right = maxOf(start.right, end.right) + side
        // Around the letters, from their tops to the tails of the ones that hang.
        val baseline = layout.getLineBaseline(line)
        val top = baseline - size * 1.05f
        val bottom = baseline + size * 0.38f
        rects.add(Rect(left, top, right, bottom))
    }
    return rects
}

private val MarkCorner = 6.dp
private val MarkPadding = 3.dp

/** This text with the highlights that have a note underlined; [rememberTrackedText] paints them. */
@Composable
fun AnnotatedString.highlighted(): AnnotatedString {
    val highlights = LocalBlockHighlights.current ?: return this
    if (highlights.spans.isEmpty()) return this
    val builder = AnnotatedString.Builder(this)
    for (span in highlights.spans.filter { it.noted }) {
        // The line under it says there is a note.
        for (range in
            HighlightText.inText(highlights.blockText, text, highlights.block, span.range)) {
            builder.addStyle(
                SpanStyle(textDecoration = TextDecoration.Underline),
                range.first,
                range.last + 1,
            )
        }
    }
    return builder.toAnnotatedString()
}
