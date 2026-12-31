package me.ash.reader.ui.page.home.feeds.subscribe

import me.ash.reader.ui.theme.CardShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.WindowInsets
import me.ash.reader.ui.component.reader.isPhoneLandscape
import me.ash.reader.ui.component.base.PanelDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import me.ash.reader.R
import me.ash.reader.ui.component.RenameDialog
import me.ash.reader.ui.component.base.TextFieldDialog
import me.ash.reader.ui.ext.MimeType
import me.ash.reader.ui.ext.collectAsStateValue

@OptIn(
    androidx.compose.ui.ExperimentalComposeUiApi::class,
    ExperimentalAnimationApi::class,
    ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
)
@Composable
fun SubscribeDialog(
    subscribeViewModel: SubscribeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val subscribeUiState = subscribeViewModel.subscribeUiState.collectAsStateValue()
    val subscribeState = subscribeViewModel.subscribeState.collectAsStateValue()

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        it?.let { uri ->
            context.contentResolver.openInputStream(uri)?.let { inputStream ->
                subscribeViewModel.importFromInputStream(inputStream)
            }
        }
    }

    if (subscribeState is SubscribeState.Visible) {

        DisposableEffect(Unit) {
            onDispose {
                subscribeViewModel.cancelSearch()
            }
        }

        val dismiss = {
            focusManager.clearFocus()
            subscribeViewModel.hideDrawer()
        }

        val form: @Composable () -> Unit = {
        // On its side the keyboard leaves room for little more than the field.
        val cramped = isPhoneLandscape() && WindowInsets.isImeVisible
        Column(
            modifier =
                Modifier.verticalScroll(rememberScrollState())
                    .padding(vertical = if (cramped) 8.dp else 20.dp)
        ) {
            val configure = subscribeState as? SubscribeState.Configure
            if (!cramped) {
                SubscribeHeader(
                    title =
                        when (subscribeState) {
                            is SubscribeState.Configure -> subscribeState.searchedFeed.title
                            is SubscribeState.Fetching -> stringResource(R.string.searching)
                            is SubscribeState.Idle -> stringResource(R.string.subscribe)
                        },
                    subtitle = configure?.feedLink,
                    iconUrl = configure?.searchedFeed?.icon?.url,
                    onClose = dismiss,
                    onRename =
                        if (configure != null) subscribeViewModel::showRenameDialog else null,
                )
                Spacer(Modifier.height(20.dp))
            }
            AnimatedContent(
                targetState = subscribeState,
                transitionSpec = {
                    (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> -width } + fadeOut()) using null
                },
                contentKey = { it is SubscribeState.Configure },
                label = "subscribeStep",
            ) { state ->
                when (state) {
                    is SubscribeState.Input ->
                        SubscribeInput(
                            state = state.linkState,
                            searching = state is SubscribeState.Fetching,
                            errorMessage = (state as? SubscribeState.Idle)?.errorMessage,
                            showImport =
                                state is SubscribeState.Idle && state.importFromOpmlEnabled,
                            onSearch = subscribeViewModel::searchFeed,
                            onImport = {
                                focusManager.clearFocus()
                                launcher.launch(arrayOf(MimeType.ANY))
                                subscribeViewModel.hideDrawer()
                            },
                        )

                    is SubscribeState.Configure ->
                        SubscribeConfigure(
                            state = state,
                            groups = state.groups,
                            onToggleFullContent =
                                subscribeViewModel::toggleParseFullContentPreset,
                            onToggleBrowser =
                                subscribeViewModel::toggleOpenInBrowserPreset,
                            onToggleNotification =
                                subscribeViewModel::toggleAllowNotificationPreset,
                            onGroupClick = subscribeViewModel::selectedGroup,
                            onNewGroup = subscribeViewModel::showNewGroupDialog,
                            onSubscribe = {
                                focusManager.clearFocus()
                                subscribeViewModel.subscribe()
                            },
                        )

                    SubscribeState.Hidden -> {}
                }
            }
        }
        }

        if (isPhoneLandscape()) {
            // Beside the keyboard's height a dialog has no room to be in the middle of.
            PanelDialog(
                onDismiss = dismiss,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                form()
            }
        } else {
            BasicAlertDialog(
                onDismissRequest = dismiss,
                properties =
                    DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
            ) {
                Surface(
                    modifier = Modifier.padding(20.dp).widthIn(max = 480.dp).fillMaxWidth(),
                    shape = CardShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    form()
                }
            }
        }

        RenameDialog(
            visible = subscribeUiState.renameDialogVisible,
            value = subscribeUiState.newName,
            onValueChange = {
                subscribeViewModel.inputNewName(it)
            },
            onDismissRequest = {
                subscribeViewModel.hideRenameDialog()
            },
            onConfirm = {
                subscribeViewModel.renameFeed()
                subscribeViewModel.hideRenameDialog()
            }
        )

        TextFieldDialog(
            visible = subscribeUiState.newGroupDialogVisible,
            title = stringResource(R.string.create_new_group),
            icon = Icons.Outlined.CreateNewFolder,
            value = subscribeUiState.newGroupContent,
            placeholder = stringResource(R.string.name),
            onValueChange = {
                subscribeViewModel.inputNewGroup(it)
            },
            onDismissRequest = {
                subscribeViewModel.hideNewGroupDialog()
            },
            onConfirm = {
                subscribeViewModel.addNewGroup()
            }
        )
    }
}
