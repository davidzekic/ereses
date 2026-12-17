package me.ash.reader.ui.page.home.feeds

import android.view.SoundEffectConstants
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import me.ash.reader.ui.theme.HeroCaptionFontFamily
import me.ash.reader.ui.theme.HeroFontFamily
import me.ash.reader.ui.theme.Shape32

/**
 * A large card with a heavy condensed title and a light caption, used for "All" and for each group
 * on the home page.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedsBanner(
    modifier: Modifier = Modifier,
    title: String,
    desc: String? = null,
    container: Color = MaterialTheme.colorScheme.primary,
    content: Color = MaterialTheme.colorScheme.onPrimary,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit = {},
) {
    val view = LocalView.current
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .combinedClickable(
                    onLongClick = onLongClick,
                    onClick = {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onClick()
                    },
                ),
        color = container,
        contentColor = content,
        shape = Shape32,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 100.dp).padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = title,
                    style =
                        TextStyle(
                            color = content,
                            fontFamily = HeroFontFamily,
                            lineHeight = 1.05.em,
                            lineHeightStyle =
                                LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both,
                                ),
                        ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    autoSize =
                        TextAutoSize.StepBased(
                            minFontSize = 24.sp,
                            maxFontSize = 55.sp,
                            stepSize = 1.sp,
                        ),
                )
                desc?.let {
                    Text(
                        text = it,
                        style =
                            MaterialTheme.typography.bodySmall.copy(
                                fontFamily = HeroCaptionFontFamily
                            ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
        }
    }
}
