package me.ash.reader.ui.page.home.feeds

import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import me.ash.reader.domain.model.general.Filter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.layout.RowScope
import me.ash.reader.ui.component.reader.isPhoneLandscape
import me.ash.reader.ui.component.base.AdaptiveSheet
import me.ash.reader.ui.page.home.feeds.drawer.group.CardSizeChoice
import androidx.compose.runtime.saveable.rememberSaveable
import me.ash.reader.ui.motion.enterOnChange
import me.ash.reader.ui.component.base.hideOnScroll
import me.ash.reader.ui.component.base.rememberHideOnScrollState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.animation.EnterExitState
import me.ash.reader.domain.model.article.ArticleWithFeed
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.infrastructure.book.BookSpeech
import me.ash.reader.ui.component.FeedIcon
import me.ash.reader.ui.page.books.BookCover
import androidx.compose.runtime.produceState
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import me.ash.reader.ui.ext.UPDATE_CHECK_ENABLED
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.LocalView
import me.ash.reader.ui.page.home.feeds.drawer.group.GroupOptionViewModel
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.eventFlow
import androidx.work.WorkInfo
import kotlin.collections.set
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.LocalNewVersionNumber
import me.ash.reader.infrastructure.preference.LocalSkipVersionNumber
import me.ash.reader.ui.component.base.HeroTitle
import me.ash.reader.ui.component.base.FeedbackIconButton
import me.ash.reader.ui.component.base.RYScaffold
import me.ash.reader.ui.component.base.ScrollWindow
import me.ash.reader.ui.component.scrollbar.drawVerticalScrollIndicator
import me.ash.reader.ui.ext.collectAsStateValue
import me.ash.reader.ui.ext.currentAccountId
import me.ash.reader.ui.ext.findActivity
import me.ash.reader.ui.ext.getCurrentVersion
import me.ash.reader.ui.page.common.RouteName
import me.ash.reader.ui.page.home.feeds.accounts.AccountsTab
import me.ash.reader.ui.page.home.feeds.drawer.feed.FeedOptionDrawer
import me.ash.reader.ui.page.home.feeds.drawer.group.GroupOptionDrawer
import me.ash.reader.ui.page.home.feeds.subscribe.SubscribeDialog
import me.ash.reader.ui.page.home.feeds.subscribe.SubscribeViewModel
import me.ash.reader.ui.page.settings.accounts.AccountViewModel

@Composable
private fun CornerButton(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    showBadge: Boolean = false,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    androidx.compose.material3.Surface(
        onClick = {
            view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
            onClick()
        },
        modifier = Modifier.size(56.dp),
        shape = me.ash.reader.ui.theme.SmoothCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.surface,
    ) {
        Box(contentAlignment = Alignment.Center) {
            androidx.compose.material3.BadgedBox(
                badge = {
                    if (showBadge) {
                        androidx.compose.material3.Badge(
                            modifier = Modifier.size(8.dp),
                            containerColor = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            ) {
                Icon(imageVector = imageVector, contentDescription = contentDescription)
            }
        }
    }
}

/** Fades what is not being arranged, and keeps taps from it, while scrolling still works. */
@Composable
private fun Modifier.steppedBack(back: Boolean): Modifier {
    val alpha by animateFloatAsState(if (back) 0.35f else 1f, label = "steppedBack")
    return graphicsLayer { this.alpha = alpha }
        .pointerInput(back) {
            if (!back) return@pointerInput
            awaitPointerEventScope {
                while (true) {
                    // A tap is made by the release, so only that is taken away.
                    awaitPointerEvent(PointerEventPass.Initial).changes.forEach {
                        if (it.changedToUp()) it.consume()
                    }
                }
            }
        }
}

/** The column beside the category cards on a phone on its side. */
private val SideColumnWidth = 240.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FeedsPage(
    //    navController: NavHostController,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    accountViewModel: AccountViewModel = hiltViewModel(),
    feedsViewModel: FeedsViewModel = hiltViewModel(),
    subscribeViewModel: SubscribeViewModel = hiltViewModel(),
    navigateToSettings: () -> Unit,
    navigationToFlow: () -> Unit,
    navigateToArticle: (String) -> Unit,
    navigateToLibrary: () -> Unit,
    navigateToBook: (String) -> Unit,
    navigateToAccountList: () -> Unit,
    navigateToAddAccount: () -> Unit = {},
    navigateToAccountDetail: (Int) -> Unit,
) {
    var accountTabVisible by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current

    val groupOptionViewModel: GroupOptionViewModel = hiltViewModel()
    val accounts = accountViewModel.accounts.collectAsStateValue(initial = emptyList())

    val feedsUiState = feedsViewModel.feedsUiState.collectAsStateValue()
    val filterState = feedsViewModel.filterStateFlow.collectAsStateValue()
    val importantSum = feedsUiState.importantSum
    val loadedGroups = feedsViewModel.loadedGroupsFlow.collectAsStateValue()
    val groupWithFeedList = loadedGroups.orEmpty()
    val groupsVisible: SnapshotStateMap<String, Boolean> = feedsUiState.groupsVisible
    val hasGroupVisible by
        remember(groupWithFeedList) {
            derivedStateOf { groupWithFeedList.fastAny { groupsVisible[it.group.id] == true } }
        }

    val newVersion = LocalNewVersionNumber.current
    val skipVersion = LocalSkipVersionNumber.current
    val currentVersion = remember { context.getCurrentVersion() }
    val listState =
        if (groupWithFeedList.isNotEmpty()) feedsUiState.listState else rememberLazyListState()

    val owner = LocalLifecycleOwner.current

    var isSyncing by remember { mutableStateOf(false) }
    val syncingState = rememberPullToRefreshState()
    val syncingScope = rememberCoroutineScope()
    val doSync: () -> Unit = {
        isSyncing = true
        syncingScope.launch { feedsViewModel.sync() }
    }

    DisposableEffect(owner) {
        scope.launch {
            owner.lifecycle.eventFlow.collect {
                when (it) {
                    Lifecycle.Event.ON_RESUME,
                    Lifecycle.Event.ON_PAUSE -> {
                        feedsViewModel.commitDiffs()
                    }

                    else -> {
                        /* no-op */
                    }
                }
            }
        }
        feedsViewModel.syncWorkLiveData.observe(owner) { workInfoList ->
            workInfoList.let {
                isSyncing = it.any { workInfo -> workInfo.state == WorkInfo.State.RUNNING }
            }
        }
        onDispose { feedsViewModel.syncWorkLiveData.removeObservers(owner) }
    }

    fun expandAllGroups() {
        groupWithFeedList.forEach { groupWithFeed -> groupsVisible[groupWithFeed.group.id] = true }
    }

    fun collapseAllGroups() {
        groupWithFeedList.forEach { groupWithFeed -> groupsVisible[groupWithFeed.group.id] = false }
    }


    val groupDrawerState =
        rememberModalBottomSheetState(initialValue = ModalBottomSheetValue.Hidden, skipHalfExpanded = true)
    val feedDrawerState = rememberModalBottomSheetState(initialValue = ModalBottomSheetValue.Hidden, skipHalfExpanded = true)

    // Not while another page is sliding over this one, or back would leave the app instead.
    val isLeaving = animatedVisibilityScope.transition.targetState != EnterExitState.Visible
    BackHandler(!isLeaving) { context.findActivity()?.moveTaskToBack(false) }

    val totalCount: Int? =
        if (importantSum.isEmpty()) null
        else groupWithFeedList.sumOf { (_, feeds) -> feeds.sumOf { it.important } }
    val gridState = rememberLazyGridState()
    val arranger = rememberCardArranger(gridState)
    val bottomBarState = rememberHideOnScrollState()

    val savedHidden = feedsViewModel.hiddenGroupsFlow.collectAsStateValue()
    val hiddenGroups = savedHidden.orEmpty()
    val shownGroups = groupWithFeedList.filter { it.group.id !in hiddenGroups }

    // Books leads until the cards are arranged otherwise.
    val savedSizes = feedsViewModel.cardSizesFlow.collectAsStateValue()
    val savedCardOrder = feedsViewModel.cardOrderFlow.collectAsStateValue()
    val cardSizes = savedSizes.orEmpty()
    val savedOrder = savedCardOrder.orEmpty()
    val cardsReady =
        loadedGroups != null &&
            savedHidden != null &&
            savedSizes != null &&
            savedCardOrder != null
    val fullOrder =
        arrangeCards(listOf(BooksCard) + groupWithFeedList.map { it.group.id }, savedOrder)
    val order = if (arranger.arranging) arranger.order else fullOrder
    val groupsById = shownGroups.associateBy { it.group.id }
    val cards =
        if (cardsReady) order.filter { it == BooksCard || it in groupsById } else emptyList()
    val onItsSide = isPhoneLandscape()
    // With three to a row no card is left alone, so there only a chosen size makes one large.
    val wide =
        if (onItsSide) cards.map { cardSizes[it] == true }
        else wideCards(cards.map { cardSizes[it] ?: if (it == BooksCard) true else null })
    fun isWide(id: String) = wide.getOrNull(cards.indexOf(id)) == true
    BackHandler(arranger.arranging) { arranger.stop() }
    var booksOptionsVisible by rememberSaveable { mutableStateOf(false) }
    var barOptionsVisible by remember { mutableStateOf(false) }

    // What is being listened to takes the bar over from what was opened last.
    val speakingId = feedsViewModel.speakingArticleIdFlow.collectAsStateValue()
    val lastId = feedsViewModel.lastArticleIdFlow.collectAsStateValue()
    val speechState = feedsViewModel.speechStateFlow.collectAsStateValue()
    val books = feedsViewModel.booksFlow.collectAsStateValue(initial = emptyList())
    val speakingBookId = BookSpeech.bookId(speakingId)
    val barBook = books.firstOrNull { it.id == speakingBookId }
    val barArticleId = if (speakingBookId != null) null else speakingId ?: lastId
    val barArticle by
        produceState<ArticleWithFeed?>(
            null,
            barArticleId,
            feedsUiState.account?.id,
            groupWithFeedList,
        ) {
            value = barArticleId?.let { feedsViewModel.findArticle(it) }
        }

    val onSubscribe: () -> Unit = { subscribeViewModel.showDrawer() }
    val canSubscribe = subscribeViewModel.rssService.get().addSubscription
    val header: @Composable () -> Unit = {
        HomeHeader(
            accountName =
                feedsUiState.account?.name ?: stringResource(R.string.read_you),
            showSettingsBadge =
                UPDATE_CHECK_ENABLED &&
                    newVersion.whetherNeedUpdate(currentVersion, skipVersion),
            onSettings = navigateToSettings,
            tight = onItsSide,
            trailing = {
                // At the side it sits up here, and reading on gets the whole width below.
                if (onItsSide && canSubscribe) {
                    SubscribeButton(Modifier.padding(start = 4.dp).size(48.dp), onSubscribe)
                }
            },
        ) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
            accountTabVisible = true
        }
    }
    val chips: @Composable (Int) -> Unit = { perRow ->
        HomeFilterChips(
            filter = filterState.filter,
            onFilter = {
                feedsViewModel.changeFilter(filterState.copy(filter = it))
            },
            perRow = perRow,
        )
    }
    val openAll: () -> Unit = {
        feedsViewModel.changeFilter(filterState.copy(group = null, feed = null))
        navigationToFlow()
    }
    val sectionHeader: @Composable () -> Unit = {
        HomeSectionHeader(
            modifier = Modifier.enterOnChange(filterState.filter.index),
            text = stringResource(R.string.groups),
            count = totalCount,
            onViewAll = openAll,
        )
    }
    // On a phone on its side the cards stand three to a row, and a large one takes two of them.
    val cardItems: LazyGridScope.(Boolean) -> Unit = { compact ->
        itemsIndexed(
            cards,
            key = { _, id -> id },
            span = { index, _ ->
                GridItemSpan(
                    if (!wide[index]) 1 else if (compact) 2 else maxLineSpan
                )
            },
        ) { index, id ->
            // The held card follows the finger, the others make way for it.
            val place =
                if (arranger.dragged == id || arranger.settling == id) Modifier
                else Modifier.animateItem()
            val drag =
                arranger.modifier(
                    id = id,
                    current = fullOrder,
                    onLift = {
                        hapticFeedback.performHapticFeedback(
                            HapticFeedbackType.LongPress
                        )
                    },
                    onDrop = feedsViewModel::setCardOrder,
                )
            val entry = groupsById[id]
            val press = remember { MutableInteractionSource() }
            val corner = rememberTileRadius(press)
            Box(modifier = place.then(drag)) {
                if (entry == null) {
                    BooksTile(
                        books = books,
                        interaction = press,
                        coverFile = feedsViewModel::coverFile,
                        wide = wide[index],
                        arranging = arranger.arranging,
                        onClick = {
                            if (!arranger.arranging) navigateToLibrary()
                        },
                    )
                } else {
                    val (group, feeds) = entry
                    GroupTile(
                        interaction = press,
                        modifier =
                            Modifier.enterOnChange(filterState.filter.index),
                        name = group.name,
                        count = feeds.sumOf { it.important },
                        feedCount = feeds.size,
                        index =
                            groupWithFeedList.indexOfFirst {
                                it.group.id == group.id
                            },
                        wide = wide[index],
                        arranging = arranger.arranging,
                    ) {
                        if (!arranger.arranging) {
                            feedsViewModel.changeFilter(
                                filterState.copy(group = group, feed = null)
                            )
                            navigationToFlow()
                        }
                    }
                }
                if (arranger.arranging) {
                    ArrangeChrome(
                        radius = corner,
                        index =
                            entry?.let {
                                groupWithFeedList.indexOfFirst { it.group.id == id }
                            },
                    ) {
                        if (entry == null) booksOptionsVisible = true
                        else {
                            scope.launch {
                                groupOptionViewModel.fetchGroup(groupId = id)
                                groupDrawerState.show()
                            }
                        }
                    }
                }
            }
        }
    }
    val bottomRow: @Composable RowScope.() -> Unit = {
        val article = barArticle
        if (arranger.arranging) {
            ArrangeDoneButton(
                modifier = Modifier.weight(1f).height(BottomBarHeight),
                onClick = arranger::stop,
            )
        } else if (article != null || barBook != null) {
            ContinueReadingBar(
                title = barBook?.title ?: article!!.article.title,
                leading = {
                    if (barBook != null) {
                        BookCover(
                            id = barBook.id,
                            title = barBook.title,
                            author = barBook.author,
                            file = feedsViewModel.coverFile(barBook),
                            radius = 6.dp,
                            showText = false,
                            modifier = Modifier.size(width = 24.dp, height = 36.dp),
                        )
                    } else {
                        FeedIcon(
                            feedName = article!!.feed.name,
                            iconUrl = article.feed.icon,
                            size = 32.dp,
                        )
                    }
                },
                speech =
                    if (barBook != null || speakingId == article?.article?.id)
                        speechState
                    else TextToSpeechManager.State.Idle,
                modifier = Modifier.weight(1f),
                onClick = {
                    if (barBook != null) navigateToBook(barBook.id)
                    else {
                        // The list behind the article should not be a stale category.
                        feedsViewModel.changeFilter(
                            filterState.copy(group = null, feed = null)
                        )
                        navigateToArticle(article!!.article.id)
                    }
                },
                onLongClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    barOptionsVisible = true
                },
                onPause = feedsViewModel::pauseSpeech,
                onResume = feedsViewModel::resumeSpeech,
                onStop = feedsViewModel::stopSpeech,
                rate = feedsViewModel.speechRateFlow.collectAsStateValue(),
                expanded = feedsViewModel.homePlayerShownFlow.collectAsStateValue(),
                onExpandedChange = feedsViewModel::setHomePlayerShown,
                onSkip = feedsViewModel::skipSpeech,
                onSeek = feedsViewModel::seekSpeech,
                onRate = feedsViewModel::setSpeechRate,
            )
        }
        if (!arranger.arranging && !onItsSide && canSubscribe) {
            SubscribeButton(modifier = Modifier.size(BottomBarHeight), onClick = onSubscribe)
        }
    }


    Box(Modifier.fillMaxSize().then(arranger.overlay())) {
    if (onItsSide) {
        Row(
            modifier =
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .windowInsetsPadding(
                        WindowInsets.navigationBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Horizontal)
                    )
        ) {
            Column(
                modifier =
                    // What is here matters less than the cards, so it takes little of the width.
                    Modifier.width(SideColumnWidth)
                        .fillMaxHeight()
                        .windowInsetsPadding(
                            WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
                        )
                        .padding(start = 16.dp, top = 8.dp)
                        // Ends where the second row of cards does.
                        .heightIn(max = CardHeight * 2 + 12.dp)
                        .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.steppedBack(arranger.arranging),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    header()
                    chips(2)
                    HomeViewAll(totalCount, onClick = openAll)
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    bottomRow()
                }
            }
            PullToRefreshBox(
                state = syncingState,
                isRefreshing = isSyncing,
                onRefresh = doSync,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                indicator = {
                    PullToRefreshDefaults.LoadingIndicator(
                        state = syncingState,
                        isRefreshing = isSyncing,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                },
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom =
                                WindowInsets.navigationBars
                                    .asPaddingValues()
                                    .calculateBottomPadding() + 12.dp,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    cardItems(true)
                }
            }
        }
    } else
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        content = { _ ->
            Box(modifier = Modifier.fillMaxSize().nestedScroll(bottomBarState.connection)) {
                PullToRefreshBox(
                    state = syncingState,
                    isRefreshing = isSyncing,
                    onRefresh = doSync,
                    indicator = {
                        PullToRefreshDefaults.LoadingIndicator(
                            state = syncingState,
                            isRefreshing = isSyncing,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    },
                ) {
                    ScrollWindow(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxSize().statusBarsPadding(),
                    ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.steppedBack(arranger.arranging)) { header() }
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.steppedBack(arranger.arranging)) {
                                chips(Filter.values.size)
                            }
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.steppedBack(arranger.arranging)) { sectionHeader() }
                        }
                        cardItems(false)
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column {
                                Spacer(modifier = Modifier.height(112.dp))
                                Spacer(
                                    modifier =
                                        Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)
                                )
                            }
                        }
                    }
                    }
                }

                Row(
                    modifier =
                        Modifier.align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            // Stays while something is being read aloud, for the controls.
                            .hideOnScroll(
                                bottomBarState.hidden &&
                                    speakingId == null &&
                                    !arranger.arranging
                            )
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    // The add button stays put while the bar grows into a player.
                    verticalAlignment = Alignment.Bottom,
                ) {
                    bottomRow()
                }
            }
        },
    )
    }

    SubscribeDialog(subscribeViewModel = subscribeViewModel)

    GroupOptionDrawer(
        drawerState = groupDrawerState,
        isHidden = { it in hiddenGroups },
        onToggleHidden = feedsViewModel::toggleHiddenGroup,
        isLarge = ::isWide,
        onSizeChange = feedsViewModel::setCardSize,
    )

    if (barOptionsVisible && (barBook != null || barArticle != null)) {
        val speaking = speakingId != null
        ContinueReadingSheet(
            title = barBook?.title ?: barArticle!!.article.title,
            link = if (barBook != null) null else barArticle!!.article.link,
            onOpenLibrary = navigateToLibrary,
            onStop = if (speaking) feedsViewModel::stopSpeech else null,
            onRemove = {
                // What is being listened to leaves the bar only once the voice stops.
                if (speaking) feedsViewModel.stopSpeech()
                if (barBook == null) feedsViewModel.forgetLastArticle()
            },
            onDismiss = { barOptionsVisible = false },
        )
    }

    if (booksOptionsVisible) {
        AdaptiveSheet(onDismiss = { booksOptionsVisible = false }) {
            CardSizeChoice(
                large = isWide(BooksCard),
                onChange = { feedsViewModel.setCardSize(BooksCard, it) },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
    FeedOptionDrawer(drawerState = feedDrawerState)

    val currentAccountId = feedsUiState.account?.id

    AccountsTab(
        visible = accountTabVisible,
        accounts = accounts,
        currentAccountId = currentAccountId,
        onAccountSwitch = { accountViewModel.switchAccount(it) { accountTabVisible = false } },
        onClickSettings = {
            accountTabVisible = false
            navigateToAccountDetail(currentAccountId!!)
        },
        onClickAdd = {
            accountTabVisible = false
            navigateToAddAccount()
        },
        onClickManage = {
            accountTabVisible = false
            navigateToAccountList()
        },
        onDismissRequest = { accountTabVisible = false },
    )
}
