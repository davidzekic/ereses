package me.ash.reader.ui.page.home.feeds.drawer.feed

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.LocalOpenLink
import me.ash.reader.infrastructure.preference.LocalOpenLinkSpecificBrowser
import me.ash.reader.ui.component.ChangeUrlDialog
import me.ash.reader.ui.component.RenameDialog
import me.ash.reader.ui.component.base.BottomDrawer
import me.ash.reader.ui.component.base.TextFieldDialog
import me.ash.reader.ui.ext.collectAsStateValue
import me.ash.reader.ui.ext.openURL
import me.ash.reader.ui.ext.showToast

@Composable
fun FeedOptionDrawer(
    drawerState: ModalBottomSheetState = rememberModalBottomSheetState(initialValue = ModalBottomSheetValue.Hidden),
    feedOptionViewModel: FeedOptionViewModel = hiltViewModel(),
    onFeedDeleted: (feedId: String) -> Unit = {},
    content: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val openLink = LocalOpenLink.current
    val openLinkSpecificBrowser = LocalOpenLinkSpecificBrowser.current
    val scope = rememberCoroutineScope()
    val feedOptionUiState = feedOptionViewModel.feedOptionUiState.collectAsStateValue()
    val feed = feedOptionUiState.feed
    val toastString = stringResource(R.string.rename_toast, feedOptionUiState.newName)


    BackHandler(drawerState.isVisible) {
        scope.launch {
            drawerState.hide()
        }
    }

    val service = feedOptionViewModel.rssService.get()
    val copiedToast = stringResource(R.string.link_copied)
    val syncingToast = stringResource(R.string.syncing)
    val readToast = stringResource(R.string.mark_all_as_read)

    BottomDrawer(
        drawerState = drawerState,
        horizontalPadding = 0.dp,
        sheetContent = {
            if (feed != null) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    FeedOptionSheet(
                        feed = feed,
                        groups = feedOptionUiState.groups,
                        capabilities =
                            FeedCapabilities(
                                edit = service.updateSubscription,
                                move = service.moveSubscription,
                                delete = service.deleteSubscription,
                            ),
                        actions =
                            FeedActions(
                                refresh = {
                                    feedOptionViewModel.refresh()
                                    context.showToast(syncingToast)
                                },
                                markRead = {
                                    feedOptionViewModel.markFeedAsRead()
                                    context.showToast(readToast)
                                },
                                copyLink = {
                                    context
                                        .getSystemService(ClipboardManager::class.java)
                                        .setPrimaryClip(ClipData.newPlainText(feed.name, feed.url))
                                    context.showToast(copiedToast)
                                },
                                share = {
                                    val send =
                                        Intent(Intent.ACTION_SEND)
                                            .setType("text/plain")
                                            .putExtra(Intent.EXTRA_TEXT, feed.url)
                                    context.startActivity(Intent.createChooser(send, feed.name))
                                },
                                openLink = {
                                    context.openURL(feed.url, openLink, openLinkSpecificBrowser)
                                },
                                rename = feedOptionViewModel::showRenameDialog,
                                changeUrl = feedOptionViewModel::showFeedUrlDialog,
                                reloadIcon = feedOptionViewModel::reloadIcon,
                                toggleFullContent =
                                    feedOptionViewModel::changeParseFullContentPreset,
                                toggleBrowser = feedOptionViewModel::changeOpenInBrowserPreset,
                                toggleNotification =
                                    feedOptionViewModel::changeAllowNotificationPreset,
                                moveToGroup = feedOptionViewModel::selectedGroup,
                                newGroup = feedOptionViewModel::showNewGroupDialog,
                                clearArticles = feedOptionViewModel::showClearDialog,
                                unsubscribe = feedOptionViewModel::showDeleteDialog,
                            ),
                    )
                }
            }
        }
    ) {
        content()
    }

    DeleteFeedDialog(
        feedName = feed?.name ?: "",
        onConfirm = {
            feed?.id?.let(onFeedDeleted)
            scope.launch { drawerState.hide() }
        })

    ClearFeedDialog(
        feedName = feed?.name ?: "",
        onConfirm = { scope.launch { drawerState.hide() } })

    TextFieldDialog(
        visible = feedOptionUiState.newGroupDialogVisible,
        title = stringResource(R.string.create_new_group),
        icon = Icons.Outlined.CreateNewFolder,
        value = feedOptionUiState.newGroupContent,
        placeholder = stringResource(R.string.name),
        onValueChange = {
            feedOptionViewModel.inputNewGroup(it)
        },
        onDismissRequest = {
            feedOptionViewModel.hideNewGroupDialog()
        },
        onConfirm = {
            feedOptionViewModel.addNewGroup()
        }
    )

    RenameDialog(
        visible = feedOptionUiState.renameDialogVisible,
        value = feedOptionUiState.newName,
        onValueChange = {
            feedOptionViewModel.inputNewName(it)
        },
        onDismissRequest = {
            feedOptionViewModel.hideRenameDialog()
        },
        onConfirm = {
            feedOptionViewModel.renameFeed()
            context.showToast(toastString)
        }
    )

    ChangeUrlDialog(
        visible = feedOptionUiState.changeUrlDialogVisible,
        value = feedOptionUiState.newUrl,
        onValueChange = {
            feedOptionViewModel.inputNewUrl(it)
        },
        onDismissRequest = {
            feedOptionViewModel.hideFeedUrlDialog()
        },
        onConfirm = {
            feedOptionViewModel.changeFeedUrl()
        }
    )
}
