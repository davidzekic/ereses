package me.ash.reader.ui.page.home.feeds

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import me.ash.reader.domain.model.article.ArticleWithFeed
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.ui.component.FeedIcon
import me.ash.reader.ui.theme.SmoothCornerShape

val BottomBarHeight = 72.dp
val BottomBarRadius = 22.dp

/**
 * The bar at the bottom of home that leads back to the last article, and works as a small player
 * while that article is being read aloud.
 *
 * @param speech the state of reading [article] aloud, idle if it is not the one being read.
 */
@Composable
fun ContinueReadingBar(
    article: ArticleWithFeed,
    speech: TextToSpeechManager.State,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val reading = speech is TextToSpeechManager.State.Reading
    val playing = reading || speech is TextToSpeechManager.State.Paused

    Row(
        modifier =
            modifier
                // The corners need room beyond their radius to ease into the sides.
                .height(BottomBarHeight)
                .clip(SmoothCornerShape(BottomBarRadius))
                .background(colors.surfaceContainerHigh)
                .clickable(onClick = onClick)
                .padding(start = 16.dp, end = if (playing) 4.dp else 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FeedIcon(feedName = article.feed.name, iconUrl = article.feed.icon, size = 32.dp)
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
                text = article.article.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (playing) {
            Row {
                IconButton(onClick = if (reading) onPause else onResume) {
                    Icon(
                        imageVector =
                            if (reading) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription =
                            stringResource(if (reading) R.string.pause else R.string.play),
                        tint = colors.onSurface,
                    )
                }
                IconButton(onClick = onStop) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.stop),
                        tint = colors.onSurface,
                    )
                }
            }
        }
    }
}
