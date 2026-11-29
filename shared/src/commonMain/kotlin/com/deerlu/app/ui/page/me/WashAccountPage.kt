package com.deerlu.app.ui.page.me

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.deerlu.app.ui.component.AppButton
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppClickRow
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppSectionTitle
import com.deerlu.app.ui.component.AppText
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.InfoRow
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Hide
import top.yukonga.miuix.kmp.icon.extended.Import
import top.yukonga.miuix.kmp.icon.extended.Show
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 胖乖生活「账号管理」页：结构与慧生活「账号管理」一致 ——
 * 账号资料卡（手机号/昵称/余额/会员/用户 ID）+ 账号列表卡（当前胖乖账号）+ 登录其它账号按钮。
 * 胖乖为单账号体系，账号列表展示当前登录账号。
 */
@Composable
fun WashAccountPage(
    appBlur: Boolean,
    onBack: () -> Unit,
    onWashLoginClick: () -> Unit = {},
    needRefresh: Int = 0,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(appBlur)

    var loggedIn by remember { mutableStateOf(WashFusion.isLoggedIn()) }
    var account by remember { mutableStateOf<WashAccount?>(null) }
    var showPhone by remember { mutableStateOf(false) }

    LaunchedEffect(loggedIn, needRefresh) {
        loggedIn = WashFusion.isLoggedIn()
        account = if (loggedIn) WashFusion.accountInfo() else null
    }

    AppScaffold(
        topBar = { BlurredTopAppBar("账号管理", blurBackdrop, scrollBehavior, onBack = onBack) },
    ) { paddingValues ->
        PageScrollColumn(blurBackdrop, scrollBehavior, paddingValues) {
            if (!loggedIn) {
                AppSectionTitle(text = "胖乖生活")
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        AppText(
                            text = "尚未登录胖乖生活",
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                AppButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onWashLoginClick,
                ) {
                    Icon(imageVector = MiuixIcons.Import, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    AppText(text = "登录胖乖账号")
                }
            } else {
                AppSectionTitle(text = "账号资料")
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppText(
                                text = "手机号",
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.weight(1f),
                            )
                            val phone = account?.phone?.takeIf { it.isNotBlank() }
                            AppText(
                                text = when {
                                    phone == null -> "—"
                                    showPhone -> phone
                                    else -> maskPhone(phone)
                                },
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                            if (phone != null) {
                                IconButton(
                                    minHeight = 24.dp,
                                    minWidth = 24.dp,
                                    onClick = { showPhone = !showPhone },
                                ) {
                                    Icon(
                                        imageVector = if (showPhone) MiuixIcons.Hide else MiuixIcons.Show,
                                        contentDescription = if (showPhone) "隐藏" else "显示",
                                        modifier = Modifier.size(16.dp),
                                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        InfoRow("昵称", account?.userName?.takeIf { it.isNotBlank() } ?: "—")
                        InfoRow("余额", account?.balance?.let { "¥$it" } ?: "—")
                        InfoRow("会员", if (account?.hasVip == true) "是" else "否")
                        InfoRow("用户 ID", account?.userId?.takeIf { it.isNotBlank() } ?: "—")
                    }
                }
            }
        }
    }

}

private fun maskPhone(phone: String): String {
    if (phone.length <= 7) return phone
    return phone.take(3) + "****" + phone.takeLast(4)
}