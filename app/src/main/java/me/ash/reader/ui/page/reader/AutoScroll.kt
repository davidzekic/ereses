package me.ash.reader.ui.page.reader

import me.ash.reader.ui.theme.PillShape
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.LocalReadingKeepScreenOn
import me.ash.reader.ui.theme.SmoothCornerShape

val AutoScrollSpeeds = 1..10

/** Moves [state] onwards by itself while [running], keeping the screen awake meanwhile. */
@Composable
fun AutoScroll(state: ScrollableState, running: Boolean, speed: Int, onEnd: () -> Unit) {
    val end by rememberUpdatedState(onEnd)
    val pace by rememberUpdatedState(speed)
    val perStep = with(LocalDensity.current) { 8.dp.toPx() }
    val view = LocalView.current
    val keepScreenOn = LocalReadingKeepScreenOn.current

    DisposableEffect(view, running, keepScreenOn) {
        if (running) view.keepScreenOn = true
        onDispose { view.keepScreenOn = keepScreenOn }
    }

    LaunchedEffect(state, running) {
        if (!running) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val distance = pace * perStep * (now - last) / 1_000_000_000f
            last = now
            try {
                if (state.scrollBy(distance) == 0f && !state.canScrollForward) break
            } catch (e: CancellationException) {
                // A finger on the text takes over; the movement resumes when it lets go.
                currentCoroutineContext().ensureActive()
            }
        }
        end()
    }
}

/** The pace of the movement and the way to stop it. */
@Composable
fun AutoScrollBar(speed: Int, onSpeed: (Int) -> Unit, onStop: () -> Unit) {
    Surface(
        shape = PillShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.height(48.dp).padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onSpeed(speed - 1) }, enabled = speed > AutoScrollSpeeds.first) {
                Icon(Icons.Rounded.Remove, stringResource(R.string.slower))
            }
            Text(
                text = speed.toString(),
                modifier = Modifier.widthIn(min = 24.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
            IconButton(onClick = { onSpeed(speed + 1) }, enabled = speed < AutoScrollSpeeds.last) {
                Icon(Icons.Rounded.Add, stringResource(R.string.faster))
            }
            IconButton(onClick = onStop) {
                Icon(Icons.Rounded.Close, stringResource(R.string.auto_scroll_stop))
            }
        }
    }
}
