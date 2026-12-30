package me.ash.reader.infrastructure.book

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.infrastructure.di.ApplicationScope
import org.jsoup.Jsoup

/**
 * Reads a book aloud a chapter at a time, going on to the next one by itself, also when the book
 * is not on screen.
 */
@Singleton
class BookSpeech
@Inject
constructor(
    private val repository: BookRepository,
    private val textToSpeechManager: TextToSpeechManager,
    @ApplicationScope private val scope: CoroutineScope,
) {
    data class Place(val bookId: String, val chapter: Int)

    private val _placeFlow = MutableStateFlow<Place?>(null)

    /** The chapter last started; only meaningful while the book is the one being spoken. */
    val placeFlow = _placeFlow.asStateFlow()

    private var job: Job? = null

    fun play(bookId: String, chapter: Int, block: Int) {
        job?.cancel()
        job = scope.launch { start(bookId, chapter, block) }
    }

    private suspend fun start(bookId: String, from: Int, block: Int) {
        val book = runCatching { repository.open(bookId) }.getOrNull() ?: return
        var chapter = from
        var skip = block
        while (chapter < book.chapters.size) {
            val blocks = repository.blocks(book.chapters[chapter])
            val html = speakable(blocks.drop(skip))
            if (html.isNotBlank()) {
                _placeFlow.value = Place(bookId, chapter)
                textToSpeechManager.readHtml(html, speechId(bookId)) {
                    val next = chapter + 1
                    if (next < book.chapters.size) {
                        job = scope.launch {
                            repository.setPosition(
                                bookId,
                                next,
                                0,
                                next.toFloat() / book.chapters.size,
                            )
                            start(bookId, next, 0)
                        }
                    }
                }
                return
            }
            // A chapter with nothing but pictures.
            chapter++
            skip = 0
        }
    }

    private fun speakable(blocks: List<Block>): String =
        blocks
            .filter { it.text.isNotEmpty() }
            .joinToString("\n") { block ->
                Jsoup.parse(block.html).also { it.select("img").remove() }.body().html()
            }

    companion object {
        private const val PREFIX = "book:"

        fun speechId(bookId: String) = PREFIX + bookId

        /** The book behind the id of what is being spoken, or null if that is an article. */
        fun bookId(speechId: String?): String? =
            speechId?.takeIf { it.startsWith(PREFIX) }?.removePrefix(PREFIX)
    }
}
