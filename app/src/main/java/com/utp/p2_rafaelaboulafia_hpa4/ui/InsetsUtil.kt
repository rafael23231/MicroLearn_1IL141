package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Baja la vista bajo el status bar (targetSdk 36 fuerza edge-to-edge en Android 15).
fun View.aplicarInsetStatusBar() {
    val padTop = paddingTop
    val padStart = paddingStart
    val padEnd = paddingEnd
    val padBottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars())
        v.setPadding(padStart, padTop + statusBar.top, padEnd, padBottom)
        insets
    }
}
