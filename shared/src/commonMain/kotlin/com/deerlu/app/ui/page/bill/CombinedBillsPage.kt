package com.deerlu.app.ui.page.bill

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deerlu.app.data.model.BillRecord
import com.deerlu.app.data.model.billStatusName
import com.deerlu.app.data.model.paymentTypeName
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.fusion.WashFusion
import com.deerlu.app.fusion.WashOrder
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppText
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.EmptyStateText
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import com.deerlu.app.util.formatDateTime
import com.deerlu.app.util.formatMoney
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val WASH_PAGE_SIZE = 40

private fun washOrderStatusText(status: Int): String =
    when (status) {
        0 -> "待支付"
        1 -> "订单超时"
        2 -> "已支付"
        3 -> "已完成"
        else -> status.toString()
    }

/** 账单视图：综合账单（洗衣+热水）/ 洗衣 / 热水。 */
private enum class BillTab { Combined, Wash, HotWater }

/** 统一账单行：把洗衣机订单与热水账单归一成同一结构，便于在综合视图按时间合并排序。 */
private class UnifiedBill(
    val key: String,
    val timeMs: Long,
    val timeText: String,
    val title: String,
    val statusText: String,
    val tagText: String,
    val amountText: String,
    val amountColor: androidx.compose.ui.graphics.Color,
    val isWash: Boolean,
    val washOrder: WashOrder?,
    val record: BillRecord?,
)

/** 从时间字符串尽力解析毫秒（用于综合账单统一排序，失败回退 0）。 */
private fun parseTimeMs(text: String): Long {
    // 期望格式 yyyy-MM-dd HH:mm:ss
    return try {
        val s = text.trim().replace("T", " ")
        if (s.length < 19) return 0L
        val y = s.substring(0, 4).toInt()
        val mo = s.substring(5, 7).toInt()
        val d = s.substring(8, 10).toInt()
        val h = s.substring(11, 13).toInt()
        val mi = s.substring(14, 16).toInt()
        val se = s.substring(17, 19).toInt()
        // 粗略换算（不依赖时区库），只用于排序比较
        ((((y.toLong() * 12 + mo) * 31 + d) * 24 + h) * 60 + mi) * 60 + se
    } catch (e: Throwable) {
        0L
    }
}

private fun washToUnified(o: WashOrder): UnifiedBill {
    val statusColor = when (o.orderStatus) {
        2, 3 -> androidx.compose.ui.graphics.Color(0xFF1565C0)
        0, 1 -> androidx.compose.ui.graphics.Color(0xFFD32F2F)
        else -> androidx.compose.ui.graphics.Color(0xFF6B6B6B)
    }
    return UnifiedBill(
        key = "wash_" + o.id,
        timeMs = parseTimeMs(o.createTime),
        timeText = o.createTime,
        title = o.machineName.ifEmpty { "洗衣机" },
        statusText = washOrderStatusText(o.orderStatus),
        tagText = o.machineFunctionName.ifEmpty { "-" },
        amountText = "¥" + o.payPrice,
        amountColor = statusColor.copy(alpha = 1f).let { androidx.compose.ui.graphics.Color(0xFF000000.toInt()) },
        isWash = true,
        washOrder = o,
        record = null,
    )
}

private fun recordToUnified(rec: BillRecord): UnifiedBill {
    val isRefund = rec.dir == 2
    return UnifiedBill(
        key = "rec_" + rec.id,
        timeMs = rec.time,
        timeText = formatDateTime(rec.time),
        title = rec.msg.ifEmpty { "账单记录" },
        statusText = billStatusName(rec.status, rec.dir),
        tagText = paymentTypeName(rec.type),
        amountText = (if (isRefund) "+¥" else "¥") + formatMoney(rec.payment),
        amountColor = androidx.compose.ui.graphics.Color(0xFF000000.toInt()),
        isWash = false,
        washOrder = null,
        record = rec,
    )
}

/**
 * 点首页「今日花费」进入的二级账单页。顶部三个切换键：综合账单（默认）/ 洗衣 / 热水。
 * 综合账单把洗衣机账单与热水（慧生活）账单按时间合并成一列展示；洗衣/热水仅显示各自。
 */
@Composable
fun CombinedBillsPage(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onOrderClick: (String) -> Unit,
    onRecordClick: (String) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(viewModel.state.appBlur)

    var tab by remember { mutableStateOf(BillTab.Combined) }
    var washOrders by remember { mutableStateOf<List<WashOrder>>(emptyList()) }
    var washLoading by remember { mutableStateOf(true) }

    // 拉取慧生活(热水)账单
    LaunchedEffect(Unit) { viewModel.refreshBillPage() }
    // 拉取胖乖(洗衣机)订单
    LaunchedEffect(Unit) {
        washLoading = true
        val (items, _) = WashFusion.orders(1, WASH_PAGE_SIZE)
        washOrders = items
        washLoading = false
    }

    val hotRecords = viewModel.state.billRecords

    AppScaffold(
        topBar = { BlurredTopAppBar("账单", blurBackdrop, scrollBehavior, onBack = onBack) },
    ) { paddingValues ->
        PageScrollColumn(blurBackdrop, scrollBehavior, paddingValues) {
            // 顶部三键切换：综合账单（上，全宽）/ 洗衣 + 热水（下，均分）
            BillTabBar(tab = tab, onSelect = { tab = it })

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    when {
                        tab == BillTab.HotWater -> {
                            if (hotRecords.isEmpty()) {
                                EmptyStateText(isLoggedIn = true, emptyText = "暂无热水账单")
                            } else hotRecords.forEach { rec ->
                                BillRecordLine(rec, onClick = { onRecordClick(rec.id) })
                            }
                        }
                        tab == BillTab.Wash -> {
                            if (washLoading) {
                                AppText("加载中…", modifier = Modifier.padding(vertical = 12.dp), color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                            } else if (washOrders.isEmpty()) {
                                EmptyStateText(isLoggedIn = true, emptyText = "暂无洗衣账单")
                            } else washOrders.forEach { o ->
                                WashOrderLine(o, onClick = { onOrderClick(o.id) })
                            }
                        }
                        else -> {
                            // 综合账单：洗衣订单与热水账单按时间合并成一列
                            if (washLoading && hotRecords.isEmpty()) {
                                AppText("加载中…", modifier = Modifier.padding(vertical = 12.dp), color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                            } else {
                                val merged = (washOrders.map { washToUnified(it) } + hotRecords.map { recordToUnified(it) })
                                    .sortedByDescending { it.timeMs }
                                if (merged.isEmpty()) {
                                    EmptyStateText(isLoggedIn = true, emptyText = "暂无账单")
                                } else merged.forEach { u ->
                                    UnifiedBillLine(
                                        u = u,
                                        onClick = {
                                            if (u.isWash) u.washOrder?.let { onOrderClick(it.id) }
                                            else u.record?.let { onRecordClick(it.id) }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnifiedBillLine(u: UnifiedBill, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                AppText(
                    text = u.title,
                    style = MiuixTheme.textStyles.subtitle,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                SourceTag(if (u.isWash) "洗衣" else "热水")
            }
            AppText(text = u.timeText, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                val statusColor = if (u.isWash) {
                    when (u.washOrder?.orderStatus) {
                        2, 3 -> androidx.compose.ui.graphics.Color(0xFF1565C0)
                        0, 1 -> androidx.compose.ui.graphics.Color(0xFFD32F2F)
                        else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
                    }
                } else u.record?.let { billStatusColor(it.status, it.dir) } ?: MiuixTheme.colorScheme.onSurfaceVariantSummary
                AppText(text = u.statusText, style = MiuixTheme.textStyles.body2, fontWeight = FontWeight.Medium, color = statusColor)
                AppText(text = "·", style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                AppText(text = u.tagText, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary, maxLines = 1)
            }
        }
        val amountColor = if (!u.isWash && u.record?.dir == 2) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface
        AppText(text = u.amountText, style = MiuixTheme.textStyles.title3, fontWeight = FontWeight.Medium, color = amountColor)
    }
}

@Composable
private fun SourceTag(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MiuixTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 6.dp, vertical = 1.dp),
    ) {
        AppText(text = text, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
    }
}

@Composable
private fun WashOrderLine(order: WashOrder, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AppText(
                text = order.machineName.ifEmpty { "洗衣机" },
                style = MiuixTheme.textStyles.subtitle,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            AppText(text = order.createTime, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                AppText(
                    text = washOrderStatusText(order.orderStatus),
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = FontWeight.Medium,
                    color = when (order.orderStatus) {
                        2, 3 -> androidx.compose.ui.graphics.Color(0xFF1565C0)
                        0, 1 -> androidx.compose.ui.graphics.Color(0xFFD32F2F)
                        else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
                    },
                )
                AppText(text = "·", style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                AppText(text = order.machineFunctionName.ifEmpty { "-" }, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary, maxLines = 1)
            }
        }
        AppText(text = "¥" + order.payPrice, style = MiuixTheme.textStyles.title3, fontWeight = FontWeight.Medium, color = MiuixTheme.colorScheme.onSurface)
    }
}

@Composable
private fun BillRecordLine(record: BillRecord, onClick: () -> Unit) {
    val isRefund = record.dir == 2
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            AppText(text = record.msg.ifEmpty { "账单记录" }, style = MiuixTheme.textStyles.subtitle, color = MiuixTheme.colorScheme.onSurface, maxLines = 1)
            AppText(text = formatDateTime(record.time), style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                AppText(
                    text = billStatusName(record.status, record.dir),
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = FontWeight.Medium,
                    color = billStatusColor(record.status, record.dir),
                )
                AppText(text = "·", style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                AppText(text = paymentTypeName(record.type), style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            }
        }
        AppText(
            text = (if (isRefund) "+¥" else "¥") + formatMoney(record.payment),
            style = MiuixTheme.textStyles.title3,
            fontWeight = FontWeight.Medium,
            color = if (isRefund) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
        )
    }
}

/** 顶部三键：综合账单（上，全宽）/ 洗衣 + 热水（下，均分）。 */
@Composable
private fun BillTabBar(tab: BillTab, onSelect: (BillTab) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TabButton("综合账单", selected = tab == BillTab.Combined, modifier = Modifier.fillMaxWidth()) { onSelect(BillTab.Combined) }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TabButton("洗衣", selected = tab == BillTab.Wash, modifier = Modifier.weight(1f)) { onSelect(BillTab.Wash) }
            TabButton("热水", selected = tab == BillTab.HotWater, modifier = Modifier.weight(1f)) { onSelect(BillTab.HotWater) }
        }
    }
}

@Composable
private fun TabButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val cs = MiuixTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) cs.primary else cs.surfaceContainerHigh)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        AppText(
            text = text,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) cs.onPrimary else cs.onSurface,
        )
    }
}
