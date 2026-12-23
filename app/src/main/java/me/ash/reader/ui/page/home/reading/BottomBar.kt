package me.ash.reader.ui.page.home.reading

import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material.icons.rounded.WatchLater
import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.LocalContentColor
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.alpha
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import me.ash.reader.ui.ext.showToast
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.LocalReadingRenderer
import me.ash.reader.infrastructure.preference.ReadingRendererPreference
import me.ash.reader.ui.component.base.CanBeDisabledIconButton
import me.ash.reader.ui.component.webview.BoldCharactersIcon

/** Every button in the bar and its player shares one corner radius. */
val ToolbarButtonShape = SmoothCornerShape(16.dp)

private val ToolbarPadding = 8.dp

/** Concentric with the buttons: their radius plus the padding around them. */
private val ToolbarShape = SmoothCornerShape(16.dp + ToolbarPadding)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BottomBar(
    isShow: Boolean,
    isUnread: Boolean,
    isStarred: Boolean,
    isReadLater: Boolean,
    isFullContent: Boolean,
    isBoldCharacters: Boolean,
    ttsButton: @Composable () -> Unit,
    ttsPlayer: @Composable () -> Unit = {},
    onUnread: (isUnread: Boolean) -> Unit = {},
    onStarred: (isStarred: Boolean) -> Unit = {},
    onReadLater: (isReadLater: Boolean) -> Unit = {},
    onFullContent: (isFullContent: Boolean) -> Unit = {},
    onBoldCharacters: () -> Unit = {},
    onReadAloud: () -> Unit = {},
) {
    val renderer = LocalReadingRenderer.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(1f),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = isShow,
            enter = slideInVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { it },
            exit = slideOutVertically(MaterialTheme.motionScheme.fastSpatialSpec()) { it },
        ) {
            val view = LocalView.current
            val context = LocalContext.current
            fun feedback(@androidx.annotation.StringRes message: Int) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                context.showToast(context.getString(message))
            }
            Column(
                modifier = Modifier.navigationBarsPadding().padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ttsPlayer()
                HorizontalFloatingToolbar(
                    expanded = true,
                    colors =
                        FloatingToolbarDefaults.standardFloatingToolbarColors(
                            toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            toolbarContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    shape = ToolbarShape,
                    contentPadding = PaddingValues(ToolbarPadding),
                ) {
                    ToolbarToggle(
                        checked = isUnread,
                        onIcon = Icons.Rounded.MarkEmailUnread,
                        offIcon = Icons.Outlined.MarkEmailRead,
                        contentDescription =
                            stringResource(if (isUnread) R.string.mark_as_read else R.string.mark_as_unread),
                    ) {
                        feedback(if (isUnread) R.string.toast_marked_read else R.string.toast_marked_unread)
                        onUnread(!isUnread)
                    }
                    ToolbarToggle(
                        checked = isStarred,
                        onIcon = Icons.Rounded.Star,
                        offIcon = Icons.Rounded.StarOutline,
                        contentDescription =
                            stringResource(if (isStarred) R.string.mark_as_unstar else R.string.mark_as_starred),
                    ) {
                        feedback(if (isStarred) R.string.toast_unstarred else R.string.toast_starred)
                        onStarred(!isStarred)
                    }
                    ToolbarToggle(
                        checked = isReadLater,
                        onIcon = Icons.Rounded.WatchLater,
                        offIcon = Icons.Outlined.WatchLater,
                        contentDescription =
                            stringResource(
                                if (isReadLater) R.string.remove_from_read_later
                                else R.string.read_later
                            ),
                    ) {
                        feedback(if (isReadLater) R.string.toast_removed_read_later else R.string.toast_added_read_later)
                        onReadLater(!isReadLater)
                    }
                    ttsButton()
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
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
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
