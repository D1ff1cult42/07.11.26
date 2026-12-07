package ru.d1ff.bratuha42.ui

import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.appbar.MaterialToolbar

fun ComponentActivity.setUpScreen(root: View, toolbar: MaterialToolbar? = null) {
    enableEdgeToEdge()
    val start = intArrayOf(root.paddingLeft, root.paddingTop, root.paddingRight, root.paddingBottom)
    ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
        val safe = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        v.updatePadding(
            left = start[0] + safe.left,
            top = start[1] + safe.top,
            right = start[2] + safe.right,
            bottom = start[3] + safe.bottom,
        )
        insets
    }
    toolbar?.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
}
