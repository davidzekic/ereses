package me.ash.reader.ui.page.home.flow

import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import androidx.compose.foundation.layout.size
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import me.ash.reader.R
import me.ash.reader.domain.model.general.Filter
import me.ash.reader.ui.motion.popOnSelect
import me.ash.reader.ui.theme.HeroFontFamily

/** Oversized list title that scrolls away with the content; the top bar picks it up afterwards. */
@Composable
fun FlowHeroHeader(
    title: String,
    subtitle: String?,
    headingModifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp)
    ) {
      androidx.compose.foundation.layout.Column(modifier = headingModifier.fillMaxWidth()) {
        BasicText(
            text = title,
            style =
                TextStyle(
                    fontFamily = HeroFontFamily,
                    color = MaterialTheme.colorScheme.primary,
                    lineHeight = 1.em,
                    lineHeightStyle =
                        LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both,
                        ),
                ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            autoSize = TextAutoSize.StepBased(minFontSize = 48.sp, maxFontSize = 112.sp, stepSize = 2.sp),
        )
        if (subtitle != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            )
        }
      }
    }
}

/**
 * Floating toolbar of the article list: the filters as toggles (the checked one shows its name).
 * "Mark all as read" has no button of its own: it is a long press on the checked filter.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FlowToolbar(
    filter: Filter,
    markAsReadOpen: Boolean,
    modifier: Modifier = Modifier,
    onFilter: (Filter) -> Unit,
    onMarkAllAsRead: (() -> Unit)?,
    vertical: Boolean = false,
) {
    val view = LocalView.current
    val longPressTimeout = LocalViewConfiguration.current.longPressTimeoutMillis
    val markAllLabel = stringResource(R.string.mark_all_as_read)
    val buttons: @Composable () -> Unit = {
        Filter.values.forEachIndexed { index, item ->
            val checked = item == filter
            val markAll = onMarkAllAsRead.takeIf { checked }
            val currentMarkAll by rememberUpdatedState(markAll)
            val interactionSource = remember { MutableInteractionSource() }
            // ToggleButton has no long click, so time the press and swallow the click after it.
            var longPressed by remember { mutableStateOf(false) }
            LaunchedEffect(interactionSource) {
                interactionSource.interactions.collectLatest {
                    if (it is PressInteraction.Press) {
                        longPressed = false
                        delay(longPressTimeout)
                        currentMarkAll?.let { action ->
                            longPressed = true
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            action()
                        }
                    }
                }
            }
            if (index > 0) Spacer(Modifier.size(4.dp))
            ToggleButton(
                checked = checked,
                onCheckedChange = {
                    if (longPressed) {
                        longPressed = false
                    } else {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        // While the date choices are open, a tap on the same filter closes them.
                        if (markAsReadOpen && markAll != null) markAll() else onFilter(item)
                    }
                },
                modifier =
                    Modifier.height(48.dp)
                        .then(if (vertical) Modifier.width(48.dp) else Modifier)
                        .semantics {
                        if (markAll != null) {
                            onLongClick(markAllLabel) {
                                markAll()
                                true
                            }
                        }
                    },
                interactionSource = interactionSource,
                contentPadding = PaddingValues(horizontal = if (vertical) 0.dp else 16.dp),
                // At the side they wear the square smooth corners of the bar buttons.
                shapes =
                    ToggleButtonDefaults.shapes(
                        shape = if (vertical) SideShape else CircleShape,
                        checkedShape = if (vertical) SideShape else CircleShape,
                    ),
                colors =
                    ToggleButtonDefaults.toggleButtonColors(
                        containerColor = Color.Transparent,
                        contentColor =
                            if (vertical) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                        checkedContainerColor =
                            if (vertical) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                        checkedContentColor =
                            if (vertical) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.primaryContainer,
                    ),
            ) {
                Icon(
                    imageVector = if (checked) item.iconFilled else item.iconOutline,
                    contentDescription = item.toName(),
                    modifier = Modifier.popOnSelect(checked),
                )
                AnimatedVisibility(
                    visible = checked && !vertical,
                    enter = fadeIn() + expandHorizontally(expandFrom = Alignment.Start),
                    exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(8.dp))
                        Text(text = item.toName(), maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
    if (vertical) {
        // As wide as the back button above it, and of the same make.
        Column(
            modifier =
                modifier
                    .width(56.dp)
                    .clip(SmoothCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            buttons()
        }
    } else {
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = modifier,
            colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
            contentPadding = PaddingValues(8.dp),
        ) {
            buttons()
        }
    }
}

private val SideShape = SmoothCornerShape(20.dp)
