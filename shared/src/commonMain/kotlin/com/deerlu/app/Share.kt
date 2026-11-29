package com.deerlu.app

// 调起系统分享面板，分享一段纯文本；返回是否成功发起。
expect fun shareText(text: String): Boolean
