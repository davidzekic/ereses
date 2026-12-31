package me.ash.reader.ui.page.home.feeds.subscribe

import me.ash.reader.ui.theme.PillShape
import me.ash.reader.ui.theme.CardShape
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import me.ash.reader.R
import me.ash.reader.domain.model.group.Group
import me.ash.reader.ui.component.FeedIcon
import me.ash.reader.ui.component.base.RYSelectionChip
import me.ash.reader.ui.component.base.RYSwitch
import me.ash.reader.ui.component.base.Subtitle
import me.ash.reader.ui.page.settings.SettingItem
import me.ash.reader.ui.page.settings.SettingsGroup
import me.ash.reader.ui.theme.SmoothCornerShape

/** Title row of the dialog: a shaped badge, the title and an optional trailing action. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SubscribeHeader(
    title: String,
    subtitle: String?,
    iconUrl: String?,
    onClose: () -> Unit,
    onRename: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier.size(56.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            if (iconUrl.isNullOrEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.RssFeed,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                FeedIcon(feedName = title, iconUrl = iconUrl, size = 32.dp)
            }
        }
        Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        onRename?.let {
            IconButton(onClick = it) {
                Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.rename))
            }
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cancel))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SubscribeInput(
    state: TextFieldState,
    searching: Boolean,
    errorMessage: String?,
    showImport: Boolean,
    onSearch: () -> Unit,
    onImport: () -> Unit,
) {
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(100) // the dialog window has to be focused before the keyboard can open
        focusRequester.requestFocus()
    }

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        TextField(
            state = state,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            readOnly = searching,
            lineLimits = TextFieldLineLimits.SingleLine,
            placeholder = { Text(stringResource(R.string.feed_or_site_url)) },
            isError = errorMessage != null,
            supportingText = errorMessage?.let { { Text(it) } },
            keyboardOptions =
                KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Search),
            onKeyboardAction = { onSearch() },
            shape = PillShape,
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    errorContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                ),
            trailingIcon = {
                if (state.text.isEmpty()) {
                    IconButton(
                        onClick = {
                            context
                                .getSystemService(ClipboardManager::class.java)
                                .primaryClip
                                ?.getItemAt(0)
                                ?.coerceToText(context)
                                ?.let { state.setTextAndPlaceCursorAtEnd(it.toString()) }
                        }
                    ) {
                        Icon(Icons.Rounded.ContentPaste, stringResource(R.string.paste))
                    }
                } else if (!searching) {
                    IconButton(onClick = { state.clearText() }) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.clear))
                    }
                }
            },
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onSearch,
            enabled = !searching && state.text.isNotBlank(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            if (searching) {
                LoadingIndicator(modifier = Modifier.size(32.dp))
            } else {
                Text(
                    stringResource(R.string.search),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        if (showImport) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onImport,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null)
                Text(
                    stringResource(R.string.import_from_opml),
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubscribeConfigure(
    state: SubscribeState.Configure,
    groups: List<Group>,
    onToggleFullContent: () -> Unit,
    onToggleBrowser: () -> Unit,
    onToggleNotification: () -> Unit,
    onGroupClick: (String) -> Unit,
    onNewGroup: () -> Unit,
    onSubscribe: () -> Unit,
) {
    Column {
        SettingsGroup {
            PresetItem(
                Icons.Rounded.Subject,
                stringResource(R.string.parse_full_content),
                state.fullContent,
                onToggleFullContent,
            )
            PresetItem(
                Icons.Rounded.OpenInBrowser,
                stringResource(R.string.open_in_browser),
                state.browser,
                onToggleBrowser,
            )
            PresetItem(
                Icons.Rounded.Notifications,
                stringResource(R.string.allow_notification),
                state.notification,
                onToggleNotification,
            )
        }
        Spacer(Modifier.height(16.dp))
        Subtitle(
            modifier = Modifier.padding(horizontal = 24.dp),
            text = stringResource(R.string.add_to_group),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            groups.forEach {
                RYSelectionChip(content = it.name, selected = it.id == state.selectedGroupId) {
                    onGroupClick(it.id)
                }
            }
            Box(
                modifier =
                    Modifier.align(Alignment.CenterVertically)
                        .size(40.dp)
                        .clip(CardShape)
                        .clickable(onClick = onNewGroup),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.create_new_group),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onSubscribe,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.subscribe), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PresetItem(icon: ImageVector, title: String, checked: Boolean, onToggle: () -> Unit) {
    SettingItem(title = title, icon = icon, onClick = onToggle) {
        RYSwitch(activated = checked, onClick = onToggle)
    }
}
