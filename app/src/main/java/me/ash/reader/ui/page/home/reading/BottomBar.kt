package me.ash.reader.ui.page.home.reading

import me.ash.reader.ui.page.reader.ReaderActionButton
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material3.IconButton
import androidx.compose.ui.Modifier

import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material.icons.rounded.WatchLater
import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import android.view.HapticFeedbackConstants
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import me.ash.reader.ui.ext.showToast
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ash.reader.R

/** Every button in the bar and its player shares one corner radius. */
val ToolbarButtonShape = SmoothCornerShape(16.dp)

/** The buttons of an article, for the toolbar across the bottom and the rail of a wide screen. */
@Composable
fun ArticleButtons(
    isFullContent: Boolean,
    isAutoScrolling: Boolean,
    ttsButton: @Composable () -> Unit,
    onFullContent: (isFullContent: Boolean) -> Unit,
    onStyle: () -> Unit,
    // Null where the text cannot be searched.
    onSearch: (() -> Unit)?,
    onAutoScroll: () -> Unit,
) {
    val feedback = rememberFeedback()
    if (onSearch != null) {
        IconButton(onClick = onSearch) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = stringResource(R.string.search_in_article),
            )
        }
    }
    IconButton(onClick = onStyle) {
        Icon(
            Icons.Rounded.FormatSize,
            contentDescription = stringResource(R.string.reading_page),
        )
    }
    ttsButton()
    ToolbarToggle(
        checked = isAutoScrolling,
        onIcon = Icons.Rounded.KeyboardDoubleArrowDown,
        offIcon = Icons.Rounded.KeyboardDoubleArrowDown,
        contentDescription =
            stringResource(
                if (isAutoScrolling) R.string.auto_scroll_stop else R.string.auto_scroll
            ),
        onToggle = onAutoScroll,
    )
    ToolbarToggle(
        checked = isFullContent,
        onIcon = Icons.AutoMirrored.Rounded.Article,
        offIcon = Icons.AutoMirrored.Outlined.Article,
        contentDescription = stringResource(R.string.parse_full_content),
    ) {
        feedback(if (isFullContent) R.string.toast_summary_content else R.string.toast_full_content)
        onFullContent(!isFullContent)
    }
}

@Composable
private fun rememberFeedback(): (Int) -> Unit {
    val view = LocalView.current
    val context = LocalContext.current
    return { message ->
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        context.showToast(context.getString(message))
    }
}

/** What is done to an article rather than while reading it, behind a button at the top. */
@Composable
fun ArticleMenu(
    isUnread: Boolean,
    isStarred: Boolean,
    isReadLater: Boolean,
    onUnread: (isUnread: Boolean) -> Unit,
    onStarred: (isStarred: Boolean) -> Unit,
    onReadLater: (isReadLater: Boolean) -> Unit,
) {
    val feedback = rememberFeedback()
    var expanded by remember { mutableStateOf(false) }
    Box {
        ReaderActionButton(
            icon = Icons.Rounded.MoreVert,
            description = stringResource(R.string.more_actions),
            onClick = { expanded = true },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = SmoothCornerShape(24.dp),
            shadowElevation = 0.dp,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            @Composable
            fun item(icon: ImageVector, label: Int, toast: Int, onClick: () -> Unit) {
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    leadingIcon = { Icon(icon, contentDescription = null) },
                    onClick = {
                        expanded = false
                        feedback(toast)
                        onClick()
                    },
                )
            }
            item(
                if (isUnread) Icons.Outlined.MarkEmailRead else Icons.Rounded.MarkEmailUnread,
                if (isUnread) R.string.mark_as_read else R.string.mark_as_unread,
                if (isUnread) R.string.toast_marked_read else R.string.toast_marked_unread,
            ) {
                onUnread(!isUnread)
            }
            item(
                if (isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                if (isStarred) R.string.mark_as_unstar else R.string.mark_as_starred,
                if (isStarred) R.string.toast_unstarred else R.string.toast_starred,
            ) {
                onStarred(!isStarred)
            }
            item(
                if (isReadLater) Icons.Rounded.WatchLater else Icons.Outlined.WatchLater,
                if (isReadLater) R.string.remove_from_read_later else R.string.read_later,
                if (isReadLater) R.string.toast_removed_read_later
                else R.string.toast_added_read_later,
            ) {
                onReadLater(!isReadLater)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ToolbarToggle(
    checked: Boolean,
    onIcon: ImageVector,
    offIcon: ImageVector,
    contentDescription: String,
    onToggle: () -> Unit,
) {
    FilledIconToggleButton(
        modifier = Modifier.size(48.dp),
        checked = checked,
        onCheckedChange = { onToggle() },
        shape = ToolbarButtonShape,
        colors =
            IconButtonDefaults.filledIconToggleButtonColors(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                checkedContainerColor = MaterialTheme.colorScheme.primary,
                checkedContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    ) {
        Icon(
            imageVector = if (checked) onIcon else offIcon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp),
        )
    }
}
