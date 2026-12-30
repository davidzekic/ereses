package me.ash.reader.ui.page.books

import me.ash.reader.infrastructure.book.Bookmark
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.infrastructure.book.Block
import me.ash.reader.infrastructure.book.BookRepository
import me.ash.reader.infrastructure.book.BookSpeech
import me.ash.reader.infrastructure.book.ChapterText
import me.ash.reader.infrastructure.book.EpubBook
import me.ash.reader.infrastructure.book.Highlight
import me.ash.reader.infrastructure.book.HighlightText
import me.ash.reader.infrastructure.book.TextRange
import me.ash.reader.infrastructure.book.range
import me.ash.reader.infrastructure.book.SearchHit
import me.ash.reader.infrastructure.di.ApplicationScope
import timber.log.Timber

/** The chapter on screen. [jump] tells apart two visits to it. */
data class ChapterState(
    val index: Int,
    val url: String,
    val blocks: List<Block>,
    val jump: Int,
)

/** A search result that was gone to, picked out until the page is next tapped. */
data class SearchMark(val chapter: Int, val block: Int, val query: String)

/** Where the reader was before jumping elsewhere in the book. */
data class Place(val chapter: Int, val block: Int)

data class SearchState(
    val query: String = "",
    val hits: List<SearchHit> = emptyList(),
    val searching: Boolean = false,
)

data class BookReaderState(
    val book: EpubBook? = null,
    val chapter: ChapterState? = null,
    val failed: Boolean = false,
)

@HiltViewModel
class BookReaderViewModel
@Inject
constructor(
    private val repository: BookRepository,
    val textToSpeechManager: TextToSpeechManager,
    private val bookSpeech: BookSpeech,
    @ApplicationScope private val applicationScope: CoroutineScope,
) : ViewModel() {

    private val _stateFlow = MutableStateFlow(BookReaderState())
    val stateFlow = _stateFlow.asStateFlow()

    private val _searchFlow = MutableStateFlow(SearchState())
    val searchFlow = _searchFlow.asStateFlow()

    private var bookId: String? = null
    private val _currentBlockFlow = MutableStateFlow(0)
    val currentBlockFlow = _currentBlockFlow.asStateFlow()

    /** The block at the top of the screen, which a page drawn again goes back to. */
    var currentBlock
        get() = _currentBlockFlow.value
        private set(value) {
            _currentBlockFlow.value = value
        }

    private var atEnd = false
    private var jumps = 0

    var mark by mutableStateOf<SearchMark?>(null)
        private set

    fun clearMark() {
        mark = null
    }
    var bookmarks by mutableStateOf(emptyList<Bookmark>())
        private set

    var highlights by mutableStateOf(emptyList<Highlight>())
        private set

    /** How many bookmarks and highlights the book has. */
    val placesKept
        get() = bookmarks.size + highlights.size

    /** The highlight whose note is open, with the note as it is being written. */
    var editing by mutableStateOf<Highlight?>(null)
        private set

    fun edit(id: Long) {
        editing = highlights.find { it.id == id }
    }

    fun draft(note: String? = null, color: Int? = null) {
        val draft = editing ?: return
        editing = draft.copy(note = note ?: draft.note, color = color ?: draft.color)
    }

    /** Keeps what was written and closes the note. */
    fun closeEditor() {
        val draft = editing ?: return
        editing = null
        applicationScope.launch { repository.updateHighlight(draft) }
    }

    fun removeHighlight(highlight: Highlight) {
        if (editing?.id == highlight.id) editing = null
        viewModelScope.launch { repository.removeHighlight(highlight.id) }
    }

    /**
     * Picks out [range] of the chapter on screen. Highlights it runs into are joined with it, so no
     * two lie over each other and no note is lost.
     */
    fun highlight(range: TextRange, color: Int, thenEdit: Boolean) {
        val id = bookId ?: return
        val chapter = _stateFlow.value.chapter ?: return
        val joined =
            highlights.filter { it.chapter == chapter.index && it.range.overlaps(range) }
        val whole = joined.fold(range) { all, it -> all.union(it.range) }
        val highlight =
            Highlight(
                bookId = id,
                chapter = chapter.index,
                block = whole.block,
                start = whole.start,
                endBlock = whole.endBlock,
                end = whole.end,
                quote = HighlightText.quote(chapter.blocks, whole),
                color = color,
                note = joined.map { it.note }.filter { it.isNotBlank() }.joinToString("\n\n"),
                createdAt = System.currentTimeMillis(),
            )
        viewModelScope.launch {
            joined.forEach { repository.removeHighlight(it.id) }
            val added = repository.addHighlight(highlight)
            if (thenEdit) editing = highlight.copy(id = added)
        }
    }

    var returnTo by mutableStateOf<Place?>(null)
        private set

    fun toggleBookmark() {
        val id = bookId ?: return
        val chapter = _stateFlow.value.chapter ?: return
        val block = currentBlock
        val there = bookmarks.find { it.chapter == chapter.index && it.block == block }
        viewModelScope.launch {
            if (there != null) repository.removeBookmark(there)
            else {
                // A picture has no words, so the ones after it name the place.
                val words = chapter.blocks.drop(block).firstOrNull { it.text.isNotBlank() }?.text
                repository.addBookmark(id, chapter.index, block, words.orEmpty().take(120))
            }
        }
    }

    fun removeBookmark(bookmark: Bookmark) {
        viewModelScope.launch { repository.removeBookmark(bookmark) }
    }

    /** Goes elsewhere in the book, remembering the way back. */
    fun jump(
        chapter: Int,
        block: Int = 0,
        anchor: String? = null,
        found: String? = null,
    ) {
        _stateFlow.value.chapter?.let { returnTo = Place(it.index, currentBlock) }
        show(chapter, block, anchor, found = found)
    }

    fun goBack() {
        val place = returnTo ?: return
        returnTo = null
        show(place.chapter, place.block)
    }

    fun forgetWayBack() {
        returnTo = null
    }

    private var loading: Job? = null
    private var searching: Job? = null

    // Kept for searching, so the book is read from disk only once.
    private val chapters = mutableMapOf<Int, List<Block>>()

    fun open(id: String) {
        if (bookId == id) return
        bookId = id
        viewModelScope.launch { repository.bookmarks(id).collect { bookmarks = it } }
        viewModelScope.launch { repository.highlights(id).collect { highlights = it } }
        viewModelScope.launch {
            try {
                val saved = repository.get(id) ?: error("No such book")
                val book = repository.open(id)
                repository.setOpened(id)
                _stateFlow.update { it.copy(book = book) }
                val speaking = speakingPlace()
                if (speaking != null && speaking.chapter != saved.chapter) show(speaking.chapter, 0)
                // A finished book stays finished when it is opened again.
                else show(saved.chapter, saved.block, atEnd = saved.progress >= 1f)
                followSpeech(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Cannot open the book")
                _stateFlow.update { it.copy(failed = true) }
            }
        }
    }

    /** The page turns along with the voice, unless another part of the book is being looked at. */
    private fun followSpeech(id: String) {
        viewModelScope.launch {
            var previous = bookSpeech.placeFlow.value
            bookSpeech.placeFlow.collect { place ->
                val before = previous
                previous = place
                if (place == null || place == before || place.bookId != id) return@collect
                val shown = _stateFlow.value.chapter?.index
                val wasHere = before == null || before.bookId != id || before.chapter == shown
                if (wasHere && place.chapter != shown) show(place.chapter)
            }
        }
    }

    private fun speakingPlace(): BookSpeech.Place? =
        bookSpeech.placeFlow.value?.takeIf {
            it.bookId == bookId &&
                BookSpeech.bookId(textToSpeechManager.articleIdFlow.value) == bookId
        }

    private suspend fun blocks(index: Int): List<Block> {
        chapters[index]?.let { return it }
        val file: File = _stateFlow.value.book!!.chapters[index]
        return repository.blocks(file).also { chapters[index] = it }
    }

    /** Opens a chapter at a block, or at the block holding [anchor]. */
    fun show(
        chapter: Int,
        block: Int = 0,
        anchor: String? = null,
        atEnd: Boolean = false,
        found: String? = null,
    ) {
        val book = _stateFlow.value.book ?: return
        val index = chapter.coerceIn(book.chapters.indices)
        loading?.cancel()
        loading =
            viewModelScope.launch {
                val blocks = blocks(index)
                val anchored =
                    anchor?.let { a -> blocks.indexOfFirst { a in it.anchors } }?.takeIf { it >= 0 }
                val target = (anchored ?: block).coerceIn(0, (blocks.size - 1).coerceAtLeast(0))
                currentBlock = target
                mark = found?.let { query -> SearchMark(index, target, query) }
                this@BookReaderViewModel.atEnd = atEnd
                _stateFlow.update {
                    it.copy(
                        chapter =
                            ChapterState(
                                index = index,
                                url = book.chapters[index].toURI().toString(),
                                blocks = blocks,
                                jump = ++jumps,
                            )
                    )
                }
                save()
            }
    }

    /** Follows a link that stays inside the book. */
    fun follow(url: String) {
        val book = _stateFlow.value.book ?: return
        val path = runCatching { java.net.URI(url.substringBefore('#')).path }.getOrNull() ?: return
        val index = book.chapters.indexOf(File(path).canonicalFile)
        if (index >= 0) jump(index, anchor = url.substringAfter('#', "").ifEmpty { null })
    }

    fun onBlockReached(block: Int, atEnd: Boolean) {
        if (block == currentBlock && atEnd == this.atEnd) return
        currentBlock = block
        this.atEnd = atEnd
        save()
    }

    private var saving: Job? = null

    private fun save() {
        saving?.cancel()
        // Outlives the page, so the last place is kept when it closes right after scrolling.
        saving =
            applicationScope.launch {
                delay(300)
                val id = bookId ?: return@launch
                val book = _stateFlow.value.book ?: return@launch
                val chapter = _stateFlow.value.chapter ?: return@launch
                val within = currentBlock.toFloat() / chapter.blocks.size.coerceAtLeast(1)
                val sizes = book.chapters.map { it.length() }
                val total = sizes.sum().coerceAtLeast(1)
                val progress =
                    (sizes.take(chapter.index).sum() + sizes[chapter.index] * within) / total
                // The last screen of the last chapter never reaches its last block.
                val finished = atEnd && chapter.index == book.chapters.lastIndex
                repository.setPosition(
                    id,
                    chapter.index,
                    currentBlock,
                    if (finished) 1f else progress,
                )
            }
    }

    fun readAloud() {
        val chapter = _stateFlow.value.chapter ?: return
        bookSpeech.play(bookId ?: return, chapter.index, currentBlock)
    }

    fun search(query: String) {
        searching?.cancel()
        _searchFlow.value = SearchState(query = query, searching = query.trim().length >= 2)
        val book = _stateFlow.value.book ?: return
        if (query.trim().length < 2) return
        searching =
            viewModelScope.launch {
                delay(250)
                for (index in book.chapters.indices) {
                    ensureActive()
                    val hits = ChapterText.search(index, blocks(index), query)
                    if (hits.isNotEmpty()) {
                        _searchFlow.update { it.copy(hits = (it.hits + hits).take(MAX_HITS)) }
                    }
                    if (_searchFlow.value.hits.size >= MAX_HITS) break
                }
                _searchFlow.update { it.copy(searching = false) }
            }
    }

    private companion object {
        const val MAX_HITS = 200
    }
}
