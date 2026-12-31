package me.ash.reader.ui.page.home.feeds.drawer.group

import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import androidx.compose.ui.unit.Dp
import me.ash.reader.ui.component.reader.isPhoneLandscape
import me.ash.reader.ui.component.base.ConnectedChoice
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.domain.model.group.Group
import me.ash.reader.ui.component.base.RYSelectionChip
import me.ash.reader.ui.page.home.feeds.drawer.feed.QuickAction
import me.ash.reader.ui.page.home.feeds.drawer.feed.SectionTitle
import me.ash.reader.ui.page.settings.SettingItem
import me.ash.reader.ui.page.settings.SettingsGroup

data class GroupActions(
    val refresh: () -> Unit,
    val markRead: () -> Unit,
    /** Null when the account can't rename groups. */
    val rename: (() -> Unit)?,
    val allNotifications: () -> Unit,
    val allFullContent: () -> Unit,
    val allBrowser: () -> Unit,
    val clearArticles: () -> Unit,
    val moveAllTo: (Group) -> Unit,
    /** Null for the default group and for accounts that can't delete. */
    val delete: (() -> Unit)?,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupOptionSheet(
    group: Group,
    feedCount: Int,
    moveTargets: List<Group>,
    actions: GroupActions,
    hidden: Boolean = false,
    onToggleHidden: (() -> Unit)? = null,
    large: Boolean = false,
    onSizeChange: ((Boolean) -> Unit)? = null,
) {
    val scrollState = key(group.id) { rememberScrollState() }
    // A side panel is as tall as the screen and bounds the list itself.
    val maxHeight =
        if (isPhoneLandscape()) Dp.Infinity
        else (LocalConfiguration.current.screenHeightDp * 0.85f).dp

    Column(modifier = Modifier.heightIn(max = maxHeight).verticalScroll(scrollState)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier.size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(
                    text = group.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${stringResource(R.string.feeds)} · $feedCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(GroupGap),
        ) {
            QuickAction(
                Icons.Rounded.Refresh,
                stringResource(R.string.refresh),
                GroupPlace(end = false),
                actions.refresh,
            )
            QuickAction(
                Icons.Rounded.DoneAll,
                stringResource(R.string.mark_read),
                GroupPlace(start = false, end = actions.rename == null),
                actions.markRead,
            )
            actions.rename?.let {
                QuickAction(
                    Icons.Rounded.Edit,
                    stringResource(R.string.rename),
                    GroupPlace(start = false),
                    it,
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        onSizeChange?.let {
            CardSizeChoice(large = large, onChange = it)
            Spacer(Modifier.height(20.dp))
        }

        onToggleHidden?.let { toggle ->
            SettingsGroup {
                SettingItem(
                    title =
                        stringResource(
                            if (hidden) R.string.show_on_home else R.string.hide_from_home
                        ),
                    icon = if (hidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    onClick = toggle,
                )
            }
            Spacer(Modifier.height(20.dp))
        }

        SectionTitle(stringResource(R.string.apply_to_all_feeds))
        SettingsGroup {
            SettingItem(
                title = stringResource(R.string.parse_full_content),
                icon = Icons.Rounded.Subject,
                onClick = actions.allFullContent,
            )
            SettingItem(
                title = stringResource(R.string.open_in_browser),
                icon = Icons.Rounded.OpenInBrowser,
                onClick = actions.allBrowser,
            )
            SettingItem(
                title = stringResource(R.string.allow_notification),
                icon = Icons.Rounded.Notifications,
                onClick = actions.allNotifications,
            )
            SettingItem(
                title = stringResource(R.string.clear_articles),
                icon = Icons.Rounded.DeleteSweep,
                onClick = actions.clearArticles,
            )
        }

        if (moveTargets.isNotEmpty() && feedCount > 0) {
            Spacer(Modifier.height(20.dp))
            SectionTitle(stringResource(R.string.move_all_feeds))
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                moveTargets.forEach {
                    RYSelectionChip(content = it.name, selected = false) { actions.moveAllTo(it) }
                }
            }
        }

        actions.delete?.let { delete ->
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = delete,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
            ) {
                Text(
                    text = stringResource(R.string.delete_group),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

/** Small or large, for a card on the home page. */
@Composable
fun CardSizeChoice(large: Boolean, onChange: (Boolean) -> Unit) {
    Column {
        SectionTitle(stringResource(R.string.card_size))
        ConnectedChoice(
            options =
                listOf(stringResource(R.string.card_small), stringResource(R.string.card_large)),
            selected = if (large) 1 else 0,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            onChange(it == 1)
        }
    }
}
