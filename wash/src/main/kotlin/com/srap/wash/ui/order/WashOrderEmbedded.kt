package com.srap.wash.ui.order

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.rememberNavController
import com.srap.wash.ui.theme.LocalWashUiStyle
import com.srap.wash.ui.theme.WashUiStyle
import com.srap.wash.ui.theme.washBrandAccent
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/**
 * 供宿主内嵌调用的胖乖「订单列表」：内部自建 NavController 与品牌主题，
 * 作为主应用一个普通页面渲染（不走独立 Activity），供「我的-胖乖生活-账单」直接进入。
 */
@Composable
fun WashOrderEmbedded() {
    val isDark = isSystemInDarkTheme()
    val nav = rememberNavController()
    if (LocalWashUiStyle.current == WashUiStyle.MaterialYou) {
        com.srap.wash.ui.theme.AppTheme(dynamicColor = false) {
            androidx.compose.material3.Surface(modifier = Modifier.fillMaxSize()) {
                OrderScreen(navController = nav)
            }
        }
    } else {
        val controller = remember(isDark) {
            val mode = if (isDark) ColorSchemeMode.Dark else ColorSchemeMode.Light
            val base = ThemeController(mode)
            val brand = if (isDark) Color(0xFF6FA0BC) else Color(0xFF19526C)
            ThemeController(
                colorSchemeMode = mode,
                lightColors = washBrandAccent(base.lightColors, brand),
                darkColors = washBrandAccent(base.darkColors, brand),
            )
        }
        MiuixTheme(controller = controller) {
            OrderScreen(navController = nav)
        }
    }
}
