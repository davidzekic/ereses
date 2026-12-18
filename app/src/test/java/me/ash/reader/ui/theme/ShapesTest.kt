package me.ash.reader.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import org.junit.Assert.assertTrue
import org.junit.Test

class ShapesTest {

    /** Material buttons cast the theme shapes on press; any other type crashes the app. */
    @Test
    fun themeShapesAreRoundedCornerShapes() {
        listOf(Shapes.extraSmall, Shapes.small, Shapes.medium, Shapes.large, Shapes.extraLarge)
            .forEach { assertTrue(it is RoundedCornerShape) }
    }
}
