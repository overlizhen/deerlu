package com.srap.wash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.srap.wash.ui.goodsdetail.DetailScreen
import com.srap.wash.ui.theme.AppTheme
import com.srap.wash.ui.theme.LocalWashUiStyle
import com.srap.wash.ui.theme.WashUiStyle
import com.srap.wash.ui.theme.readWashUiStyle
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/**
 * 独立的洗衣机商品详情页。宿主首页/扫码得到 goodsId 后可拉起本 Activity，
 * 直接展示胖乖生活原生的商品详情与支付流程，无需进入整套 wash 首页。
 * 界面风格（Miuix / Material You）跟随宿主设置 setting_ui_style，深浅色跟随系统。
 */
class GoodsDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        AppGlobal.init(this)
        super.onCreate(savedInstanceState)
        ActivityHolder.set(this)
        enableEdgeToEdge()
        val goodsId = intent.getIntExtra(EXTRA_GOODS_ID, -1)
        val style = readWashUiStyle(this)
        setContent {
            CompositionLocalProvider(LocalWashUiStyle provides style) {
                if (style == WashUiStyle.MaterialYou) {
                    AppTheme(dynamicColor = false) {
                        Surface(modifier = Modifier.fillMaxSize()) {
                            if (goodsId > 0) {
                                val navController = rememberNavController()
                                DetailScreen(navController = navController, goodsId = goodsId, onBack = { finish() })
                            }
                        }
                    }
                } else {
                    // Miuix 风格：深浅色跟随系统，主色统一为品牌深青蓝 #19526C
                    val isDark = isSystemInDarkTheme()
                    val controller = remember(isDark) {
                        val mode = if (isDark) ColorSchemeMode.Dark else ColorSchemeMode.Light
                        val base = ThemeController(mode)
                        val brand = if (isDark) androidx.compose.ui.graphics.Color(0xFF6FA0BC) else androidx.compose.ui.graphics.Color(0xFF19526C)
                        ThemeController(
                            colorSchemeMode = mode,
                            lightColors = brandAccent(base.lightColors, brand),
                            darkColors = brandAccent(base.darkColors, brand),
                        )
                    }
                    MiuixTheme(controller = controller) {
                        Surface(modifier = Modifier.fillMaxSize()) {
                            if (goodsId > 0) {
                                val navController = rememberNavController()
                                DetailScreen(navController = navController, goodsId = goodsId, onBack = { finish() })
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        ActivityHolder.clear(this)
        super.onDestroy()
    }

    companion object {
        const val EXTRA_GOODS_ID = "extra_goods_id"
    }
}

/** 仅把 primary/secondary 覆写为品牌色，其余沿用 Miuix 默认配色。 */
private fun brandAccent(
    base: top.yukonga.miuix.kmp.theme.Colors,
    accent: androidx.compose.ui.graphics.Color,
): top.yukonga.miuix.kmp.theme.Colors =
    top.yukonga.miuix.kmp.theme.Colors(
        primary = accent,
        onPrimary = base.onPrimary,
        primaryVariant = base.primaryVariant,
        onPrimaryVariant = base.onPrimaryVariant,
        error = base.error,
        onError = base.onError,
        errorContainer = base.errorContainer,
        onErrorContainer = base.onErrorContainer,
        disabledPrimary = base.disabledPrimary,
        disabledOnPrimary = base.disabledOnPrimary,
        // 禁用按钮也用品牌色的浅色版，未选模式时按钮也是品牌调，不会看着像"没换主题色"
        disabledPrimaryButton = accent.copy(alpha = 0.38f),
        disabledOnPrimaryButton = androidx.compose.ui.graphics.Color.White,
        disabledPrimarySlider = base.disabledPrimarySlider,
        primaryContainer = base.primaryContainer,
        onPrimaryContainer = base.onPrimaryContainer,
        secondary = accent,
        onSecondary = base.onSecondary,
        secondaryVariant = base.secondaryVariant,
        onSecondaryVariant = base.onSecondaryVariant,
        disabledSecondary = base.disabledSecondary,
        disabledOnSecondary = base.disabledOnSecondary,
        disabledSecondaryVariant = base.disabledSecondaryVariant,
        disabledOnSecondaryVariant = base.disabledOnSecondaryVariant,
        secondaryContainer = base.secondaryContainer,
        onSecondaryContainer = base.onSecondaryContainer,
        secondaryContainerVariant = base.secondaryContainerVariant,
        onSecondaryContainerVariant = base.onSecondaryContainerVariant,
        tertiaryContainer = base.tertiaryContainer,
        onTertiaryContainer = base.onTertiaryContainer,
        tertiaryContainerVariant = base.tertiaryContainerVariant,
        background = base.background,
        onBackground = base.onBackground,
        onBackgroundVariant = base.onBackgroundVariant,
        surface = base.surface,
        onSurface = base.onSurface,
        surfaceVariant = base.surfaceVariant,
        onSurfaceSecondary = base.onSurfaceSecondary,
        onSurfaceVariantSummary = base.onSurfaceVariantSummary,
        onSurfaceVariantActions = base.onSurfaceVariantActions,
        disabledOnSurface = base.disabledOnSurface,
        surfaceContainer = base.surfaceContainer,
        onSurfaceContainer = base.onSurfaceContainer,
        onSurfaceContainerVariant = base.onSurfaceContainerVariant,
        surfaceContainerHigh = base.surfaceContainerHigh,
        onSurfaceContainerHigh = base.onSurfaceContainerHigh,
        surfaceContainerHighest = base.surfaceContainerHighest,
        onSurfaceContainerHighest = base.onSurfaceContainerHighest,
        outline = base.outline,
        dividerLine = base.dividerLine,
        windowDimming = base.windowDimming,
        sliderKeyPoint = base.sliderKeyPoint,
        sliderKeyPointForeground = base.sliderKeyPointForeground,
        sliderBackground = base.sliderBackground,
    )
