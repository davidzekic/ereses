package me.ash.reader.ui.component.base

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.interaction.rememberPressShape

/**
 * Dialog action button. Its corners ease between two G2 (smooth) radii on press, so it keeps the
 * same continuous curvature as the rest of the app instead of the stock circular corners.
 */
@Composable
fun DialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = rememberPressShape(interactionSource, rest = 20.dp, pressed = 10.dp),
        interactionSource = interactionSource,
        content = content,
    )
}
