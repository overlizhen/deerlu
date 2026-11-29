package com.deerlu.app.ui.component

import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

@Composable
actual fun DialogNoImeResize() {
    val view = LocalView.current
    DisposableEffect(view) {
        val windowProvider = view.parent as? DialogWindowProvider
        val window = windowProvider?.window
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        }
        onDispose { }
    }
}
