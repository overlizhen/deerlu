package com.deerlu.app.ui.page.wash

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.component.SectionHeader
import com.deerlu.app.ui.component.SectionList
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import com.deerlu.app.util.formatMoney
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val PAGE_SIZE = 40

private fun washOrderStatusText(status: Int): String =
    when (status) {
        0 -> "待支付"
        1 -> "订单超时"
        2 -> "已支付"
        3 -> "已完成"
        else -> status.toString()
    }

/**
 * 胖乖生活「我的账单」：与慧生活账单同款结构 —— 钱包卡（胖乖生活余额）+ 账单记录卡（连续列表，每条可点进详情）。
 */
@Composable
fun WashOrdersPage(
    appBlur: Boolean,
    onBack: () -> Unit,
    onOrderClick: (String) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(appBlur)

    var balance by remember { mutableStateOf<String?>(null) }
    var orders by remember { mutableStateOf<List<WashOrder>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        val acc = WashFusion.accountInfo()
        balance = acc?.balance
        val (items, _) = WashFusion.orders(1, PAGE_SIZE)
        orders = items
        loading = false
    }

    AppScaffold(
        topBar = { BlurredTopAppBar("我的账单", blurBackdrop, scrollBehavior, onBack = onBack) },
    ) { paddingValues ->
        PageScrollColumn(blurBackdrop, scrollBehavior, paddingValues) {
            SectionList {
                // 钱包卡：只显示总余额（不显示昵称）
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        AppText(
                            text = "总余额",
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                        AppText(
                            text = "¥" + formatMoney(balance?.toDoubleOrNull() ?: 0.0),
                            style = MiuixTheme.textStyles.title1,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                }

                // 账单记录卡：连续列表，每条可点进详情
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader("账单记录")
                        when {
                            loading -> AppText(
                                text = "加载中…",
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            orders.isEmpty() -> EmptyStateText(isLoggedIn = balance != null)
                            else -> orders.forEach { order ->
                                WashOrderRow(order = order, onClick = { onOrderClick(order.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WashOrderRow(order: WashOrder, onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(vertical = 6.dp),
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
            AppText(
                text = order.createTime,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppText(
                    text = washOrderStatusText(order.orderStatus),
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = FontWeight.Medium,
                    color =
                        when (order.orderStatus) {
                            2, 3 -> androidx.compose.ui.graphics.Color(0xFF1565C0)
                            0, 1 -> androidx.compose.ui.graphics.Color(0xFFD32F2F)
                            else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
                        },
                )
                AppText(
                    text = "·",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                AppText(
                    text = order.machineFunctionName.ifEmpty { "-" },
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                )
            }
        }
        AppText(
            text = "¥" + order.payPrice,
            style = MiuixTheme.textStyles.title3,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface,
        )
    }
}
