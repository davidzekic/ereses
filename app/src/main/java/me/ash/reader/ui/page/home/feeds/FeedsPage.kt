package me.ash.reader.ui.page.home.feeds

import me.ash.reader.ui.motion.enterOnChange
import me.ash.reader.ui.component.base.hideOnScroll
import me.ash.reader.ui.component.base.rememberHideOnScrollState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.animation.EnterExitState
import me.ash.reader.domain.model.article.ArticleWithFeed
import me.ash.reader.infrastructure.android.TextToSpeechManager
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
import me.ash.reader.ui.ext.surfaceColorAtElevation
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
        shadowElevation = 4.dp,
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
    val groupWithFeedList = feedsViewModel.groupWithFeedsListFlow.collectAsStateValue()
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
    val bottomBarState = rememberHideOnScrollState()

    // What is being listened to takes the bar over from what was opened last.
    val speakingId = feedsViewModel.speakingArticleIdFlow.collectAsStateValue()
    val lastId = feedsViewModel.lastArticleIdFlow.collectAsStateValue()
    val speechState = feedsViewModel.speechStateFlow.collectAsStateValue()
    val barArticleId = speakingId ?: lastId
    val barArticle by
        produceState<ArticleWithFeed?>(
            null,
            barArticleId,
            feedsUiState.account?.id,
            groupWithFeedList,
        ) {
            value = barArticleId?.let { feedsViewModel.findArticle(it) }
        }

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
                            HomeHeader(
                                accountName =
                                    feedsUiState.account?.name ?: stringResource(R.string.read_you),
                                showSettingsBadge =
                                    UPDATE_CHECK_ENABLED &&
                                        newVersion.whetherNeedUpdate(currentVersion, skipVersion),
                                onSettings = navigateToSettings,
                            ) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                                accountTabVisible = true
                            }
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            HomeFilterChips(
                                filter = filterState.filter,
                                onFilter = {
                                    feedsViewModel.changeFilter(filterState.copy(filter = it))
                                },
                            )
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            HomeSectionHeader(
                                modifier = Modifier.enterOnChange(filterState.filter.index),
                                text = stringResource(R.string.groups),
                                count = totalCount,
                            ) {
                                feedsViewModel.changeFilter(
                                    filterState.copy(group = null, feed = null)
                                )
                                navigationToFlow()
                            }
                        }
                        val lastIndex = groupWithFeedList.lastIndex
                        itemsIndexed(
                            groupWithFeedList,
                            key = { _, it -> it.group.id },
                            span = { index, _ ->
                                // An odd tile out at the end takes the whole row.
                                GridItemSpan(
                                    if (index == lastIndex && groupWithFeedList.size % 2 == 1) {
                                        maxLineSpan
                                    } else 1
                                )
                            },
                        ) { index, (group, feeds) ->
                            GroupTile(
                                modifier =
                                    Modifier.animateItem()
                                        .enterOnChange(filterState.filter.index),
                                name = group.name,
                                count = feeds.sumOf { it.important },
                                feedCount = feeds.size,
                                index = index,
                                wide = index == lastIndex && groupWithFeedList.size % 2 == 1,
                                onLongClick = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        groupOptionViewModel.fetchGroup(groupId = group.id)
                                        groupDrawerState.show()
                                    }
                                },
                            ) {
                                feedsViewModel.changeFilter(
                                    filterState.copy(group = group, feed = null)
                                )
                                navigationToFlow()
                            }
                        }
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
                            .hideOnScroll(bottomBarState.hidden && speakingId == null)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    // The add button stays put while the bar grows into a player.
                    verticalAlignment = Alignment.Bottom,
                ) {
                    barArticle?.let { article ->
                        ContinueReadingBar(
                            article = article,
                            speech =
                                if (speakingId == article.article.id) speechState
                                else TextToSpeechManager.State.Idle,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                // The list behind the article should not be a stale category.
                                feedsViewModel.changeFilter(
                                    filterState.copy(group = null, feed = null)
                                )
                                navigateToArticle(article.article.id)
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
                    if (subscribeViewModel.rssService.get().addSubscription) {
                        SubscribeButton(modifier = Modifier.size(BottomBarHeight)) {
                            subscribeViewModel.showDrawer()
                        }
                    }
                }
            }
        },
    )

    SubscribeDialog(subscribeViewModel = subscribeViewModel)

    GroupOptionDrawer(drawerState = groupDrawerState)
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
