package ru.d1ff.bratuha42.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ru.d1ff.bratuha42.databinding.ActivityHomeBinding
import ru.d1ff.bratuha42.ui.shelf.ShelfActivity

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(ui.root)
        setUpScreen(ui.root)

        mapOf(
            ui.tileManuscript to ManuscriptActivity::class.java,
            ui.tileShelf to ShelfActivity::class.java,
            ui.tileCover to CoverActivity::class.java,
        ).forEach { (tile, screen) ->
            tile.setOnClickListener { startActivity(Intent(this, screen)) }
        }
    }
}
