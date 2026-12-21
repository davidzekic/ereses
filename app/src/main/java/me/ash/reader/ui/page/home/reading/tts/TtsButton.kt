package me.ash.reader.ui.page.home.reading.tts

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.ui.theme.SmoothCornerShape

/**
 * Starts reading aloud; once it runs, pauses and resumes. Long press opens the system TTS settings
 * when idle. Stopping and skipping live in [TtsPlayer].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TtsButton(
    modifier: Modifier = Modifier,
    onClick: (TextToSpeechManager.State) -> Unit,
    state: TextToSpeechManager.State,
) {
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val active =
        state is TextToSpeechManager.State.Reading || state is TextToSpeechManager.State.Paused
    val progress =
        when (state) {
            is TextToSpeechManager.State.Reading -> state.progress
            is TextToSpeechManager.State.Paused -> state.current.toFloat() / state.total
            else -> 0f
        }
    val animatedProgress by
        animateFloatAsState(progress, ProgressIndicatorDefaults.ProgressAnimationSpec, label = "tts")

    Box(
        modifier =
            modifier
                .size(48.dp)
                .clip(SmoothCornerShape(16.dp))
                .combinedClickable(
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onClick(state)
                    },
                    onLongClick = {
                        try {
                            context.startActivity(
                                Intent().apply {
                                    action = "com.android.settings.TTS_SETTINGS"
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                            )
                        } catch (e: ActivityNotFoundException) {
                            Toast.makeText(context, "TTS settings screen not found.", Toast.LENGTH_SHORT)
                                .show()
                        }
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (active) {
            CircularProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.size(40.dp),
                gapSize = 0.dp,
                strokeCap = StrokeCap.Butt,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                strokeWidth = 3.dp,
            )
        }
        Icon(
            imageVector =
                when (state) {
                    is TextToSpeechManager.State.Reading -> Icons.Rounded.Pause
                    is TextToSpeechManager.State.Paused -> Icons.Rounded.PlayArrow
                    else -> Icons.Outlined.Headphones
                },
            contentDescription =
                stringResource(
                    when (state) {
                        is TextToSpeechManager.State.Reading -> R.string.pause
                        is TextToSpeechManager.State.Paused -> R.string.play
                        else -> R.string.read_aloud
                    }
                ),
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Skip, pause or resume, and stop; shown while an article is being read aloud. */
@Composable
fun TtsPlayer(
    state: TextToSpeechManager.State,
    modifier: Modifier = Modifier,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSkip: (by: Int) -> Unit,
    onStop: () -> Unit,
) {
    val reading = state is TextToSpeechManager.State.Reading
    val (current, total) =
        when (state) {
            is TextToSpeechManager.State.Reading -> state.current to state.total
            is TextToSpeechManager.State.Paused -> state.current to state.total
            else -> return
        }
    Surface(
        modifier = modifier,
        shape = SmoothCornerShape(16.dp + 8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onSkip(-1) }) {
                Icon(Icons.Rounded.FastRewind, stringResource(R.string.previous_paragraph))
            }
            IconButton(onClick = if (reading) onPause else onResume) {
                Icon(
                    imageVector = if (reading) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(if (reading) R.string.pause else R.string.play),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = { onSkip(1) }) {
                Icon(Icons.Rounded.FastForward, stringResource(R.string.next_paragraph))
            }
            Text(
                text = "$current / $total",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(56.dp).padding(horizontal = 4.dp),
            )
            IconButton(onClick = onStop) {
                Icon(Icons.Rounded.Close, stringResource(R.string.stop))
            }
        }
    }
}
