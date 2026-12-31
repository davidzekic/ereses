package me.ash.reader.ui.page.books

import me.ash.reader.ui.theme.connectedShape
import androidx.compose.ui.graphics.Shape
import me.ash.reader.ui.theme.groupShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.component.base.rememberControlShape
import me.ash.reader.ui.page.reader.SearchResult
import me.ash.reader.ui.page.reader.ReaderSearch
import me.ash.reader.ui.component.base.SheetTitle
import me.ash.reader.ui.component.base.SheetColor
import me.ash.reader.ui.theme.PressedRadius
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.PillShape
import me.ash.reader.ui.theme.CardShape
import me.ash.reader.ui.component.base.ScreenTitleStyle
import me.ash.reader.ui.component.base.AppIconButton
import androidx.compose.ui.text.style.TextOverflow
import me.ash.reader.infrastructure.book.Bookmark
import me.ash.reader.infrastructure.book.Highlight
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import me.ash.reader.ui.component.base.ScrollWindow
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalConfiguration
import me.ash.reader.infrastructure.book.ChapterText
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import kotlinx.coroutines.launch
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import me.ash.reader.ui.theme.SheetShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ash.reader.R
import me.ash.reader.infrastructure.book.Block
import me.ash.reader.infrastructure.book.SearchHit
import me.ash.reader.infrastructure.book.TocEntry
import me.ash.reader.ui.theme.SmoothCornerShape

/** The entry of the contents that a place belongs to: the last one that starts before it. */
fun currentTocIndex(
    toc: List<TocEntry>,
    chapter: Int,
    blocks: List<Block> = emptyList(),
    block: Int = 0,
): Int {
    val started =
        toc.indexOfLast { entry ->
            when {
                entry.chapter != chapter -> entry.chapter < chapter
                entry.anchor == null -> true
                else -> blocks.indexOfFirst { entry.anchor in it.anchors } <= block
            }
        }
    return if (started >= 0) started else toc.indexOfFirst { it.chapter == chapter }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentsSheet(
    toc: List<TocEntry>,
    bookmarks: List<Bookmark>,
    chapterTitle: (Int) -> String,
    onBookmark: (Bookmark) -> Unit,
    onRemoveBookmark: (Bookmark) -> Unit,
    highlights: List<Highlight>,
    onHighlight: (Highlight) -> Unit,
    onRemoveHighlight: (Highlight) -> Unit,
    current: Int,
    onSelect: (TocEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SheetShape,
        containerColor = SheetColor,
    ) {
        // Short of the status bar: a sheet that reaches it takes on its inset, grows, moves and
        // loses the inset again, over and over.
        val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.8f).dp
        ContentsList(
            toc = toc,
            bookmarks = bookmarks,
            chapterTitle = chapterTitle,
            onBookmark = { bookmark ->
                scope.launch { sheetState.hide() }.invokeOnCompletion { onBookmark(bookmark) }
            },
            onRemoveBookmark = onRemoveBookmark,
            highlights = highlights,
            onHighlight = { highlight ->
                scope.launch { sheetState.hide() }.invokeOnCompletion { onHighlight(highlight) }
            },
            onRemoveHighlight = onRemoveHighlight,
            current = current,
            color = SheetColor,
            // Not much shorter than it can be, so it does not jump between tabs.
            modifier =
                Modifier.heightIn(min = maxHeight * 0.75f, max = maxHeight)
                    .consumeWindowInsets(WindowInsets.statusBars),
            onSelect = { entry ->
                // Slides away first, so the jump does not cut the sheet off.
                scope.launch { sheetState.hide() }.invokeOnCompletion { onSelect(entry) }
            },
        )
    }
}

/** The contents themselves, for the sheet and for the panel of a wide screen. */
@Composable
fun ContentsList(
    toc: List<TocEntry>,
    bookmarks: List<Bookmark>,
    chapterTitle: (Int) -> String,
    onBookmark: (Bookmark) -> Unit,
    onRemoveBookmark: (Bookmark) -> Unit,
    highlights: List<Highlight>,
    onHighlight: (Highlight) -> Unit,
    onRemoveHighlight: (Highlight) -> Unit,
    current: Int,
    color: Color,
    onSelect: (TocEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Entries rise in one after another, once; scrolling to more of them does not repeat it.
    val entered = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entered.animateTo(1f, tween(500, easing = LinearEasing)) }
    val first = (current - 2).coerceAtLeast(0)
    // A book without chapters opens at whatever it has of the reader's own.
    var tab by rememberSaveable {
        mutableStateOf(
            when {
                toc.isNotEmpty() -> ContentsTab.Chapters
                bookmarks.isNotEmpty() -> ContentsTab.Bookmarks
                else -> ContentsTab.Highlights
            }
        )
    }

    Column(modifier) {
        SheetTitle(stringResource(R.string.contents))
        Row(
            modifier =
                Modifier.horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(GroupGap),
        ) {
            ContentsChip(
                stringResource(R.string.chapters),
                tab == ContentsTab.Chapters,
                GroupPlace(end = false),
            ) {
                tab = ContentsTab.Chapters
            }
            ContentsChip(
                stringResource(R.string.bookmarks),
                tab == ContentsTab.Bookmarks,
                GroupPlace(start = false, end = false),
            ) {
                tab = ContentsTab.Bookmarks
            }
            ContentsChip(
                stringResource(R.string.highlights) +
                    if (highlights.isEmpty()) "" else " ${highlights.size}",
                tab == ContentsTab.Highlights,
                GroupPlace(start = false),
            ) {
                tab = ContentsTab.Highlights
            }
        }
        // Rounded off under the title, like the lists on the other pages.
        ScrollWindow(
            color = color,
            modifier = Modifier.weight(1f, fill = false),
            // The same as the chapters that slide under it.
            radius = 0.dp,
        ) {
            val chapters = rememberLazyListState(first)
            val marks = rememberLazyListState()
            val noted = rememberLazyListState()
            LazyColumn(
                state =
                    when (tab) {
                        ContentsTab.Chapters -> chapters
                        ContentsTab.Bookmarks -> marks
                        ContentsTab.Highlights -> noted
                    },
                modifier = Modifier.fillMaxWidth().nestedScroll(StopAtEnd),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(GroupGap),
            ) {
                if (tab == ContentsTab.Bookmarks) {
                    if (bookmarks.isEmpty()) {
                        item { ContentsHeading(stringResource(R.string.no_bookmarks)) }
                    }
                    itemsIndexed(bookmarks) { index, bookmark ->
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clip(groupShape(GroupPlace.of(index, bookmarks.size)))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .clickable { onBookmark(bookmark) }
                                    .padding(start = 20.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val content = MaterialTheme.colorScheme.onSurface
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = chapterTitle(bookmark.chapter),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = content,
                                )
                                Text(
                                    text = bookmark.snippet,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = content,
                                )
                            }
                            IconButton(onClick = { onRemoveBookmark(bookmark) }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.bookmark_remove),
                                    tint = content,
                                )
                            }
                        }
                    }
                }
                if (tab == ContentsTab.Highlights) {
                    if (highlights.isEmpty()) {
                        item { ContentsHeading(stringResource(R.string.no_highlights)) }
                    }
                    highlights.groupBy { it.chapter }.forEach { (chapter, inChapter) ->
                        item(key = "chapter $chapter") { ContentsHeading(chapterTitle(chapter)) }
                        itemsIndexed(inChapter, key = { _, it -> it.id }) { index, highlight ->
                            HighlightCard(
                                shape = groupShape(GroupPlace.of(index, inChapter.size)),
                                highlight = highlight,
                                onClick = { onHighlight(highlight) },
                                onRemove = { onRemoveHighlight(highlight) },
                            )
                        }
                    }
                }
                itemsIndexed(if (tab == ContentsTab.Chapters) toc else emptyList()) { index, entry ->
                    val selected = index == current
                    val colors = MaterialTheme.colorScheme
                    val interaction = remember { MutableInteractionSource() }
                    val delay = (index - first).coerceIn(0, 8) * 0.06f
                    Row(
                        modifier =
                            Modifier.fillMaxWidth()
                                .graphicsLayer {
                                    val shown =
                                        FastOutSlowInEasing.transform(
                                            ((entered.value - delay) / 0.5f).coerceIn(0f, 1f)
                                        )
                                    alpha = shown
                                    translationY = (1f - shown) * 24.dp.toPx()
                                }
                                .clip(groupShape(GroupPlace.of(index, toc.size), interaction))
                                .background(
                                    if (selected) colors.primary else colors.surfaceContainerHighest
                                )
                                .clickable(
                                    interactionSource = interaction,
                                    indication = ripple(),
                                ) {
                                    onSelect(entry)
                                }
                                .padding(
                                    start = 20.dp + 16.dp * entry.depth.coerceAtMost(3),
                                    end = 20.dp,
                                    top = 16.dp,
                                    bottom = 16.dp,
                                ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val content = if (selected) colors.onPrimary else colors.onSurface
                        Text(
                            text = entry.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = content,
                        )
                        if (selected) {
                            Text(
                                text = stringResource(R.string.you_are_here),
                                modifier = Modifier.padding(start = 12.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = content,
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class ContentsTab {
    Chapters,
    Bookmarks,
    Highlights,
}

@Composable
private fun ContentsChip(
    text: String,
    selected: Boolean,
    place: GroupPlace,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Text(
        text = text,
        modifier =
            Modifier.clip(connectedShape(place, 40.dp, interaction))
                .background(if (selected) colors.primary else colors.surfaceContainerHighest)
                .selectable(
                    selected = selected,
                    interactionSource = interaction,
                    indication = ripple(),
                    role = Role.Tab,
                    onClick = onClick,
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) colors.onPrimary else colors.onSurface,
    )
}

@Composable
private fun HighlightCard(
    highlight: Highlight,
    shape: Shape,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(shape)
                .background(colors.surfaceContainerHighest)
                .clickable(onClick = onClick)
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Quote(highlight, maxLines = 3)
            if (highlight.note.isNotBlank()) {
                Text(
                    text = highlight.note,
                    modifier = Modifier.padding(start = 16.dp, top = 6.dp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.delete))
        }
    }
}

@Composable
private fun ContentsHeading(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 4.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

/** Covers the page while looking through the book. */
@Composable
fun BookSearch(
    state: SearchState,
    chapterTitle: (Int) -> String,
    onQuery: (String) -> Unit,
    onSelect: (SearchHit) -> Unit,
    onClose: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (state.query.isEmpty()) focus.requestFocus() }
    // The field keeps its own text: one that comes back through a flow arrives late and
    // moves the cursor while typing.
    var query by remember { mutableStateOf(state.query) }
    fun type(text: String) {
        query = text
        onQuery(text)
    }

    ReaderSearch(
        query = query,
        onQuery = ::type,
        placeholder = stringResource(R.string.search_in_book),
        status =
            if (state.query.trim().length < 2) null
            else if (state.searching) stringResource(R.string.searching)
            else pluralStringResource(R.plurals.result_count, state.hits.size, state.hits.size),
        onClose = onClose,
        focus = focus,
    ) {
        itemsIndexed(state.hits) { index, hit ->
            SearchResult(
                text = highlighted(hit.snippet, state.query),
                place = GroupPlace.of(index, state.hits.size),
                label = chapterTitle(hit.chapter),
                onClick = { onSelect(hit) },
            )
        }
    }
}

/** The snippet with every place the searched words appear marked, accents aside. */
@Composable
internal fun highlighted(snippet: String, query: String): AnnotatedString {
    val mark =
        SpanStyle(
            background = MaterialTheme.colorScheme.primary,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
        )
    val needle = ChapterText.fold(query.trim())
    // Folding keeps one character for one, so places found in it fit the snippet.
    val haystack = ChapterText.fold(snippet)
    return buildAnnotatedString {
        append(snippet)
        if (needle.isEmpty()) return@buildAnnotatedString
        var at = haystack.indexOf(needle)
        while (at >= 0) {
            addStyle(mark, at, at + needle.length)
            at = haystack.indexOf(needle, at + needle.length)
        }
    }
}
