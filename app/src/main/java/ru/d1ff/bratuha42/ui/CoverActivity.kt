package ru.d1ff.bratuha42.ui

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.d1ff.bratuha42.R
import ru.d1ff.bratuha42.databinding.ActivityCoverBinding

class CoverViewModel : ViewModel() {
    private val _snapshot = MutableStateFlow<Bitmap?>(null)
    val snapshot: StateFlow<Bitmap?> = _snapshot.asStateFlow()

    fun keep(bitmap: Bitmap) {
        _snapshot.value = bitmap
    }
}

class CoverActivity : AppCompatActivity() {

    private val state: CoverViewModel by viewModels()
    private lateinit var ui: ActivityCoverBinding

    private val shutter =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { shot ->
            shot?.let(state::keep)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityCoverBinding.inflate(layoutInflater)
        setContentView(ui.root)
        setUpScreen(ui.root, ui.toolbar)

        ui.shootCover.setOnClickListener {
            try {
                shutter.launch(null)
            } catch (_: ActivityNotFoundException) {
                Snackbar.make(ui.root, R.string.cover_no_camera, Snackbar.LENGTH_LONG).show()
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                state.snapshot.collect { bitmap ->
                    ui.coverImage.setImageBitmap(bitmap)
                    ui.coverPlaceholder.isVisible = bitmap == null
                }
            }
        }
    }
}
