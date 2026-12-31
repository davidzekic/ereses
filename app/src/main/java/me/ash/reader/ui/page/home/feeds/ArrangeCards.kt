package me.ash.reader.ui.page.home.feeds

import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.SideEffect
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.VectorConverter
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.zIndex

/** Dragging the cards of the home grid into a new order. */
class CardArranger(private val grid: LazyGridState, private val scope: CoroutineScope) {
    var arranging by mutableStateOf(false)
        private set

    var order by mutableStateOf(emptyList<String>())
        private set

    var dragged by mutableStateOf<String?>(null)
        private set

    // Where the top left of the held card should be, in the grid's coordinates.
    private var position by mutableStateOf(Offset.Zero)

    /** The card let go of last, while it is still on its way into its place. */
    var settling by mutableStateOf<String?>(null)
        private set

    // How far from its place that card still is.
    private var away by mutableStateOf(Offset.Zero)
    private var settle: Job? = null

    /** A card drawn over the whole page, so the grid's edges do not slice it. */
    private class Lifted(val id: String, val layer: GraphicsLayer, val origin: () -> Offset)

    private var lifted by mutableStateOf<Lifted?>(null)

    private fun isLifted(id: String) = dragged == id || settling == id

    /** For the page's outermost box: draws the held card above everything on it. */
    @Composable
    fun overlay(): Modifier {
        var page by remember { mutableStateOf(Offset.Zero) }
        return Modifier.onGloballyPositioned { page = it.positionInRoot() }
            .drawWithContent {
                drawContent()
                val card = lifted?.takeIf { isLifted(it.id) } ?: return@drawWithContent
                val at = card.origin() - page
                translate(at.x, at.y) { drawLayer(card.layer) }
            }
    }

    private fun release(id: String) {
        val place = item(id)?.offset?.toOffset()
        dragged = null
        if (place == null) return
        away = position - place
        settling = id
        settle =
            scope.launch {
                animate(
                    typeConverter = Offset.VectorConverter,
                    initialValue = away,
                    targetValue = Offset.Zero,
                    // Runs a little past the place and comes back.
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 380f),
                ) { value, _ ->
                    away = value
                }
                settling = null
            }
    }

    fun start(current: List<String>) {
        order = current
        arranging = true
    }

    fun stop() {
        dragged = null
        arranging = false
    }

    private fun item(id: String) = grid.layoutInfo.visibleItemsInfo.firstOrNull { it.key == id }

    /**
     * Holding a card starts arranging, and the same finger can carry it on. While arranging, cards
     * are dragged without holding first.
     *
     * @param current the order as it stands, to start from.
     * @param onLift called when a hold starts the arranging.
     */
    @Composable
    fun modifier(
        id: String,
        current: List<String>,
        onLift: () -> Unit,
        onDrop: (List<String>) -> Unit,
    ): Modifier {
        val latest by rememberUpdatedState(current)
        val onLifted by rememberUpdatedState(onLift)
        val dropped by rememberUpdatedState(onDrop)
        val held = dragged == id
        // Lifting, setting down and entering the mode all ease, with a small bounce.
        val scale by
            animateFloatAsState(
                if (held) 1.04f else if (arranging) 0.95f else 1f,
                spring(dampingRatio = 0.55f, stiffness = 400f),
                label = "cardScale",
            )
        val layer = rememberGraphicsLayer()
        var origin by remember { mutableStateOf(Offset.Zero) }
        if (isLifted(id)) SideEffect { lifted = Lifted(id, layer) { origin } }
        return Modifier.zIndex(if (held) 2f else if (settling == id) 1f else 0f)
            .onGloballyPositioned { origin = it.positionInRoot() }
            // While held or on its way back, it is the page that draws it.
            .drawWithContent {
                if (isLifted(id)) layer.record { this@drawWithContent.drawContent() }
                else drawContent()
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                val now = if (held) item(id) else null
                if (now != null) {
                    translationX = position.x - now.offset.x
                    translationY = position.y - now.offset.y
                } else if (settling == id) {
                    translationX = away.x
                    translationY = away.y
                }
            }
            .semantics {
                onLongClick {
                    start(latest)
                    true
                }
            }
            .pointerInput(id) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val first =
                        if (arranging) {
                            awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                        } else {
                            awaitLongPressOrCancellation(down.id)?.also {
                                start(latest)
                                onLifted()
                            }
                        } ?: return@awaitEachGesture
                    val from = item(id) ?: return@awaitEachGesture
                    // Caught on its way, it is picked up from where it is.
                    val caught = if (settling == id) away else Offset.Zero
                    settle?.cancel()
                    settling = null
                    position = from.offset.toOffset() + caught + (first.position - down.position)
                    dragged = id
                    try {
                        drag(first.id) { change ->
                            move(id, change.positionChange())
                            change.consume()
                        }
                        // The tile under the finger must not take the release for a tap.
                        currentEvent.changes.forEach { it.consume() }
                    } finally {
                        release(id)
                        dropped(order)
                    }
                }
            }
    }

    private fun move(id: String, amount: Offset) {
        position += amount
        val size = item(id)?.size?.toSize() ?: return
        val center = position + Offset(size.width / 2, size.height / 2)
        val target =
            grid.layoutInfo.visibleItemsInfo.firstOrNull {
                it.key != id &&
                    it.key in order &&
                    Rect(it.offset.toOffset(), it.size.toSize()).contains(center)
            }
        if (target != null) order = moveCard(order, id, target.key as String)
    }
}

@Composable
fun rememberCardArranger(grid: LazyGridState): CardArranger {
    val scope = rememberCoroutineScope()
    return remember(grid) { CardArranger(grid, scope) }
}
