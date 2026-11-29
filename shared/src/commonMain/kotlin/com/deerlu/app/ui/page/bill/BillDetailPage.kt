package com.deerlu.app.ui.page.bill

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deerlu.app.copyToClipboard
import com.deerlu.app.data.model.BillDetailInfo
import com.deerlu.app.data.model.billStatusName
import com.deerlu.app.data.model.paymentTypeName
import com.deerlu.app.data.model.productTypeName
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.shared.resources.Res
import com.deerlu.app.shared.resources.bill_cleaning
import com.deerlu.app.shared.resources.bill_default
import com.deerlu.app.shared.resources.bill_recharge
import com.deerlu.app.shared.resources.bill_refund
import com.deerlu.app.shared.resources.bill_vip
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.DeviceIcon
import com.deerlu.app.ui.component.EmptyStateText
import com.deerlu.app.ui.component.HeaderRow
import com.deerlu.app.ui.component.InfoRow
import com.deerlu.app.ui.component.LoadingCard
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.component.SectionList
import com.deerlu.app.ui.component.SectionHeader
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import com.deerlu.app.util.formatDateTime
import com.deerlu.app.util.formatMoney
import org.jetbrains.compose.resources.painterResource
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppText
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior

// 账单详情：数据来自 bill/view-full
@Composable
fun BillDetailPage(
    viewModel: AppViewModel,
    billId: String,
    onBack: () -> Unit,
) {
    val state = viewModel.state
    val isLoggedIn = state.account.hasAnyToken
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(state.appBlur)
    var detail by remember(billId) { mutableStateOf<BillDetailInfo?>(null) }
    var loaded by remember(billId) { mutableStateOf(false) }

    LaunchedEffect(billId) {
        if (isLoggedIn) {
            detail = viewModel.getBillDetail(billId)
            loaded = true
        }
    }

    AppScaffold(
        topBar = {
            BlurredTopAppBar(
                title = "账单详情",
                blurBackdrop = blurBackdrop,
                scrollBehavior = scrollBehavior,
                onBack = onBack,
            )
        },
    ) { paddingValues ->
        PageScrollColumn(blurBackdrop, scrollBehavior, paddingValues) {
            val bill = detail
            when {
                !isLoggedIn -> {
                    EmptyStateText(isLoggedIn = false)
                }

                bill == null && !loaded -> {
                    LoadingCard(title = "账单信息", message = "正在加载账单信息…")
                }

                bill == null -> {
                    EmptyStateText(isLoggedIn = true, emptyText = "账单加载失败，请稍后重试")
                }

                else -> {
                    SectionList {
                        BillHeaderCard(
                            bill,
                            onCopyDeviceId = { copyToClipboard(bill.deviceId, "已复制设备编号") },
                        )
                        BillInfoCard(
                            bill,
                            onCopyBillId = { copyToClipboard(bill.id, "已复制账单编号") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BillHeaderCard(
    bill: BillDetailInfo,
    onCopyDeviceId: () -> Unit,
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            HeaderRow(
                icon = {
                    // 设备消费→设备图标；充值类→钱包；VIP/E袋洗→专属；退款→退款；兜底默认
                    if (bill.cata == 6) {
                        DeviceIcon(dtype = bill.deviceDtype, size = 40.dp)
                    } else {
                        val iconRes =
                            when {
                                bill.cata == 1 || bill.cata == 7 -> Res.drawable.bill_recharge
                                bill.cata == 9 -> Res.drawable.bill_vip
                                bill.cata == 3 -> Res.drawable.bill_cleaning
                                bill.dir == 2 -> Res.drawable.bill_refund
                                else -> Res.drawable.bill_default
                            }
                        Image(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                },
                title = bill.deviceName.ifEmpty { bill.msg.ifEmpty { "账单详情" } },
                trailing = {
                    AppText(
                        text = billStatusName(bill.status, bill.dir),
                        fontWeight = FontWeight.Medium,
                        color = billStatusColor(bill.status, bill.dir),
                    )
                },
                id = bill.deviceId,
                onIdClick = onCopyDeviceId,
            )
            if (bill.discount > 0) {
                InfoRow("原价", "¥${formatMoney(bill.payment + bill.discount)}")
                InfoRow("折扣", "-¥${formatMoney(bill.discount)}")
            }
            // 有券显示券名；未付款显示可用张数；其余隐藏
            val showPromo = bill.promoName.isNotEmpty() || bill.status == 1
            if (showPromo) {
                val promoValue =
                    when {
                        bill.promoName.isNotEmpty() -> bill.promoName
                        bill.couponCount > 0 -> "${bill.couponCount} 张可用"
                        else -> "暂无可用"
                    }
                InfoRow("优惠券", promoValue)
            }
            InfoRow(
                "合计",
                (if (bill.dir == 2) "+" else "") + "¥" + formatMoney(bill.payment),
            )
        }
    }
}

@Composable
private fun BillInfoCard(
    bill: BillDetailInfo,
    onCopyBillId: () -> Unit,
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader("账单信息")
            InfoRow("账单编号", bill.id, onValueClick = onCopyBillId)
            if (bill.enterpriseName.isNotEmpty()) {
                InfoRow("商家名称", bill.enterpriseName)
            }
            if (bill.msg.isNotEmpty()) {
                InfoRow("交易描述", bill.msg)
            }
            InfoRow("产品类型", productTypeName(bill.cata))
            InfoRow("支付方式", paymentTypeName(bill.type))
            InfoRow("创建时间", formatDateTime(bill.ctime))
            if (bill.utime > 0) {
                InfoRow("支付时间", formatDateTime(bill.utime))
            }
        }
    }
}