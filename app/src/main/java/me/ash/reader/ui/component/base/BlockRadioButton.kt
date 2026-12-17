package me.ash.reader.ui.component.base

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BlockRadioButton(
    modifier: Modifier = Modifier,
    selected: Int = 0,
    onSelected: (Int) -> Unit,
    itemRadioGroups: List<BlockRadioGroupButtonItem> = listOf(),
) {

    Column {
        ConnectedChoice(
            modifier = modifier.padding(horizontal = 24.dp),
            options = itemRadioGroups.map { it.text },
            selected = selected,
        ) { index ->
            onSelected(index)
            itemRadioGroups[index].onClick()
        }
        Spacer(modifier = Modifier.height(24.dp))
        itemRadioGroups[selected].content()
    }
}

data class BlockRadioGroupButtonItem(
    val text: String,
    val onClick: () -> Unit = {},
    val content: @Composable () -> Unit,
)