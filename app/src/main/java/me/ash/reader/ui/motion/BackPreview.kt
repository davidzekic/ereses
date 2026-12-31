package me.ash.reader.ui.motion

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/**
 * Takes the back gesture and tells how far it has got, so what it would close can show that it is
 * about to. Read the returned value while drawing. It stays where the gesture ended until the next
 * time this is [enabled], for the closing to carry on from there.
 */
@Composable
fun backProgress(enabled: Boolean, onBack: () -> Unit): () -> Float {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(enabled) { if (enabled) progress.snapTo(0f) }
    PredictiveBackHandler(enabled) { events ->
        try {
            events.collect { progress.snapTo(it.progress) }
            onBack()
        } catch (cancelled: CancellationException) {
            scope.launch { progress.animateTo(0f) }
            throw cancelled
        }
    }
    return { progress.value }
}

/** For what the back gesture would close: it draws back a little and dims as the gesture goes. */
fun Modifier.givesWay(progress: () -> Float): Modifier = graphicsLayer {
    val gone = progress()
    alpha = 1f - 0.4f * gone
    scaleX = 1f - 0.05f * gone
    scaleY = scaleX
}
