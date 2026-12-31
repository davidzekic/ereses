package me.ash.reader.ui.page.books

import me.ash.reader.ui.motion.givesWay
import me.ash.reader.ui.motion.backProgress
import me.ash.reader.ui.page.reader.AutoScrollBar
import me.ash.reader.ui.page.reader.AutoScroll
import me.ash.reader.infrastructure.preference.ReadingAutoScrollSpeedPreference
import me.ash.reader.infrastructure.preference.LocalReadingAutoScrollSpeed
import me.ash.reader.infrastructure.book.EpubBook
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowDown
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.DropdownMenuItem
import me.ash.reader.ui.page.reader.ReaderMenu
import androidx.compose.foundation.clickable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.contextmenu.provider.LocalTextContextMenuToolbarProvider
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalFocusManager
import me.ash.reader.infrastructure.book.Highlight
import me.ash.reader.infrastructure.book.HighlightText
import me.ash.reader.infrastructure.book.range
import me.ash.reader.ui.component.reader.BlockHighlights
import me.ash.reader.ui.component.reader.DrawnTexts
import me.ash.reader.ui.component.reader.HighlightSpan
import me.ash.reader.ui.component.reader.highlighted
import me.ash.reader.ui.component.reader.rememberTrackedText
import me.ash.reader.ui.theme.ShapeTop32
import me.ash.reader.ui.component.reader.marked
import androidx.compose.ui.text.AnnotatedString
import me.ash.reader.ui.page.reader.StylePanel
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedContent
import kotlinx.coroutines.flow.filter
import me.ash.reader.infrastructure.preference.LocalReadingAutoHideToolbar
import me.ash.reader.ui.page.reader.ReaderActionButton
import me.ash.reader.ui.page.reader.ReaderBar
import me.ash.reader.ui.page.reader.ReaderBarButton
import me.ash.reader.ui.page.reader.ReaderRail
import me.ash.reader.ui.page.reader.ReaderSideButtons
import me.ash.reader.ui.page.reader.ReaderTopBar
import me.ash.reader.ui.page.reader.SidePanel
import me.ash.reader.ui.component.reader.textHorizontalPadding
import me.ash.reader.ui.component.reader.isLandscape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import me.ash.reader.R
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.infrastructure.book.BookSpeech
import me.ash.reader.infrastructure.preference.LocalReadingSubheadUpperCase
import me.ash.reader.infrastructure.preference.LocalReadingTextFontSize
import me.ash.reader.infrastructure.preference.LocalReadingTextLineHeight
import me.ash.reader.ui.component.base.TopBarHeight
import me.ash.reader.ui.component.reader.LocalImageContentWidth
import me.ash.reader.ui.component.reader.LocalTextContentWidth
import me.ash.reader.ui.component.reader.Reader
import me.ash.reader.ui.component.reader.ReaderPaletteTheme
import me.ash.reader.ui.component.scrollbar.drawVerticalScrollIndicator
import me.ash.reader.ui.ext.collectAsStateValue
import me.ash.reader.ui.ext.showToast
import me.ash.reader.ui.page.home.reading.tts.TtsButton
import me.ash.reader.ui.page.home.reading.tts.TtsPlayer
import me.ash.reader.ui.theme.SmoothCornerShape

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3Api::class,
)
@Composable
fun BookReaderPage(
    bookId: String,
    onBack: () -> Unit,
    stylePage: @Composable () -> Unit,
    onDetails: () -> Unit,
    viewModel: BookReaderViewModel = hiltViewModel(),
) {
    val state = viewModel.stateFlow.collectAsStateValue()
    val search = viewModel.searchFlow.collectAsStateValue()
    var contentsVisible by rememberSaveable { mutableStateOf(false) }
    var textVisible by rememberSaveable { mutableStateOf(false) }
    // Saved, so it is still open after coming back from one of its own pages.
    var styleVisible by rememberSaveable { mutableStateOf(false) }
    var searchVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(bookId) { viewModel.open(bookId) }

    val book = state.book
    val chapter = state.chapter

    val speakingId = viewModel.textToSpeechManager.articleIdFlow.collectAsStateValue()
    val speakingThis = BookSpeech.bookId(speakingId) == bookId

    // Reading on clears the screen; going back up, or a new chapter, brings everything back.
    var chrome by remember { mutableStateOf(true) }
    var scrolled by remember { mutableStateOf(false) }
    // With hiding turned off in the settings, the controls simply stay.
    val shown = chrome || !LocalReadingAutoHideToolbar.current.value
    LaunchedEffect(chapter?.jump) { chrome = true }
    // Held upright, going back through the text also brings the controls; on its side only a tap does.
    val onItsSide = isLandscape()
    val hideOnScroll =
        rememberHideOnScroll(
            onReadOn = remember { { chrome = false } },
            onReadBack = remember(onItsSide) { { if (!onItsSide) chrome = true } },
        )
    SystemBars(visible = shown || searchVisible)
    val chapterLabel = stringResource(R.string.chapter_number)
    fun chapterTitle(book: EpubBook, index: Int) =
        book.toc.getOrNull(currentTocIndex(book.toc, index))?.title ?: chapterLabel.format(index + 1)
    var autoScrolling by remember { mutableStateOf(false) }
    val autoScrollSpeed = LocalReadingAutoScrollSpeed.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val toggleAutoScroll = {
        autoScrolling = !autoScrolling
    }
    val autoScrollBar: @Composable () -> Unit = {
        if (autoScrolling) {
            AutoScrollBar(
                speed = autoScrollSpeed,
                onSpeed = { ReadingAutoScrollSpeedPreference.put(context, scope, it) },
                onStop = { autoScrolling = false },
            )
        }
    }
    val wayBack: @Composable () -> Unit = {
        if (viewModel.returnTo != null) {
            WayBack(onBack = viewModel::goBack, onDismiss = viewModel::forgetWayBack)
        }
    }
    val landscape = isLandscape()

    ReaderPaletteTheme {
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .nestedScroll(hideOnScroll)
        ) {
            when {
                state.failed ->
                    Text(
                        text = stringResource(R.string.book_invalid),
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                chapter == null -> LoadingIndicator(modifier = Modifier.align(Alignment.Center))
                else ->
                    // The next chapter comes in from the right and the previous from the left.
                    AnimatedContent(
                        targetState = chapter,
                        contentKey = { it.jump },
                        transitionSpec = {
                            val way = targetState.index.compareTo(initialState.index)
                            (fadeIn(tween(250, delayMillis = 90)) +
                                slideInHorizontally(tween(340)) { way * it / 5 }) togetherWith
                                (fadeOut(tween(90)) +
                                    slideOutHorizontally(tween(340)) { -way * it / 5 })
                        },
                        label = "chapter",
                    ) {
                        ChapterContent(
                            chapter = it,
                            viewModel = viewModel,
                            onTap = {
                                viewModel.clearMark()
                                chrome = !chrome
                            },
                            onScrolled = { value -> scrolled = value },
                            autoScrolling =
                                autoScrolling && it.jump == chapter.jump && !textVisible &&
                                    !styleVisible && !contentsVisible && !searchVisible &&
                                    viewModel.editing == null,
                            autoScrollSpeed = autoScrollSpeed,
                            onAutoScrollEnd = { autoScrolling = false },
                        )
                    }
            }

            // Where the chapter being read sits in the contents, for the title and the panel.
            val place =
                if (book != null && chapter != null) {
                    book.toc
                        .getOrNull(
                            currentTocIndex(
                                book.toc,
                                chapter.index,
                                chapter.blocks,
                                viewModel.currentBlockFlow.collectAsStateValue(),
                            )
                        )
                        ?.title
                        ?: stringResource(R.string.chapter_of, chapter.index + 1, book.chapters.size)
                } else null

            // Top bar, or on a wide screen its two buttons down the left and the title below
            if (!landscape) {
                AnimatedVisibility(
                    visible = shown,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                ) {
                    ReaderTopBar(
                        title = book?.title.orEmpty(),
                        place = place,
                        scrolled = scrolled,
                        onBack = onBack,
                    ) {
                        ReaderActionButton(
                            icon = Icons.Rounded.Search,
                            description = stringResource(R.string.search_in_book),
                            onClick = { searchVisible = true },
                        )
                        ChapterMenu(viewModel, book, chapter, onDetails)
                    }
                }
            }

            if (landscape) {
                ReaderSideButtons(
                    visible = shown,
                    title = book?.title.orEmpty(),
                    place = place,
                    onBack = onBack,
                ) {
                    ReaderActionButton(
                        icon = Icons.Rounded.Search,
                        description = stringResource(R.string.search_in_book),
                        onClick = { searchVisible = true },
                    )
                    ChapterMenu(viewModel, book, chapter, onDetails)
                }
            }

            if (book != null && chapter != null) {
                if (landscape) {
                    AnimatedVisibility(
                        visible = shown,
                        modifier = Modifier.align(Alignment.CenterEnd),
                        enter = slideInHorizontally { it } + fadeIn(),
                        exit = slideOutHorizontally { it } + fadeOut(),
                    ) {
                        ReaderRail {
                            BookButtons(
                                hasContents =
                                                    book.toc.isNotEmpty() ||
                                                        viewModel.bookmarks.isNotEmpty() ||
                                                        viewModel.highlights.isNotEmpty(),
                                isAutoScrolling = autoScrolling,
                                onAutoScroll = toggleAutoScroll,
                                onContents = { contentsVisible = true },
                                onStyle = { textVisible = true },
                                bookmark = { BookmarkButton(viewModel, chapter) },
                                readAloud = { ReadAloudButton(viewModel, speakingId, speakingThis) },
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = shown,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                    ) {
                        Box(
                            Modifier.windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility)
                                .padding(bottom = 16.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                wayBack()
                                autoScrollBar()
                                ReadAloudPlayer(viewModel, speakingThis)
                            }
                        }
                    }
                } else AnimatedVisibility(
                    visible = shown,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                ) {
                Column(
                    modifier =
                        Modifier.windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility)
                            .padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    wayBack()
                    autoScrollBar()
                    ReadAloudPlayer(viewModel, speakingThis)
                    ReaderBar {
                        BookButtons(
                            hasContents =
                                                    book.toc.isNotEmpty() ||
                                                        viewModel.bookmarks.isNotEmpty() ||
                                                        viewModel.highlights.isNotEmpty(),
                                isAutoScrolling = autoScrolling,
                                onAutoScroll = toggleAutoScroll,
                            onContents = { contentsVisible = true },
                            onStyle = { textVisible = true },
                            bookmark = { BookmarkButton(viewModel, chapter) },
                            readAloud = { ReadAloudButton(viewModel, speakingId, speakingThis) },
                        )
                    }
                }
                }
            }

            if (landscape) {
                SidePanel(
                    visible = textVisible,
                    onDismiss = { textVisible = false },
                    // Undimmed, so the effect of a setting shows.
                    scrim = Color.Transparent,
                ) {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 16.dp)) {
                        TextSettings(
                            onMore = {
                                textVisible = false
                                styleVisible = true
                            }
                        )
                    }
                }
                SidePanel(
                    visible = contentsVisible && book != null && chapter != null,
                    onDismiss = { contentsVisible = false },
                ) {
                    if (book != null && chapter != null) {
                        ContentsList(
                            bookmarks = viewModel.bookmarks,
                            chapterTitle = { index -> chapterTitle(book, index) },
                            onBookmark = {
                                contentsVisible = false
                                viewModel.jump(it.chapter, it.block)
                            },
                            onRemoveBookmark = {
                                // Nothing is left to show once the last one of a book without chapters goes.
                                if (book.toc.isEmpty() && viewModel.placesKept == 1) contentsVisible = false
                                viewModel.removeBookmark(it)
                            },
                            highlights = viewModel.highlights,
                            onHighlight = {
                                contentsVisible = false
                                viewModel.jump(it.chapter, it.block)
                            },
                            onRemoveHighlight = {
                                if (book.toc.isEmpty() && viewModel.placesKept == 1) contentsVisible = false
                                viewModel.removeHighlight(it)
                            },
                            toc = book.toc,
                            current =
                                currentTocIndex(
                                    book.toc,
                                    chapter.index,
                                    chapter.blocks,
                                    viewModel.currentBlock,
                                ),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.padding(top = 16.dp),
                            onSelect = {
                                contentsVisible = false
                                viewModel.jump(it.chapter, anchor = it.anchor)
                            },
                        )
                    }
                }
            }

            if (landscape) {
                // Kept while the panel slides away, so it does not empty first.
                var last by remember { mutableStateOf(viewModel.editing) }
                viewModel.editing?.let { last = it }
                SidePanel(visible = viewModel.editing != null, onDismiss = viewModel::closeEditor) {
                    last?.let { NoteEditor(viewModel, it, Modifier.padding(top = 16.dp)) }
                }
            }

            if (searchVisible && book != null) {
                val back = backProgress(true) { searchVisible = false }
                Box(Modifier.givesWay(back)) {
                    BookSearch(
                        state = search,
                        chapterTitle = { index -> chapterTitle(book, index) },
                        onQuery = viewModel::search,
                        onSelect = {
                            searchVisible = false
                            viewModel.jump(it.chapter, it.block, found = search.query)
                        },
                        onClose = { searchVisible = false },
                    )
                }
            }
        }

        val editing = viewModel.editing
        if (editing != null && !landscape) {
            ModalBottomSheet(
                onDismissRequest = viewModel::closeEditor,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                shape = ShapeTop32,
                containerColor = BottomSheetDefaults.ContainerColor,
            ) {
                NoteEditor(viewModel, editing)
            }
        }

        if (textVisible && !landscape) {
            TextSheet(
                onMore = {
                    textVisible = false
                    styleVisible = true
                },
                onDismiss = { textVisible = false },
            )
        }

        if (!landscape && contentsVisible && book != null && chapter != null) {
            ContentsSheet(
                bookmarks = viewModel.bookmarks,
                chapterTitle = { index -> chapterTitle(book, index) },
                onBookmark = {
                    contentsVisible = false
                    viewModel.jump(it.chapter, it.block)
                },
                onRemoveBookmark = {
                    // Nothing is left to show once the last one of a book without chapters goes.
                    if (book.toc.isEmpty() && viewModel.placesKept == 1) contentsVisible = false
                    viewModel.removeBookmark(it)
                },
                highlights = viewModel.highlights,
                onHighlight = {
                    contentsVisible = false
                    viewModel.jump(it.chapter, it.block)
                },
                onRemoveHighlight = {
                    if (book.toc.isEmpty() && viewModel.placesKept == 1) contentsVisible = false
                    viewModel.removeHighlight(it)
                },
                toc = book.toc,
                current =
                    currentTocIndex(book.toc, chapter.index, chapter.blocks, viewModel.currentBlock),
                onSelect = {
                    contentsVisible = false
                    viewModel.jump(it.chapter, anchor = it.anchor)
                },
                onDismiss = { contentsVisible = false },
            )
        }
    }

    // Outside the reading colors, since this is a settings page.
    if (landscape) {
        StylePanel(
            visible = styleVisible,
            onDismiss = { styleVisible = false },
            content = stylePage,
        )
    } else if (styleVisible) {
        StyleSheet(onDismiss = { styleVisible = false }, content = stylePage)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChapterContent(
    chapter: ChapterState,
    viewModel: BookReaderViewModel,
    onTap: () -> Unit,
    onScrolled: (Boolean) -> Unit,
    autoScrolling: Boolean,
    autoScrollSpeed: Int,
    onAutoScrollEnd: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val subheadUpperCase = LocalReadingSubheadUpperCase.current
    val layout = remember(chapter.jump) { ChapterLayout() }
    val listState = remember(chapter.jump) { LazyListState() }
    val top = WindowInsets.statusBarsIgnoringVisibility.asPaddingValues().calculateTopPadding()
    val fontSize = LocalReadingTextFontSize.current
    val spacing = LocalReadingTextLineHeight.current
    val margin = textHorizontalPadding()
    val landscape = isLandscape()
    // A wide screen has no top bar to leave room for, and its text runs from side to side.
    val barHeight = if (landscape) 8.dp else TopBarHeight
    val textWidth =
        if (landscape) LocalConfiguration.current.screenWidthDp.dp else LocalTextContentWidth.current
    val bottom =
        WindowInsets.navigationBarsIgnoringVisibility.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(chapter.jump) {
        snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
        val block = viewModel.currentBlock
        if (block > 0) listState.scrollToItem(layout.itemOf(block))
        // Only now, or the top of the chapter would be saved over the place being returned to.
        // Every move counts, also the ones made by dragging the scrollbar.
        // A chapter on its way out no longer says where the reader is.
        snapshotFlow { listState.firstVisibleItemIndex to listState.canScrollForward }
            .drop(1)
            .filter { viewModel.stateFlow.value.chapter?.jump == chapter.jump }
            .collect { (item, more) ->
                viewModel.onBlockReached(layout.blockAt(item), atEnd = !more)
            }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.canScrollBackward }.collect(onScrolled)
    }

    AutoScroll(listState, autoScrolling, autoScrollSpeed, onAutoScrollEnd)

    val lineHeight = (fontSize * 1.5f * spacing).sp
    val menu = remember(chapter.jump) { SelectionMenu() }
    val systemClipboard = LocalClipboard.current
    val clipboard = remember(systemClipboard) { CapturingClipboard(systemClipboard) }
    val focus = LocalFocusManager.current
    val texts = remember(chapter.jump) { DrawnTexts() }
    var host by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val spans =
        viewModel.highlights
            .filter { it.chapter == chapter.index }
            .map { HighlightSpan(it.id, it.range, it.color, it.note.isNotBlank()) }
    val density = LocalDensity.current
    val tapped by rememberUpdatedState(onTap)
    Box(
        modifier =
            Modifier.fillMaxSize()
                .onGloballyPositioned { host = it }
                // A tap on a highlight opens it; anywhere else it is a tap on the page.
                .pointerInput(chapter.jump) {
                    detectTapGestures(
                        onLongPress = {},
                        onTap = { point ->
                            val highlight = host?.let { texts.at(point, it, density) }
                            if (highlight != null) viewModel.edit(highlight) else tapped()
                        },
                    )
                }
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.merge(lineHeight = lineHeight),
            LocalTextContentWidth provides textWidth,
            LocalTextContextMenuToolbarProvider provides menu,
            LocalClipboard provides clipboard,
        ) {
        SelectionContainer {
            LazyColumn(
                state = listState,
                // Room for the top bar, which a place jumped to would otherwise hide behind.
                contentPadding = PaddingValues(top = top + barHeight),
                modifier =
                    Modifier.fillMaxSize()
                        .windowInsetsPadding(
                            WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                        )
                        .drawVerticalScrollIndicator(
                            listState,
                            topInset = top + barHeight,
                            bottomInset = bottom + if (landscape) 16.dp else 96.dp,
                        ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val counting = CountingLazyListScope(this)
                val starts = IntArray(chapter.blocks.size)
                chapter.blocks.forEachIndexed { index, block ->
                    starts[index] = counting.count
                    counting.highlights =
                        BlockHighlights(
                            block = index,
                            blockText = block.text,
                            spans =
                                spans.filter { index in it.range.block..it.range.endBlock },
                            texts = texts,
                        )
                    counting.mark =
                        viewModel.mark
                            ?.takeIf { it.chapter == chapter.index && it.block == index }
                            ?.query
                    if (block.isTitle) {
                        counting.item {
                            val tracked = rememberTrackedText(block.text)
                            Text(
                                text = AnnotatedString(block.text).highlighted().marked(),
                                onTextLayout = tracked.onTextLayout,
                                modifier =
                                    Modifier.width(textWidth)
                                        .padding(horizontal = margin.dp, vertical = 16.dp)
                                        .then(tracked.modifier),
                                style = BookHeroStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        return@forEachIndexed
                    }
                    counting.Reader(
                        context = context,
                        subheadUpperCase = subheadUpperCase.value,
                        link = chapter.url,
                        content = block.html,
                        onLinkClick = { url ->
                            // A file address must never leave the app.
                            if (url.startsWith("file:")) viewModel.follow(url)
                            else
                                runCatching { uriHandler.openUri(url) }
                                    .onFailure { context.showToast(it.message) }
                        },
                    )
                    // Each block is drawn on its own, so the room between them is made here.
                    counting.item { Spacer(modifier = Modifier.height((fontSize * 0.7f).dp)) }
                }
                counting.mark = null
                counting.highlights = null
                layout.update(starts)
                counting.item { Spacer(modifier = Modifier.height(bottom + 160.dp)) }
            }
        }
        }

        val selection = menu.data
        val coordinates = host
        if (selection != null && coordinates != null && coordinates.isAttached) {
            val bounds = selection.contentBounds(coordinates)
            // Takes the selected words and finds where in the chapter they were selected.
            fun pick(color: Int, thenEdit: Boolean) {
                clipboard.captureNext { selected ->
                    val places = HighlightText.find(chapter.blocks, selected)
                    val place = texts.closest(places, bounds.topLeft, coordinates)
                    if (place == null) context.showToast(context.getString(R.string.highlight_failed))
                    else viewModel.highlight(place, color, thenEdit)
                    focus.clearFocus()
                }
                menu.copy()
            }
            HighlightBar(
                selection = bounds,
                top = top + barHeight,
                onColor = { pick(it, thenEdit = false) },
                onNote = { pick(0, thenEdit = true) },
                onCopy = {
                    menu.copy()
                    focus.clearFocus()
                },
            )
        }
    }
}

@Composable
private fun NoteEditor(
    viewModel: BookReaderViewModel,
    highlight: Highlight,
    modifier: Modifier = Modifier,
) {
    HighlightEditor(
        highlight = highlight,
        onNote = { viewModel.draft(note = it) },
        onColor = { viewModel.draft(color = it) },
        onDelete = { viewModel.removeHighlight(highlight) },
        onDone = viewModel::closeEditor,
        modifier = modifier,
    )
}

@Composable
private fun ReadAloudPlayer(viewModel: BookReaderViewModel, speakingThis: Boolean) {
    val tts = viewModel.textToSpeechManager
    val speech = tts.stateFlow.collectAsStateValue()
    TtsPlayer(
        state = if (speakingThis) speech else TextToSpeechManager.State.Idle,
        rate = tts.rateFlow.collectAsStateValue(),
        onPause = tts::pause,
        onResume = tts::resume,
        onSkip = tts::skip,
        onSeek = tts::seekTo,
        onRate = tts::setRate,
        onStop = tts::stop,
    )
}

@Composable
private fun ReadAloudButton(
    viewModel: BookReaderViewModel,
    speakingId: String?,
    speakingThis: Boolean,
) {
    val context = LocalContext.current
    val tts = viewModel.textToSpeechManager
    val speech = tts.stateFlow.collectAsStateValue()
    TtsButton(
        onClick = {
            when (it) {
                TextToSpeechManager.State.Error ->
                    context.showToast("TextToSpeech initialization failed")
                TextToSpeechManager.State.Idle -> viewModel.readAloud()
                is TextToSpeechManager.State.Reading -> tts.pause()
                is TextToSpeechManager.State.Paused -> tts.resume()
                TextToSpeechManager.State.Preparing -> {}
            }
        },
        // Something else being read is not this book's to pause.
        state = if (speakingId == null || speakingThis) speech else TextToSpeechManager.State.Idle,
    )
}

/** Keeps or lets go of the place, filled while the page is kept. */
@Composable
private fun BookmarkButton(viewModel: BookReaderViewModel, chapter: ChapterState?) {
    val block = viewModel.currentBlockFlow.collectAsStateValue()
    val there = viewModel.bookmarks.any { it.chapter == chapter?.index && it.block == block }
    ReaderBarButton(
        icon = if (there) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
        description =
            stringResource(if (there) R.string.bookmark_remove else R.string.bookmark_add),
        onClick = viewModel::toggleBookmark,
        checked = there,
    )
}

/** The steps between chapters, behind a button at the top rather than in the toolbar. */
@Composable
private fun ChapterMenu(
    viewModel: BookReaderViewModel,
    book: EpubBook?,
    chapter: ChapterState?,
    onDetails: () -> Unit,
) {
    val index = chapter?.index
    val previous = index?.takeIf { it > 0 }?.minus(1)
    val next = index?.takeIf { book != null && it < book.chapters.lastIndex }?.plus(1)
    ReaderMenu { close ->
        DropdownMenuItem(
            text = { Text(stringResource(R.string.previous_chapter)) },
            leadingIcon = { Icon(Icons.Rounded.ChevronLeft, contentDescription = null) },
            enabled = previous != null,
            onClick = {
                close()
                previous?.let { viewModel.show(it) }
            },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.next_chapter)) },
            leadingIcon = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
            enabled = next != null,
            onClick = {
                close()
                next?.let { viewModel.show(it) }
            },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.book_details)) },
            leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
            onClick = {
                close()
                onDetails()
            },
        )
    }
}

/** Offered after a jump: one tap returns to where the reader was. */
@Composable
internal fun WayBack(onBack: () -> Unit, onDismiss: () -> Unit) {
    Surface(
        shape = SmoothCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier =
                    Modifier.clickable(onClick = onBack)
                        .height(48.dp)
                        .padding(start = 16.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null)
                Text(
                    stringResource(R.string.return_to_place),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, stringResource(R.string.dismiss))
            }
        }
    }
}

/** The buttons of a book, for the toolbar and for the rail alike. */
@Composable
private fun BookButtons(
    hasContents: Boolean,
    isAutoScrolling: Boolean,
    onAutoScroll: () -> Unit,
    onContents: () -> Unit,
    onStyle: () -> Unit,
    bookmark: @Composable () -> Unit,
    readAloud: @Composable () -> Unit,
) {
    ReaderBarButton(
        icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
        description = stringResource(R.string.contents),
        onClick = onContents,
        enabled = hasContents,
    )
    ReaderBarButton(
        icon = Icons.Rounded.FormatSize,
        description = stringResource(R.string.reading_page),
        onClick = onStyle,
    )
    bookmark()
    readAloud()
    ReaderBarButton(
        icon = Icons.Rounded.KeyboardDoubleArrowDown,
        description =
            stringResource(if (isAutoScrolling) R.string.auto_scroll_stop else R.string.auto_scroll),
        onClick = onAutoScroll,
        checked = isAutoScrolling,
    )
}
