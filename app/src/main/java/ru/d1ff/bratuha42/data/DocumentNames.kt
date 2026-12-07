package ru.d1ff.bratuha42.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun ContentResolver.displayNameOf(uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            val column = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            c.takeIf { column != -1 && it.moveToFirst() }?.getString(column)
        }
    }.getOrNull()
}
