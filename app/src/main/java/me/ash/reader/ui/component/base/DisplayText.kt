package me.ash.reader.ui.component.base

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.interaction.alphaIndicationClickable

@Composable
fun DisplayText(
    modifier: Modifier = Modifier,
    text: String,
    desc: String,
    onTextClick: (() -> Unit)? = null,
) {
    val inPane = LocalInPane.current
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .alphaIndicationClickable(enabled = onTextClick != null) { onTextClick?.invoke() }
                .padding(
                    start = 24.dp,
                    top = if (inPane) 4.dp else 16.dp,
                    end = 24.dp,
                    bottom = if (inPane) 8.dp else 16.dp,
                )
                .fadeAtTop(restOffset = 16.dp)
    ) {
        PageTitle(text = text, small = inPane)
        RYExtensibleVisibility(visible = desc.isNotEmpty()) {
            Text(
                text = desc,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
