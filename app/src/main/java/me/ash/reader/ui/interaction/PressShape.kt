package me.ash.reader.ui.interaction

import me.ash.reader.ui.theme.CardRadius
import me.ash.reader.ui.theme.SmoothCornerShape
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun rememberPressShape(
    interactionSource: InteractionSource,
    rest: Dp = CardRadius,
    pressed: Dp = 12.dp,
): Shape = SmoothCornerShape(rememberPressRadius(interactionSource, rest, pressed))

/** The corner radius of [rememberPressShape], for what has to follow it from outside. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun rememberPressRadius(interactionSource: InteractionSource, rest: Dp, pressed: Dp): Dp {
    val isPressed by interactionSource.collectIsPressedAsState()
    val radius by
        animateDpAsState(
            targetValue = if (isPressed) pressed else rest,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "pressShape",
        )
    return radius.coerceAtLeast(0.dp)
}
