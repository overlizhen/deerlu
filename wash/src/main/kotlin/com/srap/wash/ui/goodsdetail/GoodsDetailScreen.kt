package com.srap.wash.ui.goodsdetail

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.alipay.sdk.app.PayTask
import com.google.gson.Gson
import com.srap.wash.logic.model.GoodsDetailsResponse
import com.srap.wash.logic.model.GoodsSkusResponse
import com.srap.wash.logic.model.PayResult
import com.srap.wash.utils.ToastUtil
import com.srap.wash.ui.theme.LocalWashUiStyle
import com.srap.wash.ui.theme.WashUiStyle
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.basic.ScrollBehavior as MiuixScrollBehaviorApi
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.Community


fun pay(activity: Activity?, payModel: PayViewModel, orgId: Int, goodsId: Int, skuId: Int) {
    val promotions = listOf(
        mapOf(
            "assetId" to "0",
            "oldPromotionId" to "3482",
            "orgId" to orgId.toString(),
            "promotionId" to "0",
            "promotionType" to "4"
        )
    )
    val items = listOf(
        mapOf(
            "amount" to "1",
            "goodsId" to goodsId.toString(),
            "num" to "1",
            "skuId" to skuId.toString(),
            "soldType" to "1"
        )
    )
    val handler = Handler(Looper.getMainLooper()) { msg ->
        if (com.srap.wash.BuildConfig.DEBUG) Log.i("Pay", "pay: ${msg.what} ${msg.obj}")
        if (msg.what == 1) {
            val gson = Gson()
            val payResult = gson.fromJson(gson.toJson(msg.obj), PayResult::class.java)
            if (payResult.resultStatus == 9000) {
                ToastUtil.show("支付成功")
            } else {
                ToastUtil.show("支付失败")
            }
        }
        return@Handler false
    }

    payModel.createTrade(promotions, items) {
        if (it == null) return@createTrade
        payModel.prePay(orderNo = it.orderId, payType = 13) { payIt ->
            if (payIt == null) return@prePay
            val payRunnable = Runnable {
                val alipay = PayTask(activity)
                val result = alipay.payV2(payIt.prepayParam, true)
                val msg = Message()
                msg.what = 1
                msg.obj = result
                handler.sendMessage(msg)
            }
            val payThread = Thread(payRunnable)
            payThread.start()
        }
    }
}

/** 从 "¥3.50" / "3.5" 之类的字符串里解析出浮点值，失败返回 null。 */
private fun parsePrice(s: String?): Double? {
    if (s.isNullOrBlank()) return null
    val cleaned = s.replace("¥", "").replace("￥", "").trim()
    return cleaned.toDoubleOrNull()
}

/** 计算展示价与划线原价：优先折扣价，其次原价。 */
private fun effectivePrice(item: GoodsSkusResponse.Data): Pair<String, String?> {
    val orig = parsePrice(item.price)
    val candidates = listOfNotNull(
        parsePrice(item.vipDiscountPrice),
        parsePrice(item.discountPrice),
    ).filter { it > 0.0 }
    val best = candidates.minOrNull()
    return if (best != null && orig != null && best < orig) {
        formatPrice(best) to formatPrice(orig)
    } else {
        formatPrice(orig ?: parsePrice(item.price) ?: 0.0) to null
    }
}

private fun formatPrice(v: Double): String {
    val cents = Math.round(v * 100)
    val whole = cents / 100
    val frac = (cents % 100).toInt()
    return "¥${whole}.${frac.toString().padStart(2, '0')}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    navController: NavController,
    goodsId: Int,
    onBack: () -> Unit = { runCatching { navController.popBackStack() }; Unit },
    alias: String = "",
    note: String = "",
    onEditAlias: () -> Unit = {},
    onEditNote: () -> Unit = {},
) {
    val viewModel: GoodsDetailViewModel = viewModel { GoodsDetailViewModel(goodsId = goodsId) }
    val data = viewModel.data

    if (LocalWashUiStyle.current == WashUiStyle.Miuix) {
        if (data == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            MiuixDetailContent(data, onBack = onBack, alias = alias, note = note, onEditAlias = onEditAlias, onEditNote = onEditNote)
        }
    } else {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            if (data == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                DetailContent(data, onBack = onBack)
            }
        }
    }
}

@Composable
private fun DetailContent(data: GoodsDetailsResponse.Data, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    val items: GoodsSkusViewModel = viewModel { GoodsSkusViewModel(goodsId = data.goodsId) }
    val payModel: PayViewModel = viewModel()
    var selected by remember { mutableStateOf<GoodsSkusResponse.Data?>(null) }

    val accent = MaterialTheme.colorScheme.primary
    val gradStart = MaterialTheme.colorScheme.primaryContainer
    val gradEnd = MaterialTheme.colorScheme.secondaryContainer

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp),
        ) {
            // 顶部渐变 Hero
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(gradStart, gradEnd)))
                        .padding(20.dp),
                ) {
                    Column {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "返回",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF40BBFD)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(com.srap.wash.R.drawable.ic_wash_machine),
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    data.name.ifEmpty { "洗衣机" },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    data.orgName.ifEmpty { "" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (data.soldState == 1) Color(0xFF2ECC71) else Color(0xFFFF9800))
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (data.soldState == 1) "设备在线 · 可立即使用" else "设备使用中 · 暂不可用",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                            )
                        }
                    }
                }
            }

            // 商家信息条
            if (data.serviceTelephone.isNotBlank() || data.brandName.isNotBlank()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 14.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Phone,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            if (data.brandName.isNotBlank()) {
                                Text(
                                    data.brandName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            if (data.serviceTelephone.isNotBlank()) {
                                Text(
                                    "客服 ${data.serviceTelephone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // 区块标题
            item {
                Text(
                    "选择洗涤模式",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 8.dp),
                )
            }

            if (items.data.isEmpty()) {
                item {
                    Box(
                        Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center,
                    ) { CircularProgressIndicator(Modifier.size(28.dp)) }
                }
            }

            items(items.data, key = { it.skuId }) { item ->
                val isSel = selected?.skuId == item.skuId
                val (priceText, origText) = effectivePrice(item)
                val scale by animateFloatAsState(if (isSel) 1f else 0.99f, label = "scale")
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(280)),
                ) {
                    ModeCard(
                        item = item,
                        priceText = priceText,
                        origText = origText,
                        selected = isSel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        onClick = { selected = item },
                    )
                }
            }
        }

        // 底部结算条
        val sel = selected
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            tonalElevation = 3.dp,
        ) {
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    if (sel == null) {
                        Text(
                            "请选择洗涤模式",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        val (p, o) = effectivePrice(sel)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                p,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                            if (o != null) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    o,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                                )
                            }
                        }
                        Text(
                            sel.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Button(
                    onClick = {
                        val s = sel
                        if (s != null) {
                            pay(
                                activity = activity,
                                payModel = payModel,
                                orgId = data.orgId,
                                goodsId = data.goodsId,
                                skuId = s.skuId,
                            )
                        }
                    },
                    enabled = sel != null && data.soldState == 1,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                ) {
                    Text(
                        if (data.soldState == 1) "立即下单" else "使用中",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    item: GoodsSkusResponse.Data,
    priceText: String,
    origText: String?,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    val border = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
    val bg = if (selected) accent.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                item.name.ifEmpty { "洗涤" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (item.feature.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    item.feature,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                priceText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            if (origText != null) {
                Text(
                    origText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

// ============ Miuix 风格详情页 ============

@Composable
private fun MiuixDetailContent(
    data: GoodsDetailsResponse.Data,
    onBack: () -> Unit,
    alias: String = "",
    note: String = "",
    onEditAlias: () -> Unit = {},
    onEditNote: () -> Unit = {},
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val items: GoodsSkusViewModel = viewModel { GoodsSkusViewModel(goodsId = data.goodsId) }
    val payModel: PayViewModel = viewModel()
    var selected by remember { mutableStateOf<GoodsSkusResponse.Data?>(null) }

    val cs = MiuixTheme.colorScheme
    val accent = cs.primary

    MiuixScaffold(
        topBar = {
            MiuixTopAppBar(
                title = "洗衣机详情",
                scrollBehavior = MiuixScrollBehavior(),
                navigationIcon = {
                    MiuixIconButton(onClick = onBack) {
                        MiuixIcon(imageVector = MiuixIcons.Back, contentDescription = "返回")
                    }
                },
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cs.surface)
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                MiuixButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val s = selected
                        if (s != null) {
                            pay(
                                activity = activity,
                                payModel = payModel,
                                orgId = data.orgId,
                                goodsId = data.goodsId,
                                skuId = s.skuId,
                            )
                        }
                    },
                    enabled = selected != null && data.soldState == 1,
                    colors = MiuixButtonDefaults.buttonColorsPrimary(),
                ) {
                    MiuixText(
                        text = if (data.soldState == 1) "立即下单" else "使用中",
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        ) {
            item {
                MiuixCard {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF40BBFD)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(com.srap.wash.R.drawable.ic_wash_machine),
                                    contentDescription = null,
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                MiuixText(
                                    text = data.name.ifEmpty { "洗衣机" },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (data.orgName.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    MiuixText(
                                        text = data.orgName,
                                        fontSize = 13.sp,
                                        color = cs.onSurfaceVariantSummary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(if (data.soldState == 1) Color(0xFF2ECC71) else Color(0xFFFF9800)))
                            Spacer(Modifier.width(6.dp))
                            MiuixText(
                                text = if (data.soldState == 1) "设备在线 · 可立即使用" else "设备使用中 · 暂不可用",
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariantSummary,
                            )
                        }
                        if (data.serviceTelephone.isNotBlank() || data.brandName.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Phone, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                MiuixText(
                                    text = listOfNotNull(
                                        data.brandName.takeIf { it.isNotBlank() },
                                        data.serviceTelephone.takeIf { it.isNotBlank() }?.let { "客服 $it" },
                                    ).joinToString(" · "),
                                    fontSize = 13.sp,
                                    color = cs.onSurfaceVariantSummary,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiuixText(text = "别名", fontSize = 13.sp, color = cs.onSurfaceVariantSummary)
                            Spacer(Modifier.weight(1f))
                            MiuixText(
                                text = alias.ifBlank { "添加别名" },
                                fontSize = 13.sp,
                                color = if (alias.isBlank()) cs.onSurfaceVariantSummary else cs.onSurface,
                                modifier = Modifier.padding(horizontal = 4.dp).clickable { onEditAlias() },
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiuixText(text = "备注", fontSize = 13.sp, color = cs.onSurfaceVariantSummary)
                            Spacer(Modifier.weight(1f))
                            MiuixText(
                                text = note.ifBlank { "添加备注" },
                                fontSize = 13.sp,
                                color = if (note.isBlank()) cs.onSurfaceVariantSummary else cs.onSurface,
                                modifier = Modifier.padding(horizontal = 4.dp).clickable { onEditNote() },
                            )
                        }
                    }
                }
            }

            item {
                Column(Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp)) {
                    MiuixText(text = "选择洗涤模式", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (items.data.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(28.dp))
                    }
                }
            }

            items(items.data, key = { it.skuId }) { item ->
                val isSel = selected?.skuId == item.skuId
                val (priceText, origText) = effectivePrice(item)
                MiuixModeCard(
                    item = item,
                    priceText = priceText,
                    origText = origText,
                    selected = isSel,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    onClick = { selected = item },
                )
            }
        }
    }
}

@Composable
private fun MiuixModeCard(
    item: GoodsSkusResponse.Data,
    priceText: String,
    origText: String?,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val cs = MiuixTheme.colorScheme
    val accent = cs.primary
    MiuixCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (selected) Modifier.background(accent.copy(alpha = 0.10f)) else Modifier)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                MiuixText(
                    text = item.name.ifEmpty { "洗涤" },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (item.feature.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    MiuixText(
                        text = item.feature,
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariantSummary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                MiuixText(text = priceText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = accent)
                if (origText != null) {
                    MiuixText(text = origText, fontSize = 11.sp, color = cs.onSurfaceVariantSummary)
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) accent else cs.outline.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}