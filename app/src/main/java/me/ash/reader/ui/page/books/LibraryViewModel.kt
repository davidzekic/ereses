package me.ash.reader.ui.page.books

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.ash.reader.R
import me.ash.reader.infrastructure.android.TextToSpeechManager
import me.ash.reader.infrastructure.book.Book
import me.ash.reader.infrastructure.book.BookRepository
import me.ash.reader.infrastructure.book.BookSpeech
import me.ash.reader.infrastructure.book.EpubException
import timber.log.Timber

@HiltViewModel
class LibraryViewModel
@Inject
constructor(
    private val repository: BookRepository,
    private val textToSpeechManager: TextToSpeechManager,
) : ViewModel() {

    /** Null until the database has answered. */
    val books = repository.books.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _importingFlow = MutableStateFlow(false)
    val importingFlow = _importingFlow.asStateFlow()

    private val _errorFlow = MutableStateFlow<Int?>(null)
    val errorFlow = _errorFlow.asStateFlow()

    private val _openFlow = MutableStateFlow<String?>(null)

    /** A book that was just added and should be opened. */
    val openFlow = _openFlow.asStateFlow()

    fun coverFile(book: Book): File? = repository.coverFile(book)

    fun import(uri: Uri) {
        viewModelScope.launch {
            _importingFlow.value = true
            try {
                _openFlow.value = repository.import(uri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Cannot import the book")
                _errorFlow.value =
                    when ((e as? EpubException)?.reason) {
                        EpubException.Reason.Protected -> R.string.book_protected
                        EpubException.Reason.TooLarge -> R.string.book_too_large
                        else -> R.string.book_invalid
                    }
            } finally {
                _importingFlow.value = false
            }
        }
    }

    fun opened() {
        _openFlow.value = null
    }

    fun errorShown() {
        _errorFlow.value = null
    }

    fun hasCustomCover(book: Book) = repository.hasCustomCover(book)

    fun setCover(bookId: String, picture: Bitmap) =
        changeCover { repository.setCover(bookId, picture) }

    fun coverFailed() {
        _errorFlow.value = R.string.cover_failed
    }

    fun resetCover(book: Book) = changeCover { repository.resetCover(book.id) }

    private fun changeCover(change: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                change()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Cannot change the cover")
                _errorFlow.value = R.string.cover_failed
            }
        }
    }

    fun delete(book: Book) {
        viewModelScope.launch {
            val speaking = textToSpeechManager.articleIdFlow.value
            if (BookSpeech.bookId(speaking) == book.id) textToSpeechManager.stop()
            repository.delete(book.id)
        }
    }
}
