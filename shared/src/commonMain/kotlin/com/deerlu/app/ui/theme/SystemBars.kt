package com.deerlu.app.ui.theme

/**
 * 让状态栏/导航栏图标颜色随深浅色主题切换：
 * 浅色主题时用深色图标(darkIcons=true)，深色主题用浅色图标。
 */
expect fun applySystemBarAppearance(isDark: Boolean)
