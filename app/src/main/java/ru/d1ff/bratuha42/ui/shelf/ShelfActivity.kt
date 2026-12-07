package ru.d1ff.bratuha42.ui.shelf

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.d1ff.bratuha42.R
import ru.d1ff.bratuha42.databinding.ActivityShelfBinding
import ru.d1ff.bratuha42.ui.setUpScreen

/**
 * Пример №2 (Room): книги, у каждой — цитаты (1:N) и жанры (M:N).
 */
class ShelfActivity : AppCompatActivity() {

    private val shelf: ShelfViewModel by viewModels()

    private val adapter = BookAdapter(
        onQuoteRequested = { bookId ->
            promptText(R.string.quote_new, R.string.quote_hint) { shelf.addQuote(bookId, it) }
        },
        onGenreRequested = ::chooseGenre,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = ActivityShelfBinding.inflate(layoutInflater)
        setContentView(ui.root)
        setUpScreen(ui.root, ui.toolbar)

        ui.books.adapter = adapter
        ui.newBook.setOnClickListener {
            promptText(R.string.book_new, R.string.book_hint, shelf::addBook)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                shelf.shelf.collect { cards ->
                    adapter.submitList(cards)
                    ui.emptyShelf.isVisible = cards.isEmpty()
                }
            }
        }
    }

    private fun chooseGenre(bookId: Long) {
        lifecycleScope.launch {
            val free = shelf.genresNotOn(bookId)
            val picker = MaterialAlertDialogBuilder(this@ShelfActivity)
                .setTitle(R.string.genre_pick)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.genre_new) { _, _ ->
                    promptText(R.string.genre_new, R.string.genre_hint) { shelf.tagWithGenre(bookId, it) }
                }

            if (free.isEmpty()) {
                picker.setMessage(R.string.genre_all_used)
            } else {
                picker.setItems(free.toTypedArray()) { _, i -> shelf.tagWithGenre(bookId, free[i]) }
            }
            picker.show()
        }
    }
}
