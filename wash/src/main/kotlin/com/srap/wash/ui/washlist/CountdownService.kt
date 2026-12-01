package com.srap.wash.ui.washlist

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.Service.START_STICKY
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 洗衣机运行倒计时前台服务：常驻通知显示本人正在运行的洗衣机剩余时间与进度。
 * 由 WasherCountdownController 在「检测到运行中订单」时拉起，订单结束/无订单时停止。
 */
class CountdownService : Service() {

    private val channelId = "countdown_channel"
    private var timeStamp: Long = 0
    private var allTimeStamp: Long = 0
    private var id: Int = 0
    private var machineName: String = ""
    private var functionName: String = ""
    private var job: Job? = null

    override fun onCreate() {
        super.onCreate()
        initNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        timeStamp = intent?.getLongExtra("timeStamp", 0) ?: 0
        allTimeStamp = intent?.getLongExtra("allTimeStamp", 0) ?: 0
        id = intent?.getIntExtra("id", 0) ?: 0
        machineName = intent?.getStringExtra("machineName") ?: ""
        functionName = intent?.getStringExtra("functionName") ?: ""

        if (timeStamp <= 0) {
            stopSelfClean()
            return START_STICKY
        }

        startForeground(1, createNotification(timeStamp, allTimeStamp))

        job?.cancel()
        job = CoroutineScope(Dispatchers.Main).launch {
            startCountdown()
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        job?.cancel()
    }

    private fun initNotificationChannel() {
        val name = "洗衣倒计时"
        val importance = NotificationManager.IMPORTANCE_LOW
        val channel = NotificationChannel(channelId, name, importance)
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private fun mmss(timeLeft: Long): String {
        val m = timeLeft / 60
        val s = timeLeft % 60
        return if (s < 10) m.toString() + ":0" + s.toString() else m.toString() + ":" + s.toString()
    }

    // 折叠态标题：洗衣倒计时后面直接跟剩余时间，如「洗衣倒计时 9:15」。
    private fun titleText(timeLeft: Long): String = "洗衣倒计时 " + mmss(timeLeft)

    // 折叠态正文：显示机器名（没有机器名时给一句兜底文案）。
    private fun bodyText(): String =
        if (machineName.isNotEmpty()) machineName else "查看剩余时间"

    // 展开态（BigText）：机器名 + 洗衣模式，如「5栋南6层1号 · 标准洗+超净漂洗」。
    private fun expandedText(): String {
        val parts = ArrayList<String>()
        if (machineName.isNotEmpty()) parts.add(machineName)
        if (functionName.isNotEmpty()) parts.add(functionName)
        return if (parts.isEmpty()) "正在运行中" else parts.joinToString(" · ")
    }

    private fun createNotification(timeStamp: Long, allTimeStamp: Long): Notification {
        val progress = if (allTimeStamp > 0) {
            (timeStamp.toFloat() / allTimeStamp.toFloat() * 100).toInt().coerceIn(0, 100)
        } else 0
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(titleText(timeStamp))
            .setSmallIcon(com.srap.wash.R.drawable.ic_wash_machine)
            .setContentText(bodyText())
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText()))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(100, progress, false)
            .build()
    }

    private fun updateNotification(timeStamp: Long, allTimeStamp: Long) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(1, createNotification(timeStamp, allTimeStamp))
    }

    private suspend fun startCountdown() {
        while (timeStamp > 0) {
            sendTimeUpdateBroadcast(timeStamp)
            delay(1000)
            timeStamp -= 1
            updateNotification(timeStamp, allTimeStamp)
        }
        stopSelfClean()
    }

    private fun stopSelfClean() {
        runCatching {
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(1)
        }
        stopForeground(STOP_FOREGROUND_DETACH)
        stopSelf()
    }

    private fun sendTimeUpdateBroadcast(timeLeft: Long) {
        val intent = Intent("com.srap.wash.UPDATE_TIME").apply {
            putExtra("residualTime", timeLeft)
            putExtra("id", id)
        }
        sendBroadcast(intent)
    }
}
