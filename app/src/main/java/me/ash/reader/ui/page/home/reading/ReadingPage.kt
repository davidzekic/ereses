package me.ash.reader.ui.page.home.reading

import me.ash.reader.infrastructure.preference.LocalReadingTextFontSize
import android.app.Activity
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
import androidx.compose.material3.Scaffold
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
import kotlin.math.abs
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

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterialApi::class)
@Composable
fun ReadingPage(
    //    navController: NavHostController,
    viewModel: ArticleListReaderViewModel,
    navigationAction: NavigationAction,
    onLoadArticle: (String, Int) -> Unit,
    onNavAction: (NavigationAction) -> Unit,
    onNavigateToStylePage: () -> Unit,
) {
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val isPullToSwitchArticleEnabled = LocalPullToSwitchArticle.current.value
    val readingUiState = viewModel.readingUiState.collectAsStateValue()
    val readerState = viewModel.readerStateStateFlow.collectAsStateValue()
    val boldCharacters = LocalReadingBoldCharacters.current
    val coroutineScope = rememberCoroutineScope()

    var isReaderScrollingDown by remember { mutableStateOf(false) }
    var showFullScreenImageViewer by remember { mutableStateOf(false) }

    var currentImageData by remember { mutableStateOf(ImageData()) }

    val isShowToolBar =
        if (LocalReadingAutoHideToolbar.current.value) {
            readerState.articleId != null && !isReaderScrollingDown
        } else {
            true
        }

    var showTopDivider by remember { mutableStateOf(false) }

    //    LaunchedEffect(readerState.listIndex) {
    //        readerState.listIndex?.let {
    //            navController.previousBackStackEntry?.savedStateHandle?.set("articleIndex", it)
    //        }
    //    }

    var bringToTop by remember { mutableStateOf(false) }

    ReaderPaletteTheme {
        ReaderWindowEffects()
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            content = { paddings ->
                Box(modifier = Modifier.fillMaxSize()) {
                    if (readerState.articleId != null) {
                        TopBar(
                            isShow = isShowToolBar,
                            isScrolled = showTopDivider,
                            title = readerState.title,
                            link = readerState.link,
                            onClick = { bringToTop = true },
                            navigationAction = navigationAction,
                            onNavButtonClick = onNavAction,
                            onNavigateToStylePage = onNavigateToStylePage,
                        )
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
                                                        onScroll = { f ->
                                                            if (abs(f) > 2f)
                                                                isReaderScrollingDown = f < 0f
                                                        },
                                                        enabled = isPullToSwitchArticleEnabled,
                                                    ),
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
                    // Bottom Bar
                    if (readerState.articleId != null) {
                        BottomBar(
                            isShow = isShowToolBar,
                            isUnread = readingUiState.isUnread,
                            isStarred = readingUiState.isStarred,
                            isReadLater = readingUiState.isReadLater,
                            isFullContent =
                                readerState.content is ReaderState.FullContent ||
                                    readerState.content is ReaderState.Error,
                            isBoldCharacters = boldCharacters.value,
                            onUnread = { viewModel.updateReadStatus(it) },
                            onStarred = { viewModel.updateStarredStatus(it) },
                            onReadLater = { saved ->
                                readerState.articleId?.let {
                                    viewModel.updateReadLaterStatus(it, saved)
                                }
                            },
                            onFullContent = {
                                if (it) viewModel.renderFullContent()
                                else viewModel.renderDescriptionContent()
                            },
                            onBoldCharacters = { (!boldCharacters).put(context, coroutineScope) },
                            onReadAloud = {
                                viewModel.textToSpeechManager.readHtml(
                                    readerState.content.text ?: return@BottomBar,
                                    readerState.articleId,
                                )
                            },
                            ttsPlayer = {
                                val speech = viewModel.textToSpeechManager.stateFlow.collectAsStateValue()
                                val speakingId =
                                    viewModel.textToSpeechManager.articleIdFlow.collectAsStateValue()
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
                }
            },
        )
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
    DisposableEffect(view, light) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val before = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = light
        onDispose { before?.let { controller.isAppearanceLightStatusBars = it } }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
