package me.ash.reader.ui.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import android.os.Build
import android.view.SoundEffectConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .padding(horizontal = filterBarPadding, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color =
                if (filterBarTonalElevation > 0.dp) {
                    MaterialTheme.colorScheme.surfaceColorAtElevation(filterBarTonalElevation)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.padding(8.dp).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Filter.values.forEach { item ->
                    val selected = filter == item
                    val showLabel =
                        when (filterBarStyle) {
                            FlowFilterBarStylePreference.IconLabel.value -> true
                            FlowFilterBarStylePreference.IconLabelOnlySelected.value -> selected
                            else -> false
                        }
                    ToggleButton(
                        checked = selected,
                        onCheckedChange = {
                            view.playSoundEffect(SoundEffectConstants.CLICK)
                            filterOnClick(item)
                        },
                        modifier =
                            Modifier.height(56.dp).semantics { role = Role.RadioButton },
                        shapes =
                            ToggleButtonDefaults.shapes(
                                shape = CircleShape,
                                pressedShape = RoundedCornerShape(16.dp),
                                checkedShape = CircleShape,
                            ),
                        colors =
                            ToggleButtonDefaults.toggleButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkedContainerColor = MaterialTheme.colorScheme.primary,
                                checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                    ) {
                        Icon(
                            imageVector =
                                if (selected && filterBarFilled) item.iconFilled
                                else item.iconOutline,
                            contentDescription = if (showLabel) null else item.toName(),
                        )
                        if (showLabel) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = item.toName(), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
