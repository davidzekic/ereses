package me.ash.reader.ui.page.nav3

import me.ash.reader.ui.motion.backProgress
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.EnterTransition
import androidx.compose.ui.graphics.graphicsLayer
import me.ash.reader.ui.page.settings.SettingsListState
import androidx.compose.runtime.remember
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import me.ash.reader.ui.page.settings.settingsCategory
import me.ash.reader.ui.page.settings.SettingsFrame
import me.ash.reader.ui.component.reader.isPhoneLandscape
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.navigation3.scene.Scene
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldDestinationItem
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.delay
import me.ash.reader.ui.motion.materialSharedAxisXIn
import me.ash.reader.ui.motion.materialSharedAxisXOut
import me.ash.reader.ui.page.adaptive.ArticleData
import me.ash.reader.ui.page.adaptive.ArticleListReaderPage
import me.ash.reader.ui.page.adaptive.ArticleListReaderViewModel
import me.ash.reader.ui.page.books.BookDetailsPage
import me.ash.reader.ui.page.books.BookReaderPage
import me.ash.reader.ui.page.books.LibraryPage
import me.ash.reader.ui.page.home.feeds.FeedsPage
import me.ash.reader.ui.page.home.feeds.subscribe.SubscribeViewModel
import me.ash.reader.ui.page.nav3.key.Route
import me.ash.reader.ui.page.settings.SettingsPage
import me.ash.reader.ui.page.settings.accounts.AccountDetailsPage
import me.ash.reader.ui.page.settings.accounts.AccountViewModel
import me.ash.reader.ui.page.settings.accounts.AccountsPage
import me.ash.reader.ui.page.settings.accounts.AddAccountsPage
import me.ash.reader.ui.page.settings.color.ColorAndStylePage
import me.ash.reader.ui.page.settings.color.flow.FlowPageStylePage
import me.ash.reader.ui.page.settings.color.reading.BoldCharactersPage
import me.ash.reader.ui.page.settings.color.reading.ReadingImagePage
import me.ash.reader.ui.page.settings.color.reading.ReadingStylePage
import me.ash.reader.ui.page.settings.color.reading.ReadingTitlePage
import me.ash.reader.ui.page.settings.interaction.InteractionPage
import me.ash.reader.ui.page.settings.languages.LanguagesPage
import me.ash.reader.ui.page.settings.tips.LicenseListPage
import me.ash.reader.ui.page.settings.tips.TipsAndSupportPage
import me.ash.reader.ui.page.settings.troubleshooting.TroubleshootingPage
import me.ash.reader.ui.page.startup.StartupPage

private const val INITIAL_OFFSET_FACTOR = 0.25f
private const val SettingsPaneKey = "settingsPane"

/**
 * Pages open from the right and close to the right. The direction comes from how deep the two pages
 * sit, because NavDisplay takes a page closed while it is still opening for another push.
 */
private fun <S : Scene<*>> AnimatedContentTransitionScope<S>.pageTransition(): ContentTransform {
    val closing = targetState.previousEntries.size < initialState.previousEntries.size
    val sign = if (closing) -1 else 1
    return materialSharedAxisXIn(
        initialOffsetX = { sign * (it * INITIAL_OFFSET_FACTOR).toInt() }
    ) togetherWith
        materialSharedAxisXOut(targetOffsetX = { -sign * (it * INITIAL_OFFSET_FACTOR).toInt() })
}

/**
 * Between two settings pages the list stays where it is, and only the page beside it changes: the
 * old one goes first, then the new one rises into place.
 */
private fun <S : Scene<*>> AnimatedContentTransitionScope<S>.paneSwap(): ContentTransform {
    val within =
        initialState.entries.lastOrNull()?.metadata?.containsKey(SettingsPaneKey) == true &&
            targetState.entries.lastOrNull()?.metadata?.containsKey(SettingsPaneKey) == true
    // Within them the page beside the list moves by itself, as its entry says.
    return if (!within) pageTransition() else EnterTransition.None togetherWith ExitTransition.None
}

@OptIn(
    ExperimentalSharedTransitionApi::class,
    ExperimentalMaterial3AdaptiveApi::class,
    ExperimentalMaterial3AdaptiveApi::class,
)
@Composable
fun AppEntry(backStack: NavBackStack<NavKey>) {
    val subscribeViewModel = hiltViewModel<SubscribeViewModel>()

    val onBack: () -> Unit = {
        if (backStack.size == 1) backStack[0] = Route.Feeds else backStack.removeLastOrNull()
    }

    // A phone on its side is wide enough for two panes by the numbers, but too low to use them:
    // what is being read gets the whole screen, as a book does.
    val isPhone = LocalConfiguration.current.smallestScreenWidthDp < 600
    val phoneOnItsSide = isPhoneLandscape()
    // Leaving from beside the list leaves the settings as a whole.
    val leaveSettings: () -> Unit = {
        while (backStack.size > 1 && settingsCategory(backStack.last()) != null) {
            backStack.removeLastOrNull()
        }
        if (settingsCategory(backStack.last()) != null) backStack[0] = Route.Feeds
    }
    val selectCategory: (Route) -> Unit = { category ->
        if (backStack.lastOrNull() != category) {
            while (backStack.size > 1 && settingsCategory(backStack.last()) != null) {
                backStack.removeLastOrNull()
            }
            backStack.add(Route.Settings)
            backStack.add(category)
        }
    }
    val paneTransition: Map<String, Any> =
        if (!phoneOnItsSide) emptyMap()
        else
            NavDisplay.transitionSpec { paneSwap() } +
                NavDisplay.popTransitionSpec { paneSwap() } +
                NavDisplay.predictivePopTransitionSpec { paneSwap() } +
                (SettingsPaneKey to true)
    val settingsList = remember { SettingsListState() }
    val scaffoldDirective =
        calculatePaneScaffoldDirective(currentWindowAdaptiveInfo()).let {
            if (isPhone) it.copy(maxHorizontalPartitions = 1) else it
        }

    val navigator =
        rememberListDetailPaneScaffoldNavigator<ArticleData>(
            scaffoldDirective = scaffoldDirective,
            isDestinationHistoryAware = false,
        )

    // The reading page settings, where a reader shows them itself: in a sheet or beside the text.
    val stylePanel: @Composable () -> Unit = {
        ReadingStylePage(
            onBack = null,
            navigateToReadingBoldCharacters = { backStack.add(Route.ReadingBoldCharacters) },
            navigateToReadingPageTitle = { backStack.add(Route.ReadingPageTitle) },
            navigateToReadingPageImage = { backStack.add(Route.ReadingPageImage) },
        )
    }

    SharedTransitionLayout {
        fun settingsEntry(route: Route, content: @Composable () -> Unit) =
            NavEntry<NavKey>(route, metadata = paneTransition) {
                val root = phoneOnItsSide && route == settingsCategory(route)
                val back = backProgress(root) { leaveSettings() }
                val pane =
                    if (!phoneOnItsSide) Modifier
                    else
                        with(LocalNavAnimatedContentScope.current) {
                            Modifier.animateEnterExit(
                                enter =
                                    fadeIn(tween(220, delayMillis = 90)) +
                                        slideInVertically(tween(310, delayMillis = 60)) { it / 16 },
                                exit = fadeOut(tween(90)),
                            )
                        }
                SettingsFrame(
                    route = route,
                    list = settingsList,
                    contentModifier = pane,
                    // Leaving from the list is leaving the page, and it starts to go.
                    modifier =
                        Modifier.graphicsLayer {
                            translationX = back() * size.width * 0.1f
                            alpha = 1f - 0.4f * back()
                        },
                    onSelect = selectCategory,
                    onBack = leaveSettings,
                    content = content,
                )
            }
        NavDisplay(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
            backStack = backStack,
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
            transitionSpec = { pageTransition() },
            popTransitionSpec = { pageTransition() },
            predictivePopTransitionSpec = { pageTransition() },
            onBack = { backStack.removeLastOrNull() },
            entryProvider = { key ->
                when (key) {
                    Route.Feeds -> {
                        NavEntry(key) {
                            FeedsPage(
                                subscribeViewModel = subscribeViewModel,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                                navigateToSettings = { backStack.add(Route.Settings) },
                                navigationToFlow = { backStack.add(Route.Reading(null)) },
                                navigateToArticle = {
                                    backStack.add(Route.Reading(it, standalone = true))
                                },
                                navigateToLibrary = { backStack.add(Route.Library()) },
                                navigateToBook = { backStack.add(Route.BookReader(it)) },
                                navigateToAccountList = { backStack.add(Route.Accounts) },
                                navigateToAddAccount = { backStack.add(Route.AddAccounts) },
                                navigateToAccountDetail = {
                                    backStack.add(Route.AccountDetails(it))
                                },
                            )
                        }
                    }
                    is Route.Reading -> {
                        NavEntry(key) {
                            val standalone = key.standalone
                            val key = rememberSaveable(saver = Route.Reading.Saver) { key }

                            // Starting on the article itself keeps the list from showing first.
                            val entryNavigator =
                                if (standalone && key.articleId != null) {
                                    rememberListDetailPaneScaffoldNavigator(
                                        scaffoldDirective = scaffoldDirective,
                                        isDestinationHistoryAware = false,
                                        initialDestinationHistory =
                                            listOf(
                                                ThreePaneScaffoldDestinationItem(
                                                    ListDetailPaneScaffoldRole.Detail,
                                                    ArticleData(key.articleId),
                                                )
                                            ),
                                    )
                                } else navigator

                            LaunchedEffect(key) {
                                if (!standalone && key.articleId != null) {
                                    delay(50L)
                                    navigator.navigateTo(
                                        ListDetailPaneScaffoldRole.Detail,
                                        ArticleData(key.articleId),
                                    )
                                }
                            }

                            val viewModel = hiltViewModel<ArticleListReaderViewModel>()

                            ArticleListReaderPage(
                                scaffoldDirective = scaffoldDirective,
                                navigator = entryNavigator,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                                viewModel = viewModel,
                                onBack = onBack,
                                stylePage = stylePanel,
                            )
                        }
                    }
                    //                    is Route.Reading -> {
                    //                        NavEntry(key) {
                    //                            val articleId = key.articleId
                    //
                    //                            val readingViewModel: ReadingViewModel =
                    //                                hiltViewModel<
                    //                                    ReadingViewModel,
                    //                                    ReadingViewModel.ReadingViewModelFactory,
                    //                                > { factory ->
                    //                                    factory.create(articleId.toString(), null)
                    //                                }
                    //
                    //                            ReadingPage(
                    //                                readingViewModel = readingViewModel,
                    //                                onBack = onBack,
                    //                                onNavigateToStylePage = {
                    // backStack.add(Route.ReadingPageStyle) },
                    //                            )
                    //                        }
                    //                    }
                    Route.Startup -> {
                        NavEntry(key) {
                            StartupPage(
                                onNavigateToFeeds = {
                                    // Home takes its place: back from home leaves the app.
                                    backStack.add(Route.Feeds)
                                    backStack.remove(Route.Startup)
                                }
                            )
                        }
                    }
                    is Route.Library ->
                        NavEntry(key) {
                            LibraryPage(
                                importUri = key.importUri,
                                onBack = onBack,
                                onOpenBook = { backStack.add(Route.BookReader(it)) },
                            )
                        }
                    is Route.BookReader ->
                        NavEntry(key) {
                            BookReaderPage(
                                bookId = key.bookId,
                                onBack = onBack,
                                stylePage = stylePanel,
                                onDetails = { backStack.add(Route.BookDetails(key.bookId)) },
                            )
                        }
                    is Route.BookDetails ->
                        NavEntry(key) {
                            BookDetailsPage(bookId = key.bookId, onBack = onBack)
                        }
                    Route.Settings ->
                        settingsEntry(key as Route) {
                            // On its side the categories are always there, so one of them is too.
                            if (phoneOnItsSide) {
                                AccountsPage(
                                    onBack = leaveSettings,
                                    navigateToAddAccount = { backStack.add(Route.AddAccounts) },
                                    navigateToAccountDetails = {
                                        backStack.add(Route.AccountDetails(it))
                                    },
                                )
                            } else {
                                SettingsPage(
                                    onBack = onBack,
                                    navigateToAccounts = { backStack.add(Route.Accounts) },
                                    navigateToColorAndStyle = { backStack.add(Route.ColorAndStyle) },
                                    navigateToInteraction = { backStack.add(Route.Interaction) },
                                    navigateToLanguages = { backStack.add(Route.Languages) },
                                    navigateToTroubleshooting = {
                                        backStack.add(Route.Troubleshooting)
                                    },
                                    navigateToTipsAndSupport = { backStack.add(Route.TipsAndSupport) },
                                )
                            }
                        }
                    Route.Accounts ->
                        settingsEntry(key as Route) {
                            AccountsPage(
                                onBack = onBack,
                                navigateToAddAccount = { backStack.add(Route.AddAccounts) },
                                navigateToAccountDetails = {
                                    backStack.add(Route.AccountDetails(it))
                                },
                            )
                        }
                    is Route.AccountDetails ->
                        settingsEntry(key as Route) {
                            AccountDetailsPage(
                                viewModel =
                                    hiltViewModel<AccountViewModel>().also {
                                        it.initData(key.accountId)
                                    },
                                onBack = onBack,
                                // Done closes everything above home rather than opening another one.
                                navigateToFeeds = {
                                    val home = backStack.indexOf(Route.Feeds)
                                    if (home < 0) backStack.add(Route.Feeds)
                                    else {
                                        while (backStack.size > home + 1) {
                                            backStack.removeLastOrNull()
                                        }
                                    }
                                },
                            )
                        }
                    Route.AddAccounts ->
                        settingsEntry(key as Route) {
                            AddAccountsPage(
                                onBack = onBack,
                                navigateToAccountDetails = {
                                    backStack.add(Route.AccountDetails(it))
                                },
                            )
                        }
                    Route.ColorAndStyle ->
                        settingsEntry(key as Route) {
                            ColorAndStylePage(
                                onBack = onBack,
                                navigateToFlowPageStyle = { backStack.add(Route.FlowPageStyle) },
                                navigateToReadingPageStyle = {
                                    backStack.add(Route.ReadingPageStyle)
                                },
                            )
                        }
                    Route.FlowPageStyle -> settingsEntry(key as Route) { FlowPageStylePage(onBack = onBack) }
                    Route.ReadingPageStyle ->
                        settingsEntry(key as Route) {
                            ReadingStylePage(
                                onBack = onBack,
                                navigateToReadingBoldCharacters = {
                                    backStack.add(Route.ReadingBoldCharacters)
                                },
                                navigateToReadingPageTitle = {
                                    backStack.add(Route.ReadingPageTitle)
                                },
                                navigateToReadingPageImage = {
                                    backStack.add(Route.ReadingPageImage)
                                },
                            )
                        }
                    Route.ReadingBoldCharacters ->
                        settingsEntry(key as Route) { BoldCharactersPage(onBack = onBack) }
                    Route.ReadingPageTitle -> settingsEntry(key as Route) { ReadingTitlePage(onBack = onBack) }
                    Route.ReadingPageImage -> settingsEntry(key as Route) { ReadingImagePage(onBack = onBack) }
                    Route.Interaction -> settingsEntry(key as Route) { InteractionPage(onBack = onBack) }
                    Route.Languages -> settingsEntry(key as Route) { LanguagesPage(onBack = onBack) }
                    Route.Troubleshooting -> settingsEntry(key as Route) { TroubleshootingPage(onBack = onBack) }
                    Route.TipsAndSupport ->
                        settingsEntry(key as Route) {
                            TipsAndSupportPage(
                                onBack = onBack,
                                navigateToLicenseList = { backStack.add(Route.LicenseList) },
                            )
                        }
                    Route.LicenseList -> settingsEntry(key as Route) { LicenseListPage(onBack = onBack) }
                    else -> NavEntry(key) { throw Exception("Unknown destination") }
                }
            },
        )
    }
}
