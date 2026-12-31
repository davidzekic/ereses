package me.ash.reader.ui.page.home.flow

import me.ash.reader.ui.theme.GroupPlace
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import me.ash.reader.domain.data.Diff
import me.ash.reader.domain.model.article.ArticleFlowItem
import me.ash.reader.domain.model.article.ArticleWithFeed

@Suppress("FunctionName")
@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.ArticleList(
    pagingItems: LazyPagingItems<ArticleFlowItem>,
    diffMap: Map<String, Diff>,
    isShowFeedIcon: Boolean,
    isShowStickyHeader: Boolean,
    isSwipeEnabled: () -> Boolean = { false },
    isMenuEnabled: Boolean = true,
    onClick: (ArticleWithFeed, Int) -> Unit = { _, _ -> },
    onToggleStarred: (ArticleWithFeed) -> Unit = {},
    onToggleReadLater: (ArticleWithFeed) -> Unit = {},
    onToggleRead: (ArticleWithFeed) -> Unit = {},
    onMarkAboveAsRead: ((ArticleWithFeed) -> Unit)? = null,
    onMarkBelowAsRead: ((ArticleWithFeed) -> Unit)? = null,
    onShare: ((ArticleWithFeed) -> Unit)? = null,
    collapsedDates: Set<String> = emptySet(),
    onToggleDate: (String) -> Unit = {},
    columns: Int = 1,
) {
    // https://issuetracker.google.com/issues/193785330
    // FIXME: Using sticky header with paging-compose need to iterate through the entire list
    //  to figure out where to add sticky headers, which significantly impacts the performance
    // Collapsed days are left out of the list altogether, which also needs the full iteration.
    if (!isShowStickyHeader && collapsedDates.isEmpty() && columns == 1) {
        items(
            count = pagingItems.itemCount,
            key = pagingItems.itemKey(::key),
            contentType = pagingItems.itemContentType(::contentType),
        ) { index ->
            val featured = index == 1 && pagingItems.peek(0) is ArticleFlowItem.Date
            when (val item = pagingItems[index]) {
                is ArticleFlowItem.Article -> {
                    val article = item.articleWithFeed.article
                    Box(Modifier.animateItem()) {
                        SwipeableArticleItem(
                            articleWithFeed = item.articleWithFeed,
                            isUnread = diffMap[article.id]?.isUnread ?: article.isUnread,
                            featured = featured,
                            place = pagingItems.placeOf(index),
                            onClick = { onClick(it, index) },
                            isSwipeEnabled = isSwipeEnabled,
                            isMenuEnabled = isMenuEnabled,
                            onToggleStarred = onToggleStarred,
                            onToggleReadLater = onToggleReadLater,
                            onToggleRead = onToggleRead,
                            onMarkAboveAsRead =
                                if (index == 1) null
                                else onMarkAboveAsRead, // index == 0 -> ArticleFlowItem.Date
                            onMarkBelowAsRead =
                                if (index == pagingItems.itemCount - 1) null else onMarkBelowAsRead,
                            onShare = onShare,
                        )
                    }
                }

                is ArticleFlowItem.Date -> {
                    if (item.showSpacer) {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                    StickyHeader(item.date, collapsed = false) { onToggleDate(item.date) }
                }

                else -> {}
            }
        }
    } else {
        var collapsed = false
        // How many articles of the current day came before, to tell where a row starts.
        var inDay = 0
        for (index in 0 until pagingItems.itemCount) {
            val featured = index == 1 && pagingItems.peek(0) is ArticleFlowItem.Date
            when (val item = pagingItems.peek(index)) {
                is ArticleFlowItem.Article -> {
                    if (collapsed) continue
                    // The rest of a row is drawn with its first article.
                    if (inDay++ % columns != 0) continue
                    val firstRow = inDay <= columns
                    item(key = key(item), contentType = contentType(item)) {
                        val card: @Composable (ArticleFlowItem.Article, Int) -> Unit =
                            { cardItem, cardIndex ->
                                val article = cardItem.articleWithFeed.article
                                SwipeableArticleItem(
                                    articleWithFeed = cardItem.articleWithFeed,
                                    isUnread = diffMap[article.id]?.isUnread ?: article.isUnread,
                                    featured = featured,
                                    place =
                                        pagingItems.placeOf(
                                            index = cardIndex,
                                            columns = columns,
                                            column = cardIndex - index,
                                            firstRow = firstRow,
                                        ),
                                    onClick = { onClick(it, cardIndex) },
                                    isSwipeEnabled = isSwipeEnabled,
                                    isMenuEnabled = isMenuEnabled,
                                    onToggleStarred = onToggleStarred,
                                    onToggleReadLater = onToggleReadLater,
                                    onToggleRead = onToggleRead,
                                    onMarkAboveAsRead =
                                        if (cardIndex == 1) null
                                        else onMarkAboveAsRead, // index 0 -> ArticleFlowItem.Date
                                    onMarkBelowAsRead =
                                        if (cardIndex == pagingItems.itemCount - 1) null
                                        else onMarkBelowAsRead,
                                    onShare = onShare,
                                )
                            }
                        if (columns == 1) {
                            Box(Modifier.animateItem()) { card(item, index) }
                        } else {
                            Row(Modifier.animateItem()) {
                                var more = true
                                for (column in 0 until columns) {
                                    val other = index + column
                                    val neighbor =
                                        if (more && other < pagingItems.itemCount) {
                                            pagingItems.peek(other) as? ArticleFlowItem.Article
                                        } else null
                                    more = neighbor != null
                                    Box(Modifier.weight(1f)) {
                                        neighbor?.let { card(it, other) }
                                    }
                                }
                            }
                        }
                    }
                }

                is ArticleFlowItem.Date -> {
                    // Collapsed days sit close together.
                    if (item.showSpacer && !collapsed) {
                        item { Spacer(modifier = Modifier.height(32.dp)) }
                    }
                    val isCollapsed = item.date in collapsedDates
                    collapsed = isCollapsed
                    inDay = 0
                    val header: @Composable () -> Unit = {
                        StickyHeader(item.date, isCollapsed) { onToggleDate(item.date) }
                    }
                    if (isShowStickyHeader) {
                        stickyHeader(key = key(item), contentType = contentType(item)) { header() }
                    } else {
                        item(key = key(item), contentType = contentType(item)) { header() }
                    }
                }

                else -> {}
            }
        }
    }
}

/**
 * The place of the article at [index] in the group of its day. In rows of [columns] it stands in
 * [column], and [firstRow] says whether its row is the one under the date.
 */
private fun LazyPagingItems<ArticleFlowItem>.placeOf(
    index: Int,
    columns: Int = 1,
    column: Int = 0,
    firstRow: Boolean = index == 0 || peek(index - 1) !is ArticleFlowItem.Article,
): GroupPlace {
    fun isArticle(at: Int) = at < itemCount && peek(at) is ArticleFlowItem.Article
    return GroupPlace(
        top = firstRow,
        // Something is under it only if the day goes on for a whole row more.
        bottom = !(1..columns).all { isArticle(index + it) },
        start = column == 0,
        end = column == columns - 1 || !isArticle(index + 1),
    )
}

/** Where [ArticleList] puts the article at [index], given folded days and the cards in a row. */
fun List<ArticleFlowItem?>.lazyIndexOf(index: Int, collapsedDates: Set<String>, columns: Int): Int {
    if (columns == 1) return index - countCollapsedBefore(index, collapsedDates)
    var position = 0
    var collapsed = false
    var inDay = 0
    for (i in 0 until index) {
        when (val item = this[i]) {
            is ArticleFlowItem.Date -> {
                if (item.showSpacer && !collapsed) position++
                position++
                collapsed = item.date in collapsedDates
                inDay = 0
            }
            is ArticleFlowItem.Article -> if (!collapsed && inDay++ % columns == 0) position++
            else -> {}
        }
    }
    // An article that does not start its row is in the row before.
    return if (inDay % columns == 0) position else position - 1
}

private fun key(item: ArticleFlowItem): String {
    return when (item) {
        is ArticleFlowItem.Article -> item.articleWithFeed.article.id
        is ArticleFlowItem.Date -> item.date
    }
}

private fun contentType(item: ArticleFlowItem): Int {
    return when (item) {
        is ArticleFlowItem.Article -> CONTENT_TYPE_ARTICLE
        is ArticleFlowItem.Date -> CONTENT_TYPE_DATE_HEADER
    }
}

const val CONTENT_TYPE_ARTICLE = 1
const val CONTENT_TYPE_DATE_HEADER = 2
