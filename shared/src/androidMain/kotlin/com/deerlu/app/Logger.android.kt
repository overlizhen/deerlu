package com.deerlu.app

import android.util.Log

/** 是否输出调试日志；仅由宿主在启动时按 BuildConfig.DEBUG 设置。release 下保持 false。 */
object DebugLog {
    @Volatile
    var enabled: Boolean = false
}

actual fun logDebug(
    tag: String,
    message: String,
) {
    if (DebugLog.enabled) Log.d(tag, message)
}
