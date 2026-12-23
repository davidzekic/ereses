package me.ash.reader.ui.component.scrollbar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.ScrollIndicatorState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private val ThumbThickness = 6.dp
private val DraggedThumbThickness = 10.dp
private val MinThumbLength = 48.dp
private val TouchWidth = 28.dp
private val TouchSlack = 8.dp
private val EdgePadding = 2.dp

@Composable
fun Modifier.drawVerticalScrollIndicator(
    scrollState: ScrollState,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
): Modifier =
    draggableScrollbar(scrollState, scrollState.scrollIndicatorState!!, topInset, bottomInset)

@Composable
fun Modifier.drawVerticalScrollIndicator(
    listState: LazyListState,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
): Modifier = draggableScrollbar(listState, listState.scrollIndicatorState!!, topInset, bottomInset)

private class Thumb(val top: Float, val length: Float, val scrollPerPixel: Float)

/** Where the thumb sits, or null if the content fits within the viewport. */
private fun Density.thumb(
    indicator: ScrollIndicatorState,
    height: Float,
    topInset: Dp,
    bottomInset: Dp,
): Thumb? {
    val scrollRange = indicator.contentSize - indicator.viewportSize
    val track = height - topInset.toPx() - bottomInset.toPx()
    if (scrollRange <= 0 || track <= MinThumbLength.toPx()) return null

    val length =
        (track * indicator.viewportSize / indicator.contentSize).coerceIn(
            MinThumbLength.toPx(),
            track,
        )
    val travel = track - length
    if (travel <= 0f) return null
    val progress = (indicator.scrollOffset.toFloat() / scrollRange).coerceIn(0f, 1f)

    return Thumb(topInset.toPx() + travel * progress, length, scrollRange / travel)
}

/** A scrollbar that fades out when idle and can be dragged while it is showing. */
@Composable
private fun Modifier.draggableScrollbar(
    state: ScrollableState,
    indicator: ScrollIndicatorState,
    topInset: Dp,
    bottomInset: Dp,
): Modifier {
    val alpha = remember { Animatable(0f) }
    var isDragged by remember { mutableStateOf(false) }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val idleColor = MaterialTheme.colorScheme.outline.copy(alpha = .5f)
    val draggedColor = MaterialTheme.colorScheme.primary

    LaunchedEffect(indicator, isDragged) {
        snapshotFlow { indicator.scrollOffset }
            .collectLatest {
                alpha.snapTo(1f)
                if (!isDragged) {
                    delay(3000)
                    alpha.animateTo(0f, animationSpec = spring())
                }
            }
    }

    return pointerInput(state, indicator, topInset, bottomInset, isRtl) {
            coroutineScope {
                val scrollScope = this
                awaitEachGesture {
                    // Taken on the initial pass so the content underneath does not react.
                    val down =
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val thumb =
                        thumb(indicator, size.height.toFloat(), topInset, bottomInset)
                            ?: return@awaitEachGesture
                    val isOnEdge =
                        if (isRtl) down.position.x <= TouchWidth.toPx()
                        else down.position.x >= size.width - TouchWidth.toPx()
                    val slack = TouchSlack.toPx()
                    val isOnThumb =
                        down.position.y in
                            (thumb.top - slack)..(thumb.top + thumb.length + slack)
                    // A hidden scrollbar leaves the touch to the content.
                    if (alpha.value == 0f || !isOnEdge || !isOnThumb) return@awaitEachGesture

                    down.consume()
                    isDragged = true
                    val deltas = Channel<Float>(Channel.UNLIMITED)
                    // A regular scroll session, so the list reports that it is scrolling.
                    scrollScope.launch {
                        state.scroll(MutatePriority.UserInput) {
                            for (delta in deltas) scrollBy(delta)
                        }
                    }
                    try {
                        var lastY = down.position.y
                        while (true) {
                            val change =
                                awaitPointerEvent(PointerEventPass.Initial)
                                    .changes
                                    .firstOrNull { it.id == down.id } ?: break
                            change.consume()
                            if (!change.pressed) break
                            val scrollPerPixel =
                                thumb(indicator, size.height.toFloat(), topInset, bottomInset)
                                    ?.scrollPerPixel ?: break
                            deltas.trySend((change.position.y - lastY) * scrollPerPixel)
                            lastY = change.position.y
                        }
                    } finally {
                        deltas.close()
                        isDragged = false
                    }
                }
            }
        }
        .drawWithContent {
            drawContent()
            if (alpha.value == 0f) return@drawWithContent
            val thumb =
                thumb(indicator, size.height, topInset, bottomInset) ?: return@drawWithContent
            val thickness = (if (isDragged) DraggedThumbThickness else ThumbThickness).toPx()
            val x =
                if (layoutDirection == LayoutDirection.Rtl) EdgePadding.toPx()
                else size.width - thickness - EdgePadding.toPx()

            drawRoundRect(
                color = if (isDragged) draggedColor else idleColor,
                topLeft = Offset(x, thumb.top),
                size = Size(thickness, thumb.length),
                cornerRadius = CornerRadius(thickness / 2),
                alpha = alpha.value,
            )
        }
}
