package me.ash.reader.ui.page.home.flow

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent

/**
 * For parts of the first list item: instead of being sliced by the top edge of the viewport, the
 * element shrinks towards its bottom as it reaches the edge, so it is always seen whole. Its parent
 * has to start at the top of the item.
 */
@Composable
fun Modifier.shrinkAtTop(listState: LazyListState): Modifier {
    var top by remember { mutableFloatStateOf(0f) }
    return onPlaced { top = it.positionInParent().y }
        .graphicsLayer {
            val hidden =
                if (listState.firstVisibleItemIndex > 0) size.height
                else listState.firstVisibleItemScrollOffset - top
            val scale = if (size.height > 0f) 1f - (hidden / size.height).coerceIn(0f, 1f) else 1f
            transformOrigin = TransformOrigin(0f, 1f)
            scaleX = scale
            scaleY = scale
            alpha = scale
        }
}
