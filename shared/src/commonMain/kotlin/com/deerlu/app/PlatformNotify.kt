package com.deerlu.app

// 请求通知权限（Android 13+ 需要），挂起直到权限弹窗关闭（无论是否授权）。
expect suspend fun requestNotificationPermission()
