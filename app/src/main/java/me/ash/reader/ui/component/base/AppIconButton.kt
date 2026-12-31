package me.ash.reader.ui.component.base

import me.ash.reader.ui.theme.connectedShape
import me.ash.reader.ui.theme.GroupPlace
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.interaction.rememberPressRadius
import me.ash.reader.ui.theme.PressedRadius

/** Set by top bars, so the [FeedbackIconButton]s placed in them become [AppIconButton]s. */
val LocalInTopBar = compositionLocalOf { false }

/** The size of every button that stands by itself. */
val ButtonSize = 48.dp

/** Height of a top bar: the buttons with 8dp above and below. */
val TopBarHeight = ButtonSize + 16.dp

/** A round shape that squares up a little while pressed, for a control [height] tall. */
@Composable
fun rememberControlShape(interaction: MutableInteractionSource, height: Dp = ButtonSize) =
    RoundedCornerShape(
        rememberPressRadius(interaction, rest = height / 2, pressed = PressedRadius)
    )

/** The one button of the app: the way back, and the actions beside it. */
@Composable
fun AppIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    container: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    /** Where it stands among the buttons it is grouped with; null for one on its own. */
    place: GroupPlace? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .size(ButtonSize)
                .clip(
                    if (place == null) rememberControlShape(interaction)
                    else connectedShape(place, ButtonSize, interaction)
                )
                .background(container)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor, content = content)
    }
}

@Composable
fun AppIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    place: GroupPlace? = null,
) {
    AppIconButton(
        onClick = onClick,
        modifier = modifier,
        container = container,
        contentColor = contentColor,
        place = place,
    ) {
        Icon(icon, contentDescription = description)
    }
}
