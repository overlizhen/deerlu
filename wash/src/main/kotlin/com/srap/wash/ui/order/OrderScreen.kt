package com.srap.wash.ui.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.srap.wash.logic.model.OrderListResponse
import com.srap.wash.ui.component.RefreshLoadList
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 获取订单状态说明
 *
 * @param orderStatus 订单状态ID
 */
fun getOrderStatus(orderStatus: Int): String {
    return when (orderStatus) {
        0 -> "待支付"
        1 -> "订单超时"
        2 -> "已支付"
        3 -> "已完成"
        else -> orderStatus.toString()
    }
}

@Composable
fun OrderCard(item: OrderListResponse.Item) {
    val cs = MiuixTheme.colorScheme
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.machineName.ifEmpty { "洗衣机" },
                    style = MiuixTheme.textStyles.subtitle,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.createTime,
                    style = MiuixTheme.textStyles.body2,
                    color = cs.onSurfaceVariantSummary,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = getOrderStatus(item.orderStatus),
                        style = MiuixTheme.textStyles.body2,
                        color =
                            when (item.orderStatus) {
                                2, 3 -> cs.primary
                                else -> cs.onSurfaceVariantSummary
                            },
                    )
                    Text(text = "·", style = MiuixTheme.textStyles.body2, color = cs.onSurfaceVariantSummary)
                    Text(
                        text = item.machineFunctionName.ifEmpty { "-" },
                        style = MiuixTheme.textStyles.body2,
                        color = cs.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = "¥" + item.payPrice,
                style = MiuixTheme.textStyles.title3,
                color = cs.onSurface,
            )
        }
    }
}

@Composable
fun OrderScreen(navController: NavController) {
    val viewModel: OrderViewModel = viewModel()
    val scrollBehavior = MiuixScrollBehavior()

    Scaffold(
        topBar = {
            TopAppBar(title = "胖乖账单", scrollBehavior = scrollBehavior)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            RefreshLoadList(
                viewModel = viewModel,
            ) {
                OrderCard(it)
            }
        }
    }
}
