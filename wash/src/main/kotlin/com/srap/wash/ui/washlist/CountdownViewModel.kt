package com.srap.wash.ui.washlist

import com.srap.wash.currentActivityContext

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class CountdownViewModel(
    private val context: android.content.Context = currentActivityContext(),
) : ViewModel() {

    var residualTime by mutableLongStateOf(0)

    fun startCountdown(id: Int, timeStamp: Long, allTimeStamp: Long) {
        residualTime = timeStamp

        // 通过 Intent 启动服务
        val intent = Intent(context, CountdownService::class.java).apply {
            putExtra("timeStamp", timeStamp)
            putExtra("allTimeStamp", allTimeStamp)
            putExtra("id", id)
        }
        context.startService(intent)
    }
}
