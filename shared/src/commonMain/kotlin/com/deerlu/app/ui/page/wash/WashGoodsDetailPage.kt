package com.deerlu.app.ui.page.wash

import androidx.compose.runtime.Composable

/**
 * 内嵌洗衣机（胖乖生活）商品详情页。
 * commonMain 仅声明；Android 端 actual 直接渲染 wash 模块的 Miuix 详情页，
 * 使其成为主应用导航栈中的一个普通页面，避免独立 Activity 的启动闪屏。
 */
@Composable
expect fun WashGoodsDetailPage(
    goodsId: Int,
    onBack: () -> Unit,
    isDark: Boolean,
    alias: String = "",
    note: String = "",
    onEditAlias: () -> Unit = {},
    onEditNote: () -> Unit = {},
)
