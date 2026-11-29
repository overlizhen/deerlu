package com.deerlu.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.pay.setWeChatFallbackAppId
import com.deerlu.app.ui.component.BrandSplash
import com.deerlu.app.ui.component.DisclaimerDialog
import com.deerlu.app.ui.navigation.MainScaffold
import androidx.compose.foundation.isSystemInDarkTheme
import com.deerlu.app.data.model.ThemeMode
import com.deerlu.app.ui.theme.AppTheme
import com.deerlu.app.ui.theme.applySystemBarAppearance

@Composable
fun App(weChatFallbackAppId: String = "") {
    // 仅 Android 写一次；iOS 无微信 SDK，忽略该值。
    remember(weChatFallbackAppId) { setWeChatFallbackAppId(weChatFallbackAppId) }
    val viewModel = viewModel { AppViewModel() }
    val state = viewModel.state
    val widgetAccountKeys =
        (state.accountList.map { it.account } + state.account)
            .filter { it.hasAnyToken }
            .map { DeviceWidgets.accountKey(it) }
            .filter { it.isNotEmpty() }
            .toSet()
    val widgetEntries = viewModel.deviceWidgetEntries()
    LaunchedEffect(widgetAccountKeys, widgetEntries) {
        runCatching { DeviceWidgets.controller?.sync(widgetAccountKeys, widgetEntries) }
            .onFailure { logDebug("ILife798", "syncDeviceWidgets: ${it.message}") }
    }
    val appIsDark =
        when (state.themeMode) {
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
            ThemeMode.System -> isSystemInDarkTheme()
        }
    LaunchedEffect(appIsDark) {
        runCatching { applySystemBarAppearance(appIsDark) }
    }
    AppTheme(
        themeMode = state.themeMode,
        customColor = state.customColor,
        dynamicColor = state.dynamicColor,
        paletteStyle = state.paletteStyle,
        seedColor = Color(state.seedColor),
    ) {
        var showSplash by remember { mutableStateOf(true) }
        // 主界面画出第一帧就算"加载出来"，开屏立刻收尾
        var contentReady by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            withFrameNanos { }
            contentReady = true
        }
        Box(modifier = Modifier.fillMaxSize()) {
            MainScaffold(viewModel = viewModel)
            if (showSplash) {
                BrandSplash(contentReady = contentReady, onFinished = { showSplash = false })
            }
        }

        // 首次启动时弹出免责声明，确认后持久化不再弹出
        if (!state.disclaimerAcknowledged) {
            DisclaimerDialog(
                appBlur = state.appBlur,
                onDismiss = { viewModel.acknowledgeDisclaimer() },
            )
        }

    }
}