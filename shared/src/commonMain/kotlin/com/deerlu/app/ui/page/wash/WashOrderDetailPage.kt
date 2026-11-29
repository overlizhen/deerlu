package com.deerlu.app.ui.page.wash

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deerlu.app.fusion.WashFusion
import com.deerlu.app.fusion.WashOrder
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppText
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.EmptyStateText
import com.deerlu.app.ui.component.HeaderRow
import com.deerlu.app.ui.component.InfoRow
import com.deerlu.app.ui.component.LoadingCard
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.component.SectionHeader
import com.deerlu.app.ui.component.SectionList
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import com.deerlu.app.util.formatDateTime
import com.deerlu.app.util.formatMoney
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Community
import top.yukonga.miuix.kmp.theme.MiuixTheme

private fun statusName(status: Int): String =
    when (status) {
        0 -> "待支付"
        1 -> "订单超时"
        2 -> "已支付"
        3 -> "已完成"
        else -> status.toString()
    }

@Composable
private fun statusColor(status: Int): androidx.compose.ui.graphics.Color =
    when (status) {
        2, 3 -> MiuixTheme.colorScheme.primary
        else -> MiuixTheme.colorScheme.error
    }

/**
 * 胖乖生活订单详情：与慧生活「账单详情」同款结构 ——
 * 顶部卡片（HeaderRow：图标 + 机器名 + 状态 + 订单号）+ 信息卡（账单信息：订单号/机器/模式/门店/状态/时间等）。
 */
@Composable
fun WashOrderDetailPage(
    appBlur: Boolean,
    orderId: String,
    onBack: () -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(appBlur)
    var order by remember { mutableStateOf<WashOrder?>(null) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) {
        order = WashFusion.orderDetail(orderId)
        loaded = true
    }

    AppScaffold(
        topBar = { BlurredTopAppBar("订单详情", blurBackdrop, scrollBehavior, onBack = onBack) },
    ) { paddingValues ->
        PageScrollColumn(blurBackdrop, scrollBehavior, paddingValues) {
            val o = order
            when {
                o == null && !loaded -> {
                    LoadingCard(title = "订单信息", message = "正在加载订单信息…")
                }
                o == null -> {
                    EmptyStateText(isLoggedIn = true, emptyText = "订单加载失败，请稍后重试")
                }
                else -> {
                    SectionList {
                        OrderHeaderCard(o)
                        OrderInfoCard(o)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHeaderCard(order: WashOrder) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            HeaderRow(
                icon = {
                    com.deerlu.app.ui.component.DeviceIcon(dtype = 10, size = 40.dp)
                },
                title = order.machineName.ifEmpty { "洗衣机" },
                trailing = {
                    AppText(
                        text = statusName(order.orderStatus),
                        fontWeight = FontWeight.Medium,
                        color = statusColor(order.orderStatus),
                    )
                },
                id = order.orderNo,
            )
            InfoRow("合计", "¥" + formatMoney(order.payPrice.toDoubleOrNull() ?: 0.0))
        }
    }
}

@Composable
private fun OrderInfoCard(order: WashOrder) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader("订单信息")
            InfoRow("订单编号", order.orderNo)
            if (order.machineName.isNotBlank()) {
                InfoRow("机器名称", order.machineName)
            }
            if (order.machineFunctionName.isNotBlank()) {
                InfoRow("服务项目", order.machineFunctionName)
            }
            if (order.shopName.isNotBlank()) {
                InfoRow("门店", order.shopName)
            }
            InfoRow("订单状态", statusName(order.orderStatus))
            InfoRow("实付金额", "¥" + formatMoney(order.payPrice.toDoubleOrNull() ?: 0.0))
            InfoRow("原价", "¥" + formatMoney(order.markPrice.toDoubleOrNull() ?: 0.0))
            InfoRow("下单时间", order.createTime)
            if (!order.completeTime.isNullOrBlank()) {
                InfoRow("预计完成", order.completeTime)
            }
            if (!order.finishTime.isNullOrBlank()) {
                InfoRow("完成时间", order.finishTime)
            }
        }
    }
}
