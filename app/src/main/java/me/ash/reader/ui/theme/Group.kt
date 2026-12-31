package me.ash.reader.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Items that follow one another form a group: they sit a hairline apart, with the card radius on
// the outer corners of the group and a tight one where they meet.

val GroupGap = 2.dp

val GroupInnerRadius = 6.dp

private val GroupPressedRadius = 20.dp

/** Which sides of an item are on the outside of its group. */
@Immutable
data class GroupPlace(
    val top: Boolean = true,
    val bottom: Boolean = true,
    val start: Boolean = true,
    val end: Boolean = true,
) {
    companion object {
        /** The place of the item at [index] in a column of [count]. */
        fun of(index: Int, count: Int) = GroupPlace(top = index == 0, bottom = index == count - 1)

        /** Away from every edge, for items in a column that is itself clipped to the card. */
        val Inner = GroupPlace(top = false, bottom = false, start = false, end = false)
    }
}

/** The shape of an item at [place]; with an [interaction] its corners answer to the press. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun groupShape(place: GroupPlace, interaction: InteractionSource? = null): Shape {
    val pressed = interaction?.collectIsPressedAsState()?.value == true
    val inner: Dp by
        animateDpAsState(
            targetValue = if (pressed) GroupPressedRadius else GroupInnerRadius,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "groupShape",
        )
    fun corner(first: Boolean, second: Boolean) =
        if (first && second) CardRadius else inner.coerceAtLeast(0.dp)
    return SmoothCornerShape(
        corner(place.top, place.start),
        corner(place.top, place.end),
        corner(place.bottom, place.end),
        corner(place.bottom, place.start),
    )
}

/** The margins of a card in a list that runs down the page: the edge outside, the hairline between. */
fun Modifier.groupPadding(place: GroupPlace): Modifier =
    padding(
        start = if (place.start) 16.dp else GroupGap / 2,
        end = if (place.end) 16.dp else GroupGap / 2,
        top = GroupGap / 2,
        bottom = GroupGap / 2,
    )
