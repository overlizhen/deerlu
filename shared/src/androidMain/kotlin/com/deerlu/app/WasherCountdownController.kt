package com.deerlu.app

import android.content.Intent
import com.srap.wash.ui.washlist.CountdownService

/**
 * 本人运行中洗衣机订单的常驻倒计时通知：检测到运行中订单时拉起 CountdownService，
 * 订单结束/无订单时停止该服务并撤通知。
 */
object WasherCountdownController {
    /** 启动/更新倒计时通知。remainSeconds<=0 时等价于停止。 */
    fun start(
        machineName: String,
        functionName: String,
        remainSeconds: Long,
        totalSeconds: Long,
        goodsId: Int,
    ) {
        runCatching {
            val ctx = ApplicationContext.instance
            if (remainSeconds <= 0) {
                stop()
                return
            }
            val intent = Intent(ctx, CountdownService::class.java).apply {
                putExtra("timeStamp", remainSeconds)
                putExtra("allTimeStamp", totalSeconds)
                putExtra("id", goodsId)
                putExtra("machineName", machineName)
                putExtra("functionName", functionName)
            }
            androidx.core.content.ContextCompat.startForegroundService(ctx, intent)
        }
    }

    /** 停止倒计时通知。 */
    fun stop() {
        runCatching {
            val ctx = ApplicationContext.instance
            ctx.stopService(Intent(ctx, CountdownService::class.java))
        }
    }
}
