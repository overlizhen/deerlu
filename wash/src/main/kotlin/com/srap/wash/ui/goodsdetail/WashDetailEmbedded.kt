package com.srap.wash.ui.goodsdetail

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.rememberNavController
import com.srap.wash.myApplication
import com.srap.wash.ui.theme.LocalWashUiStyle
import com.srap.wash.ui.theme.WashUiStyle
import com.srap.wash.ui.theme.washBrandAccent
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/**
 * 供宿主内嵌调用的洗衣机商品详情：内部自建 NavController 与主题，
 * 作为主应用一个普通页面渲染（不走独立 Activity）。
 */
@Composable
fun WashDetailEmbedded(
    goodsId: Int,
    onBack: () -> Unit,
    isDark: Boolean = isSystemInDarkTheme(),
    alias: String = "",
    note: String = "",
    onEditAlias: () -> Unit = {},
    onEditNote: () -> Unit = {},
) {
    val nav = rememberNavController()
    if (LocalWashUiStyle.current == WashUiStyle.MaterialYou) {
        com.srap.wash.ui.theme.AppTheme(darkTheme = isDark, dynamicColor = false) {
            androidx.compose.material3.Surface(modifier = Modifier.fillMaxSize()) {
                DetailScreen(navController = nav, goodsId = goodsId, onBack = onBack, alias = alias, note = note, onEditAlias = onEditAlias, onEditNote = onEditNote)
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
            DetailScreen(navController = nav, goodsId = goodsId, onBack = onBack, alias = alias, note = note, onEditAlias = onEditAlias, onEditNote = onEditNote)
        }
    }
}
