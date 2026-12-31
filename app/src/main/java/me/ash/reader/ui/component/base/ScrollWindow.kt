package me.ash.reader.ui.component.base

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.SmoothCornerShape

/** Where the top edge of the enclosing [ScrollWindow] is, in window coordinates. */
val LocalScrollWindowTop = compositionLocalOf<FloatState?> { null }

/**
 * The area a page scrolls inside. Its top corners are rounded and line up with the card edges, so
 * content leaving the screen slides under a soft edge instead of being cut off flat.
 */
@Composable
fun ScrollWindow(
    color: Color,
    modifier: Modifier = Modifier,
    radius: Dp = CardRadius,
    /** How much of the radius to draw, read while drawing: 0 leaves the corners alone. */
    rounding: () -> Float = { 1f },
    content: @Composable BoxScope.() -> Unit,
) {
    var top by remember { mutableFloatStateOf(0f) }
    val topState = remember {
        object : FloatState {
            override val floatValue
                get() = top
        }
    }
    Box(
        modifier =
            modifier
                .onGloballyPositioned { top = it.positionInWindow().y }
                .drawWithContent {
                    drawContent()
                    val rounded = radius * rounding().coerceIn(0f, 1f)
                    if (rounded > 0.dp) drawWindowCorners(color, 0f, rounded)
                }
    ) {
        CompositionLocalProvider(LocalScrollWindowTop provides topState) { content() }
    }
}

/** Paints over the two corners below [top], which rounds off whatever is scrolling there. */
fun DrawScope.drawWindowCorners(color: Color, top: Float, corner: Dp = CardRadius) {
    val inset = 16.dp.toPx()
    val radius = corner.toPx()
    val width = size.width - 2 * inset
    val window = Path()
    // Much taller than the corner, so only the top two corners fall inside the painted band.
    window.addOutline(
        SmoothCornerShape(corner)
            .createOutline(Size(width, radius * 4), layoutDirection, this)
    )
    val band = Path().apply { addRect(Rect(0f, 0f, width, radius * 2)) }
    val corners = Path().apply { op(band, window, PathOperation.Difference) }
    translate(left = inset, top = top) { drawPath(corners, color) }
}

/**
 * For large titles: instead of being sliced by the edge of the [ScrollWindow], the title stays put
 * at the edge and fades out while the rest of the page slides over it.
 *
 * @param restOffset how far below the edge the title sits before any scrolling.
 */
fun Modifier.fadeAtTop(restOffset: Dp): Modifier = composed {
    val windowTop = LocalScrollWindowTop.current ?: return@composed Modifier
    val rest = with(LocalDensity.current) { restOffset.toPx() }
    var alpha by remember { mutableFloatStateOf(1f) }
    var held by remember { mutableFloatStateOf(0f) }
    Modifier.onGloballyPositioned {
            val offset = it.positionInWindow().y - windowTop.floatValue
            val margin = it.size.height * 0.6f
            alpha = ((offset + margin) / (rest + margin)).coerceIn(0f, 1f)
            held = (-offset).coerceAtLeast(0f)
        }
        .graphicsLayer {
            this.alpha = alpha
            // An offscreen layer would crop whatever the glyphs draw outside their bounds.
            compositingStrategy = CompositingStrategy.ModulateAlpha
            translationY = held
        }
}
