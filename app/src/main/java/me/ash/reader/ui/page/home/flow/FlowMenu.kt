package me.ash.reader.ui.page.home.flow

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.domain.model.feed.Feed
import me.ash.reader.ui.component.base.AppIconButton
import me.ash.reader.ui.component.base.MenuGroup
import me.ash.reader.ui.component.base.MenuItem
import me.ash.reader.ui.theme.CardShape
import me.ash.reader.ui.theme.GroupPlace

/**
 * The menu beside the search of the article list. What it offers follows the list: the switches of
 * a feed, and the way to all the options of a feed or a category.
 */
@Composable
fun FlowMenu(
    /** The feed being listed with its switches as they stand, null for any other list. */
    feed: Feed?,
    onOpen: () -> Unit,
    onRefresh: () -> Unit,
    onMarkAllAsRead: (() -> Unit)?,
    onToggleFullContent: () -> Unit,
    onToggleBrowser: () -> Unit,
    onToggleNotification: () -> Unit,
    onAllOptions: (() -> Unit)?,
) {
    var expanded by remember { mutableStateOf(false) }
    fun close(then: () -> Unit) {
        expanded = false
        then()
    }
    Box {
        AppIconButton(
            icon = Icons.Rounded.MoreVert,
            description = stringResource(R.string.more_actions),
            place = GroupPlace(start = false, end = true),
            onClick = {
                onOpen()
                expanded = true
            },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = DpOffset(x = 0.dp, y = 8.dp),
            shape = CardShape,
            shadowElevation = 0.dp,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            MenuGroup {
                MenuItem(Icons.Rounded.Refresh, stringResource(R.string.refresh)) {
                    close(onRefresh)
                }
                if (onMarkAllAsRead != null) {
                    MenuItem(Icons.Outlined.DoneAll, stringResource(R.string.mark_all_as_read)) {
                        close(onMarkAllAsRead)
                    }
                }
                // The switches leave the menu open, so that their new color is seen.
                if (feed != null) {
                    MenuItem(
                        icon = Icons.Outlined.Article,
                        text = stringResource(R.string.parse_full_content),
                        checked = feed.isFullContent,
                        onClick = onToggleFullContent,
                    )
                    MenuItem(
                        icon = Icons.Outlined.OpenInBrowser,
                        text = stringResource(R.string.open_in_browser),
                        checked = feed.isBrowser,
                        onClick = onToggleBrowser,
                    )
                    MenuItem(
                        icon = Icons.Outlined.Notifications,
                        text = stringResource(R.string.allow_notification),
                        checked = feed.isNotification,
                        onClick = onToggleNotification,
                    )
                }
                if (onAllOptions != null) {
                    MenuItem(Icons.Outlined.Settings, stringResource(R.string.options)) {
                        close(onAllOptions)
                    }
                }
            }
        }
    }
}
