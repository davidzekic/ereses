package me.ash.reader.ui.component.base

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource

/**
 * Tracks which way the content was last scrolled. Put [connection] above the scrolling list with
 * `nestedScroll` and [hideOnScroll] on the bottom bar that should get out of the way.
 */
@Stable
class HideOnScrollState {
    var hidden by mutableStateOf(false)
        private set

    fun show() {
        hidden = false
    }

    val connection =
        object : NestedScrollConnection {
            // Added up so that a slight wobble of the finger does not flip the bar.
            private var travelled = 0f

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (consumed.y * travelled < 0) travelled = 0f
                travelled += consumed.y
                if (travelled < -Threshold) hidden = true
                if (travelled > Threshold) hidden = false
                return Offset.Zero
            }
        }

    private companion object {
        const val Threshold = 24f
    }
}

@Composable fun rememberHideOnScrollState(): HideOnScrollState = remember { HideOnScrollState() }

/** Slides the element out below the screen edge while [hidden]. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun Modifier.hideOnScroll(hidden: Boolean): Modifier = composed {
    val fraction by
        animateFloatAsState(
            targetValue = if (hidden) 1f else 0f,
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "hideOnScroll",
        )
    // A little past its own height, so the shadow leaves too.
    graphicsLayer { translationY = fraction * size.height * 1.2f }
}
