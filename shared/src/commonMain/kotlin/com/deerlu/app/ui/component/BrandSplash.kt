package com.deerlu.app.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.deerlu.app.shared.resources.Res
import com.deerlu.app.shared.resources.ic_deer_mark
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

/** 品牌底色，与启动窗口 / 应用图标一致（图标 SVG 的底就是 #19526C）。 */
private val BrandBlue = Color(0xFF19526C)

/**
 * 开屏：**固定显示一张静态鹿形矢量图**（与图标里那条白鹿同一份路径，白色摊在品牌蓝底上），
 * 不做淡入/缩放/旋转。
 *
 * 时序：冷启动到主界面出图本身要 0.8s+（这段时间被系统启动窗口的纯蓝盖住，看不见鹿），
 * 所以在系统窗口退去后，鹿至少保证稳定显示 [MIN_VISIBLE_MS] 再 120ms 淡出，避免"闪现一下"。
 * 冷启动整体开屏时间仍然只在 1s 上下，是能做到的最短。
 */
@Composable
fun BrandSplash(
    contentReady: Boolean,
    onFinished: () -> Unit,
) {
    val veil = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // 鹿先稳定可见一小段（这段期间多数还在系统启动窗口期），再收尾
        delay(MIN_VISIBLE_MS)
        veil.animateTo(0f, tween(120, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = veil.value }
                .background(BrandBlue),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_deer_mark),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(168.dp),
        )
    }
}

/** 鹿的保底可见时长。 */
private const val MIN_VISIBLE_MS = 700L