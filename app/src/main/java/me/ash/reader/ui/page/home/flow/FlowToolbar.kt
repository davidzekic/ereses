package me.ash.reader.ui.page.home.flow

import me.ash.reader.ui.motion.popOnSelect
import me.ash.reader.ui.theme.SmoothCornerShape
import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import me.ash.reader.R
import me.ash.reader.domain.model.general.Filter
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
 * Floating toolbar of the article list: the three filters as connected toggles (the checked one
 * shows its name) and "mark all as read" as the vibrant FAB.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FlowToolbar(
    filter: Filter,
    markAsReadOpen: Boolean,
    modifier: Modifier = Modifier,
    onFilter: (Filter) -> Unit,
    onMarkAllAsRead: (() -> Unit)?,
) {
    val view = LocalView.current
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
        floatingActionButton = {
            if (onMarkAllAsRead != null) {
                FloatingToolbarDefaults.VibrantFloatingActionButton(
                    shape = SmoothCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onMarkAllAsRead()
                    },
                ) {
                    Icon(
                        imageVector = if (markAsReadOpen) Icons.Rounded.Close else Icons.Rounded.DoneAll,
                        contentDescription = stringResource(R.string.mark_all_as_read),
                    )
                }
            }
        },
    ) {
        Filter.values.forEach { item ->
            val checked = item == filter
            ToggleButton(
                checked = checked,
                onCheckedChange = {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                    onFilter(item)
                },
                contentPadding = PaddingValues(horizontal = 14.dp),
                shapes = ToggleButtonDefaults.shapes(checkedShape = CircleShape),
                colors =
                    ToggleButtonDefaults.toggleButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        checkedContainerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
            ) {
                Icon(
                    imageVector = if (checked) item.iconFilled else item.iconOutline,
                    contentDescription = item.toName(),
                    modifier = Modifier.popOnSelect(checked),
                )
                AnimatedVisibility(
                    visible = checked,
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
}
