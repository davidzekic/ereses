package me.ash.reader.ui.component.base

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ash.reader.ui.interaction.alphaIndicationClickable
import me.ash.reader.ui.theme.HeroFontFamily

/** A title that grows to fill the width of the screen. */
@Composable
fun HeroTitle(text: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val color = MaterialTheme.colorScheme.primary
    BasicText(
        text = text,
        modifier =
            modifier
                .fillMaxWidth()
                .alphaIndicationClickable { onClick() }
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
        style =
            TextStyle(
                color = color,
                fontFamily = HeroFontFamily,
            ),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        autoSize =
            TextAutoSize.StepBased(minFontSize = 48.sp, maxFontSize = 200.sp, stepSize = 2.sp),
    )
}
