package me.ash.reader.ui.page.books

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import me.ash.reader.ui.theme.groupShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.CardShape
import me.ash.reader.ui.component.base.SheetColor
import me.ash.reader.ui.theme.SheetShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import me.ash.reader.R
import me.ash.reader.infrastructure.preference.LocalReadingTextFontSize
import me.ash.reader.infrastructure.preference.LocalReadingTextLineHeight
import me.ash.reader.infrastructure.preference.ReadingTextFontSizePreference
import me.ash.reader.infrastructure.preference.ReadingTextHorizontalPaddingPreference
import me.ash.reader.infrastructure.preference.ReadingTextLineHeightPreference
import me.ash.reader.infrastructure.preference.ReadingTextLandscapePaddingPreference
import me.ash.reader.infrastructure.preference.ReadingThemePreference
import me.ash.reader.ui.component.reader.isLandscape
import me.ash.reader.ui.component.reader.textHorizontalPadding

/** The text settings tried most, over an undimmed page so their effect shows. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextSheet(onMore: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = SheetShape,
        containerColor = SheetColor,
        scrimColor = Color.Transparent,
    ) {
        TextSettings(onMore)
    }
}

/** The settings themselves, for the sheet and for the panel of a wide screen. */
@Composable
fun TextSettings(onMore: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    fun markCustom() = ReadingThemePreference.Custom.put(context, scope)
    // Each way of holding the screen has its own margin, and only the one in sight is offered.
    val landscape = isLandscape()

    Column(
        modifier = modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.clip(CardShape),
            verticalArrangement = Arrangement.spacedBy(GroupGap),
        ) {
                Setting(
                    title = stringResource(R.string.line_height_multiple),
                    value = LocalReadingTextLineHeight.current,
                    range = 0.8f..2f,
                    step = 0.1f,
                    label = { "%.1f".format(it) },
                ) {
                    ReadingTextLineHeightPreference.put(context, scope, it)
                    markCustom()
                }
                Setting(
                    title = stringResource(R.string.font_size),
                    value = LocalReadingTextFontSize.current.toFloat(),
                    range = 14f..36f,
                    step = 1f,
                    label = { "${it.roundToInt()}pt" },
                ) {
                    ReadingTextFontSizePreference.put(context, scope, it.roundToInt())
                    markCustom()
                }
                Setting(
                    title = stringResource(R.string.horizontal_padding),
                    value = textHorizontalPadding().toFloat(),
                    range = if (landscape) 0f..160f else 0f..48f,
                    step = if (landscape) 8f else 4f,
                    label = { "${it.roundToInt()}dp" },
                ) {
                    if (landscape) {
                        ReadingTextLandscapePaddingPreference.put(context, scope, it.roundToInt())
                    } else {
                        ReadingTextHorizontalPaddingPreference.put(context, scope, it.roundToInt())
                    }
                    markCustom()
                }
        }
            TextButton(onClick = onMore, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.reading_page))
            }
    }
}

@Composable
private fun Setting(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    label: (Float) -> String,
    onChange: (Float) -> Unit,
) {
    var position by remember(value) { mutableFloatStateOf(value) }
    Column(
        modifier =
            Modifier.clip(groupShape(GroupPlace.Inner))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(label(position), style = MaterialTheme.typography.labelLarge)
        }
        Slider(
            value = position,
            onValueChange = { position = it },
            // Saved when let go, so the page is not laid out again all the way along.
            onValueChangeFinished = { onChange(position) },
            valueRange = range,
            steps = ((range.endInclusive - range.start) / step).roundToInt() - 1,
        )
    }
}
