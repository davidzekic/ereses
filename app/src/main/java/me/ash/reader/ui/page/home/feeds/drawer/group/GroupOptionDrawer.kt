package me.ash.reader.ui.page.home.feeds.drawer.group

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.ui.component.RenameDialog
import me.ash.reader.ui.component.base.BottomDrawer
import me.ash.reader.ui.ext.*

@Composable
fun GroupOptionDrawer(
    drawerState: ModalBottomSheetState = rememberModalBottomSheetState(initialValue = ModalBottomSheetValue.Hidden),
    viewModel: GroupOptionViewModel = hiltViewModel(),
    isHidden: (String) -> Boolean = { false },
    onToggleHidden: ((String) -> Unit)? = null,
    isLarge: (String) -> Boolean = { false },
    onSizeChange: ((String, Boolean) -> Unit)? = null,
    onGroupDeleted: () -> Unit = {},
    content: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val groupOptionUiState = viewModel.groupOptionUiState.collectAsStateValue()
    val group = groupOptionUiState.group
    val toastString = stringResource(R.string.rename_toast, groupOptionUiState.newName)

    BackHandler(drawerState.isVisible) {
        scope.launch {
            drawerState.hide()
        }
    }

    val service = viewModel.rssService.get()
    val syncingToast = stringResource(R.string.syncing)
    val readToast = stringResource(R.string.mark_all_as_read)

    BottomDrawer(
        drawerState = drawerState,
        horizontalPadding = 0.dp,
        sheetContent = {
            if (group != null) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    GroupOptionSheet(
                        group = group,
                        feedCount = groupOptionUiState.feedCount,
                        moveTargets =
                            if (service.moveSubscription) {
                                groupOptionUiState.groups.filter { it.id != group.id }
                            } else emptyList(),
                        large = isLarge(group.id),
                        onSizeChange =
                            onSizeChange?.let { change -> { large -> change(group.id, large) } },
                        hidden = isHidden(group.id),
                        onToggleHidden =
                            onToggleHidden?.let { toggle ->
                                {
                                    toggle(group.id)
                                    scope.launch { drawerState.hide() }
                                }
                            },
                        actions =
                            GroupActions(
                                refresh = {
                                    viewModel.refresh()
                                    context.showToast(syncingToast)
                                },
                                markRead = {
                                    viewModel.markGroupAsRead()
                                    context.showToast(readToast)
                                },
                                rename =
                                    if (service.updateSubscription) viewModel::showRenameDialog
                                    else null,
                                allNotifications = viewModel::showAllAllowNotificationDialog,
                                allFullContent = viewModel::showAllParseFullContentDialog,
                                allBrowser = viewModel::showAllOpenInBrowserDialog,
                                clearArticles = viewModel::showClearDialog,
                                moveAllTo = viewModel::showAllMoveToGroupDialog,
                                delete =
                                    if (
                                        service.deleteSubscription &&
                                            group.id != context.currentAccountId.getDefaultGroupId()
                                    ) viewModel::showDeleteDialog
                                    else null,
                            ),
                    )
                }
            }
        }
    ) {
        content()
    }

    ClearGroupDialog(
        groupName = group?.name ?: "",
        onConfirm = { scope.launch { drawerState.hide() } })
    DeleteGroupDialog(
        groupName = group?.name ?: "",
        onConfirm = {
            scope.launch { drawerState.hide() }
            onGroupDeleted()
        })
    AllAllowNotificationDialog(
        groupName = group?.name ?: "",
        onConfirm = { scope.launch { drawerState.hide() } })
    AllParseFullContentDialog(
        groupName = group?.name ?: "",
        onConfirm = { scope.launch { drawerState.hide() } })
    AllOpenInBrowserDialog(
        groupName = group?.name ?: "",
        onConfirm = { scope.launch { drawerState.hide() } })
    AllMoveToGroupDialog(
        groupName = group?.name ?: "",
        onConfirm = { scope.launch { drawerState.hide() } })
    RenameDialog(
        visible = groupOptionUiState.renameDialogVisible,
        value = groupOptionUiState.newName,
        onValueChange = {
            viewModel.inputNewName(it)
        },
        onDismissRequest = {
            viewModel.hideRenameDialog()
        },
        onConfirm = {
            viewModel.rename()
            context.showToast(toastString)
        }
    )
}
