package me.ash.reader.ui.page.home.feeds

import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.PillShape
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.rotate
import me.ash.reader.ui.page.home.reading.tts.isActive
import me.ash.reader.ui.page.home.reading.tts.rememberLastActive
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.ui.page.home.reading.tts.TtsControls
import me.ash.reader.ui.theme.SmoothCornerShape

val BottomBarHeight = 72.dp
val BottomBarRadius = CardRadius

/**
 * The bar at the bottom of home that leads back to the last article, and works as a small player
 * while that article is being read aloud.
 *
 * @param speech the state of reading [article] aloud, idle if it is not the one being read.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
fun ContinueReadingBar(
    title: String,
    leading: @Composable () -> Unit,
    speech: TextToSpeechManager.State,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    rate: Float,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSkip: (by: Int) -> Unit,
    onSeek: (progress: Float) -> Unit,
    onRate: (rate: Float) -> Unit,
    onStop: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val playing = speech.isActive
    val shown = rememberLastActive(speech)
    val motion = MaterialTheme.motionScheme

    Column(
        modifier =
            modifier
                // The corners need room beyond their radius to ease into the sides.
                .clip(PillShape)
                .background(colors.surfaceContainerHigh)
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .height(BottomBarHeight)
                    .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                    .padding(start = 16.dp, end = if (playing) 4.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text =
                        stringResource(
                            if (playing) R.string.listening else R.string.continue_reading
                        ),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface.copy(alpha = 0.7f),
                    maxLines = 1,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (playing) {
                Row {
                    // The full player has its own play button.
                    AnimatedVisibility(
                        visible = !expanded,
                        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(),
                        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(),
                    ) {
                        val reading = shown is TextToSpeechManager.State.Reading
                        IconButton(onClick = if (reading) onPause else onResume) {
                            Icon(
                                imageVector =
                                    if (reading) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription =
                                    stringResource(if (reading) R.string.pause else R.string.play),
                                tint = colors.onSurface,
                            )
                        }
                    }
                    IconButton(onClick = { onExpandedChange(!expanded) }) {
                        val turn by
                            animateFloatAsState(
                                if (expanded) 0f else 180f,
                                motion.defaultSpatialSpec(),
                                label = "chevron",
                            )
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription =
                                stringResource(
                                    if (expanded) R.string.hide_player else R.string.show_player
                                ),
                            modifier = Modifier.rotate(turn),
                            tint = colors.onSurface,
                        )
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = playing && expanded,
            enter =
                expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit =
                shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        ) {
            TtsControls(
                state = shown,
                rate = rate,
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
