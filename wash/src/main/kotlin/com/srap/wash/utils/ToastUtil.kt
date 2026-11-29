package com.srap.wash.utils

import android.widget.Toast
import com.srap.wash.AppGlobal

object ToastUtil {
    fun show(msg: String) {
        val ctx = AppGlobal.context ?: return
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
    }
}
