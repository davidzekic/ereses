package me.ash.reader.ui.page.reader

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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

/**
 * A toolbar made of one segment for each button: the ends of the bar are round, the segments meet
 * with tight corners. Lies across the width it is given, or stands on end when [vertical].
 */
@Composable
internal fun ConnectedBar(
    vertical: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var count by remember { mutableIntStateOf(0) }
    CompositionLocalProvider(LocalContentColor provides colors.onPrimaryContainer) {
        Layout(
            content = content,
            modifier =
                modifier
                    // A tap between the buttons must not reach the page underneath.
                    .pointerInput(Unit) { detectTapGestures {} }
                    .drawBehind {
                        if (count == 0) return@drawBehind
                        val gap = GroupGap.toPx()
                        val along = if (vertical) size.height else size.width
                        val step = (along - gap * (count - 1)) / count
                        val outer = CornerRadius(BarThickness.toPx() / 2)
                        val inner = CornerRadius(GroupInnerRadius.toPx())
                        repeat(count) { index ->
                            val at = index * (step + gap)
                            val offset = if (vertical) Offset(0f, at) else Offset(at, 0f)
                            val slot =
                                if (vertical) Size(size.width, step) else Size(step, size.height)
                            val rect = slot.toRect().translate(offset)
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
                            drawPath(path, colors.primaryContainer)
                        }
                    },
        ) { measurables, constraints ->
            // What takes no room, such as a closed popup, gets no segment.
            val buttons =
                measurables.map { it.measure(Constraints()) }.filter { it.width > 0 }
            count = buttons.size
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
            layout(width, height) {
                buttons.forEachIndexed { index, button ->
                    val middle = (index * (step + gap) + step / 2).toInt()
                    if (vertical) {
                        button.placeRelative((width - button.width) / 2, middle - button.height / 2)
                    } else {
                        button.placeRelative(middle - button.width / 2, (height - button.height) / 2)
                    }
                }
            }
        }
    }
}
