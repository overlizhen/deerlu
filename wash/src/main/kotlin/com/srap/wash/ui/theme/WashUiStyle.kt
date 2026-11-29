package com.srap.wash.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

/** 洗衣机详情页的界面风格：跟随宿主设置（Miuix / Material You）。 */
enum class WashUiStyle { Miuix, MaterialYou }

/** 由 GoodsDetailActivity 读取宿主设置后向下提供。默认 Miuix。 */
val LocalWashUiStyle = staticCompositionLocalOf { WashUiStyle.Miuix }

/** 从宿主应用 SharedPreferences（ilife798_prefs）读取 setting_ui_style。 */
fun readWashUiStyle(context: android.content.Context): WashUiStyle {
    // 已移除 Material You，统一使用 Miuix
    return WashUiStyle.Miuix
}