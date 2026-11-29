package com.deerlu.app

import android.content.Intent

// Android：走系统分享面板。调用方可能不在 Activity 上（如 ViewModel），统一加 NEW_TASK。
actual fun shareText(text: String): Boolean =
    try {
        val send =
            Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text)
        val chooser =
            Intent
                .createChooser(send, null)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ApplicationContext.instance.startActivity(chooser)
        true
    } catch (e: Exception) {
        // 没有应用能处理分享时 startActivity 会抛异常，按失败返回由调用方提示
        logDebug("ILife798", "shareText: ${e.message}")
        false
    }
