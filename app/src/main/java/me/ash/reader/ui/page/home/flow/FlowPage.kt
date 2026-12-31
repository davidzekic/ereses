package me.ash.reader.ui.page.home.flow

import androidx.compose.ui.platform.LocalDensity
import me.ash.reader.ui.page.home.feeds.drawer.group.GroupOptionViewModel
import me.ash.reader.ui.page.home.feeds.drawer.group.GroupOptionDrawer
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideOutHorizontally
import me.ash.reader.ui.motion.givesWay
import me.ash.reader.ui.motion.backProgress
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.ui.unit.IntOffset
import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.ContentTransform
import me.ash.reader.ui.component.base.AppIconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.core.animateDpAsState
import me.ash.reader.ui.theme.CardRadius
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.displayCutout
import me.ash.reader.ui.component.reader.isPhoneLandscape
import me.ash.reader.ui.component.base.hideOnScroll
import me.ash.reader.ui.component.base.rememberHideOnScrollState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.foundation.layout.Column
import me.ash.reader.domain.model.feed.Feed
import me.ash.reader.ui.page.home.feeds.drawer.feed.FeedOptionDrawer
import me.ash.reader.ui.page.home.feeds.drawer.feed.FeedOptionViewModel
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.domain.data.PagerData
import me.ash.reader.domain.model.article.ArticleFlowItem
import me.ash.reader.domain.model.article.ArticleWithFeed
import me.ash.reader.infrastructure.preference.LocalFlowArticleListDateStickyHeader
import me.ash.reader.infrastructure.preference.LocalFlowArticleListFeedIcon
import me.ash.reader.infrastructure.preference.LocalMarkAsReadOnScroll
import me.ash.reader.infrastructure.preference.LocalOpenLink
import me.ash.reader.infrastructure.preference.LocalOpenLinkSpecificBrowser
import me.ash.reader.infrastructure.preference.LocalSettings
import me.ash.reader.infrastructure.preference.LocalSharedContent
import me.ash.reader.infrastructure.preference.LocalSortUnreadArticles
import me.ash.reader.infrastructure.preference.PullToLoadNextFeedPreference
import me.ash.reader.infrastructure.preference.SortUnreadArticlesPreference
import me.ash.reader.ui.component.base.RYExtensibleVisibility
import me.ash.reader.ui.component.base.RYScaffold
import me.ash.reader.ui.component.base.ScrollWindow
import me.ash.reader.ui.component.scrollbar.drawVerticalScrollIndicator
import me.ash.reader.ui.ext.collectAsStateValue
import me.ash.reader.ui.ext.openURL
import me.ash.reader.ui.page.adaptive.ArticleListReaderViewModel
import me.ash.reader.ui.page.home.reading.PullToLoadDefaults
import me.ash.reader.ui.page.home.reading.PullToLoadDefaults.ContentOffsetMultiple
import me.ash.reader.ui.page.home.reading.PullToLoadState
import me.ash.reader.ui.page.home.reading.pullToLoad
import me.ash.reader.ui.page.home.reading.rememberPullToLoadState

/** The room the filters take at the left: their width and the gap after them. */
private val SideBarWidth = 64.dp

@OptIn(ExperimentalMaterialApi::class, 
    ExperimentalMaterial3Api::class,
    ExperimentalSharedTransitionApi::class,
    ExperimentalMaterialApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun FlowPage(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    isTwoPane: Boolean,
    viewModel: ArticleListReaderViewModel,
    onNavigateUp: () -> Unit,
    navigateToArticle: (String, Int) -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val articleListFeedIcon = LocalFlowArticleListFeedIcon.current
    val articleListDateStickyHeader = LocalFlowArticleListDateStickyHeader.current
    val sharedContent = LocalSharedContent.current
    val markAsReadOnScroll = LocalMarkAsReadOnScroll.current.value
    val context = LocalContext.current

    val openLink = LocalOpenLink.current
    val openLinkSpecificBrowser = LocalOpenLinkSpecificBrowser.current

    val settings = LocalSettings.current
    val pullToSwitchFeed = settings.pullToSwitchFeed

    val flowUiState = viewModel.flowUiState.collectAsStateValue()
    if (flowUiState == null) return

    val pagerData: PagerData = flowUiState.pagerData

    val filterUiState = pagerData.filterState

    val listState = rememberSaveable(pagerData, saver = LazyListState.Saver) { LazyListState(0, 0) }

    // Days whose articles are folded away under their date header.
    var collapsedDates by
        rememberSaveable(
            stateSaver =
                listSaver(save = { it.toList() }, restore = { it.toSet() })
        ) {
            mutableStateOf(emptySet<String>())
        }

    val groupWithFeeds = viewModel.groupWithFeedsFlow.collectAsStateValue()
    val allFeeds = groupWithFeeds.flatMap { it.feeds }
    val selectedFeed =
        filterUiState.feed?.let { feed -> allFeeds.firstOrNull { it.id == feed.id } ?: feed }
    // Whether the current feed was picked from the unscoped list, so "All" leads back there.
    var pickedFromAll by rememberSaveable { mutableStateOf(false) }
    val chipFeeds =
        when {
            filterUiState.group != null ->
                groupWithFeeds.firstOrNull { it.group.id == filterUiState.group.id }?.feeds.orEmpty()

            selectedFeed != null && !pickedFromAll ->
                groupWithFeeds
                    .firstOrNull { it.group.id == selectedFeed.groupId }
                    ?.feeds
                    .orEmpty()

            else -> allFeeds
        }.let { feeds ->
            // Keep the selected feed reachable even when the filter leaves it out of the list.
            if (selectedFeed != null && feeds.none { it.id == selectedFeed.id }) {
                listOf(selectedFeed) + feeds
            } else feeds
        }

    fun selectFeed(feed: Feed?) {
        if (feed?.id == filterUiState.feed?.id) return
        if (filterUiState.feed == null) pickedFromAll = filterUiState.group == null
        val group =
            when {
                feed != null || pickedFromAll -> null
                else -> groupWithFeeds.firstOrNull { it.group.id == selectedFeed?.groupId }?.group
            }
        viewModel.changeFilter(filterUiState.copy(feed = feed, group = group))
    }

    val feedDrawerState =
        rememberModalBottomSheetState(
            initialValue = ModalBottomSheetValue.Hidden,
            skipHalfExpanded = true,
        )
    val feedOptionViewModel: FeedOptionViewModel = hiltViewModel()
    val groupDrawerState =
        rememberModalBottomSheetState(
            initialValue = ModalBottomSheetValue.Hidden,
            skipHalfExpanded = true,
        )
    val groupOptionViewModel: GroupOptionViewModel = hiltViewModel()

    val titleText =
        when {
            filterUiState.group != null -> filterUiState.group.name
            selectedFeed != null -> selectedFeed.name
            else -> filterUiState.filter.toName()
        }

    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    var markAsRead by remember { mutableStateOf(false) }
    var onSearch by rememberSaveable { mutableStateOf(false) }

    var currentPullToLoadState: PullToLoadState? by remember { mutableStateOf(null) }
    var currentLoadAction: LoadAction? by remember { mutableStateOf(null) }

    val settleSpec = remember { spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy) }

    val onToggleStarred: (ArticleWithFeed) -> Unit = remember {
        { article ->
            viewModel.updateStarredStatus(
                articleId = article.article.id,
                isStarred = !article.article.isStarred,
            )
        }
    }

    val onToggleRead: (ArticleWithFeed) -> Unit = remember {
        { articleWithFeed -> viewModel.diffMapHolder.updateDiff(articleWithFeed) }
    }

    val onToggleReadLater: (ArticleWithFeed) -> Unit = remember {
        { article ->
            viewModel.updateReadLaterStatus(
                articleId = article.article.id,
                isReadLater = !article.article.isReadLater,
            )
        }
    }

    val sortByEarliest =
        filterUiState.filter.isUnread() &&
            LocalSortUnreadArticles.current == SortUnreadArticlesPreference.Earliest

    val onMarkAboveAsRead: ((ArticleWithFeed) -> Unit)? =
        remember(sortByEarliest) {
            {
                viewModel.markAsReadFromListByDate(
                    date = it.article.date,
                    isBefore = sortByEarliest,
                )
            }
        }

    val onMarkBelowAsRead: ((ArticleWithFeed) -> Unit)? =
        remember(sortByEarliest) {
            {
                viewModel.markAsReadFromListByDate(
                    date = it.article.date,
                    isBefore = !sortByEarliest,
                )
            }
        }

    val onShare: ((ArticleWithFeed) -> Unit)? = remember {
        { articleWithFeed ->
            with(articleWithFeed.article) { sharedContent.share(context, title, link) }
        }
    }

    LaunchedEffect(onSearch) {
        if (!onSearch) {
            keyboardController?.hide()
            viewModel.inputSearchContent(null)
        }
    }

    val readerState = viewModel.readerStateStateFlow.collectAsStateValue()
    // A phone on its side is short and wide: a low header and the articles two in a row.
    val compact = isPhoneLandscape()
    val columns = if (compact) 2 else 1

    var pagingItems: LazyPagingItems<ArticleFlowItem>? by remember { mutableStateOf(null) }

    if (isTwoPane) {
        LaunchedEffect(readerState) {
            if (readerState.articleId != null) {
                val articleId = readerState.articleId

                val itemList = pagingItems?.itemSnapshotList

                val index =
                    itemList?.indexOfFirst {
                        it is ArticleFlowItem.Article && it.articleWithFeed.article.id == articleId
                    } ?: -1

                if (index != -1) {
                    listState.animateScrollToItem(
                        itemList!!.lazyIndexOf(index, collapsedDates, columns),
                        scrollOffset = -200,
                    )
                }
            }
        }
    } else {
        LaunchedEffect(Unit) {
            if (readerState.articleId != null) {
                val articleId = readerState.articleId

                val itemList = pagingItems?.itemSnapshotList

                val index =
                    itemList?.indexOfFirst {
                        it is ArticleFlowItem.Article && it.articleWithFeed.article.id == articleId
                    } ?: -1

                if (index != -1) {
                    listState.requestScrollToItem(
                        itemList!!.lazyIndexOf(index, collapsedDates, columns),
                        scrollOffset = -400,
                    )
                }
            }
        }
    }

    val isSyncing = viewModel.isSyncingFlow.collectAsStateValue()

    val toggleMarkAsRead: () -> Unit = {
        if (markAsRead) {
            markAsRead = false
        } else {
            scope
                .launch {
                    if (listState.firstVisibleItemIndex != 0) {
                        listState.animateScrollToItem(0)
                    }
                }
                .invokeOnCompletion {
                    markAsRead = true
                    onSearch = false
                }
        }
    }

    val chipsMemory = remember(filterUiState.group?.id) { FeedChipsMemory() }
    val searchBack = backProgress(onSearch) { onSearch = false }
    val markBack = backProgress(markAsRead) { markAsRead = false }
    val bottomBarState = rememberHideOnScrollState()
    // Scrolling to the top from code is not a gesture, so being there brings the bar back too.
    val isAtTop by remember(listState) { derivedStateOf { !listState.canScrollBackward } }
    // The height of [FlowTopBar], where the scrolling starts.
    val topBarContentHeight = if (compact) 64.dp else 72.dp
    val topInset =
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + topBarContentHeight

    val filterBar: @Composable () -> Unit = {
        FlowToolbar(
            modifier =
                with(sharedTransitionScope) {
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState("filterBar"),
                        animatedVisibilityScope = animatedVisibilityScope,
                    )
                },
            filter = filterUiState.filter,
            markAsReadOpen = markAsRead,
            onFilter = {
                if (filterUiState.filter != it) {
                    viewModel.changeFilter(filterUiState.copy(filter = it))
                } else {
                    scope.launch {
                        if (listState.firstVisibleItemIndex != 0) {
                            listState.animateScrollToItem(0)
                        }
                    }
                }
            },
            vertical = compact,
            onMarkAllAsRead =
                if (filterUiState.filter.run { isStarred() || isReadLater() }) null
                else toggleMarkAsRead,
        )
    }
    val sideBar = if (compact) SideBarWidth else 0.dp
    // On its side the search bar gives its height to the list while reading down.
    val topBarAway = compact && bottomBarState.hidden && !isAtTop && !onSearch && !markAsRead
    val listTop by
        animateDpAsState(
            if (topBarAway) topInset - topBarContentHeight else topInset,
            label = "listTop",
        )

    Box(modifier = Modifier.fillMaxSize()) {
        RYScaffold(
            contentBehindTopBar = true,
            topBar = {
                // The bar draws back while a gesture is about to close the search.
                Box(if (onSearch) Modifier.givesWay(searchBack) else Modifier) {
                    FlowTopBar(
                        title = titleText,
                        compact = compact,
                        // The back button stands with the filters, so it stays when the bar leaves.
                        startSpace = sideBar,
                        hidden = topBarAway,
                        searching = onSearch,
                        value = filterUiState.searchContent ?: "",
                        placeholder =
                            when {
                                filterUiState.group != null ->
                                    stringResource(
                                        R.string.search_for_in,
                                        filterUiState.filter.toName(),
                                        filterUiState.group.name,
                                    )

                                filterUiState.feed != null ->
                                    stringResource(
                                        R.string.search_for_in,
                                        filterUiState.filter.toName(),
                                        filterUiState.feed.name,
                                    )

                                else ->
                                    stringResource(
                                        R.string.search_for,
                                        filterUiState.filter.toName(),
                                    )
                            },
                        focusRequester = focusRequester,
                        onBack = if (isTwoPane || compact) null else onNavigateUp,
                        onTitleClick = { scope.launch { listState.animateScrollToItem(0) } },
                        onOpenSearch = {
                            scope
                                .launch {
                                    if (listState.firstVisibleItemIndex != 0) {
                                        listState.animateScrollToItem(0)
                                    }
                                }
                                .invokeOnCompletion {
                                    scope.launch {
                                        onSearch = true
                                        markAsRead = false
                                        delay(100)
                                        focusRequester.requestFocus()
                                    }
                                }
                        },
                        onValueChange = { viewModel.inputSearchContent(it) },
                        onCloseSearch = {
                            onSearch = false
                            viewModel.inputSearchContent(null)
                        },
                        menu = {
                            val menuFeed = feedOptionViewModel.feedOptionUiState
                                .collectAsStateValue()
                                .feed
                                ?.takeIf { it.id == filterUiState.feed?.id }
                            val group = filterUiState.group
                            val feed = filterUiState.feed
                            FlowMenu(
                                feed = menuFeed,
                                onOpen = {
                                    feed?.let { scope.launch { feedOptionViewModel.fetchFeed(it.id) } }
                                },
                                onRefresh = { viewModel.sync() },
                                onMarkAllAsRead =
                                    if (
                                        filterUiState.filter.run { isStarred() || isReadLater() }
                                    ) null
                                    else toggleMarkAsRead,
                                onToggleFullContent =
                                    feedOptionViewModel::changeParseFullContentPreset,
                                onToggleBrowser = feedOptionViewModel::changeOpenInBrowserPreset,
                                onToggleNotification =
                                    feedOptionViewModel::changeAllowNotificationPreset,
                                onAllOptions =
                                    when {
                                        feed != null -> {
                                            {
                                                scope.launch {
                                                    feedOptionViewModel.fetchFeed(feed.id)
                                                    feedDrawerState.show()
                                                }
                                            }
                                        }
                                        group != null -> {
                                            {
                                                groupOptionViewModel.fetchGroup(group.id)
                                                scope.launch { groupDrawerState.show() }
                                            }
                                        }
                                        else -> null
                                    },
                            )
                        },
                    )
                }
            },
            content = {
                RYExtensibleVisibility(
                    markAsRead,
                    modifier =
                        Modifier.padding(top = topInset, start = sideBar).givesWay(markBack),
                ) {
                    MarkAsReadBar {
                        markAsRead = false
                        viewModel.updateReadStatus(
                            groupId = filterUiState.group?.id,
                            feedId = filterUiState.feed?.id,
                            articleId = null,
                            conditions = it,
                            isUnread = false,
                        )
                    }
                }
                // Both lists are on the move along the way the filters are laid out, down the side
                // or across the bottom: the old one goes a short way out as the new one comes in,
                // close enough behind that the screen is never left empty.
                val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
                val change: (Int, Boolean) -> ContentTransform = { sign, upright ->
                    val enter =
                        fadeIn(tween(230, delayMillis = 70)) +
                            if (upright) slideInVertically(spatial) { sign * it / 14 }
                            else slideInHorizontally(spatial) { sign * it / 8 }
                    val exit =
                        fadeOut(tween(90)) +
                            if (upright) slideOutVertically(tween(90)) { -sign * it / 20 }
                            else slideOutHorizontally(tween(90)) { -sign * it / 12 }
                    enter togetherWith exit
                }
                // A layout of its own for the chips to stand still in: in the app's, they would
                // also be lifted above the page while it is being left.
                SharedTransitionLayout {
                    val chipsLayout = this
                    AnimatedContent(
                        targetState = flowUiState,
                        contentKey = { it.pagerData.filterState.copy(searchContent = null) },
                        transitionSpec = {
                            val targetFilter = targetState.pagerData.filterState
                            val initialFilter = initialState.pagerData.filterState

                            if (targetFilter.filter.index != initialFilter.filter.index) {
                                change(
                                    if (targetFilter.filter.index > initialFilter.filter.index) 1 else -1,
                                    compact,
                                )
                            } else if (
                                targetFilter.group != initialFilter.group ||
                                    targetFilter.feed != initialFilter.feed
                            ) {
                                change(1, true)
                            } else {
                                EnterTransition.None togetherWith ExitTransition.None
                            }
                        },
                    ) { flowUiState ->
                        val pager = flowUiState.pagerData.pager
                        val filterState = flowUiState.pagerData.filterState
                        val pagingItems = pager.collectAsLazyPagingItems().also { pagingItems = it }

                        if (markAsReadOnScroll && filterState.filter.isUnread()) {
                            LaunchedEffect(listState.isScrollInProgress) {
                                if (!listState.isScrollInProgress) {
                                    val firstItemKey =
                                        listState.layoutInfo.visibleItemsInfo
                                            .firstOrNull { it.contentType == CONTENT_TYPE_ARTICLE }
                                            ?.key
                                    val items = mutableListOf<ArticleWithFeed>()
                                    var found = false
                                    var collapsed = false
                                    val itemCount = pagingItems.itemCount
                                    for (index in 0 until itemCount) {
                                        pagingItems.peek(index).let {
                                            if (it is ArticleFlowItem.Date) {
                                                collapsed = it.date in collapsedDates
                                            }
                                            if (it is ArticleFlowItem.Article) {
                                                if (it.articleWithFeed.article.id == firstItemKey) {
                                                    found = true
                                                    break
                                                }
                                                if (!collapsed) items.add(it.articleWithFeed)
                                            }
                                        }
                                    }
                                    if (items.isNotEmpty() && found) {
                                        viewModel.diffMapHolder.updateDiff(
                                            articleWithFeed = items.toTypedArray(),
                                            isUnread = false,
                                        )
                                    }
                                }
                            }
                        }

                        // Only composing an item makes paging load more, and the dated list composes
                        // from a snapshot, so ask for the last loaded one when the end comes near.
                        LaunchedEffect(pagingItems, listState) {
                            snapshotFlow {
                                    val info = listState.layoutInfo
                                    val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
                                    if (last >= info.totalItemsCount - 25) pagingItems.itemCount else 0
                                }
                                .collect { if (it > 0) pagingItems[it - 1] }
                        }

                        val listState = remember(pager) { listState }

                        val isSyncing by rememberUpdatedState(isSyncing)

                        LaunchedEffect(pagingItems) {
                            snapshotFlow { pagingItems.loadState.isIdle }
                                .collect {
                                    if (isSyncing) {
                                        listState.scrollToItem(0)
                                    }
                                }
                        }

                        val loadAction =
                            remember(pager, flowUiState, pullToSwitchFeed) {
                                    when (pullToSwitchFeed) {
                                        PullToLoadNextFeedPreference.None -> null
                                        else -> {
                                            when {
                                                flowUiState.nextFilterState != null ->
                                                    LoadAction.NextFeed.fromFilterState(
                                                        flowUiState.nextFilterState
                                                    )

                                                filterState.filter.isUnread() &&
                                                    pullToSwitchFeed ==
                                                        PullToLoadNextFeedPreference
                                                            .MarkAsReadAndLoadNextFeed ->
                                                    LoadAction.MarkAllAsRead

                                                else -> null
                                            }
                                        }
                                    }
                                }
                                .also { currentLoadAction = it }

                        val onLoadNext: (() -> Unit)? =
                            when (loadAction) {
                                is LoadAction.NextFeed -> viewModel::loadNextFeedOrGroup
                                LoadAction.MarkAllAsRead -> {
                                    {
                                        viewModel.markAllAsRead()
                                        currentPullToLoadState?.animateDistanceTo(
                                            targetValue = 0f,
                                            animationSpec = settleSpec,
                                        )
                                    }
                                }

                                else -> null
                            }

                        val onPullToSync: (() -> Unit)? =
                            if (isSyncing) null
                            else {
                                {
                                    viewModel.sync()
                                    currentPullToLoadState?.animateDistanceTo(
                                        targetValue = 0f,
                                        animationSpec = settleSpec,
                                    )
                                }
                            }

                        val pullToLoadState =
                            rememberPullToLoadState(
                                    key = pager,
                                    onLoadNext = onLoadNext,
                                    onLoadPrevious = onPullToSync,
                                    loadThreshold = PullToLoadDefaults.loadThreshold(.1f),
                                )
                                .also { currentPullToLoadState = it }

                        val cornerScroll = with(LocalDensity.current) { CardRadius.toPx() }

                        ScrollWindow(
                            color = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                            modifier =
                                Modifier.fillMaxSize()
                                    // The mark-as-read bar already sits below the top bar.
                                    .padding(top = if (markAsRead) 0.dp else listTop, start = sideBar),
                            // Tighter on its side, or the corners would bite into the chips.
                            radius = if (compact) 20.dp else CardRadius,
                            // Nothing has left the window while the list is at its top, and the
                            // filters standing there must not be cut; the corners grow in with it.
                            rounding = {
                                if (listState.firstVisibleItemIndex > 0) 1f
                                else listState.firstVisibleItemScrollOffset / cornerScroll
                            },
                        ) {
                            LazyColumn(
                                modifier =
                                    Modifier.pullToLoad(
                                            state = pullToLoadState,
                                            enabled = true,
                                            contentOffsetY = { fraction ->
                                                if (fraction > 0f) {
                                                    (fraction * ContentOffsetMultiple * 1.5f)
                                                        .dp
                                                        .roundToPx()
                                                } else {
                                                    (fraction * ContentOffsetMultiple * 2f)
                                                        .dp
                                                        .roundToPx()
                                                }
                                            },
                                            onScroll = {
                                                if (it < -10f) {
                                                    markAsRead = false
                                                }
                                            },
                                        )
                                        .nestedScroll(bottomBarState.connection)
                                        .fillMaxSize()
                                        .drawVerticalScrollIndicator(
                                            listState,
                                            // Stay clear of the floating bottom bar.
                                            bottomInset =
                                                WindowInsets.navigationBars
                                                    .asPaddingValues()
                                                    .calculateBottomPadding() +
                                                    if (compact) 8.dp else 96.dp,
                                        ),
                                state = listState,
                            ) {
                                if (!onSearch && !markAsRead) item(key = "flowHeroHeader") {
                                    Column {
                                        // Level with the filters at the side.
                                        Spacer(Modifier.height(if (compact) 4.dp else 8.dp))
                                        if (chipFeeds.isNotEmpty()) {
                                            FeedChips(
                                                feeds = chipFeeds,
                                                selectedFeedId = filterUiState.feed?.id,
                                                onSelect = ::selectFeed,
                                                onLongClick = { feed ->
                                                    scope.launch {
                                                        feedOptionViewModel.fetchFeed(feed.id)
                                                        feedDrawerState.show()
                                                    }
                                                },
                                                modifier =
                                                    with(chipsLayout) {
                                                            // Stands still while the list changes.
                                                            Modifier.sharedElement(
                                                                rememberSharedContentState("feedChips"),
                                                                this@AnimatedContent,
                                                            )
                                                        }
                                                        .padding(bottom = if (compact) 0.dp else 16.dp),
                                                clipAtCards = compact,
                                                memory = chipsMemory,
                                            )
                                        }
                                    }
                                }
                                ArticleList(
                                    pagingItems = pagingItems,
                                    diffMap = viewModel.diffMapHolder.diffMap,
                                    isShowFeedIcon = articleListFeedIcon.value,
                                    isShowStickyHeader = articleListDateStickyHeader.value,
                                    isSwipeEnabled = { listState.isScrollInProgress },
                                    onClick = { articleWithFeed, index ->
                                        if (articleWithFeed.feed.isBrowser) {
                                            viewModel.diffMapHolder.updateDiff(
                                                articleWithFeed,
                                                isUnread = false,
                                            )
                                            context.openURL(
                                                articleWithFeed.article.link,
                                                openLink,
                                                openLinkSpecificBrowser,
                                            )
                                        } else {
                                            navigateToArticle(articleWithFeed.article.id, index)
                                        }
                                    },
                                    onToggleStarred = onToggleStarred,
                                    onToggleReadLater = onToggleReadLater,
                                    onToggleRead = onToggleRead,
                                    onMarkAboveAsRead = onMarkAboveAsRead,
                                    onMarkBelowAsRead = onMarkBelowAsRead,
                                    onShare = onShare,
                                    collapsedDates = collapsedDates,
                                    columns = columns,
                                    onToggleDate = { date ->
                                        if (date in collapsedDates) {
                                            collapsedDates = collapsedDates - date
                                        } else {
                                            // Folding the day being read would otherwise leave the
                                            // list somewhere in an older one, so stay on its header.
                                            val header =
                                                listState.layoutInfo.visibleItemsInfo
                                                    .firstOrNull { it.key == date }
                                                    ?.index
                                            if (
                                                header != null &&
                                                    listState.firstVisibleItemIndex >= header
                                            ) {
                                                listState.requestScrollToItem(header)
                                            }
                                            collapsedDates = collapsedDates + date
                                        }
                                    },
                                )
                                item {
                                    Spacer(modifier = Modifier.height(if (compact) 24.dp else 128.dp))
                                    Spacer(
                                        modifier =
                                            Modifier.windowInsetsBottomHeight(
                                                WindowInsets.navigationBars
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!compact)
                    Box(
                        modifier =
                            Modifier.fillMaxWidth()
                                .hideOnScroll(bottomBarState.hidden && !isAtTop && !markAsRead)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(bottom = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        filterBar()
                    }
            },
        )
        // On its side the screen is short, so the filters stand under the back button, over none
        // of the list.
        if (compact) {
            Box(
                modifier =
                    Modifier.align(Alignment.TopStart)
                        .windowInsetsPadding(
                            WindowInsets.navigationBars
                                .union(WindowInsets.displayCutout)
                                .only(WindowInsetsSides.Horizontal)
                        )
                        .padding(start = 16.dp, top = topInset - topBarContentHeight + 4.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isTwoPane) {
                        AppIconButton(onClick = { if (onSearch) onSearch = false else onNavigateUp() }) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                            )
                        }
                    }
                    filterBar()
                }
            }
        }
        FeedOptionDrawer(
            drawerState = feedDrawerState,
            feedOptionViewModel = feedOptionViewModel,
            onFeedDeleted = { if (it == filterUiState.feed?.id) selectFeed(null) },
        )
        GroupOptionDrawer(
            drawerState = groupDrawerState,
            viewModel = groupOptionViewModel,
            onGroupDeleted = { if (!isTwoPane) onNavigateUp() },
        )
        currentPullToLoadState?.let {
            PullToSyncIndicator(pullToLoadState = it, isSyncing = isSyncing)
            PullToLoadIndicator(
                state = it,
                loadAction = currentLoadAction,
                modifier =
                    Modifier.padding(bottom = 36.dp)
                        .windowInsetsPadding(
                            WindowInsets.safeContent.only(WindowInsetsSides.Horizontal)
                        ),
            )
        }
    }
}

/** How many articles of collapsed days come before [index], and so are missing from the list. */
internal fun List<ArticleFlowItem?>.countCollapsedBefore(
    index: Int,
    collapsedDates: Set<String>,
): Int {
    var collapsed = false
    return take(index).count {
        if (it is ArticleFlowItem.Date) collapsed = it.date in collapsedDates
        collapsed && it is ArticleFlowItem.Article
    }
}
