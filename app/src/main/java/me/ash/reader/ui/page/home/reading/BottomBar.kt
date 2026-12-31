package me.ash.reader.ui.page.home.reading

import me.ash.reader.ui.page.reader.ReaderActionButton
import me.ash.reader.ui.page.reader.ReaderMenu
import me.ash.reader.ui.page.reader.ReaderBarButton
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.material3.Text
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import me.ash.reader.R

/** Every button in the bar and its player shares one corner radius. */
val ToolbarButtonShape = SmoothCornerShape(16.dp)

/** The buttons of an article, for the toolbar across the bottom and the rail of a wide screen. */
@Composable
fun ArticleButtons(
    isAutoScrolling: Boolean,
    ttsButton: @Composable () -> Unit,
    onStyle: () -> Unit,
    // Null where the text cannot be searched.
    onSearch: (() -> Unit)?,
    onAutoScroll: () -> Unit,
) {
    if (onSearch != null) {
        ReaderBarButton(
            icon = Icons.Rounded.Search,
            description = stringResource(R.string.search_in_article),
            onClick = onSearch,
        )
    }
    ReaderBarButton(
        icon = Icons.Rounded.FormatSize,
        description = stringResource(R.string.reading_page),
        onClick = onStyle,
    )
    ttsButton()
    ReaderBarButton(
        icon = Icons.Rounded.KeyboardDoubleArrowDown,
        description =
            stringResource(if (isAutoScrolling) R.string.auto_scroll_stop else R.string.auto_scroll),
        onClick = onAutoScroll,
        checked = isAutoScrolling,
    )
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
    onShare: () -> Unit,
) {
    val feedback = rememberFeedback()
    ReaderMenu { close ->
        @Composable
        fun item(icon: ImageVector, label: Int, toast: Int, onClick: () -> Unit) {
            DropdownMenuItem(
                text = { Text(stringResource(label)) },
                leadingIcon = { Icon(icon, contentDescription = null) },
                onClick = {
                    close()
                    feedback(toast)
                    onClick()
                },
            )
        }
        DropdownMenuItem(
            text = { Text(stringResource(R.string.share)) },
            leadingIcon = { Icon(Icons.Outlined.Share, contentDescription = null) },
            onClick = {
                close()
                onShare()
            },
        )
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
            if (isReadLater) R.string.toast_removed_read_later else R.string.toast_added_read_later,
        ) {
            onReadLater(!isReadLater)
        }
    }
}
