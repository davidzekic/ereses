package me.ash.reader.ui.page.settings.color.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.ui.component.base.DialogButton
import me.ash.reader.ui.component.base.RYDialog
import me.ash.reader.ui.component.base.RYFieldShape
import me.ash.reader.ui.component.base.outlinedFieldColors
import me.ash.reader.ui.component.reader.ReaderPalette
import me.ash.reader.ui.component.reader.parseHexColor
import me.ash.reader.ui.component.reader.toHex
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
    val shape = SmoothCornerShape(20.dp)
    Column(
        modifier = Modifier.width(72.dp).clip(shape).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier.size(72.dp)
                    .clip(shape)
                    .background(background)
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

private val swatches =
    listOf(
        0xFFFFFFFF, 0xFFFBF8F1, 0xFFF1E4C9, 0xFFE3F0E4, 0xFFE4ECF7, 0xFFF6E3E8,
        0xFFD8DCE3, 0xFFCFCFCF, 0xFF8A8F99, 0xFF4A3823, 0xFF26231D, 0xFF1E3325,
        0xFF2B2F36, 0xFF141821, 0xFF000000, 0xFF2A1B3D, 0xFF102A43, 0xFFFFE3A8,
    )
        .map { Color(it) }

@Composable
fun ColorPickerDialog(
    title: String,
    initial: String,
    onDismissRequest: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var hex by remember { mutableStateOf(initial) }
    val color = parseHexColor(hex)

    RYDialog(
        visible = true,
        onDismissRequest = onDismissRequest,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    maxItemsInEachRow = 6,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    swatches.forEach { swatch ->
                        Box(
                            Modifier.size(40.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (color == swatch) 4.dp else 1.dp,
                                    color =
                                        if (color == swatch) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape,
                                )
                                .clickable { hex = swatch.toHex() }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = hex,
                    onValueChange = { hex = it.take(7) },
                    placeholder = { Text(stringResource(R.string.hex_color)) },
                    isError = color == null,
                    singleLine = true,
                    shape = RYFieldShape,
                    colors = outlinedFieldColors(),
                )
            }
        },
        confirmButton = {
            DialogButton(enabled = color != null, onClick = { color?.let { onConfirm(it.toHex()) } }) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            DialogButton(onClick = onDismissRequest) { Text(stringResource(R.string.cancel)) }
        },
    )
}
