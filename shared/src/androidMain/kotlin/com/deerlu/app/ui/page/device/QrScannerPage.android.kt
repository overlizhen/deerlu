package com.deerlu.app.ui.page.device

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.deerlu.app.shared.resources.Res
import com.deerlu.app.shared.resources.ic_torch_off
import com.deerlu.app.shared.resources.ic_torch_on
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration.Companion.milliseconds
import android.util.Size as AndroidSize

/**
 * 扫码页（非全屏）：相机只占一张圆角取景卡，页面本身是正常的 App 内页
 * —— 顶部标题栏 + 取景卡 + 说明 + 手电筒开关，和「我的」「任务」保持同一套界面语言。
 */
@Composable
actual fun QrScannerPage(
    onBack: () -> Unit,
    onResult: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalActivity.current as? LifecycleOwner

    var hasPermission by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var showPermissionDialog by remember { mutableStateOf(false) }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { granted ->
            hasPermission = granted
            if (!granted) showPermissionDialog = true
        }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // 进入扫码页时强制收起可能残留的软键盘
    val rootView = LocalView.current
    LaunchedEffect(Unit) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(rootView.windowToken, 0)
    }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
    }
    val handled = remember { AtomicBoolean(false) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    var camera by remember { mutableStateOf<Camera?>(null) }
    // 相机从绑定到 PreviewView 真正出画面约需 1s（含 surface 初始化），
    // 期间盖一层品牌色遮罩，确保点底栏瞬间看到的是卡片而不是黑屏；绑定后再留 1200ms 撤罩
    var previewReady by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }

    // 摄像头就绪或开关状态变化时应用手电筒
    LaunchedEffect(torchOn, camera) {
        camera?.cameraControl?.enableTorch(torchOn)
    }

    // 摄像头就绪后先对中心做一次自动对焦
    LaunchedEffect(camera) {
        val cam = camera ?: return@LaunchedEffect
        delay(500.milliseconds)
        val cx = previewView.width / 2f
        val cy = previewView.height / 2f
        if (cx > 0f && cy > 0f) {
            runCatching {
                cam.cameraControl.startFocusAndMetering(
                    FocusMeteringAction.Builder(previewView.meteringPointFactory.createPoint(cx, cy)).build(),
                )
            }
        }
    }
    val reader = remember { createQrReader() }

    // 相机一绑定就开始计时，留 1200ms 预热余量再撤遮罩
    LaunchedEffect(camera) {
        if (camera != null) {
            delay(1200.milliseconds)
            previewReady = true
        } else {
            previewReady = false
        }
    }

    DisposableEffect(hasPermission, lifecycleOwner, previewView) {
        if (!hasPermission || lifecycleOwner == null) {
            return@DisposableEffect onDispose { }
        }
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val cameraProvider = providerFuture.get()
            val preview =
                Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
            val resolutionSelector =
                ResolutionSelector
                    .Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            AndroidSize(1280, 720),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
                        ),
                    ).build()
            val analysis =
                ImageAnalysis
                    .Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setResolutionSelector(resolutionSelector)
                    .build()
            analysis.setAnalyzer(executor) { imageProxy ->
                try {
                    val value = decodeQr(reader, imageProxy)
                    if (!value.isNullOrEmpty() && handled.compareAndSet(false, true)) {
                        mainExecutor.execute { onResult(value) }
                    }
                } catch (_: Exception) {
                } finally {
                    imageProxy.close()
                }
            }
            try {
                cameraProvider.unbindAll()
                camera =
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis,
                    )
            } catch (_: Exception) {
            }
        }, mainExecutor)

        onDispose {
            runCatching { providerFuture.get().unbindAll() }
            camera = null
            executor.shutdown()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MiuixTheme.colorScheme.surface),
    ) {
        TopAppBar(
            title = "扫描二维码",
        )
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))
            // 取景卡：相机只在这张卡里，不再是全屏摄像头；垂直居中，四边留白均衡
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(MiuixTheme.colorScheme.surfaceContainer),
            ) {
                if (hasPermission && lifecycleOwner != null) {
                    AndroidView(
                        factory = { previewView },
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = if (previewReady) 1f else 0f },
                    )
                    // 相机预热遮罩：相机还没出第一帧时盖一层品牌色底（不是黑），
                    // 预热完成(camera!=null)后 200ms 淡出，避免"点底栏先黑一下"
                    val coverAlpha by animateFloatAsState(
                        targetValue = if (previewReady) 0f else 1f,
                        animationSpec = tween(200),
                        label = "camCover",
                    )
                    if (coverAlpha > 0.01f) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .background(MiuixTheme.colorScheme.surfaceContainer.copy(alpha = coverAlpha)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "正在启动相机…",
                                color = MiuixTheme.colorScheme.onSurfaceVariantActions.copy(alpha = coverAlpha),
                                style = MiuixTheme.textStyles.body1,
                            )
                        }
                    }
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .pointerInput(camera) {
                                    detectTapGestures { offset ->
                                        val cam = camera ?: return@detectTapGestures
                                        runCatching {
                                            cam.cameraControl.startFocusAndMetering(
                                                FocusMeteringAction
                                                    .Builder(
                                                        previewView.meteringPointFactory.createPoint(offset.x, offset.y),
                                                    ).build(),
                                            )
                                        }
                                    }
                                },
                    )
                    ScanFrameOverlay(modifier = Modifier.fillMaxSize())
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "未获得相机权限",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MiuixTheme.textStyles.body1,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            // 说明文案：告诉用户把洗衣机机身上的二维码放进框内
            Text(
                text = "将洗衣机机身上的二维码放入框内，即可自动识别",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
            // 手电筒：动态图标 —— 开启时图标点亮、外圈光晕呼吸脉冲、点击有回弹；居中
            TorchButton(
                torchOn = torchOn,
                onToggle = { torchOn = !torchOn },
                accent = MiuixTheme.colorScheme.primary,
                idleTint = MiuixTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }

    if (showPermissionDialog) {
        WindowDialog(
            show = true,
            onDismissRequest = { showPermissionDialog = false },
            title = "需要相机权限",
            content = {
                val dismiss = LocalDismissState.current
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(text = "扫描设备二维码需要相机权限，请在系统设置中开启。")
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextButton(
                            text = "取消",
                            modifier = Modifier.weight(1f),
                            onClick = { dismiss?.invoke() },
                        )
                        TextButton(
                            text = "去设置",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                dismiss?.invoke()
                                val intent =
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                        )
                    }
                }
            },
        )
    }
}

/** 取景卡里的四角框 + 上下往复的扫描线。 */
@Composable
private fun ScanFrameOverlay(modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "scanFrame")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Reverse),
        label = "scanSweep",
    )
    Canvas(modifier = modifier) {
        val inset = 26.dp.toPx()
        val arm = 26.dp.toPx()
        val stroke = 3.dp.toPx()
        val color = Color.White.copy(alpha = 0.9f)
        val r = size
        // 左上
        drawLine(color, Offset(inset, inset + arm), Offset(inset, inset), stroke, StrokeCap.Round)
        drawLine(color, Offset(inset, inset), Offset(inset + arm, inset), stroke, StrokeCap.Round)
        // 右上
        drawLine(color, Offset(r.width - inset, inset + arm), Offset(r.width - inset, inset), stroke, StrokeCap.Round)
        drawLine(color, Offset(r.width - inset, inset), Offset(r.width - inset - arm, inset), stroke, StrokeCap.Round)
        // 左下
        drawLine(color, Offset(inset, r.height - inset - arm), Offset(inset, r.height - inset), stroke, StrokeCap.Round)
        drawLine(color, Offset(inset, r.height - inset), Offset(inset + arm, r.height - inset), stroke, StrokeCap.Round)
        // 右下
        drawLine(color, Offset(r.width - inset, r.height - inset - arm), Offset(r.width - inset, r.height - inset), stroke, StrokeCap.Round)
        drawLine(color, Offset(r.width - inset, r.height - inset), Offset(r.width - inset - arm, r.height - inset), stroke, StrokeCap.Round)
        // 扫描线
        val top = inset + 8.dp.toPx()
        val bottom = r.height - inset - 8.dp.toPx()
        val y = top + (bottom - top) * sweep
        drawLine(
            color = Color(0xFF7CC7FF).copy(alpha = 0.85f),
            start = Offset(inset + 10.dp.toPx(), y),
            end = Offset(r.width - inset - 10.dp.toPx(), y),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/**
 * 动态手电筒按钮：
 * - 开启：图标点亮为品牌色，外圈光晕做呼吸脉冲，整体轻微缩放呼吸；
 * - 关闭：图标为暗色静态；
 * - 点击：按下的回弹（scale 立即缩一下再回弹）。
 */
@Composable
private fun TorchButton(
    torchOn: Boolean,
    onToggle: () -> Unit,
    accent: Color,
    idleTint: Color,
) {
    // 图标点亮/熄灭的平滑过渡
    val tint by androidx.compose.animation.animateColorAsState(
        targetValue = if (torchOn) accent else idleTint,
        animationSpec = tween(220),
        label = "torchTint",
    )
    // 开启时的呼吸脉冲（用于光晕透明度与图标轻微缩放）
    val pulse = rememberInfiniteTransition(label = "torchPulse")
    val breath by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "torchBreath",
    )
    // 点击回弹：按下瞬间缩一下
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.82f else 1f,
        animationSpec = tween(140),
        label = "torchPress",
    )
    val glowAlpha = if (torchOn) (0.14f + 0.16f * breath) else 0f

    Box(
        modifier =
            Modifier
                .size(width = 76.dp, height = 76.dp)
                .clip(RoundedCornerShape(50))
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onToggle,
                ),
        contentAlignment = Alignment.Center,
    ) {
        // 光晕：开启时向外扩散的径向渐变，随呼吸脉冲明暗变化
        if (torchOn) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = glowAlpha + 0.10f),
                            accent.copy(alpha = glowAlpha * 0.4f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = size.minDimension * 0.5f,
                    ),
                    radius = size.minDimension * 0.5f,
                )
            }
        }
        Icon(
            painter = painterResource(if (torchOn) Res.drawable.ic_torch_on else Res.drawable.ic_torch_off),
            contentDescription = if (torchOn) "关闭手电筒" else "打开手电筒",
            tint = tint,
            modifier =
                Modifier
                    .size(width = 36.dp, height = 48.dp)
                    .graphicsLayer {
                        val breathingScale = if (torchOn) 1f + 0.05f * breath else 1f
                        scaleX = pressScale * breathingScale
                        scaleY = pressScale * breathingScale
                    },
        )
    }
}
