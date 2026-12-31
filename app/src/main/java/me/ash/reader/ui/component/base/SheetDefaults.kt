package me.ash.reader.ui.component.base

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import me.ash.reader.ui.theme.Spacing

/** The color of every sheet and side panel. */
val SheetColor: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceContainer

/** The title at the top of a sheet or a side panel. */
@Composable
fun SheetTitle(text: String, modifier: Modifier = Modifier) {
    PageTitle(
        text = text,
        small = true,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.padding(start = Spacing.xl, end = Spacing.xl, bottom = Spacing.l),
    )
}
