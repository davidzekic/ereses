package me.ash.reader.ui.page.home.reading.tts

import androidx.compose.foundation.shape.CircleShape
import me.ash.reader.ui.page.reader.barSegment
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.MutableInteractionSource
import me.ash.reader.ui.component.base.ButtonSize
import me.ash.reader.ui.theme.CardShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateDpAsState
import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import java.math.BigDecimal
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.LocalContentColor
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
            is TextToSpeechManager.State.Paused -> state.progress
            else -> 0f
        }
    val animatedProgress by
        animateFloatAsState(progress, ProgressIndicatorDefaults.ProgressAnimationSpec, label = "tts")

    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .barSegment(interaction)
                .size(ButtonSize)
                .clip(CircleShape)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(),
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
            tint = LocalContentColor.current,
        )
    }
}

private val SpeechRates = listOf(0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f)

/** The floating player above the reading toolbar. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TtsPlayer(
    state: TextToSpeechManager.State,
    rate: Float,
    modifier: Modifier = Modifier,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSkip: (by: Int) -> Unit,
    onSeek: (progress: Float) -> Unit,
    onRate: (rate: Float) -> Unit,
    onStop: () -> Unit,
) {
    val active = state.isActive
    val shown = rememberLastActive(state)
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = active,
        enter =
            slideInVertically(motion.defaultSpatialSpec()) { it / 2 } +
                scaleIn(motion.defaultSpatialSpec(), initialScale = 0.8f) +
                fadeIn(motion.defaultEffectsSpec()),
        exit =
            slideOutVertically(motion.fastSpatialSpec()) { it / 2 } +
                scaleOut(motion.fastSpatialSpec(), targetScale = 0.8f) +
                fadeOut(motion.fastEffectsSpec()),
    ) {
    Surface(
        modifier = modifier.padding(horizontal = 16.dp).widthIn(max = 420.dp).fillMaxWidth(),
        shape = CardShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        TtsControls(
            state = shown,
            rate = rate,
            modifier = Modifier.padding(top = 8.dp),
            onPause = onPause,
            onResume = onResume,
            onSkip = onSkip,
            onSeek = onSeek,
            onRate = onRate,
            onStop = onStop,
        )
    }
    }
}

val TextToSpeechManager.State.isActive: Boolean
    get() =
        this is TextToSpeechManager.State.Reading || this is TextToSpeechManager.State.Paused

/** Holds on to the last reading or paused state, so a player can still draw it while it leaves. */
@Composable
fun rememberLastActive(state: TextToSpeechManager.State): TextToSpeechManager.State {
    val last = remember { mutableStateOf(state) }
    if (state.isActive) last.value = state
    return if (state.isActive) state else last.value
}

/**
 * Seek bar with the time left, and speed, skip, pause or resume and stop; shown while an article is
 * being read aloud.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TtsControls(
    state: TextToSpeechManager.State,
    rate: Float,
    modifier: Modifier = Modifier,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSkip: (by: Int) -> Unit,
    onSeek: (progress: Float) -> Unit,
    onRate: (rate: Float) -> Unit,
    onStop: () -> Unit,
) {
    val reading = state is TextToSpeechManager.State.Reading
    val (progress, remaining) =
        when (state) {
            is TextToSpeechManager.State.Reading -> state.progress to state.remainingSeconds
            is TextToSpeechManager.State.Paused -> state.progress to state.remainingSeconds
            else -> return
        }
    // Follows the finger while dragging; the reading jumps once it is let go.
    var dragged by remember { mutableStateOf<Float?>(null) }
    val motion = MaterialTheme.motionScheme
    // Glides from word to word instead of hopping.
    val glided by animateFloatAsState(progress, motion.defaultEffectsSpec(), label = "progress")
    // Rounder while paused, squarer while it reads.
    val corner by
        animateDpAsState(
            if (reading) 16.dp else 28.dp,
            motion.fastSpatialSpec(),
            label = "corner",
        )
    Column(
        modifier = modifier.padding(horizontal = 8.dp).padding(top = 4.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Slider(
                value = dragged ?: glided,
                onValueChange = { dragged = it },
                onValueChangeFinished = {
                    dragged?.let(onSeek)
                    dragged = null
                },
                modifier = Modifier.weight(1f),
                // The default track vanishes into the bar on home.
                colors =
                    SliderDefaults.colors(
                        inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                    ),
            )
            TimeLeft(remaining.toLong())
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val speed = stringResource(R.string.speech_speed)
            TextButton(
                onClick = {
                    onRate(SpeechRates.firstOrNull { it > rate } ?: SpeechRates.first())
                },
                modifier = Modifier.width(56.dp).semantics { contentDescription = speed },
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(
                    text = "${BigDecimal(rate.toString()).stripTrailingZeros().toPlainString()}×",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            IconButton(onClick = { onSkip(-1) }, modifier = Modifier.size(56.dp)) {
                Icon(
                    imageVector = Icons.Rounded.FastRewind,
                    contentDescription = stringResource(R.string.previous_paragraph),
                    modifier = Modifier.size(32.dp),
                )
            }
            FilledIconButton(
                onClick = if (reading) onPause else onResume,
                modifier = Modifier.size(width = 72.dp, height = 56.dp),
                shape = SmoothCornerShape(corner.coerceAtLeast(0.dp)),
            ) {
                AnimatedContent(
                    targetState = reading,
                    transitionSpec = {
                        (scaleIn(motion.fastSpatialSpec()) + fadeIn()) togetherWith
                            (scaleOut(motion.fastSpatialSpec()) + fadeOut())
                    },
                    label = "playPause",
                ) { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription =
                            stringResource(if (playing) R.string.pause else R.string.play),
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            IconButton(onClick = { onSkip(1) }, modifier = Modifier.size(56.dp)) {
                Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = stringResource(R.string.next_paragraph),
                    modifier = Modifier.size(32.dp),
                )
            }
            Box(modifier = Modifier.width(56.dp), contentAlignment = Alignment.Center) {
                IconButton(onClick = onStop) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.stop))
                }
            }
        }
    }
}

/** The time left, in a box that stays as wide as its widest digits so the bar beside it holds still. */
@Composable
private fun TimeLeft(seconds: Long) {
    val text = "-" + DateUtils.formatElapsedTime(seconds)
    val style = MaterialTheme.typography.labelMedium
    // Ten minutes dropping to nine must not stretch the bar either.
    var length by remember { mutableIntStateOf(text.length) }
    if (text.length > length) length = text.length
    val measurer = rememberTextMeasurer()
    val width =
        remember(length, style, measurer) {
            val shape = if (length > 6) "-0:00:00".padEnd(length, '0') else "-00:00".take(length)
            ('0'..'9').maxOf { digit ->
                measurer.measure(shape.replace('0', digit), style).size.width
            }
        }
    Text(
        text = text,
        modifier = Modifier.width(with(LocalDensity.current) { width.toDp() }),
        style = style,
        color = LocalContentColor.current,
        textAlign = TextAlign.End,
        maxLines = 1,
        softWrap = false,
    )
}
