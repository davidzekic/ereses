package me.ash.reader.infrastructure.book

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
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

@Dao
interface BookDao {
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
@Database(entities = [Book::class], version = 1)
abstract class BookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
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
            .build()
            .bookDao()
}
