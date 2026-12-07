package ru.d1ff.bratuha42.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.Junction
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow


@Entity(tableName = "book")
data class Book(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "book_id") val bookId: Long = 0L,
    @ColumnInfo(name = "title") val title: String,
)

@Entity(
    tableName = "quote",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["book_id"],
            childColumns = ["owner_book_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["owner_book_id"])],
)
data class Quote(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "quote_id") val quoteId: Long = 0L,
    @ColumnInfo(name = "owner_book_id") val ownerBookId: Long,
    @ColumnInfo(name = "body") val body: String,
)

@Entity(tableName = "genre")
data class Genre(
    @PrimaryKey
    @ColumnInfo(name = "genre_label") val label: String,
)

@Entity(
    tableName = "book_genre",
    primaryKeys = ["book_ref", "genre_ref"],
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["book_id"],
            childColumns = ["book_ref"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Genre::class,
            parentColumns = ["genre_label"],
            childColumns = ["genre_ref"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["genre_ref"])],
)
data class BookGenreLink(
    @ColumnInfo(name = "book_ref") val bookRef: Long,
    @ColumnInfo(name = "genre_ref") val genreRef: String,
)


data class BookCard(
    @Embedded val book: Book,

    @Relation(parentColumn = "book_id", entityColumn = "owner_book_id")
    val quotes: List<Quote>,

    @Relation(
        parentColumn = "book_id",
        entityColumn = "genre_label",
        associateBy = Junction(
            value = BookGenreLink::class,
            parentColumn = "book_ref",
            entityColumn = "genre_ref",
        ),
    )
    val genres: List<Genre>,
)


@Dao
abstract class ShelfDao {

    @Transaction
    @Query("SELECT * FROM book ORDER BY book_id DESC")
    abstract fun observeShelf(): Flow<List<BookCard>>

    @Query(
        """
        SELECT g.genre_label
        FROM genre AS g
        LEFT JOIN book_genre AS bg
            ON bg.genre_ref = g.genre_label AND bg.book_ref = :bookId
        WHERE bg.book_ref IS NULL
        ORDER BY g.genre_label
        """
    )
    abstract suspend fun genresMissingFrom(bookId: Long): List<String>

    @Insert
    abstract suspend fun putBook(book: Book): Long

    @Insert
    abstract suspend fun putQuote(quote: Quote): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun putGenre(genre: Genre)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun putLink(link: BookGenreLink)

    @Transaction
    open suspend fun attachGenre(bookId: Long, label: String) {
        putGenre(Genre(label))
        putLink(BookGenreLink(bookId, label))
    }
}

@Database(
    entities = [Book::class, Quote::class, Genre::class, BookGenreLink::class],
    version = 1,
    exportSchema = false,
)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun shelf(): ShelfDao

    companion object {
        const val FILE_NAME = "reading_journal.db"
    }
}
