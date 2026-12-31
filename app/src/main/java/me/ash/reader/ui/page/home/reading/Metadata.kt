package me.ash.reader.ui.page.home.reading

import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import me.ash.reader.ui.theme.Spacing
import me.ash.reader.ui.theme.PillShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.ash.reader.infrastructure.preference.LocalReadingFonts
import me.ash.reader.infrastructure.preference.LocalReadingTextRoundness
import me.ash.reader.infrastructure.preference.LocalReadingTitleAlign
import me.ash.reader.infrastructure.preference.LocalReadingTitleBold
import me.ash.reader.infrastructure.preference.LocalReadingTitleUpperCase
import me.ash.reader.ui.ext.formatAsString
import me.ash.reader.ui.ext.requiresBidi
import me.ash.reader.ui.theme.applyTextDirection
import java.util.Date

@Composable
fun Metadata(
    feedName: String,
    title: String,
    publishedDate: Date,
    modifier: Modifier = Modifier,
    author: String? = null,
    subtitle: String? = null,
) {
    val context = LocalContext.current
    val dateString =
        remember(publishedDate) { publishedDate.formatAsString(context, atHourMinute = true) }

    ReadingHeader(
        source = feedName,
        meta = listOfNotNull(author?.takeIf { it.isNotBlank() }, dateString).joinToString("  ·  "),
        modifier = modifier,
        subtitle = subtitle,
    ) { style, upperCase, align ->
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = if (upperCase) title.uppercase() else title,
            color = MaterialTheme.colorScheme.onSurface,
            style = style.applyTextDirection(requiresBidi = title.requiresBidi()),
            textAlign = align,
        )
    }
}

/**
 * What opens an article and a chapter alike: its title in the reading font as the settings have it and a
 * short accent bar, with where it is from and what is known of it where that is worth saying.
 */
@Composable
fun ReadingHeader(
    modifier: Modifier = Modifier,
    source: String? = null,
    meta: String? = null,
    subtitle: String? = null,
    title: @Composable (style: TextStyle, upperCase: Boolean, align: TextAlign) -> Unit,
) {
    val context = LocalContext.current
    val titleBold = LocalReadingTitleBold.current
    val titleUpperCase = LocalReadingTitleUpperCase.current
    val titleAlign = LocalReadingTitleAlign.current.toTextAlign()
    val fontFamily = LocalReadingFonts.current.asFontFamily(context, LocalReadingTextRoundness.current)

    val alignment =
        when (titleAlign) {
            TextAlign.Center -> Alignment.CenterHorizontally
            TextAlign.End, TextAlign.Right -> Alignment.End
            else -> Alignment.Start
        }

    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = Spacing.l),
        horizontalAlignment = alignment,
    ) {
        if (source != null) {
            DisableSelection {
                Text(
                    modifier =
                        Modifier.clip(PillShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = Spacing.m, vertical = Spacing.s),
                    text = source,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(Spacing.l))
        }
        title(
            MaterialTheme.typography.displaySmall.merge(
                fontFamily = fontFamily,
                fontWeight = if (titleBold.value) FontWeight.Bold else FontWeight.SemiBold,
            ),
            titleUpperCase.value,
            titleAlign,
        )
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(Spacing.m))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style =
                    MaterialTheme.typography.titleMedium
                        .merge(fontFamily = fontFamily)
                        .applyTextDirection(requiresBidi = subtitle.requiresBidi()),
                textAlign = titleAlign,
            )
        }
        if (meta != null) {
            Spacer(modifier = Modifier.height(Spacing.l))
            DisableSelection {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = meta,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge.merge(fontFamily = fontFamily),
                    textAlign = titleAlign,
                )
            }
        }
        Spacer(modifier = Modifier.height(Spacing.l))
        Spacer(
            modifier =
                Modifier.size(width = 56.dp, height = 6.dp)
                    .background(MaterialTheme.colorScheme.primary, PillShape)
        )
    }
}
