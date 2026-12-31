package me.ash.reader.ui.page.settings.color.reading

import me.ash.reader.ui.theme.CardShape
import androidx.compose.runtime.remember
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.indication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.ui.component.reader.ReaderPalette
import me.ash.reader.ui.theme.SmoothCornerShape

/** A row of "Aa" tiles, one per palette, ending with the user's own colors. */
@Composable
fun PaletteRow(
    selected: Int,
    customBackground: Color,
    customText: Color,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ReaderPalette.presets.forEach {
            PaletteTile(
                name = stringResource(it.nameRes),
                background = it.background ?: MaterialTheme.colorScheme.surface,
                text = it.text ?: MaterialTheme.colorScheme.onSurface,
                selected = selected == it.id,
                onClick = { onSelect(it.id) },
            )
        }
        PaletteTile(
            name = stringResource(R.string.palette_custom),
            background = customBackground,
            text = customText,
            selected = selected == ReaderPalette.CUSTOM,
            onClick = { onSelect(ReaderPalette.CUSTOM) },
        )
    }
}

@Composable
private fun PaletteTile(
    name: String,
    background: Color,
    text: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = CardShape
    val interaction = remember { MutableInteractionSource() }
    // The press shows on the tile only; clipping the column would cut into the name under it.
    Column(
        modifier =
            Modifier.width(72.dp)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier.size(72.dp)
                    .clip(shape)
                    .background(background)
                    .indication(interaction, ripple())
                    .border(
                        width = if (selected) 4.dp else 1.dp,
                        color =
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                        shape = shape,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Text("Aa", color = text, style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(4.dp))
        Text(name, maxLines = 1, style = MaterialTheme.typography.labelMedium)
    }
}
