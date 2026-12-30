package me.ash.reader.ui.page.home.reading

import me.ash.reader.ui.page.reader.AutoScrollBar
import me.ash.reader.ui.page.reader.AutoScroll
import me.ash.reader.ui.component.webview.PageFind
import me.ash.reader.infrastructure.preference.ReadingAutoScrollSpeedPreference
import me.ash.reader.infrastructure.preference.LocalReadingAutoScrollSpeed
import me.ash.reader.infrastructure.preference.ReadingRendererPreference
import me.ash.reader.infrastructure.preference.LocalReadingRenderer
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.runtime.mutableIntStateOf
import androidx.activity.compose.BackHandler
import me.ash.reader.ui.page.books.StyleSheet
import me.ash.reader.ui.page.reader.StylePanel
import me.ash.reader.ui.page.reader.onPageTap
import me.ash.reader.infrastructure.preference.LocalReadingTextFontSize
import android.app.Activity
import me.ash.reader.infrastructure.preference.LocalDarkTheme
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import me.ash.reader.ui.page.reader.SidePanel
import me.ash.reader.ui.page.reader.ReaderTopBar
import me.ash.reader.ui.page.reader.ReaderSideButtons
import me.ash.reader.ui.page.reader.ReaderRail
import me.ash.reader.ui.page.reader.ReaderBar
import me.ash.reader.ui.page.reader.ReaderActionButton
import me.ash.reader.ui.page.books.rememberHideOnScroll
import me.ash.reader.ui.page.books.TextSheet
import me.ash.reader.ui.page.books.TextSettings
import me.ash.reader.ui.page.books.SystemBars
import me.ash.reader.infrastructure.preference.LocalSharedContent
import me.ash.reader.ui.component.reader.isLandscape
import me.ash.reader.ui.component.reader.LocalTextContentWidth
import me.ash.reader.ui.component.base.TopBarHeight
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.AnimatedVisibility
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import me.ash.reader.infrastructure.preference.LocalReadingKeepScreenOn
import me.ash.reader.ui.component.reader.ReaderPaletteTheme
import me.ash.reader.ui.component.reader.readerColors
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.ui.page.home.reading.tts.TtsPlayer
import me.ash.reader.infrastructure.preference.LocalPullToSwitchArticle
import me.ash.reader.infrastructure.preference.LocalReadingAutoHideToolbar
import me.ash.reader.infrastructure.preference.LocalReadingBoldCharacters
import me.ash.reader.infrastructure.preference.LocalReadingTextLineHeight
import me.ash.reader.infrastructure.preference.not
import me.ash.reader.ui.ext.collectAsStateValue
import me.ash.reader.ui.ext.showToast
import me.ash.reader.ui.page.adaptive.ArticleListReaderViewModel
import me.ash.reader.ui.page.adaptive.NavigationAction
import me.ash.reader.ui.page.adaptive.ReaderState
import me.ash.reader.ui.page.home.reading.tts.TtsButton

private const val UPWARD = 1
private const val DOWNWARD = -1

@OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalMaterialApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun ReadingPage(
    //    navController: NavHostController,
    viewModel: ArticleListReaderViewModel,
    navigationAction: NavigationAction,
    onLoadArticle: (String, Int) -> Unit,
    onNavAction: (NavigationAction) -> Unit,
    // The same settings, to be shown beside the text on a wide screen.
    stylePage: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val isPullToSwitchArticleEnabled = LocalPullToSwitchArticle.current.value
    val readingUiState = viewModel.readingUiState.collectAsStateValue()
    val readerState = viewModel.readerStateStateFlow.collectAsStateValue()
    val boldCharacters = LocalReadingBoldCharacters.current
    val coroutineScope = rememberCoroutineScope()

    // Reading on clears the screen; a tap, or another article, brings everything back.
    var chrome by remember(readerState.articleId) { mutableStateOf(true) }
    // Held upright, going back through the text also brings the controls; on its side only a tap does.
    val onItsSide = isLandscape()
    val hideOnScroll =
        rememberHideOnScroll(
            onReadOn = remember(readerState.articleId) { { chrome = false } },
            onReadBack =
                remember(readerState.articleId, onItsSide) { { if (!onItsSide) chrome = true } },
        )
    var showFullScreenImageViewer by remember { mutableStateOf(false) }

    var currentImageData by remember { mutableStateOf(ImageData()) }

    val isShowToolBar = chrome || !LocalReadingAutoHideToolbar.current.value
    // Beside the list the article is laid out as when upright.
    val landscape = onItsSide && navigationAction != NavigationAction.HideList
    var textVisible by rememberSaveable { mutableStateOf(false) }
    // Saved, so it is still open after coming back from one of its own pages.
    var styleVisible by rememberSaveable { mutableStateOf(false) }
    val sharedContent = LocalSharedContent.current
    val top = WindowInsets.statusBarsIgnoringVisibility.asPaddingValues().calculateTopPadding()
    val bottom =
        WindowInsets.navigationBarsIgnoringVisibility.asPaddingValues().calculateBottomPadding()
    val paddings = PaddingValues(top = top, bottom = bottom)
    val textWidth =
        if (landscape) LocalConfiguration.current.screenWidthDp.dp
        else LocalTextContentWidth.current

    var showTopDivider by remember { mutableStateOf(false) }

    //    LaunchedEffect(readerState.listIndex) {
    //        readerState.listIndex?.let {
    //            navController.previousBackStackEntry?.savedStateHandle?.set("articleIndex", it)
    //        }
    //    }

    var bringToTop by remember { mutableStateOf(false) }

    val renderer = LocalReadingRenderer.current
    val autoScrollSpeed = LocalReadingAutoScrollSpeed.current
    var autoScrolling by remember(readerState.articleId) { mutableStateOf(false) }
    var searching by remember(readerState.articleId) { mutableStateOf(false) }
    var query by remember(readerState.articleId) { mutableStateOf("") }
    var match by remember(readerState.articleId) { mutableIntStateOf(0) }
    var matches by remember(readerState.articleId) { mutableIntStateOf(0) }
    fun endSearch() {
        searching = false
        query = ""
        match = 0
        matches = 0
    }
    // A tap on the page first puts a search away, and only then brings the controls.
    fun tapped() {
        if (searching) endSearch() else chrome = !chrome
    }

    // One box, so that what is beside the reading colors lies over the article, not after it.
    Box(Modifier.fillMaxSize()) {
        ReaderPaletteTheme {
            ReaderWindowEffects()
            // Beside the list the bars stay, since the list is there to be used.
            if (readerState.articleId != null && navigationAction == NavigationAction.Close) {
                SystemBars(visible = isShowToolBar || searching)
            }
            val backIcon =
                when (navigationAction) {
                    NavigationAction.Close -> Icons.AutoMirrored.Rounded.ArrowBack
                    NavigationAction.HideList -> Icons.AutoMirrored.Rounded.MenuOpen
                    NavigationAction.ExpandList -> Icons.Rounded.Menu
                }
            val backDescription =
                when (navigationAction) {
                    NavigationAction.Close -> stringResource(R.string.back)
                    NavigationAction.HideList -> "Hide list"
                    NavigationAction.ExpandList -> "Expand list"
                }
            val menu: @Composable () -> Unit = {
                ArticleMenu(
                    isUnread = readingUiState.isUnread,
                    isStarred = readingUiState.isStarred,
                    isReadLater = readingUiState.isReadLater,
                    onUnread = { viewModel.updateReadStatus(it) },
                    onStarred = { viewModel.updateStarredStatus(it) },
                    onReadLater = { saved ->
                        readerState.articleId?.let { viewModel.updateReadLaterStatus(it, saved) }
                    },
                )
            }
            val share: @Composable () -> Unit = {
                ReaderActionButton(
                    icon = Icons.Outlined.Share,
                    description = stringResource(R.string.share),
                    onClick = {
                        sharedContent.share(context, readerState.title, readerState.link)
                    },
                )
            }
                    Box(
                        modifier =
                            Modifier.fillMaxSize()
                                .background(MaterialTheme.colorScheme.surface)
                                .nestedScroll(hideOnScroll)
                    ) {
                        // Beside the list the status bar never leaves, so the text passes under a strip.
                        if (navigationAction != NavigationAction.Close) {
                            Box(
                                Modifier.zIndex(.5f)
                                    .fillMaxWidth()
                                    .height(top)
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                        }

                        if (readerState.articleId != null && !landscape && !searching) {
                            AnimatedVisibility(
                                visible = isShowToolBar,
                                modifier = Modifier.zIndex(1f),
                                enter = slideInVertically { -it } + fadeIn(),
                                exit = slideOutVertically { -it } + fadeOut(),
                            ) {
                                ReaderTopBar(
                                    title = readerState.feedName,
                                    place = readerState.title,
                                    scrolled = showTopDivider,
                                    onBack = { onNavAction(navigationAction) },
                                    backIcon = backIcon,
                                    backDescription = backDescription,
                                    onClick = { bringToTop = true },
                                    action = {
                                        share()
                                        menu()
                                    },
                                )
                            }
                        }
                        if (searching) {
                            BackHandler { endSearch() }
                            Box(Modifier.zIndex(1f)) {
                                ArticleSearchBar(
                                    query = query,
                                    current = match,
                                    count = matches,
                                    onQuery = {
                                        query = it
                                        match = 0
                                    },
                                    onPrevious = { match = (match - 1 + matches) % matches },
                                    onNext = { match = (match + 1) % matches },
                                    onClose = { endSearch() },
                                )
                            }
                        }

                        val isNextArticleAvailable = readerState.nextArticle != null
                        val isPreviousArticleAvailable = readerState.previousArticle != null

                        if (readerState.articleId != null) {
                            // Content
                            AnimatedContent(
                                targetState = readerState,
                                contentKey = {
                                    it.articleId to (it.content is ReaderState.FullContent || it.content is ReaderState.Error)
                                },
                                transitionSpec = {
                                    val direction =
                                        when {
                                            initialState.nextArticle?.articleId == targetState.articleId ->
                                                UPWARD
                                            initialState.previousArticle?.articleId ==
                                                targetState.articleId -> DOWNWARD
                                            initialState.articleId == targetState.articleId -> {
                                                when (targetState.content) {
                                                    is ReaderState.Description -> DOWNWARD
                                                    else -> UPWARD
                                                }
                                            }

                                            else -> UPWARD
                                        }
                                    val exit = 100
                                    val enter = exit * 2
                                    (slideInVertically(
                                        initialOffsetY = { (it * 0.2f * direction).toInt() },
                                        animationSpec =
                                            spring(
                                                dampingRatio = .9f,
                                                stiffness = Spring.StiffnessLow,
                                                visibilityThreshold = IntOffset.VisibilityThreshold,
                                            ),
                                    ) +
                                        fadeIn(
                                            tween(
                                                delayMillis = exit,
                                                durationMillis = enter,
                                                easing = LinearOutSlowInEasing,
                                            )
                                        )) togetherWith
                                        (slideOutVertically(
                                            targetOffsetY = { (it * -0.2f * direction).toInt() },
                                            animationSpec =
                                                spring(
                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                    stiffness = Spring.StiffnessLow,
                                                    visibilityThreshold = IntOffset.VisibilityThreshold,
                                                ),
                                        ) +
                                            fadeOut(
                                                tween(durationMillis = exit, easing = FastOutLinearInEasing)
                                            ))
                                },
                                label = "",
                            ) {
                                it.run {
                                        val state =
                                            rememberPullToLoadState(
                                                key = content,
                                                onLoadNext =
                                                    if (isNextArticleAvailable) {
                                                        {
                                                            val (id, index) = readerState.nextArticle
                                                            onLoadArticle(id, index)
                                                        }
                                                    } else null,
                                                onLoadPrevious =
                                                    if (isPreviousArticleAvailable) {
                                                        {
                                                            val (id, index) = readerState.previousArticle
                                                            onLoadArticle(id, index)
                                                        }
                                                    } else null,
                                            )

                                        val listState =
                                            rememberSaveable(
                                                inputs = arrayOf(content),
                                                saver = LazyListState.Saver,
                                            ) {
                                                LazyListState()
                                            }

                                        val scrollState = rememberScrollState()

                                        val scope = rememberCoroutineScope()

                                        // The page going out of sight must not move.
                                        val current = articleId == readerState.articleId
                                        AutoScroll(
                                            state =
                                                if (renderer == ReadingRendererPreference.WebView)
                                                    scrollState
                                                else listState,
                                            running =
                                                current && autoScrolling && !textVisible &&
                                                    !styleVisible && !searching,
                                            speed = autoScrollSpeed,
                                            onEnd = { autoScrolling = false },
                                        )
                                        val viewport = LocalWindowInfo.current.containerSize.height

                                        LaunchedEffect(bringToTop) {
                                            if (bringToTop) {
                                                scope
                                                    .launch {
                                                        if (scrollState.value != 0) {
                                                            scrollState.animateScrollTo(0)
                                                        } else if (listState.firstVisibleItemIndex != 0) {
                                                            listState.animateScrollToItem(0)
                                                        }
                                                    }
                                                    .invokeOnCompletion { bringToTop = false }
                                            }
                                        }

                                        showTopDivider =
                                            snapshotFlow {
                                                    scrollState.value >= 120 ||
                                                        listState.firstVisibleItemIndex != 0
                                                }
                                                .collectAsStateValue(initial = false)

                                        CompositionLocalProvider(
                                            LocalTextContentWidth provides textWidth,
                                            LocalTextStyle provides
                                                LocalTextStyle.current.merge(
                                                    lineHeight =
                                                        (LocalReadingTextFontSize.current *
                                                                1.5f *
                                                                LocalReadingTextLineHeight.current)
                                                            .sp
                                                )
                                        ) {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Content(
                                                    modifier =
                                                        Modifier.pullToLoad(
                                                                state = state,
                                                                onScroll = {},
                                                                enabled = isPullToSwitchArticleEnabled,
                                                            )
                                                            .onPageTap { tapped() }
                                                            .windowInsetsPadding(
                                                                WindowInsets.displayCutout.only(
                                                                    WindowInsetsSides.Horizontal
                                                                )
                                                            ),
                                                    topBarHeight =
                                                        if (landscape) 8.dp else TopBarHeight,
                                                    contentPadding = paddings,
                                                    content = content.text ?: "",
                                                    feedName = feedName,
                                                    title = title.toString(),
                                                    author = author,
                                                    subtitle = subtitle,
                                                    link = link,
                                                    publishedDate = publishedDate,
                                                    isLoading = content is ReaderState.Loading,
                                                    scrollState = scrollState,
                                                    listState = listState,
                                                    // The web page hears its own taps.
                                                    onTap = { tapped() },
                                                    find =
                                                        if (searching && current)
                                                            PageFind(query, match)
                                                        else null,
                                                    onFound = { count, y ->
                                                        matches = count
                                                        if (count > 0) scope.launch {
                                                            // A third down, clear of the bar.
                                                            scrollState.animateScrollTo(
                                                                (y - viewport / 3f).toInt()
                                                                    .coerceAtLeast(0)
                                                            )
                                                        }
                                                    },
                                                    onImageClick = { imgUrl, altText ->
                                                        currentImageData = ImageData(imgUrl, altText)
                                                        showFullScreenImageViewer = true
                                                    },
                                                )
                                                PullToLoadIndicator(
                                                    state = state,
                                                    canLoadPrevious = isPreviousArticleAvailable,
                                                    canLoadNext = isNextArticleAvailable,
                                                )
                                            }
                                        }
                                    }
                            }
                        }
                        if (readerState.articleId != null) {
                            val speech = viewModel.textToSpeechManager.stateFlow.collectAsStateValue()
                            val speakingId =
                                viewModel.textToSpeechManager.articleIdFlow.collectAsStateValue()
                            val buttons: @Composable () -> Unit = {
                                ArticleButtons(
                                    isFullContent =
                                        readerState.content is ReaderState.FullContent ||
                                            readerState.content is ReaderState.Error,
                                    isAutoScrolling = autoScrolling,
                                    onFullContent = {
                                        if (it) viewModel.renderFullContent()
                                        else viewModel.renderDescriptionContent()
                                    },
                                    onStyle = { textVisible = true },
                                    onSearch =
                                        if (renderer == ReadingRendererPreference.WebView) {
                                            { searching = true }
                                        } else null,
                                    onAutoScroll = {
                                        autoScrolling = !autoScrolling
                                    },
                                    ttsButton = {
                                            TtsButton(
                                                onClick = {
                                                    when (it) {
                                                        TextToSpeechManager.State.Error -> {
                                                            context.showToast("TextToSpeech initialization failed")
                                                        }

                                                        TextToSpeechManager.State.Idle -> {
                                                            viewModel.textToSpeechManager.readHtml(
                                                                readerState.content.text ?: "",
                                                                readerState.articleId,
                                                            )
                                                        }

                                                        is TextToSpeechManager.State.Reading -> {
                                                            viewModel.textToSpeechManager.pause()
                                                        }

                                                        is TextToSpeechManager.State.Paused -> {
                                                            viewModel.textToSpeechManager.resume()
                                                        }

                                                        TextToSpeechManager.State.Preparing -> {
                                                            /* no-op */
                                                        }
                                                    }
                                                },
                                                state = run {
                                                    val speech =
                                                        viewModel.textToSpeechManager.stateFlow
                                                            .collectAsStateValue()
                                                    val speakingId =
                                                        viewModel.textToSpeechManager.articleIdFlow
                                                            .collectAsStateValue()
                                                    // Another article being read is not this one's to pause.
                                                    if (speakingId == null || speakingId == readerState.articleId)
                                                        speech
                                                    else TextToSpeechManager.State.Idle
                                                },
                                            )
                                    },
                                )
                            }
                            val player: @Composable () -> Unit = {
                                TtsPlayer(
                                    // Another article's reading has no player here.
                                    state =
                                        if (speakingId == readerState.articleId) speech
                                        else TextToSpeechManager.State.Idle,
                                    rate = viewModel.textToSpeechManager.rateFlow.collectAsStateValue(),
                                    onSeek = { viewModel.textToSpeechManager.seekTo(it) },
                                    onRate = { viewModel.textToSpeechManager.setRate(it) },
                                    onPause = { viewModel.textToSpeechManager.pause() },
                                    onResume = { viewModel.textToSpeechManager.resume() },
                                    onSkip = { viewModel.textToSpeechManager.skip(it) },
                                    onStop = { viewModel.textToSpeechManager.stop() },
                                )
                            }

                            if (landscape && !searching) {
                                ReaderSideButtons(
                                    visible = isShowToolBar,
                                    title = readerState.feedName,
                                    place = readerState.title,
                                    onBack = { onNavAction(navigationAction) },
                                    backIcon = backIcon,
                                    backDescription = backDescription,
                                    onClick = { bringToTop = true },
                                    action = {
                                        share()
                                        menu()
                                    },
                                )
                                AnimatedVisibility(
                                    visible = isShowToolBar,
                                    modifier = Modifier.align(Alignment.CenterEnd).zIndex(1f),
                                    enter = slideInHorizontally { it } + fadeIn(),
                                    exit = slideOutHorizontally { it } + fadeOut(),
                                ) {
                                    ReaderRail { buttons() }
                                }
                            }
                            AnimatedVisibility(
                                visible = isShowToolBar && !searching,
                                modifier = Modifier.align(Alignment.BottomCenter).zIndex(1f),
                                enter = slideInVertically { it } + fadeIn(),
                                exit = slideOutVertically { it } + fadeOut(),
                            ) {
                                Column(
                                    modifier =
                                        Modifier.windowInsetsPadding(
                                                WindowInsets.navigationBarsIgnoringVisibility
                                            )
                                            .padding(bottom = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (autoScrolling) {
                                        AutoScrollBar(
                                            speed = autoScrollSpeed,
                                            onSpeed = {
                                                ReadingAutoScrollSpeedPreference.put(
                                                    context, coroutineScope, it)
                                            },
                                            onStop = { autoScrolling = false },
                                        )
                                    }
                                    player()
                                    if (!landscape) ReaderBar { buttons() }
                                }
                            }
                        }

                        if (onItsSide) {
                            Box(Modifier.fillMaxSize().zIndex(2f)) {
                                SidePanel(
                                    visible = textVisible,
                                    onDismiss = { textVisible = false },
                                    scrim = Color.Transparent,
                                ) {
                                    Column(
                                        Modifier.verticalScroll(rememberScrollState())
                                            .padding(top = 16.dp)
                                    ) {
                                        TextSettings(
                                            onMore = {
                                                textVisible = false
                                                styleVisible = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
            if (textVisible && !onItsSide) {
                TextSheet(
                    onMore = {
                        textVisible = false
                        styleVisible = true
                    },
                    onDismiss = { textVisible = false },
                )
            }
            if (showFullScreenImageViewer) {

                ReaderImageViewer(
                    imageData = currentImageData,
                    onDownloadImage = {
                        viewModel.downloadImage(
                            it,
                            onSuccess = { context.showToast(context.getString(R.string.image_saved)) },
                            onFailure = {
                                // FIXME: crash the app for error report
                                th ->
                                throw th
                            },
                        )
                    },
                    onDismissRequest = { showFullScreenImageViewer = false },
                )
            }
        }

        // Outside the reading colors, since this is a settings page.
        if (onItsSide) {
            StylePanel(
                visible = styleVisible,
                onDismiss = { styleVisible = false },
                content = stylePage,
            )
        } else if (styleVisible) {
            StyleSheet(onDismiss = { styleVisible = false }, content = stylePage)
        }
    }
}

/** Keeps the screen awake if asked to, and keeps status bar icons readable on the reader palette. */
@Composable
private fun ReaderWindowEffects() {
    val view = LocalView.current
    val keepScreenOn = LocalReadingKeepScreenOn.current
    DisposableEffect(view, keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    val background = readerColors()?.first ?: return
    val light = background.luminance() > .4f
    // The rest of the app follows its own theme. Reading the old value back is no good: right
    // after a rotation the window does not report it yet.
    val darkTheme = LocalDarkTheme.current.isDarkTheme()
    DisposableEffect(view, light, darkTheme) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = light
        onDispose { controller?.isAppearanceLightStatusBars = !darkTheme }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
