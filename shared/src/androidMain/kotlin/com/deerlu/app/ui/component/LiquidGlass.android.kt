package com.deerlu.app.ui.component

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope

internal actual object LiquidGlass {
    private var cached: RuntimeShader? = null
    private var cachedKey: String? = null

    actual val supported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    actual fun draw(
        scope: DrawScope,
        code: String,
        size: Size,
        radiusPx: Float,
        rim: Float,
        tint: Color,
        alpha: Float,
    ): Boolean {
        if (!supported) return false
        return try {
            val shader =
                if (cachedKey == code) {
                    cached ?: RuntimeShader(code).also { cached = it }
                } else {
                    RuntimeShader(code).also { cached = it; cachedKey = code }
                }
            shader.setFloatUniform("uSize", size.width, size.height)
            shader.setFloatUniform("uRadius", radiusPx)
            shader.setFloatUniform("uRefract", 60f)
            shader.setFloatUniform("uBevel", 14f)
            shader.setFloatUniform("uRim", rim)
            shader.setFloatUniform("uTint", tint.red, tint.green, tint.blue, 1f)
            shader.setFloatUniform("uAlpha", alpha)
            scope.drawRect(brush = ShaderBrush(shader), size = size)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
