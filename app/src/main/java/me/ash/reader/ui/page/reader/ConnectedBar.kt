package me.ash.reader.ui.page.reader

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.GroupInnerRadius

private val BarThickness = 56.dp
private val RailStep = 52.dp

/** What a button tells the bar about the segment behind it. */
private class BarSegment(val radius: State<Dp>, val color: State<Color>) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?) = this@BarSegment
}

/**
 * Makes a button one segment of a [ConnectedBar]: filled while [checked], round all over only while
 * [interaction] holds it down.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun Modifier.barSegment(
    interaction: InteractionSource,
    checked: Boolean = false,
): Modifier {
    val colors = MaterialTheme.colorScheme
    val pressed by interaction.collectIsPressedAsState()
    val radius =
        animateDpAsState(
            if (pressed) BarThickness / 2 else GroupInnerRadius,
            MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "barSegment",
        )
    val color =
        animateColorAsState(
            if (checked) colors.primary else colors.primaryContainer,
            MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "barSegmentColor",
        )
    return then(BarSegment(radius, color))
}

/**
 * A toolbar made of one segment for each button: the ends of the bar are round, the segments meet
 * with tight corners. Lies across the width it is given, or stands on end when [vertical]. Each
 * button is as large as its segment and marks itself with [barSegment].
 */
@Composable
internal fun ConnectedBar(
    vertical: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var segments by remember { mutableStateOf(emptyList<BarSegment?>()) }
    CompositionLocalProvider(LocalContentColor provides colors.onPrimaryContainer) {
        Layout(
            content = content,
            modifier =
                modifier
                    // A tap between the buttons must not reach the page underneath.
                    .pointerInput(Unit) { detectTapGestures {} }
                    .drawBehind {
                        val count = segments.size
                        if (count == 0) return@drawBehind
                        val gap = GroupGap.toPx()
                        val along = if (vertical) size.height else size.width
                        val step = (along - gap * (count - 1)) / count
                        val outer = CornerRadius(BarThickness.toPx() / 2)
                        segments.forEachIndexed { index, segment ->
                            val at = index * (step + gap)
                            val offset = if (vertical) Offset(0f, at) else Offset(at, 0f)
                            val slot =
                                if (vertical) Size(size.width, step) else Size(step, size.height)
                            val rect = slot.toRect().translate(offset)
                            val inner =
                                CornerRadius(
                                    (segment?.radius?.value ?: GroupInnerRadius)
                                        .toPx()
                                        .coerceAtLeast(0f)
                                )
                            val first = if (index == 0) outer else inner
                            val last = if (index == count - 1) outer else inner
                            val path =
                                Path().apply {
                                    addRoundRect(
                                        RoundRect(
                                            rect = rect,
                                            topLeft = first,
                                            topRight = if (vertical) first else last,
                                            bottomRight = last,
                                            bottomLeft = if (vertical) last else first,
                                        )
                                    )
                                }
                            drawPath(path, segment?.color?.value ?: colors.primaryContainer)
                        }
                    },
        ) { measurables, constraints ->
            val count = measurables.size
            segments = measurables.map { it.parentData as? BarSegment }
            val gap = GroupGap.roundToPx()
            val width = if (vertical) BarThickness.roundToPx() else constraints.maxWidth
            val height =
                if (vertical) {
                    (RailStep.roundToPx() * count + gap * (count - 1)).coerceAtLeast(0)
                } else {
                    BarThickness.roundToPx()
                }
            val along = if (vertical) height else width
            val step = if (count == 0) 0f else (along - gap * (count - 1f)) / count
            // Each button fills its segment, so that all of it can be pressed.
            val slot =
                if (vertical) Constraints.fixed(width, step.toInt())
                else Constraints.fixed(step.toInt(), height)
            val buttons = measurables.map { it.measure(slot) }
            layout(width, height) {
                buttons.forEachIndexed { index, button ->
                    val at = (index * (step + gap)).toInt()
                    if (vertical) button.placeRelative(0, at) else button.placeRelative(at, 0)
                }
            }
        }
    }
}
