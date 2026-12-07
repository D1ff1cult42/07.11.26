package ru.d1ff.bratuha42.ui.shelf

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import ru.d1ff.bratuha42.R
import ru.d1ff.bratuha42.data.BookCard
import ru.d1ff.bratuha42.databinding.ItemBookBinding

class BookAdapter(
    private val onQuoteRequested: (bookId: Long) -> Unit,
    private val onGenreRequested: (bookId: Long) -> Unit,
) : ListAdapter<BookCard, BookAdapter.Holder>(SAME_CARD) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position))

    inner class Holder(private val row: ItemBookBinding) : RecyclerView.ViewHolder(row.root) {

        fun bind(card: BookCard) = with(row) {
            val ctx = root.context
            bookTitle.text = card.book.title

            bookQuotes.text = if (card.quotes.isEmpty()) {
                ctx.getString(R.string.shelf_no_quotes)
            } else {
                card.quotes.joinToString("\n\n") { ctx.getString(R.string.shelf_quote_format, it.body) }
            }

            genreChips.removeAllViews()
            card.genres.forEach { genre ->
                genreChips.addView(Chip(ctx).apply {
                    text = genre.label
                    isClickable = false
                    isCheckable = false
                })
            }
            genreChips.isVisible = card.genres.isNotEmpty()
            noGenres.isVisible = card.genres.isEmpty()

            addQuote.setOnClickListener { onQuoteRequested(card.book.bookId) }
            addGenre.setOnClickListener { onGenreRequested(card.book.bookId) }
        }
    }

    private companion object {
        val SAME_CARD = object : DiffUtil.ItemCallback<BookCard>() {
            override fun areItemsTheSame(a: BookCard, b: BookCard) = a.book.bookId == b.book.bookId
            override fun areContentsTheSame(a: BookCard, b: BookCard) = a == b
        }
    }
}
