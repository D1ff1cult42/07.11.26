package ru.d1ff.bratuha42.ui

import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ru.d1ff.bratuha42.R
import ru.d1ff.bratuha42.data.displayNameOf
import ru.d1ff.bratuha42.databinding.ActivityManuscriptBinding

class ManuscriptActivity : AppCompatActivity() {

    private lateinit var ui: ActivityManuscriptBinding

    private val documentPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { picked: Uri? ->
            picked ?: return@registerForActivityResult
            lifecycleScope.launch {
                ui.manuscriptName.text =
                    contentResolver.displayNameOf(picked) ?: getString(R.string.manuscript_unnamed)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityManuscriptBinding.inflate(layoutInflater)
        setContentView(ui.root)
        setUpScreen(ui.root, ui.toolbar)

        ui.attachManuscript.setOnClickListener {
            try {
                documentPicker.launch(arrayOf("*/*"))
            } catch (_: ActivityNotFoundException) {
                Snackbar.make(ui.root, R.string.manuscript_no_picker, Snackbar.LENGTH_LONG).show()
            }
        }
    }
}
