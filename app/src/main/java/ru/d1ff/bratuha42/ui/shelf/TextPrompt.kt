package ru.d1ff.bratuha42.ui.shelf

import android.content.Context
import android.view.LayoutInflater
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ru.d1ff.bratuha42.R
import ru.d1ff.bratuha42.databinding.DialogTextPromptBinding

/**
 * Диалог с одним полем ввода. Пустой текст не принимается —
 * диалог остаётся открытым и подсвечивает ошибку.
 */
fun Context.promptText(
    @StringRes title: Int,
    @StringRes hint: Int,
    onAccepted: (String) -> Unit,
) {
    val form = DialogTextPromptBinding.inflate(LayoutInflater.from(this))
    form.field.setHint(hint)

    val dialog = MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setView(form.root)
        .setNegativeButton(android.R.string.cancel, null)
        .setPositiveButton(R.string.action_save, null)
        .create()

    fun trySubmit() {
        val value = form.input.text?.toString()?.trim().orEmpty()
        if (value.isEmpty()) {
            form.field.error = getString(R.string.error_blank)
        } else {
            dialog.dismiss()
            onAccepted(value)
        }
    }

    form.input.doAfterTextChanged { form.field.error = null }
    form.input.setOnEditorActionListener { _, action, _ ->
        (action == EditorInfo.IME_ACTION_DONE).also { if (it) trySubmit() }
    }

    dialog.setOnShowListener {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { trySubmit() }
        form.input.requestFocus()
    }
    dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
    dialog.show()
}
