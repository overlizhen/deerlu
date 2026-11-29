package com.deerlu.app.ui.component

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * 液态玻璃渲染桥：AGSL RuntimeShader 只在 Android 13+ 可用，
 * commonMain 只声明能力，绘制由平台实现；失败返回 false，调用方回退到普通磨砂胶囊。
 */
internal expect object LiquidGlass {
    val supported: Boolean

    /**
     * 用 AGSL 把玻璃胶囊画进 [scope]。
     * @return true 表示已绘制，false 表示不支持/编译失败，需要回退。
     */
    fun draw(
        scope: DrawScope,
        code: String,
        size: Size,
        radiusPx: Float,
        rim: Float,
        tint: Color,
        alpha: Float,
    ): Boolean
}
