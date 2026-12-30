package me.ash.reader.infrastructure.book

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.migration.Migration
import androidx.room.OnConflictStrategy
import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

/** [id] is the hash of the file, so the same book is never added twice. */
@Entity(tableName = "book")
data class Book(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    /** Relative to the folder of the book. */
    val cover: String?,
    val addedAt: Long,
    val openedAt: Long = 0,
    val chapter: Int = 0,
    val block: Int = 0,
    /** How far into the whole book, 0..1. */
    val progress: Float = 0f,
)

/** A place kept in a book: a block of a chapter, with its first words to know it by. */
@Entity(tableName = "bookmark", primaryKeys = ["bookId", "chapter", "block"])
data class Bookmark(
    val bookId: String,
    val chapter: Int,
    val block: Int,
    val snippet: String,
    val createdAt: Long,
)

@Dao
interface BookDao {
    @Query("SELECT * FROM highlight WHERE bookId = :bookId ORDER BY chapter, block, start")
    fun observeHighlights(bookId: String): Flow<List<Highlight>>

    @Insert suspend fun addHighlight(highlight: Highlight): Long

    @Update suspend fun updateHighlight(highlight: Highlight)

    @Query("DELETE FROM highlight WHERE id = :id") suspend fun removeHighlight(id: Long)

    @Query("DELETE FROM highlight WHERE bookId = :bookId")
    suspend fun removeHighlights(bookId: String)

    @Query("SELECT * FROM bookmark WHERE bookId = :bookId ORDER BY chapter, block")
    fun observeBookmarks(bookId: String): Flow<List<Bookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addBookmark(bookmark: Bookmark)

    @Query("DELETE FROM bookmark WHERE bookId = :bookId AND chapter = :chapter AND block = :block")
    suspend fun removeBookmark(bookId: String, chapter: Int, block: Int)

    @Query("DELETE FROM bookmark WHERE bookId = :bookId")
    suspend fun removeBookmarks(bookId: String)

    @Query("SELECT * FROM book ORDER BY openedAt DESC, addedAt DESC")
    fun observeAll(): Flow<List<Book>>

    @Query("SELECT * FROM book WHERE id = :id") suspend fun get(id: String): Book?

    @Insert suspend fun insert(book: Book)

    @Query("UPDATE book SET chapter = :chapter, block = :block, progress = :progress WHERE id = :id")
    suspend fun setPosition(id: String, chapter: Int, block: Int, progress: Float)

    @Query("UPDATE book SET openedAt = :time WHERE id = :id")
    suspend fun setOpened(id: String, time: Long)

    @Query("UPDATE book SET cover = :cover WHERE id = :id")
    suspend fun setCover(id: String, cover: String?)

    @Query("DELETE FROM book WHERE id = :id") suspend fun delete(id: String)
}

/**
 * Apart from the feeds database: books belong to no account, and a separate file cannot collide
 * with the migrations of the app this one is forked from.
 */
@Database(entities = [Book::class, Bookmark::class, Highlight::class], version = 3)
abstract class BookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}

private val AddBookmarks =
    object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `bookmark` (`bookId` TEXT NOT NULL, " +
                    "`chapter` INTEGER NOT NULL, `block` INTEGER NOT NULL, `snippet` TEXT NOT NULL, " +
                    "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`bookId`, `chapter`, `block`))"
            )
        }
    }

private val AddHighlights =
    object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `highlight` (`id` INTEGER PRIMARY KEY AUTOINCREMENT " +
                    "NOT NULL, `bookId` TEXT NOT NULL, `chapter` INTEGER NOT NULL, " +
                    "`block` INTEGER NOT NULL, `start` INTEGER NOT NULL, `endBlock` INTEGER NOT NULL, " +
                    "`end` INTEGER NOT NULL, `quote` TEXT NOT NULL, `color` INTEGER NOT NULL, " +
                    "`note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)"
            )
        }
    }

@Module
@InstallIn(SingletonComponent::class)
object BookDatabaseModule {
    @Provides
    @Singleton
    fun provideBookDao(@ApplicationContext context: Context): BookDao =
        Room.databaseBuilder(
                context,
                BookDatabase::class.java,
                // Next to the books, which are too big for the system backup.
                File(context.noBackupFilesDir, "books.db").absolutePath,
            )
            .addMigrations(AddBookmarks, AddHighlights)
            .build()
            .bookDao()
}
