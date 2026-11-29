package com.deerlu.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.deerlu.app.data.model.DEFAULT_SEED_COLOR
import com.deerlu.app.data.model.PaletteStyle
import com.deerlu.app.data.model.ThemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

/** 全局「黑灰蓝」主题的种子色（深钢蓝）。 */
val KEY_COLOR = Color(0xFF19526C)

@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.System,
    customColor: Boolean = true,
    dynamicColor: Boolean = true,
    paletteStyle: PaletteStyle = PaletteStyle.TonalSpot,
    seedColor: Color = Color(DEFAULT_SEED_COLOR),
    content: @Composable () -> Unit,
) {
    val isDark =
        when (themeMode) {
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
            ThemeMode.System -> isSystemInDarkTheme()
        }

    // 全局主题色：深青蓝 #19526C（与开屏/图标底色一致），覆写 primary/secondary。
    // 开关/底栏选中/按钮等强调元素统一为该色。
    val accent = if (isDark) Color(0xFF6FA0BC) else Color(0xFF19526C)
    val controller =
        remember(isDark) {
            val mode =
                if (isDark) {
                    top.yukonga.miuix.kmp.theme.ColorSchemeMode.Dark
                } else {
                    top.yukonga.miuix.kmp.theme.ColorSchemeMode.Light
                }
            val base = ThemeController(colorSchemeMode = mode)
            ThemeController(
                colorSchemeMode = mode,
                lightColors = overrideAccent(base.lightColors, if (isDark) Color(0xFF6FA0BC) else Color(0xFF19526C)),
                darkColors = overrideAccent(base.darkColors, Color(0xFF6FA0BC)),
            )
        }

    MiuixTheme(controller = controller) {
        content()
    }
}

/** 复制一份配色，仅替换 primary / secondary 为指定钢蓝。 */
private fun overrideAccent(base: top.yukonga.miuix.kmp.theme.Colors, accent: Color): top.yukonga.miuix.kmp.theme.Colors =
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
        disabledPrimaryButton = base.disabledPrimaryButton,
        disabledOnPrimaryButton = base.disabledOnPrimaryButton,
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