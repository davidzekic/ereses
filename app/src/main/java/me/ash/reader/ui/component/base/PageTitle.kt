package me.ash.reader.ui.component.base

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import me.ash.reader.ui.theme.HeroFontFamily

private val heroStyle =
    TextStyle(
        fontFamily = HeroFontFamily,
        lineHeight = 1.05.em,
        lineHeightStyle =
            LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both,
            ),
    )

/** The narrow slanted face of the titles: large on a screen, small on a sheet or a panel. */
val ScreenTitleStyle = heroStyle.copy(fontSize = 48.sp)
val PanelTitleStyle = heroStyle.copy(fontSize = 32.sp)

@Composable
fun PageTitle(
    text: String,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        text = text,
        modifier = modifier,
        style = if (small) PanelTitleStyle else ScreenTitleStyle,
        color = color,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}
