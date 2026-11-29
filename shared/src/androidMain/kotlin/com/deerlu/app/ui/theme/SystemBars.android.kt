package com.deerlu.app.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.core.view.WindowCompat

private fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

actual fun applySystemBarAppearance(isDark: Boolean) {
    runCatching {
        val activity = currentActivity() ?: return
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
    }
}

// Activity 由 Application 侧注入，避免在 commonMain 依赖 LocalContext 类型问题
object SystemBarActivityHolder {
    @Volatile
    var activity: Activity? = null
}

fun currentActivity(): Activity? = SystemBarActivityHolder.activity
