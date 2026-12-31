package me.ash.reader.ui.page.books

import androidx.compose.foundation.lazy.itemsIndexed
import me.ash.reader.ui.theme.groupShape
import me.ash.reader.ui.theme.GroupPlace
import me.ash.reader.ui.theme.GroupGap
import me.ash.reader.ui.theme.CardShape
import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.DateFormat
import java.util.Date
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.infrastructure.book.Book
import me.ash.reader.infrastructure.book.BookRepository
import me.ash.reader.ui.ext.collectAsStateValue
import me.ash.reader.ui.page.reader.ReaderTopBar
import me.ash.reader.ui.theme.SmoothCornerShape

/** What is known of a book's file, and of what has been done with the book. */
data class BookDetailsState(
    val book: Book? = null,
    val chapters: Int = 0,
    val files: Int = 0,
    val size: Long = 0,
    val bookmarks: Int = 0,
    val highlights: Int = 0,
)

@HiltViewModel
class BookDetailsViewModel @Inject constructor(private val repository: BookRepository) :
    ViewModel() {

    private val _state = MutableStateFlow(BookDetailsState())
    val state: StateFlow<BookDetailsState> = _state.asStateFlow()

    private var loaded: String? = null

    fun load(id: String) {
        if (loaded == id) return
        loaded = id
        viewModelScope.launch {
            val book = repository.get(id) ?: return@launch
            _state.update { it.copy(book = book) }
            launch {
                val (files, size) = repository.storage(id)
                _state.update { it.copy(files = files, size = size) }
            }
            launch {
                runCatching { repository.open(id) }.onSuccess { epub ->
                    _state.update { it.copy(chapters = epub.chapters.size) }
                }
            }
            launch {
                repository.bookmarks(id).collect { list ->
                    _state.update { it.copy(bookmarks = list.size) }
                }
            }
            launch {
                repository.highlights(id).collect { list ->
                    _state.update { it.copy(highlights = list.size) }
                }
            }
        }
    }
}

/** The file of a book and what is kept with it, on a page of its own. */
@Composable
fun BookDetailsPage(
    bookId: String,
    onBack: () -> Unit,
    viewModel: BookDetailsViewModel = hiltViewModel(),
) {
    val state = viewModel.state.collectAsStateValue()
    LaunchedEffect(bookId) { viewModel.load(bookId) }
    val context = LocalContext.current
    val book = state.book

    val rows: List<Pair<String, String>> =
        if (book == null) emptyList()
        else
            listOf(
                stringResource(R.string.details_title) to book.title,
                stringResource(R.string.details_author) to book.author,
                stringResource(R.string.details_format) to
                    stringResource(R.string.details_format_epub),
                stringResource(R.string.details_chapters) to state.chapters.toString(),
                stringResource(R.string.details_size) to
                    Formatter.formatFileSize(context, state.size),
                stringResource(R.string.details_files) to state.files.toString(),
                stringResource(R.string.details_progress) to
                    "${(book.progress * 100).roundToInt()}%",
                stringResource(R.string.details_added) to date(book.addedAt),
                stringResource(R.string.details_opened) to
                    if (book.openedAt == 0L) stringResource(R.string.details_never)
                    else date(book.openedAt),
                stringResource(R.string.details_bookmarks) to state.bookmarks.toString(),
                stringResource(R.string.details_highlights) to state.highlights.toString(),
                stringResource(R.string.details_hash) to book.id,
            )

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        ReaderTopBar(
            title = stringResource(R.string.book_details),
            place = book?.title,
            scrolled = false,
            onBack = onBack,
            action = {},
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(GroupGap),
        ) {
            itemsIndexed(rows) { index, (label, value) ->
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .clip(groupShape(GroupPlace.of(index, rows.size)))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(16.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

private fun date(millis: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(millis))
