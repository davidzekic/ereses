package me.ash.reader.ui.component.base

import me.ash.reader.ui.theme.connectedShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import androidx.compose.runtime.remember
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConnectedChoice(
    options: List<String>,
    selected: Int,
    modifier: Modifier = Modifier,
    onSelected: (Int) -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GroupGap),
    ) {
        options.forEachIndexed { index, label ->
            val interaction = remember { MutableInteractionSource() }
            // One shape for every state: the chosen one differs only in color.
            val shape = connectedShape(GroupPlace(start = index == 0, end = index == options.lastIndex), 48.dp, interaction)
            ToggleButton(
                checked = index == selected,
                onCheckedChange = { onSelected(index) },
                modifier =
                    Modifier.weight(1f).heightIn(min = 48.dp).semantics { role = Role.RadioButton },
                shapes =
                    ToggleButtonDefaults.shapes(
                        shape = shape,
                        pressedShape = shape,
                        checkedShape = shape,
                    ),
                interactionSource = interaction,
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
