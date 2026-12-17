package me.ash.reader.ui.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import android.view.SoundEffectConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.ash.reader.domain.model.general.Filter
import me.ash.reader.infrastructure.preference.FlowFilterBarStylePreference
import me.ash.reader.infrastructure.preference.LocalThemeIndex
import me.ash.reader.ui.ext.surfaceColorAtElevation
import me.ash.reader.ui.theme.palette.onDark

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FilterBar(
    modifier: Modifier = Modifier,
    filter: Filter,
    filterBarStyle: Int,
    filterBarFilled: Boolean,
    filterBarPadding: Dp,
    filterBarTonalElevation: Dp,
    filterOnClick: (Filter) -> Unit = {},
) {
    val view = LocalView.current
    val bounds = remember { mutableMapOf<Int, ClosedFloatingPointRange<Float>>() }
    val currentFilter by rememberUpdatedState(filter)
    val currentOnClick by rememberUpdatedState(filterOnClick)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                // The stored side padding (60dp by default) is too wide for a labelled bar.
                .padding(horizontal = minOf(filterBarPadding, 16.dp), vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier =
                    Modifier.padding(6.dp)
                        .selectableGroup()
                        .pointerInput(Unit) {
                            // Scrub across the bar to switch pages.
                            detectHorizontalDragGestures { change, _ ->
                                val x = change.position.x
                                val target =
                                    bounds.entries.firstOrNull { x in it.value }?.key?.let { idx ->
                                        Filter.values.firstOrNull { it.index == idx }
                                    }
                                if (target != null && target != currentFilter) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    currentOnClick(target)
                                }
                            }
                        },
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Filter.values.forEach { item ->
                    val selected = filter == item
                    val itemName = item.toName()
                    // The selected page always shows its name; the label animates in and out.
                    val showLabel =
                        selected || filterBarStyle == FlowFilterBarStylePreference.IconLabel.value
                    ToggleButton(
                        checked = selected,
                        onCheckedChange = {
                            view.playSoundEffect(SoundEffectConstants.CLICK)
                            filterOnClick(item)
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier =
                            Modifier.defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
                                .height(52.dp)
                                .onGloballyPositioned {
                                    val left = it.positionInParent().x
                                    bounds[item.index] = left..(left + it.size.width)
                                }
                                .semantics {
                                role = Role.RadioButton
                                contentDescription = itemName
                            },
                        shapes =
                            ToggleButtonDefaults.shapes(
                                shape = CircleShape,
                                pressedShape = RoundedCornerShape(16.dp),
                                checkedShape = CircleShape,
                            ),
                        colors =
                            ToggleButtonDefaults.toggleButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.surface,
                                checkedContainerColor = MaterialTheme.colorScheme.surface,
                                checkedContentColor = MaterialTheme.colorScheme.primary,
                            ),
                    ) {
                        Icon(
                            imageVector =
                                if (selected && filterBarFilled) item.iconFilled
                                else item.iconOutline,
                            contentDescription = null,
                        )
                        AnimatedVisibility(
                            visible = showLabel,
                            enter = fadeIn() + expandHorizontally(expandFrom = Alignment.Start),
                            exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = item.toName(), maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
    }
}
