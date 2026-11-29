package com.deerlu.app.ui.page.login

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppClickRow
import com.deerlu.app.ui.component.AppSectionTitle
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold

/**
 * 登录方式选择页。承接账号管理页的「登录其它账号」，把登录入口按方式拆开，
 * 具体流程交给 [LoginPage]（手机号）与 [TokenLoginPage]（账户凭证）。
 */
@Composable
fun LoginMethodPage(
    viewModel: AppViewModel,
    onPhoneLogin: () -> Unit,
    onCredentialLogin: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(viewModel.state.appBlur)

    com.deerlu.app.ui.component.AppScaffold(
        topBar = { BlurredTopAppBar("登录方式", blurBackdrop, scrollBehavior, onBack = onBack) },
    ) { paddingValues ->
        PageScrollColumn(blurBackdrop, scrollBehavior, paddingValues) {
            AppSectionTitle(text = "选择登录方式")
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    AppClickRow(
                        title = "手机号登录",
                        summary = "通过短信验证码登录设备控制",
                        arrow = true,
                        onClick = onPhoneLogin,
                    )
                    AppClickRow(
                        title = "账户凭证",
                        summary = "自行填写已有登录信息，适合无法接收短信时使用",
                        arrow = true,
                        onClick = onCredentialLogin,
                    )
                }
            }
        }
    }
}
