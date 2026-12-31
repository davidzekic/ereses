package me.ash.reader.ui.page.home.feeds.drawer.feed

import me.ash.reader.ui.theme.groupShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.PressedRadius
import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.CardShape
import androidx.compose.ui.unit.Dp
import me.ash.reader.ui.component.reader.isPhoneLandscape
import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.domain.model.feed.Feed
import me.ash.reader.domain.model.group.Group
import me.ash.reader.ui.component.FeedIcon
import me.ash.reader.ui.component.base.RYSelectionChip
import me.ash.reader.ui.component.base.RYSwitch
import me.ash.reader.ui.component.base.Subtitle
import me.ash.reader.ui.interaction.rememberPressShape
import me.ash.reader.ui.page.settings.SettingItem
import me.ash.reader.ui.page.settings.SettingsGroup

/** What the account allows to be changed; services without a write API hide those rows. */
data class FeedCapabilities(val edit: Boolean, val move: Boolean, val delete: Boolean)

data class FeedActions(
    val refresh: () -> Unit,
    val markRead: () -> Unit,
    val copyLink: () -> Unit,
    val share: () -> Unit,
    val openLink: () -> Unit,
    val rename: () -> Unit,
    val changeUrl: () -> Unit,
    val reloadIcon: () -> Unit,
    val toggleFullContent: () -> Unit,
    val toggleBrowser: () -> Unit,
    val toggleNotification: () -> Unit,
    val moveToGroup: (String) -> Unit,
    val newGroup: () -> Unit,
    val clearArticles: () -> Unit,
    val unsubscribe: () -> Unit,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedOptionSheet(
    feed: Feed,
    groups: List<Group>,
    capabilities: FeedCapabilities,
    actions: FeedActions,
) {
    // A new feed starts at the top again.
    val scrollState = key(feed.id) { rememberScrollState() }
    // A side panel is as tall as the screen and bounds the list itself.
    val maxHeight =
        if (isPhoneLandscape()) Dp.Infinity
        else (LocalConfiguration.current.screenHeightDp * 0.85f).dp

    Column(modifier = Modifier.heightIn(max = maxHeight).verticalScroll(scrollState)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeedIcon(feedName = feed.name, iconUrl = feed.icon, size = 48.dp)
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(
                    text = feed.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                groups.firstOrNull { it.id == feed.groupId }?.let {
                    Text(
                        text = it.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
                GroupPlace(start = false, end = false),
                actions.markRead,
            )
            QuickAction(
                Icons.Rounded.ContentCopy,
                stringResource(R.string.copy_link),
                GroupPlace(start = false, end = false),
                actions.copyLink,
            )
            QuickAction(
                Icons.Rounded.Share,
                stringResource(R.string.share),
                GroupPlace(start = false),
                actions.share,
            )
        }
        Spacer(Modifier.height(20.dp))

        SectionTitle(stringResource(R.string.reading_page))
        SettingsGroup {
            ToggleItem(
                Icons.Rounded.Subject,
                stringResource(R.string.parse_full_content),
                feed.isFullContent,
                actions.toggleFullContent,
            )
            ToggleItem(
                Icons.Rounded.OpenInBrowser,
                stringResource(R.string.open_in_browser),
                feed.isBrowser,
                actions.toggleBrowser,
            )
            ToggleItem(
                Icons.Rounded.Notifications,
                stringResource(R.string.allow_notification),
                feed.isNotification,
                actions.toggleNotification,
            )
        }
        Spacer(Modifier.height(20.dp))

        SectionTitle(stringResource(R.string.feed))
        SettingsGroup {
            if (capabilities.edit) {
                SettingItem(
                    title = stringResource(R.string.rename),
                    desc = feed.name,
                    icon = Icons.Rounded.Edit,
                    onClick = actions.rename,
                )
                SettingItem(
                    title = stringResource(R.string.change_url),
                    desc = feed.url,
                    icon = Icons.Rounded.Link,
                    onClick = actions.changeUrl,
                )
            }
            SettingItem(
                title = stringResource(R.string.open_feed_link),
                desc = feed.url,
                icon = Icons.Rounded.OpenInBrowser,
                onClick = actions.openLink,
            )
            SettingItem(
                title = stringResource(R.string.reload_icon),
                icon = Icons.Rounded.Image,
                onClick = actions.reloadIcon,
            )
            SettingItem(
                title = stringResource(R.string.clear_articles),
                icon = Icons.Rounded.DeleteSweep,
                onClick = actions.clearArticles,
            )
        }

        if (capabilities.move) {
            Spacer(Modifier.height(20.dp))
            SectionTitle(stringResource(R.string.move_to_group))
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                groups.forEach {
                    RYSelectionChip(content = it.name, selected = it.id == feed.groupId) {
                        if (it.id != feed.groupId) actions.moveToGroup(it.id)
                    }
                }
                Box(
                    modifier =
                        Modifier.align(Alignment.CenterVertically)
                            .size(40.dp)
                            .clip(CardShape)
                            .clickable(onClick = actions.newGroup),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.create_new_group),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        if (capabilities.delete) {
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = actions.unsubscribe,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
            ) {
                Text(
                    text = stringResource(R.string.unsubscribe),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Subtitle(modifier = Modifier.padding(horizontal = 24.dp), text = text)
}

@Composable
private fun ToggleItem(icon: ImageVector, title: String, checked: Boolean, onToggle: () -> Unit) {
    SettingItem(title = title, icon = icon, onClick = onToggle) {
        RYSwitch(activated = checked, onClick = onToggle)
    }
}

@Composable
internal fun androidx.compose.foundation.layout.RowScope.QuickAction(
    icon: ImageVector,
    label: String,
    place: GroupPlace,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier.weight(1f).height(88.dp),
        shape = groupShape(place, interactionSource),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
