package com.deerlu.app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deerlu.app.fusion.WashAccount
import com.deerlu.app.fusion.WashFusion
import com.deerlu.app.ui.theme.WindowBlurEffect
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * 管理胖乖生活账户弹窗：
 * - 已登录：展示手机号 / 余额 / 会员，可「切换/管理账户」或「退出登录」。
 * - 未登录：提示登录，可「去登录」。
 * 数据经 [WashFusion.accountInfo] 异步拉取。
 */
@Composable
fun WashAccountDialog(
    appBlur: Boolean,
    onDismiss: () -> Unit,
    onCardBagClick: () -> Unit = {},
) {
    var loading by remember { mutableStateOf(true) }
    var account by remember { mutableStateOf<WashAccount?>(null) }
    var loggedIn by remember { mutableStateOf(WashFusion.isLoggedIn()) }
    var confirmLogout by remember { mutableStateOf(false) }

    LaunchedEffect(loggedIn) {
        loading = true
        loggedIn = WashFusion.isLoggedIn()
        account = if (loggedIn) WashFusion.accountInfo() else null
        loading = false
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = "退出胖乖生活账户",
            message = "退出后需重新登录才能使用洗衣等胖乖生活功能，是否继续？",
            appBlur = appBlur,
            destructive = true,
            confirmText = "退出登录",
            onConfirm = {
                WashFusion.logout()
                confirmLogout = false
                loggedIn = false
                account = null
            },
            onDismiss = { confirmLogout = false },
        )
    }

    WindowDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = "胖乖生活账户",
        content = {
            WindowBlurEffect(useBlur = appBlur)
            val dismiss = LocalDismissState.current
            Column(modifier = Modifier.fillMaxWidth()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainerHighest),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (loading) {
                            Text("加载中…", style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        } else if (!loggedIn) {
                            Text("尚未登录胖乖生活。", style = MiuixTheme.textStyles.body1, color = MiuixTheme.colorScheme.onSurfaceContainer)
                            Text("登录后即可使用洗衣机、查看订单与余额。", style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        } else {
                            InfoRow("手机号", account?.phone?.takeIf { it.isNotBlank() } ?: "—")
                            InfoRow("昵称", account?.userName ?: "—")
                            InfoRow("余额", account?.balance?.let { "¥$it" } ?: "—")
                            InfoRow("会员", if (account?.hasVip == true) "是" else "否")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (loggedIn) {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { dismiss?.invoke(); WashFusion.openWashMain() },
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) { Text(text = "管理费用 / 订单") }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { dismiss?.invoke(); onCardBagClick() },
                        colors = ButtonDefaults.buttonColors(),
                    ) { Text(text = "卡包") }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { confirmLogout = true },
                        colors = ButtonDefaults.buttonColors(),
                    ) { Text(text = "退出登录") }
                } else {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { dismiss?.invoke(); WashFusion.openWashMain() },
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) { Text(text = "去登录") }
                }
            }
        },
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MiuixTheme.textStyles.body1, color = MiuixTheme.colorScheme.onSurfaceContainer)
        Text(value, style = MiuixTheme.textStyles.body1, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
    }
}
