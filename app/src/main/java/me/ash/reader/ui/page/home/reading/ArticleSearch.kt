package me.ash.reader.ui.page.home.reading

import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.page.reader.SearchResult
import me.ash.reader.ui.page.reader.ReaderSearch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ash.reader.R
import me.ash.reader.ui.page.books.highlighted
import me.ash.reader.ui.theme.SmoothCornerShape

/**
 * Covers the article while looking for words in it, with the text around each place they appear.
 * Going to one of them picks the words out in the page.
 */
@Composable
fun ArticleSearch(
    query: String,
    count: Int,
    snippets: List<String>,
    onQuery: (String) -> Unit,
    onSelect: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (query.isEmpty()) focus.requestFocus() }

    ReaderSearch(
        query = query,
        onQuery = onQuery,
        placeholder = stringResource(R.string.search_in_article),
        status =
            if (query.trim().length < 2) null
            else pluralStringResource(R.plurals.result_count, count, count),
        onClose = onClose,
        focus = focus,
    ) {
        itemsIndexed(snippets) { index, snippet ->
            SearchResult(
                text = highlighted(snippet, query),
                place = GroupPlace.of(index, snippets.size),
                onClick = { onSelect(index) },
            )
        }
    }
}
