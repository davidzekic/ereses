package me.ash.reader.ui.component.reader

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import me.ash.reader.infrastructure.book.ChapterText

/** What was searched for, to be picked out in the text drawn beneath it. */
val LocalSearchMark = compositionLocalOf<String?> { null }

/** This text with every occurrence of the searched words picked out, matched as search matches. */
@Composable
fun AnnotatedString.marked(): AnnotatedString {
    val needle = ChapterText.fold(LocalSearchMark.current?.trim().orEmpty())
    if (needle.isEmpty()) return this
    val style =
        SpanStyle(
            background = MaterialTheme.colorScheme.primary,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    val folded = ChapterText.fold(text)
    return AnnotatedString.Builder(this)
        .apply {
            var at = folded.indexOf(needle)
            while (at >= 0) {
                addStyle(style, at, at + needle.length)
                at = folded.indexOf(needle, at + needle.length)
            }
        }
        .toAnnotatedString()
}
