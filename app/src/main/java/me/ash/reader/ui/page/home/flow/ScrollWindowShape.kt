package me.ash.reader.ui.page.home.flow

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import me.ash.reader.ui.theme.SmoothCornerShape

/**
 * The window the article list scrolls inside: its top corners are rounded like the date chips and line up with the card
 * edges, so cards leaving the screen slide under a soft edge instead of being cut off flat. The
 * bottom is left open.
 */
object ScrollWindowShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val inset = with(density) { 16.dp.toPx() }
        val radius = with(density) { 18.dp.toPx() }
        // Taller than the viewport, which puts the bottom corners out of sight.
        val window =
            SmoothCornerShape(18.dp)
                .createOutline(
                    Size(size.width - 2 * inset, size.height + 2 * radius),
                    layoutDirection,
                    density,
                )
        val path = Path().apply { addOutline(window) }
        path.translate(Offset(inset, 0f))
        return Outline.Generic(path)
    }
}
