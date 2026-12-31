package me.ash.reader.infrastructure.book

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import me.ash.reader.infrastructure.di.IODispatcher

/** The library: the files of the books and what is remembered about them. */
@Singleton
class BookRepository
@Inject
constructor(
    @ApplicationContext private val context: Context,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
    private val dao: BookDao,
) {
    private val root = File(context.noBackupFilesDir, "books")
    private val importing = Mutex()

    val books = dao.observeAll()

    suspend fun get(id: String): Book? = dao.get(id)

    fun folder(id: String) = File(root, id)

    fun coverFile(book: Book): File? = book.cover?.let { File(folder(book.id), it) }

    suspend fun open(id: String): EpubBook =
        withContext(ioDispatcher) { EpubParser.parse(folder(id)) }

    suspend fun blocks(file: File): List<Block> =
        withContext(ioDispatcher) { ChapterText.blocks(file) }

    suspend fun setPosition(id: String, chapter: Int, block: Int, progress: Float) =
        dao.setPosition(id, chapter, block, progress)

    fun bookmarks(id: String) = dao.observeBookmarks(id)

    suspend fun addBookmark(id: String, chapter: Int, block: Int, snippet: String) =
        dao.addBookmark(Bookmark(id, chapter, block, snippet, System.currentTimeMillis()))

    suspend fun removeBookmark(bookmark: Bookmark) =
        dao.removeBookmark(bookmark.bookId, bookmark.chapter, bookmark.block)

    fun highlights(id: String) = dao.observeHighlights(id)

    suspend fun addHighlight(highlight: Highlight): Long = dao.addHighlight(highlight)

    suspend fun updateHighlight(highlight: Highlight) = dao.updateHighlight(highlight)

    suspend fun removeHighlight(id: Long) = dao.removeHighlight(id)

    suspend fun setOpened(id: String) = dao.setOpened(id, System.currentTimeMillis())

    /** How many files the book takes up in the library, and how many bytes they are. */
    suspend fun storage(id: String): Pair<Int, Long> =
        withContext(ioDispatcher) {
            folder(id).walkTopDown().filter { it.isFile }.fold(0 to 0L) { total, file ->
                (total.first + 1) to (total.second + file.length())
            }
        }

    /** Copies the book in and returns its id. */
    suspend fun import(uri: Uri): String =
        importing.withLock {
            withContext(ioDispatcher) {
                val copy = File.createTempFile("import", ".epub", context.cacheDir)
                try {
                    val id = copy(uri, copy)
                    val folder = folder(id)
                    if (dao.get(id) != null && folder.isDirectory) return@withContext id

                    val unpacked = File(root, "$id.tmp")
                    try {
                        unpacked.deleteRecursively()
                        EpubExtractor.extract(copy, unpacked)
                        folder.deleteRecursively()
                        if (!unpacked.renameTo(folder)) throw IOException("Cannot move the book")
                        val epub = EpubParser.parse(folder)
                        dao.delete(id)
                        dao.insert(
                            Book(
                                id = id,
                                title = epub.title,
                                author = epub.author,
                                cover = epub.cover?.relativeTo(folder.canonicalFile)?.path,
                                addedAt = System.currentTimeMillis(),
                            )
                        )
                    } catch (e: Exception) {
                        unpacked.deleteRecursively()
                        folder.deleteRecursively()
                        throw e
                    }
                    id
                } finally {
                    copy.delete()
                }
            }
        }

    /** Writes what [uri] holds to [target] and returns its hash. */
    private fun copy(uri: Uri, target: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input =
            context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot read $uri")
        input.use {
            target.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > EpubExtractor.MAX_BYTES) {
                        throw EpubException(EpubException.Reason.TooLarge)
                    }
                    digest.update(buffer, 0, read)
                    output.write(buffer, 0, read)
                }
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** Puts a picture of the reader's choosing in place of the cover. */
    suspend fun setCover(id: String, picture: Bitmap) =
        withContext(ioDispatcher) {
            // A new name every time, or the old picture would be shown from the cache.
            val file = File(folder(id), CUSTOM_COVER + System.currentTimeMillis())
            try {
                file.outputStream().use {
                    if (!picture.compress(Bitmap.CompressFormat.JPEG, 92, it)) {
                        throw IOException("Cannot write the picture")
                    }
                }
            } catch (e: Exception) {
                file.delete()
                throw e
            }
            dao.setCover(id, file.name)
            removeCustomCovers(id, keep = file)
        }

    /** Goes back to the cover the book came with. */
    suspend fun resetCover(id: String) =
        withContext(ioDispatcher) {
            val folder = folder(id)
            val cover = EpubParser.parse(folder).cover
            dao.setCover(id, cover?.relativeTo(folder.canonicalFile)?.path)
            removeCustomCovers(id)
        }

    fun hasCustomCover(book: Book) = book.cover?.startsWith(CUSTOM_COVER) == true

    private fun removeCustomCovers(id: String, keep: File? = null) {
        folder(id)
            .listFiles { file -> file.name.startsWith(CUSTOM_COVER) && file != keep }
            ?.forEach { it.delete() }
    }

    private companion object {
        const val CUSTOM_COVER = "custom-cover-"
    }

    suspend fun delete(id: String) =
        withContext(ioDispatcher) {
            dao.delete(id)
            dao.removeBookmarks(id)
            dao.removeHighlights(id)
            folder(id).deleteRecursively()
        }
}
