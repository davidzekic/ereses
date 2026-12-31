package me.ash.reader.ui.page.home.flow

import androidx.compose.foundation.lazy.itemsIndexed
import me.ash.reader.ui.theme.connectedShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.PressedRadius
import me.ash.reader.ui.theme.NestedRadius
import me.ash.reader.ui.theme.PillShape
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.Dp
import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.getValue
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.domain.model.feed.Feed
import me.ash.reader.ui.component.FeedIcon

/** The feeds of the shown group: tap narrows the list to one feed, long press opens its options. */
@Composable
fun FeedChips(
    feeds: List<Feed>,
    selectedFeedId: String?,
    onSelect: (Feed?) -> Unit,
    onLongClick: (Feed) -> Unit,
    modifier: Modifier = Modifier,
    /**
     * Scrolled chips leave along the edges of the cards, with a rounded end, rather than being
     * sliced where the list happens to stop.
     */
    clipAtCards: Boolean = false,
    /** Where the row is scrolled to and which chip is marked, kept while the list below changes. */
    memory: FeedChipsMemory = remember { FeedChipsMemory() },
) {
    // Starts from what was marked before and moves on, so the mark is seen to change.
    LaunchedEffect(selectedFeedId) { memory.marked = selectedFeedId }
    val marked = if (memory.used) memory.marked else selectedFeedId
    // Shorter at the cards' edges, which is where the screen is short.
    val height = if (clipAtCards) 40.dp else 48.dp
    // "All" is the first item, so a feed at index i sits at i + 1.
    val state =
        rememberLazyListState(
            initialFirstVisibleItemIndex =
                if (memory.used) memory.index
                else (feeds.indexOfFirst { it.id == selectedFeedId }).coerceAtLeast(0),
            initialFirstVisibleItemScrollOffset = memory.offset,
        )
    LaunchedEffect(state) {
        snapshotFlow { state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                memory.index = index
                memory.offset = offset
                memory.used = true
            }
    }
    LazyRow(
        // Always the full width: each filter has its own feeds, and a row only as wide as its chips
        // can be left at the width of the previous one, with the rest of the chips cut off.
        modifier =
            if (clipAtCards)
                modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(PillShape)
            else modifier.fillMaxWidth(),
        state = state,
        contentPadding = PaddingValues(horizontal = if (clipAtCards) 0.dp else 16.dp),
        horizontalArrangement = Arrangement.spacedBy(GroupGap),
    ) {
        item(key = "all") {
            FeedChip(
                selected = marked == null,
                place = GroupPlace(end = feeds.isEmpty()),
                onClick = { onSelect(null) },
                height = height,
            ) {
                Text(stringResource(R.string.all), style = MaterialTheme.typography.titleSmall)
            }
        }
        itemsIndexed(feeds, key = { _, it -> it.id }) { index, feed ->
            FeedChip(
                selected = feed.id == marked,
                place = GroupPlace(start = false, end = index == feeds.lastIndex),
                onClick = { onSelect(feed) },
                onLongClick = { onLongClick(feed) },
                height = height,
            ) {
                FeedIcon(feedName = feed.name, iconUrl = feed.icon)
                Text(
                    text = feed.name,
                    modifier = Modifier.widthIn(max = 180.dp),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (feed.important > 0) {
                    Text(
                        text = feed.important.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalContentColor.current.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

class FeedChipsMemory {
    var marked by mutableStateOf<String?>(null)
    var used = false
    var index = 0
    var offset = 0
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun FeedChip(
    selected: Boolean,
    place: GroupPlace,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    height: Dp = 48.dp,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = connectedShape(place, height, selected, interactionSource)
    val motion = MaterialTheme.motionScheme
    val container by
        animateColorAsState(
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondaryContainer,
            motion.defaultEffectsSpec(),
            label = "chipContainer",
        )
    val contentColor by
        animateColorAsState(
            if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondaryContainer,
            motion.defaultEffectsSpec(),
            label = "chipContent",
        )
    Surface(
        modifier = Modifier.semantics { this.selected = selected },
        shape = shape,
        color = container,
        contentColor = contentColor,
    ) {
        Row(
            modifier =
                Modifier.clip(shape)
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onClick,
                        onLongClick =
                            onLongClick?.let {
                                {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    it()
                                }
                            },
                    )
                    .height(height)
                    .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            content()
        }
    }
}
