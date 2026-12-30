package me.ash.reader.ui.page.home.flow

import androidx.compose.runtime.compositionLocalOf
import me.ash.reader.ui.component.reader.isPhoneLandscape
import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.foundation.layout.heightIn
import me.ash.reader.ui.theme.SmoothCornerShape
import me.ash.reader.ui.page.home.feeds.drawer.feed.QuickAction
import me.ash.reader.ui.theme.CardInset
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.interaction.rememberPressShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.sp
import coil.size.Precision
import coil.size.Scale
import me.ash.reader.R
import me.ash.reader.domain.model.article.ArticleWithFeed
import me.ash.reader.infrastructure.preference.FlowArticleListDescPreference
import me.ash.reader.infrastructure.preference.FlowArticleReadIndicatorPreference
import me.ash.reader.infrastructure.preference.LocalArticleListSwipeEndAction
import me.ash.reader.infrastructure.preference.LocalArticleListSwipeStartAction
import me.ash.reader.infrastructure.preference.LocalFlowArticleListDesc
import me.ash.reader.infrastructure.preference.LocalFlowArticleListFeedIcon
import me.ash.reader.infrastructure.preference.LocalFlowArticleListFeedName
import me.ash.reader.infrastructure.preference.LocalFlowArticleListImage
import me.ash.reader.infrastructure.preference.LocalFlowArticleListReadIndicator
import me.ash.reader.infrastructure.preference.LocalFlowArticleListTime
import me.ash.reader.infrastructure.preference.SwipeEndActionPreference
import me.ash.reader.infrastructure.preference.SwipeStartActionPreference
import me.ash.reader.ui.component.FeedIcon
import me.ash.reader.ui.component.base.RYAsyncImage
import me.ash.reader.ui.component.base.SIZE_1000
import me.ash.reader.ui.component.menu.AnimatedDropdownMenu
import me.ash.reader.ui.component.swipe.SwipeAction
import me.ash.reader.ui.component.swipe.SwipeableActionsBox
import me.ash.reader.ui.ext.requiresBidi
import me.ash.reader.ui.page.home.fullSubtitle
import me.ash.reader.ui.theme.Shape20
import me.ash.reader.ui.theme.applyTextDirection

private const val TAG = "ArticleItem"

@Composable
fun ArticleItem(
    modifier: Modifier = Modifier,
    articleWithFeed: ArticleWithFeed,
    isUnread: Boolean = articleWithFeed.article.isUnread,
    featured: Boolean = false,
    onClick: (ArticleWithFeed) -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    val feed = articleWithFeed.feed
    val article = articleWithFeed.article

    ArticleItem(
        modifier = modifier,
        feedName = feed.name,
        feedIconUrl = feed.icon,
        title = article.title,
        shortDescription = article.shortDescription,
        fullDescription = {
            fullSubtitle(article.shortDescription, article.rawDescription, article.link)
        },
        timeString = article.dateString,
        imgData = article.img,
        isStarred = article.isStarred,
        isReadLater = article.isReadLater,
        isUnread = isUnread,
        featured = featured,
        selected = LocalSelectedArticle.current == article.id,
        onClick = { onClick(articleWithFeed) },
        onLongClick = onLongClick,
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArticleItem(
    modifier: Modifier = Modifier,
    feedName: String = "",
    feedIconUrl: String? = null,
    title: String = "",
    shortDescription: String = "",
    fullDescription: () -> String = { shortDescription },
    timeString: String? = null,
    imgData: Any? = null,
    isStarred: Boolean = false,
    isReadLater: Boolean = false,
    isUnread: Boolean = false,
    featured: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    if (isPhoneLandscape()) {
        CompactArticleItem(
            modifier, feedName, feedIconUrl, title, shortDescription, timeString, imgData,
            isStarred, isReadLater, isUnread, selected, onClick, onLongClick,
        )
        return
    }
    val articleListFeedIcon = LocalFlowArticleListFeedIcon.current
    val articleListFeedName = LocalFlowArticleListFeedName.current
    val articleListImage = LocalFlowArticleListImage.current
    val articleListDesc = LocalFlowArticleListDesc.current
    val articleListDate = LocalFlowArticleListTime.current
    val articleListReadIndicator = LocalFlowArticleListReadIndicator.current
    val interactionSource = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val showImage = imgData != null && articleListImage.value
    val isFeatured = featured && showImage
    val showDesc =
        articleListDesc != FlowArticleListDescPreference.NONE && shortDescription.isNotBlank()

    // The card can be expanded to read the whole title and subtitle without opening the article.
    var isExpanded by rememberSaveable(title) { mutableStateOf(false) }
    var isTitleCut by remember(title) { mutableStateOf(false) }
    var isDescCut by remember(shortDescription) { mutableStateOf(false) }
    val description =
        remember(isExpanded, shortDescription) {
            if (isExpanded) fullDescription() else shortDescription
        }

    Column(
        modifier =
            modifier
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(rememberPressShape(interactionSource, rest = CardRadius, pressed = 16.dp))
                .background(if (isFeatured) colors.primaryContainer else colors.surfaceContainerHigh)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .alpha(
                    when (articleListReadIndicator) {
                        FlowArticleReadIndicatorPreference.None -> 1f
                        FlowArticleReadIndicatorPreference.AllRead -> if (isUnread) 1f else 0.55f
                        FlowArticleReadIndicatorPreference.ExcludingStarred ->
                            if (isUnread || isStarred) 1f else 0.55f
                    }
                )
    ) {
        val contentColor = if (isFeatured) colors.onPrimaryContainer else colors.onSurface
        val subColor = if (isFeatured) colors.onPrimaryContainer.copy(alpha = 0.75f) else colors.onSurfaceVariant

        // Featured: the image leads, inset so its smooth corners stay concentric with the card.
        if (isFeatured) {
            RYAsyncImage(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(196.dp)
                        .padding(8.dp)
                        // Concentric with the card: its radius minus this inset.
                        .clip(
                            rememberPressShape(
                                interactionSource,
                                rest = CardRadius - 8.dp,
                                pressed = 16.dp - 8.dp,
                            )
                        ),
                data = imgData,
                scale = Scale.FILL,
                precision = Precision.INEXACT,
                size = SIZE_1000,
                contentScale = ContentScale.Crop,
            )
        }

        Column(
            modifier =
                Modifier.animateContentSize()
                    .padding(
                    start = CardInset,
                    end = CardInset,
                    top = if (isFeatured) 4.dp else CardInset,
                    bottom = CardInset,
                )
        ) {
            // Meta row: feed chip on the left, star and time on the right.
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (isUnread) {
                    Box(
                        Modifier.padding(end = 8.dp)
                            .size(8.dp)
                            .background(
                                if (isFeatured) colors.onPrimaryContainer else colors.primary,
                                CircleShape,
                            )
                    )
                }
                // All the space the markers and time leave over goes to the feed name.
                Box(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                if (articleListFeedName.value || articleListFeedIcon.value) {
                    Row(
                        modifier =
                            Modifier.clip(CircleShape)
                                .background(
                                    if (isFeatured) colors.onPrimaryContainer.copy(alpha = 0.1f)
                                    else colors.surfaceContainer
                                )
                                .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (articleListFeedIcon.value) {
                            FeedIcon(feedName = feedName, iconUrl = feedIconUrl, size = 20.dp)
                        }
                        if (articleListFeedName.value) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = feedName,
                                color = contentColor,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                }
                if (isReadLater) {
                    Icon(
                        modifier = Modifier.padding(end = 4.dp).size(18.dp),
                        imageVector = Icons.Rounded.WatchLater,
                        contentDescription = stringResource(R.string.read_later),
                        tint = if (isFeatured) colors.onPrimaryContainer else colors.primary,
                    )
                }
                if (isStarred) {
                    Icon(
                        modifier = Modifier.padding(end = 4.dp).size(18.dp),
                        imageVector = Icons.Rounded.Star,
                        contentDescription = stringResource(R.string.starred),
                        tint = if (isFeatured) colors.onPrimaryContainer else colors.primary,
                    )
                }
                if (articleListDate.value) {
                    Text(
                        text = timeString ?: "",
                        color = subColor,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                // Offered only when there is something hidden to show.
                if (isExpanded || isTitleCut || (showDesc && isDescCut)) {
                    Box(
                        modifier =
                            Modifier.padding(start = 8.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isFeatured) colors.onPrimaryContainer.copy(alpha = 0.1f)
                                    else colors.surfaceContainer
                                )
                                .clickable { isExpanded = !isExpanded },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            imageVector =
                                if (isExpanded) Icons.Rounded.KeyboardArrowUp
                                else Icons.Rounded.KeyboardArrowDown,
                            contentDescription =
                                stringResource(
                                    if (isExpanded) R.string.expand_less else R.string.expand_more
                                ),
                            tint = contentColor,
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = contentColor,
                        style =
                            (if (isFeatured) MaterialTheme.typography.headlineSmall
                                else MaterialTheme.typography.titleLarge)
                                .applyTextDirection(title.requiresBidi())
                                .merge(fontWeight = FontWeight.Medium),
                        maxLines =
                            when {
                                isExpanded -> Int.MAX_VALUE
                                articleListDesc != FlowArticleListDescPreference.NONE -> 3
                                else -> 4
                            },
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { if (!isExpanded) isTitleCut = it.hasVisualOverflow },
                    )
                    if (showDesc) {
                        Text(
                            modifier = Modifier.padding(top = 6.dp),
                            text = description,
                            color = subColor,
                            style =
                                MaterialTheme.typography.bodyMedium.applyTextDirection(
                                    shortDescription.requiresBidi()
                                ),
                            maxLines =
                                when {
                                    isExpanded -> Int.MAX_VALUE
                                    articleListDesc == FlowArticleListDescPreference.LONG -> 4
                                    else -> 2
                                },
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { if (!isExpanded) isDescCut = it.hasVisualOverflow },
                        )
                    }
                }

                // Thumbnail clipped to one of the expressive shapes, picked per article.
                if (showImage && !isFeatured) {
                    val thumbShape =
                        listOf(
                                MaterialShapes.Cookie7Sided,
                                MaterialShapes.Square,
                                MaterialShapes.Arch,
                                MaterialShapes.Pentagon,
                            )[title.hashCode().mod(4)]
                            .toShape()
                    RYAsyncImage(
                        modifier = Modifier.padding(start = 12.dp).size(88.dp).clip(thumbShape),
                        data = imgData,
                        scale = Scale.FILL,
                        precision = Precision.INEXACT,
                        size = SIZE_1000,
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
    }
}

/** The article open beside the list, for its card to stand out. */
val LocalSelectedArticle = compositionLocalOf<String?> { null }

/** A row for the narrow list beside the article: picture first, everything else small. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactArticleItem(
    modifier: Modifier,
    feedName: String,
    feedIconUrl: String?,
    title: String,
    shortDescription: String,
    timeString: String?,
    imgData: Any?,
    isStarred: Boolean,
    isReadLater: Boolean,
    isUnread: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    val showFeedIcon = LocalFlowArticleListFeedIcon.current.value
    val showFeedName = LocalFlowArticleListFeedName.current.value
    val showImage = LocalFlowArticleListImage.current.value && imgData != null
    val showDesc =
        LocalFlowArticleListDesc.current != FlowArticleListDescPreference.NONE &&
            shortDescription.isNotBlank()
    val showTime = LocalFlowArticleListTime.current.value
    val readIndicator = LocalFlowArticleListReadIndicator.current
    val interaction = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val content = if (selected) colors.onPrimary else colors.onSurface
    val sub = if (selected) colors.onPrimary.copy(alpha = 0.8f) else colors.onSurfaceVariant
    val mark = if (selected) colors.onPrimary else colors.primary

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 3.dp)
                .clip(rememberPressShape(interaction, rest = 20.dp, pressed = 12.dp))
                .background(if (selected) colors.primary else colors.surfaceContainerHigh)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .alpha(
                    when {
                        selected || readIndicator == FlowArticleReadIndicatorPreference.None -> 1f
                        readIndicator == FlowArticleReadIndicatorPreference.ExcludingStarred &&
                            isStarred -> 1f
                        isUnread -> 1f
                        else -> 0.55f
                    }
                )
                .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showImage) {
            RYAsyncImage(
                modifier = Modifier.size(64.dp).clip(SmoothCornerShape(14.dp)),
                data = imgData,
                scale = Scale.FILL,
                precision = Precision.INEXACT,
                size = SIZE_1000,
                contentScale = ContentScale.Crop,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = content,
                style =
                    MaterialTheme.typography.titleSmall.applyTextDirection(title.requiresBidi()),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isUnread) {
                    Box(Modifier.size(6.dp).background(mark, CircleShape))
                }
                if (showFeedIcon) {
                    FeedIcon(feedName = feedName, iconUrl = feedIconUrl, size = 16.dp)
                }
                Text(
                    text =
                        listOfNotNull(
                                feedName.takeIf { showFeedName },
                                timeString.takeIf { showTime },
                            )
                            .joinToString(" · "),
                    modifier = Modifier.weight(1f),
                    color = sub,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isReadLater) {
                    Icon(
                        Icons.Rounded.WatchLater,
                        contentDescription = stringResource(R.string.read_later),
                        modifier = Modifier.size(14.dp),
                        tint = mark,
                    )
                }
                if (isStarred) {
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = stringResource(R.string.starred),
                        modifier = Modifier.size(14.dp),
                        tint = mark,
                    )
                }
            }
            if (showDesc) {
                Text(
                    text = shortDescription,
                    modifier = Modifier.padding(top = 2.dp),
                    color = sub,
                    style =
                        MaterialTheme.typography.bodySmall.applyTextDirection(
                            shortDescription.requiresBidi()
                        ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun StarredIcon(modifier: Modifier = Modifier) {
    val fontSize = LocalTextStyle.current.fontSize
    val iconSize = with(LocalDensity.current) { fontSize.toDp() }

    Icon(
        modifier = modifier
            .size(iconSize)
            .padding(end = 2.dp),
        imageVector = Icons.Rounded.Star,
        contentDescription = stringResource(R.string.starred),
        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
    )
}

private const val PositionalThresholdFraction = 0.4f
private const val SwipeActionDelay = 300L

@Composable
fun SwipeableArticleItem(
    articleWithFeed: ArticleWithFeed,
    isUnread: Boolean = articleWithFeed.article.isUnread,
    featured: Boolean = false,
    onClick: (ArticleWithFeed) -> Unit = {},
    isSwipeEnabled: () -> Boolean = { false },
    isMenuEnabled: Boolean = true,
    onToggleStarred: (ArticleWithFeed) -> Unit = {},
    onToggleReadLater: (ArticleWithFeed) -> Unit = {},
    onToggleRead: (ArticleWithFeed) -> Unit = {},
    onMarkAboveAsRead: ((ArticleWithFeed) -> Unit)? = null,
    onMarkBelowAsRead: ((ArticleWithFeed) -> Unit)? = null,
    onShare: ((ArticleWithFeed) -> Unit)? = null,
) {

    var isMenuExpanded by remember { mutableStateOf(false) }

    val onLongClick =
        if (isMenuEnabled) {
            { isMenuExpanded = true }
        } else {
            null
        }
    var menuOffset by remember { mutableStateOf(IntOffset.Zero) }

    SwipeActionBox(
        articleWithFeed = articleWithFeed,
        isRead = !isUnread,
        isStarred = articleWithFeed.article.isStarred,
        onToggleStarred = onToggleStarred,
        onToggleRead = onToggleRead,
    ) {
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .pointerInput(isMenuExpanded) {
                        awaitEachGesture {
                            while (true) {
                                awaitFirstDown(requireUnconsumed = false).let {
                                    menuOffset = it.position.round()
                                }
                            }
                        }
                    }
                    .background(
                        MaterialTheme.colorScheme.surface
                    )
                    .wrapContentSize()
        ) {
            ArticleItem(
                articleWithFeed = articleWithFeed,
                isUnread = isUnread,
                featured = featured,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            with(articleWithFeed.article) {
                if (isMenuEnabled) {
                    AnimatedDropdownMenu(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                        offset = menuOffset,
                    ) {
                        ArticleItemMenuContent(
                            articleWithFeed = articleWithFeed,
                            isStarred = isStarred,
                            isRead = !isUnread,
                            onToggleStarred = onToggleStarred,
                            onToggleReadLater = onToggleReadLater,
                            onToggleRead = onToggleRead,
                            onMarkAboveAsRead = onMarkAboveAsRead,
                            onMarkBelowAsRead = onMarkBelowAsRead,
                            onShare = onShare,
                        ) {
                            isMenuExpanded = false
                        }
                    }
                }
            }
        }
    }
}

private enum class SwipeDirection {
    StartToEnd,
    EndToStart,
}

@Composable
private fun SwipeActionBox(
    modifier: Modifier = Modifier,
    articleWithFeed: ArticleWithFeed,
    isStarred: Boolean,
    isRead: Boolean,
    onToggleStarred: (ArticleWithFeed) -> Unit,
    onToggleRead: (ArticleWithFeed) -> Unit,
    content: @Composable () -> Unit,
) {
    val containerColor = MaterialTheme.colorScheme.tertiaryContainer

    val swipeToStartAction = LocalArticleListSwipeStartAction.current
    val swipeToEndAction = LocalArticleListSwipeEndAction.current

    val onSwipeEndToStart =
        when (swipeToStartAction) {
            SwipeStartActionPreference.None -> null
            SwipeStartActionPreference.ToggleRead -> onToggleRead
            SwipeStartActionPreference.ToggleStarred -> onToggleStarred
        }

    val onSwipeStartToEnd =
        when (swipeToEndAction) {
            SwipeEndActionPreference.None -> null
            SwipeEndActionPreference.ToggleRead -> onToggleRead
            SwipeEndActionPreference.ToggleStarred -> onToggleStarred
        }

    if (onSwipeStartToEnd == null && onSwipeEndToStart == null) {
        content()
        return
    }

    val startAction =
        onSwipeStartToEnd?.let {
            SwipeAction(
                icon = {
                    swipeActionIcon(
                            direction = SwipeDirection.StartToEnd,
                            isStarred = isStarred,
                            isRead = isRead,
                        )
                        ?.let {
                            Icon(
                                imageVector = it,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                },
                background = containerColor,
                isUndo = false,
                onSwipe = { onSwipeStartToEnd.invoke(articleWithFeed) },
            )
        }

    val endAction =
        onSwipeEndToStart?.let {
            SwipeAction(
                icon = {
                    swipeActionIcon(
                            direction = SwipeDirection.EndToStart,
                            isStarred = isStarred,
                            isRead = isRead,
                        )
                        ?.let {
                            Icon(
                                imageVector = it,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                },
                background = containerColor,
                isUndo = false,
                onSwipe = { onSwipeEndToStart.invoke(articleWithFeed) },
            )
        }

    SwipeableActionsBox(
        modifier = modifier,
        startActions = listOfNotNull(startAction),
        endActions = listOfNotNull(endAction),
        backgroundUntilSwipeThreshold = MaterialTheme.colorScheme.surface,
    ) {
        content.invoke()
    }
}

@Composable
private fun swipeActionIcon(
    direction: SwipeDirection,
    isStarred: Boolean,
    isRead: Boolean,
): ImageVector? {
    val swipeToStartAction = LocalArticleListSwipeStartAction.current
    val swipeToEndAction = LocalArticleListSwipeEndAction.current

    val starImageVector =
        remember(isStarred) { if (isStarred) Icons.Outlined.StarOutline else Icons.Rounded.Star }

    val readImageVector =
        remember(isRead) { if (isRead) Icons.Outlined.MarkEmailUnread else Icons.Rounded.MarkEmailUnread }

    return remember(direction) {
        when (direction) {
            SwipeDirection.StartToEnd -> {

                when (swipeToEndAction) {
                    SwipeEndActionPreference.None -> null
                    SwipeEndActionPreference.ToggleRead -> readImageVector
                    SwipeEndActionPreference.ToggleStarred -> starImageVector
                }
            }

            SwipeDirection.EndToStart -> {
                when (swipeToStartAction) {
                    SwipeStartActionPreference.None -> null
                    SwipeStartActionPreference.ToggleRead -> readImageVector
                    SwipeStartActionPreference.ToggleStarred -> starImageVector
                }
            }
        }
    }
}

@Composable
private fun swipeActionText(
    direction: SwipeDirection,
    isStarred: Boolean,
    isRead: Boolean,
): String {
    val swipeToStartAction = LocalArticleListSwipeStartAction.current
    val swipeToEndAction = LocalArticleListSwipeEndAction.current

    val starText =
        stringResource(if (isStarred) R.string.mark_as_unstar else R.string.mark_as_starred)

    val readText = stringResource(if (isRead) R.string.mark_as_unread else R.string.mark_as_read)

    return remember(direction) {
        when (direction) {
            SwipeDirection.StartToEnd -> {
                when (swipeToEndAction) {
                    SwipeEndActionPreference.None -> "null"
                    SwipeEndActionPreference.ToggleRead -> readText
                    SwipeEndActionPreference.ToggleStarred -> starText
                }
            }

            SwipeDirection.EndToStart -> {
                when (swipeToStartAction) {
                    SwipeStartActionPreference.None -> "null"
                    SwipeStartActionPreference.ToggleRead -> readText
                    SwipeStartActionPreference.ToggleStarred -> starText
                }
            }
        }
    }
}

@Composable
fun ArticleItemMenuContent(
    articleWithFeed: ArticleWithFeed,
    iconSize: DpSize = DpSize(width = 20.dp, height = 20.dp),
    isStarred: Boolean = false,
    isRead: Boolean = false,
    onToggleStarred: (ArticleWithFeed) -> Unit = {},
    onToggleReadLater: (ArticleWithFeed) -> Unit = {},
    onToggleRead: (ArticleWithFeed) -> Unit = {},
    onMarkAboveAsRead: ((ArticleWithFeed) -> Unit)? = null,
    onMarkBelowAsRead: ((ArticleWithFeed) -> Unit)? = null,
    onShare: ((ArticleWithFeed) -> Unit)? = null,
    onItemClick: (() -> Unit)? = null,
) {
    val starImageVector =
        remember(isStarred) { if (isStarred) Icons.Outlined.StarOutline else Icons.Rounded.Star }

    val readImageVector =
        remember(isRead) {
            if (isRead) Icons.Outlined.MarkEmailUnread else Icons.Rounded.MarkEmailUnread
        }

    val starText =
        stringResource(if (isStarred) R.string.mark_as_unstar else R.string.mark_as_starred)

    val isReadLater = articleWithFeed.article.isReadLater

    val readText = stringResource(if (isRead) R.string.mark_as_unread else R.string.mark_as_read)

    // Quick actions as tiles, list-wide ones as a segmented group underneath.
    Column(modifier = Modifier.width(264.dp).padding(horizontal = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QuickAction(
                readImageVector,
                stringResource(if (isRead) R.string.unread_action else R.string.read_action),
            ) {
                onToggleRead(articleWithFeed)
                onItemClick?.invoke()
            }
            QuickAction(
                starImageVector,
                stringResource(if (isStarred) R.string.unstar_action else R.string.star_action),
            ) {
                onToggleStarred(articleWithFeed)
                onItemClick?.invoke()
            }
            onShare?.let {
                QuickAction(Icons.Rounded.Share, stringResource(R.string.share)) {
                    it(articleWithFeed)
                    onItemClick?.invoke()
                }
            }
        }

        val rows =
            listOfNotNull(
                Triple(
                    if (isReadLater) Icons.Rounded.WatchLater else Icons.Outlined.WatchLater,
                    if (isReadLater) R.string.remove_from_read_later else R.string.read_later,
                    onToggleReadLater,
                ),
                onMarkAboveAsRead?.let {
                    Triple(Icons.Rounded.ArrowUpward, R.string.mark_above_as_read, it)
                },
                onMarkBelowAsRead?.let {
                    Triple(Icons.Rounded.ArrowDownward, R.string.mark_below_as_read, it)
                },
            )
        if (rows.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(top = 8.dp).clip(SmoothCornerShape(20.dp)),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                rows.forEach { (icon, label, action) ->
                    Surface(
                        onClick = {
                            action(articleWithFeed)
                            onItemClick?.invoke()
                        },
                        shape = SmoothCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Row(
                            modifier =
                                Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
                            Text(
                                text = stringResource(label),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}
