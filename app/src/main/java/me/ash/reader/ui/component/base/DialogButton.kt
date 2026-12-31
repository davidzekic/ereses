package me.ash.reader.ui.component.base

import me.ash.reader.ui.theme.PressedRadius
import me.ash.reader.ui.theme.CardRadius
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.interaction.rememberPressShape

enum class DialogButtonRole {
    Confirm,
    Dismiss,
}

val LocalDialogButtonRole = compositionLocalOf<DialogButtonRole?> { null }

/**
 * Dialog action button: filled for the confirm slot of [RYDialog], outlined for the dismiss slot and
 * a plain text button elsewhere. Its corners ease between two G2 (smooth) radii on press.
 */
@Composable
fun DialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberPressShape(interactionSource, rest = CardRadius, pressed = PressedRadius)
    val fullWidth = modifier.fillMaxWidth().heightIn(min = 56.dp)
    when (LocalDialogButtonRole.current) {
        DialogButtonRole.Confirm ->
            Button(
                onClick = onClick,
                modifier = fullWidth,
                enabled = enabled,
                shape = shape,
                interactionSource = interactionSource,
                content = content,
            )
        DialogButtonRole.Dismiss ->
            OutlinedButton(
                onClick = onClick,
                modifier = fullWidth,
                enabled = enabled,
                shape = shape,
                interactionSource = interactionSource,
                content = content,
            )
        null ->
            TextButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                shape = shape,
                interactionSource = interactionSource,
                content = content,
            )
    }
}
