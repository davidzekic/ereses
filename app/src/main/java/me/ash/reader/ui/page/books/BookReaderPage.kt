package me.ash.reader.ui.page.books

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
import androidx.activity.compose.BackHandler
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
import me.ash.reader.infrastructure.preference.LocalReadingTextHorizontalPadding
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun BookReaderPage(
    bookId: String,
    onBack: () -> Unit,
    stylePage: @Composable () -> Unit,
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
    LaunchedEffect(chapter?.jump) { chrome = true }
    val scrollDirection = rememberScrollDirection(remember { { back: Boolean -> chrome = back } })
    SystemBars(visible = chrome || searchVisible)

    ReaderPaletteTheme {
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .nestedScroll(scrollDirection)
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
                        ChapterContent(it, viewModel, onEnd = { chrome = true })
                    }
            }

            // Top bar
            AnimatedVisibility(
                visible = chrome,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
            ) {
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)
                        .height(TopBarHeight)
                        .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BookButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    description = stringResource(R.string.back),
                    onClick = onBack,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book?.title.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (book != null && chapter != null) {
                        Text(
                            text =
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
                                    ?: stringResource(
                                        R.string.chapter_of,
                                        chapter.index + 1,
                                        book.chapters.size,
                                    ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                BookButton(
                    icon = Icons.Rounded.Search,
                    description = stringResource(R.string.search_in_book),
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    content = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = { searchVisible = true },
                )
            }
            }

            if (book != null && chapter != null) {
                AnimatedVisibility(
                    visible = chrome,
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
                    ReadAloudPlayer(viewModel, speakingThis)
                    BookBar(
                        hasPrevious = chapter.index > 0,
                        hasNext = chapter.index < book.chapters.lastIndex,
                        hasContents = book.toc.isNotEmpty(),
                        onPrevious = { viewModel.show(chapter.index - 1) },
                        onContents = { contentsVisible = true },
                        onStyle = { textVisible = true },
                        onNext = { viewModel.show(chapter.index + 1) },
                        readAloud = { ReadAloudButton(viewModel, speakingId, speakingThis) },
                    )
                }
                }
            }

            if (searchVisible && book != null) {
                BackHandler { searchVisible = false }
                val chapterLabel = stringResource(R.string.chapter_number)
                BookSearch(
                    state = search,
                    chapterTitle = { index ->
                        book.toc.getOrNull(currentTocIndex(book.toc, index))?.title
                            ?: chapterLabel.format(index + 1)
                    },
                    onQuery = viewModel::search,
                    onSelect = {
                        searchVisible = false
                        viewModel.show(it.chapter, it.block)
                    },
                    onClose = { searchVisible = false },
                )
            }
        }

        if (textVisible) {
            TextSheet(
                onMore = {
                    textVisible = false
                    styleVisible = true
                },
                onDismiss = { textVisible = false },
            )
        }

        if (contentsVisible && book != null && chapter != null) {
            ContentsSheet(
                toc = book.toc,
                current =
                    currentTocIndex(book.toc, chapter.index, chapter.blocks, viewModel.currentBlock),
                onSelect = {
                    contentsVisible = false
                    viewModel.show(it.chapter, anchor = it.anchor)
                },
                onDismiss = { contentsVisible = false },
            )
        }
    }

    // Outside the reading colors, since this is a settings page.
    if (styleVisible) {
        StyleSheet(onDismiss = { styleVisible = false }, content = stylePage)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChapterContent(
    chapter: ChapterState,
    viewModel: BookReaderViewModel,
    onEnd: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val subheadUpperCase = LocalReadingSubheadUpperCase.current
    val layout = remember(chapter.jump) { ChapterLayout() }
    val listState = remember(chapter.jump) { LazyListState() }
    val top = WindowInsets.statusBarsIgnoringVisibility.asPaddingValues().calculateTopPadding()
    val fontSize = LocalReadingTextFontSize.current
    val spacing = LocalReadingTextLineHeight.current
    val margin = LocalReadingTextHorizontalPadding.current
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
                // The way to the next chapter is down there.
                if (!more) onEnd()
            }
    }

    val lineHeight = (fontSize * 1.5f * spacing).sp
    Box(modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.merge(lineHeight = lineHeight)
        ) {
        SelectionContainer {
            LazyColumn(
                state = listState,
                // Room for the top bar, which a place jumped to would otherwise hide behind.
                contentPadding = PaddingValues(top = top + TopBarHeight),
                modifier =
                    Modifier.fillMaxSize()
                        .drawVerticalScrollIndicator(
                            listState,
                            topInset = top + TopBarHeight,
                            bottomInset = bottom + 96.dp,
                        ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val counting = CountingLazyListScope(this)
                val starts = IntArray(chapter.blocks.size)
                chapter.blocks.forEachIndexed { index, block ->
                    starts[index] = counting.count
                    if (block.isTitle) {
                        counting.item {
                            Text(
                                text = block.text,
                                modifier =
                                    Modifier.width(LocalTextContentWidth.current)
                                        .padding(horizontal = margin.dp, vertical = 16.dp),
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
                layout.update(starts)
                counting.item { Spacer(modifier = Modifier.height(bottom + 160.dp)) }
            }
        }
        }
    }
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

@Composable
private fun BookBar(
    hasPrevious: Boolean,
    hasNext: Boolean,
    hasContents: Boolean,
    onPrevious: () -> Unit,
    onContents: () -> Unit,
    onStyle: () -> Unit,
    onNext: () -> Unit,
    readAloud: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        shape = SmoothCornerShape(32.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.height(64.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPrevious, enabled = hasPrevious) {
                Icon(
                    Icons.Rounded.ChevronLeft,
                    contentDescription = stringResource(R.string.previous_chapter),
                )
            }
            IconButton(onClick = onContents, enabled = hasContents) {
                Icon(
                    Icons.AutoMirrored.Rounded.FormatListBulleted,
                    contentDescription = stringResource(R.string.contents),
                )
            }
            IconButton(onClick = onStyle) {
                Icon(
                    Icons.Rounded.FormatSize,
                    contentDescription = stringResource(R.string.reading_page),
                )
            }
            readAloud()
            IconButton(onClick = onNext, enabled = hasNext) {
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = stringResource(R.string.next_chapter),
                )
            }
        }
    }
}
