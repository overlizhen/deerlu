package com.deerlu.app.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deerlu.app.ui.theme.appBarBlur
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Scan
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class LiquidGlassDockItem(val label: String, val icon: ImageVector)

private const val DOCK_H = 62f
private const val DOCK_RADIUS = 31f

/** 镜头（高亮胶囊）相对槽位左右内缩的一半，单位 dp。 */
private const val LENS_INSET = 5f

/**
 * 液态玻璃胶囊的 AGSL（Android 13+ RuntimeShader）。
 * 圆角 SDF 裁形 + 边缘折射亮带(rimBand) + 菲涅耳(fresnel) + 顶部镜面高光(spec) + 中心压暗，
 * 输出预乘 alpha：half4(col * a, a)。
 */
private const val GLASS_AGSL = """uniform float2 uSize;
uniform float uRadius;
uniform float uRefract;
uniform float uBevel;
uniform float uRim;
uniform float4 uTint;
uniform float uAlpha;

float roundedBoxSDF(float2 p, float2 halfSize, float r) {
    float2 q = abs(p) - halfSize + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 main(float2 fragCoord) {
    float2 p = fragCoord - uSize * 0.5;
    float2 halfSize = uSize * 0.5;
    float dist = roundedBoxSDF(p, halfSize, uRadius);

    float aa = 1.2;
    float inside = 1.0 - smoothstep(-aa, aa, dist);
    if (inside <= 0.001) { return half4(0.0); }

    // 到边缘的内向距离
    float edge = -dist;
    // 边缘亮线：1.6px 内快速衰减
    float line = exp(-edge / 1.1);
    // 边缘折射带：随 bevel 衰减
    float rimBand = exp(-edge / uBevel);
    // 顶部镜面高光：上半部渐隐
    float gloss = smoothstep(0.62, 0.0, fragCoord.y / uSize.y);
    // 底部反光：更弱
    float under = smoothstep(0.90, 1.0, fragCoord.y / uSize.y) * 0.35;
    // 横向渐变：左侧略亮，模拟折射
    float lateral = mix(0.04, -0.03, fragCoord.x / uSize.x);

    float3 col = uTint.rgb;
    // 玻璃体：中心通透、靠边变亮（折射聚光）
    col += (uRim * 0.55) * rimBand;
    col += 0.55 * line;
    col += 0.26 * gloss;
    col += 0.10 * under;
    col += lateral;
    // 中心轻微压暗，增加厚度感
    float depth = smoothstep(0.02, 0.55, edge / min(halfSize.x, halfSize.y));
    col *= mix(0.94, 1.03, depth);

    float a = uAlpha * inside;
    // 边缘更不透明，形成玻璃壳
    a = clamp(a + 0.55 * line * inside + 0.18 * rimBand * inside, 0.0, 0.98);
    return half4(clamp(col, 0.0, 1.0) * a, a);
}"""

private data class DockEntry(val item: LiquidGlassDockItem, val pageIndex: Int)

/**
 * 液态玻璃悬浮底栏（FlClash 风格）：
 * - 玻璃胶囊由 AGSL RuntimeShader 渲染（圆角 SDF + 边缘折射 + 菲涅耳 + 镜面高光），API33+ 生效，
 *   不支持或着色器编译失败时回退为半透明描边胶囊（drawFallback）；背后另有 miuix textureBlur 做真实模糊。
 * - 「镜头」是一枚独立高亮胶囊，位置由 [lensPos]（连续槽位坐标）驱动：按下即贴到手指所在格，
 *   拖动时连续跟手（不是逐格跳），松手弹簧吸附到最近的页面槽并回调 onSelect。
 * - 扫码作为插入槽只响应点击，不参与镜头吸附。
 */
@Composable
fun LiquidGlassDock(
    items: List<LiquidGlassDockItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    accent: Color,
    inactive: Color,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = null,
    onScan: (() -> Unit)? = null,
) {
    val entries =
        remember(items, onScan) {
            buildList {
                items.forEachIndexed { i, item ->
                    add(DockEntry(item, i))
                    if (i == 0 && onScan != null) {
                        add(DockEntry(LiquidGlassDockItem("扫码", MiuixIcons.Scan), -1))
                    }
                }
            }
        }
    val count = entries.size
    val pageSlots = remember(entries) { entries.indices.filter { entries[it].pageIndex >= 0 } }
    val slotOfPage = remember(entries) {
        entries.withIndex().filter { it.value.pageIndex >= 0 }.associate { it.value.pageIndex to it.index }
    }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    // pointerInput 的块只在 key 变化时重建，必须用 rememberUpdatedState 拿最新值，
    // 否则闭包里是首次组合的 selectedIndex/onSelect，切页后滑回首页会被判成同页而吞掉。
    val latestIndex by rememberUpdatedState(selectedIndex)
    val latestSelect by rememberUpdatedState(onSelect)
    val latestScan by rememberUpdatedState(onScan)

    var lensPos by remember { mutableFloatStateOf((slotOfPage[selectedIndex] ?: 0).toFloat()) }
    var dragging by remember { mutableStateOf(false) }
    var jelly by remember { mutableFloatStateOf(0f) }
    val press = remember { Animatable(0f) }
    val tint = MiuixTheme.colorScheme.surface
    // derivedStateOf：拖动时 lensPos 每帧变，但高亮只在跨槽时才需要重组
    val activeSlot by remember {
        derivedStateOf { pageSlots.minByOrNull { kotlin.math.abs(it - lensPos) } ?: 0 }
    }

    // 玻璃背后先做 miuix textureBlur 真实背景模糊，再由 AGSL 叠折射亮边
    val glassBlur =
        Modifier.appBarBlur(
            backdrop = backdrop,
            shape = RoundedCornerShape(DOCK_RADIUS.dp),
            blendColor = Color.Black.copy(alpha = 0.06f),
        )

    // 只跟着 selectedIndex 走：以前把 dragging 也当 key，松手 dragging=false 会用「旧的 selectedIndex」
    // 触发一次回弹动画，于是出现「松手先弹回原格、再闪到目标格」的假跟手。拖动期间由手势自己写 lensPos。
    LaunchedEffect(selectedIndex) {
        if (!dragging) {
            val target = (slotOfPage[selectedIndex] ?: 0).toFloat()
            animate(
                initialValue = lensPos,
                targetValue = target,
                animationSpec = spring(0.55f, Spring.StiffnessMediumLow),
            ) { value, _ -> lensPos = value }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val pitch = maxWidth / count
        val lensWidth = pitch - 16.dp
        val densityLocal = LocalDensity.current
        val pitchPx = with(densityLocal) { pitch.toPx() }
        val lensWidthPx = with(densityLocal) { lensWidth.toPx() }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(DOCK_H.dp)
                    .graphicsLayer {
                        val s = 1f + 0.035f * press.value
                        scaleX = s
                        scaleY = s
                    }
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(DOCK_RADIUS.dp),
                        ambientColor = Color.Black,
                        spotColor = Color.Black,
                    )
                    .clip(RoundedCornerShape(DOCK_RADIUS.dp))
                    .then(glassBlur)
                    .drawBehind {
                        val drawn =
                            LiquidGlass.draw(
                                scope = this,
                                code = GLASS_AGSL,
                                size = size,
                                radiusPx = DOCK_RADIUS * density,
                                rim = 0.9f,
                                tint = tint,
                                alpha = 0.42f + 0.06f * press.value,
                            )
                        if (!drawn) drawFallback(size, tint)
                    },
        )
        // 镜头：连续槽位坐标 → 精确像素偏移（第 i 格中心 = pitch*(i+0.5)）
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .offset(y = 8.dp)
                    .width(lensWidth)
                    .height((DOCK_H - 16).dp)
                    .graphicsLayer {
                        // 位置只走 draw 阶段的 translationX：拖动时不再触发每次事件都重新排版，
                        // 镜头才能真的贴着手指走。
                        translationX = pitchPx * (lensPos + 0.5f) - lensWidthPx / 2f
                        scaleX = 1f + 0.10f * kotlin.math.abs(jelly) + 0.04f * press.value
                        scaleY = 1f + 0.05f * kotlin.math.abs(jelly)
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.30f),
                        shape = RoundedCornerShape(22.dp),
                    )
                    .background(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.30f),
                            0.45f to Color.White.copy(alpha = 0.12f),
                            0.75f to accent.copy(alpha = 0.18f),
                            1f to Color.White.copy(alpha = 0.03f),
                        ),
                    ),
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(DOCK_H.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            entries.forEachIndexed { index, entry ->
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    DockCell(
                        entry = entry,
                        highlighted = entry.pageIndex >= 0 && index == activeSlot,
                        accent = accent,
                        inactive = inactive,
                        onClick = {
                            if (entry.pageIndex >= 0) {
                                if (entry.pageIndex != latestIndex) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                latestSelect(entry.pageIndex)
                            } else {
                                latestScan?.invoke()
                            }
                        },
                    )
                }
            }
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(DOCK_H.dp)
                    .pointerInput(count) {
                        val pitchPx = if (size.width > 0) size.width.toFloat() / count else 1f
                        val lo = (pageSlots.firstOrNull() ?: 0).toFloat()
                        val hi = (pageSlots.lastOrNull() ?: (count - 1)).toFloat()
                        fun slotAt(x: Float): Int = (x / pitchPx).toInt().coerceIn(0, count - 1)
                        fun pageSlotNear(x: Float): Int {
                            val f = x / pitchPx - 0.5f
                            return pageSlots.minByOrNull { kotlin.math.abs(it - f) } ?: pageSlots.first()
                        }
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            dragging = true
                            val scanTap = (entries.getOrNull(slotAt(down.position.x))?.pageIndex ?: 0) < 0
                            // 按下「不瞬移」：镜头停在原地，等手指真的移动超过 touchSlop 才贴上去，
                            // 否则点一下会先跳到目标格再谈得上跟手。
                            var tracking = false
                            var lastSlot = pageSlots.minByOrNull { kotlin.math.abs(it - lensPos) } ?: 0
                            down.consume()
                            scope.launch { press.animateTo(1f, spring(0.45f, Spring.StiffnessMedium)) }
                            var lastX = down.position.x
                            val slop = viewConfiguration.touchSlop
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                if (!scanTap) {
                                    if (!tracking && kotlin.math.abs(change.position.x - down.position.x) > slop) {
                                        tracking = true
                                    }
                                    if (tracking) {
                                        // 镜头中心就是手指：连续、无量化、无吸附
                                        lensPos = ((change.position.x / pitchPx) - 0.5f).coerceIn(lo, hi)
                                        val s = pageSlots.minByOrNull { kotlin.math.abs(it - lensPos) } ?: lastSlot
                                        if (s != lastSlot) {
                                            lastSlot = s
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                }
                                val dx = ((change.position.x - lastX) / pitchPx).coerceIn(-0.35f, 0.35f)
                                jelly += (dx - jelly) * 0.4f
                                lastX = change.position.x
                                change.consume()
                            }
                            dragging = false
                            jelly = 0f
                            scope.launch { press.animateTo(0f, spring(0.45f, Spring.StiffnessMedium)) }
                            if (scanTap) {
                                latestScan?.invoke()
                            } else {
                                // 没拖动（纯点击）时按手指落点取槽；拖动过才按镜头位置取槽
                                val slot =
                                    if (tracking) {
                                        pageSlots.minByOrNull { kotlin.math.abs(it - lensPos) } ?: 0
                                    } else {
                                        pageSlots.minByOrNull { kotlin.math.abs(it - slotAt(down.position.x)) } ?: 0
                                    }
                                val page = entries.getOrNull(slot)?.pageIndex ?: -1
                                if (page >= 0 && page != latestIndex) {
                                    // 换页时交给 LaunchedEffect(selectedIndex) 统一滑一次，避免两段动画抢同一个 lensPos
                                    latestSelect(page)
                                } else {
                                    // 同页重按/轻点：从当前位置短促滑到槽位，无回弹
                                    scope.launch {
                                        animate(
                                            initialValue = lensPos,
                                            targetValue = slot.toFloat(),
                                            animationSpec = spring(dampingRatio = 1f, stiffness = 900f),
                                        ) { v, _ -> lensPos = v }
                                    }
                                }
                            }
                        }
                    },
        )
    }
}

private fun DrawScope.drawFallback(size: Size, tintColor: Color) {
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.10f), tintColor.copy(alpha = 0.10f)),
        ),
        cornerRadius = CornerRadius(DOCK_RADIUS * density),
        size = size,
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.18f),
        cornerRadius = CornerRadius(DOCK_RADIUS * density),
        size = size,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f * density),
    )
}

@Composable
private fun DockCell(
    entry: DockEntry,
    highlighted: Boolean,
    accent: Color,
    inactive: Color,
    onClick: () -> Unit,
) {
    val color = if (highlighted) accent else inactive
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        Icon(
            entry.item.icon,
            contentDescription = entry.item.label,
            tint = color,
            modifier = Modifier.size(24.dp),
        )
        Text(
            entry.item.label,
            color = color,
            fontSize = 10.sp,
            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
