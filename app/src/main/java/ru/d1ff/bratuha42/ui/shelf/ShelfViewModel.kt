package ru.d1ff.bratuha42.ui.shelf

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.d1ff.bratuha42.JournalApp
import ru.d1ff.bratuha42.data.Book
import ru.d1ff.bratuha42.data.BookCard
import ru.d1ff.bratuha42.data.Quote

class ShelfViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = (app as JournalApp).database.shelf()

    /** Книги с цитатами (по порядку добавления) и жанрами (по алфавиту). */
    val shelf: StateFlow<List<BookCard>> = dao.observeShelf()
        .map { cards ->
            cards.map { card ->
                card.copy(
                    quotes = card.quotes.sortedBy { it.quoteId },
                    genres = card.genres.sortedBy { it.label },
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addBook(title: String) {
        viewModelScope.launch { dao.putBook(Book(title = title)) }
    }

    fun addQuote(bookId: Long, text: String) {
        viewModelScope.launch { dao.putQuote(Quote(ownerBookId = bookId, body = text)) }
    }

    fun tagWithGenre(bookId: Long, label: String) {
        viewModelScope.launch { dao.attachGenre(bookId, label) }
    }

    suspend fun genresNotOn(bookId: Long): List<String> = dao.genresMissingFrom(bookId)
}
