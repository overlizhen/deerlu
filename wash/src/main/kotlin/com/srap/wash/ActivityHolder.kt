package com.srap.wash

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/**
 * 简易 Activity 持有器，替代 Hilt 的 ActivityHolder / 注入 Context。
 */
object ActivityHolder {
    var current: Activity? = null
        private set

    fun set(activity: Activity) {
        current = activity
    }

    fun clear(activity: Activity) {
        if (current === activity) current = null
    }
}

fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * 获取当前 Activity 的 Context，供 ViewModel 使用。
 */
fun currentActivityContext(): Context =
    ActivityHolder.current ?: AppGlobal.requireContext()
