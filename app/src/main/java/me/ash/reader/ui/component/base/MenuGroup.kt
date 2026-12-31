package me.ash.reader.ui.component.base

import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.GroupInnerRadius
import me.ash.reader.ui.theme.SmoothCornerShape

// Concentric with the menu: its radius minus the margin around the group.
private val MenuGroupShape = SmoothCornerShape(20.dp)

/** The items of a popup menu, as one group. */
@Composable
fun MenuGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp).clip(MenuGroupShape),
        verticalArrangement = Arrangement.spacedBy(GroupGap),
        content = content,
    )
}

@Composable
fun MenuItem(
    icon: ImageVector?,
    text: String,
    enabled: Boolean = true,
    /** For a switch: whether it is on, which shows in its color. */
    checked: Boolean? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = SmoothCornerShape(GroupInnerRadius),
        color =
            if (checked == true) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondaryContainer,
        contentColor =
            if (checked == true) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondaryContainer,
        modifier =
            if (checked == null) Modifier else Modifier.semantics { selected = checked },
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .alpha(if (enabled) 1f else 0.38f)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) Icon(icon, contentDescription = null, Modifier.size(20.dp))
            Text(text, style = MaterialTheme.typography.titleSmall)
        }
    }
}
