package com.deerlu.app.ui.component

import androidx.compose.runtime.Composable

/**
 * 让当前所在的 Compose Dialog 弹窗窗口「不随软键盘调整大小」（adjustNothing），
 * 避免输入框获取焦点、键盘弹出时弹窗因可用高度变化而重新居中导致「先下沉再弹起」。
 * iOS 为空实现。
 */
@Composable
expect fun DialogNoImeResize()
