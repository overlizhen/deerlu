package com.deerlu.app.ui.page.login

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.component.AppButton
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppSectionTitle
import com.deerlu.app.ui.component.AppText
import com.deerlu.app.ui.component.AppTextField
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior

/**
 * 账户凭证登录页。用户直接粘贴已有登录信息，跳过短信验证码流程。
 *
 * 两个输入框对应 [com.deerlu.app.data.model.Account] 的两个独立凭据槽位：
 * 设备控制（appToken，必填）与积分任务（token，可选）。提交后由 ViewModel
 * 校验有效性并确认两条凭据属于同一账户。
 */
@Composable
fun TokenLoginPage(
    viewModel: AppViewModel,
    initialAppToken: String = "",
    initialToken: String = "",
    onBack: () -> Unit,
) {
    // 链接可以只带其中一个凭据，另一槽由用户自己补
    var deviceToken by remember { mutableStateOf(initialAppToken) }
    var pointsToken by remember { mutableStateOf(initialToken) }
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val dynamicColor = viewModel.state.dynamicColor
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(viewModel.state.appBlur)

    // 登录成功后账号会带上凭据，据此自动返回上一页，与手机号登录页行为一致
    val initialAccount = remember { viewModel.state.account }
    val loginDone =
        viewModel.state.account != initialAccount &&
            viewModel.state.account.appToken
                .isNotEmpty()
    LaunchedEffect(loginDone) {
        if (loginDone) onBack()
    }

    AppScaffold(
        topBar = {
            BlurredTopAppBar(
                title = "账户凭证",
                blurBackdrop = blurBackdrop,
                scrollBehavior = scrollBehavior,
                onBack = {
                    viewModel.clearError()
                    onBack()
                },
            )
        },
    ) { paddingValues ->
        PageScrollColumn(
            blurBackdrop = blurBackdrop,
            scrollBehavior = scrollBehavior,
            contentPadding = paddingValues,
            modifier =
                Modifier.pointerInput(Unit) {
                    detectTapGestures {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                },
        ) {
            AppSectionTitle(text = "填写登录信息")
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    AppTextField(
                        value = deviceToken,
                        onValueChange = { deviceToken = it },
                        label = "设备控制（必填）",
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AppTextField(
                        value = pointsToken,
                        onValueChange = { pointsToken = it },
                        label = "积分任务（可选）",
                    )
                }
            }

            AppCard(modifier = Modifier.fillMaxWidth()) {
                AppText(
                    text = "登录信息即账号凭据，填写后由本机校验有效性并保存，不会上传到其它位置。",
                    modifier = Modifier.padding(16.dp),
                )
            }

            if (errorMessage != null) {
                AppText(
                    text = errorMessage,
                    color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.error,
                )
            }

            AppButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.loginWithCredentials(deviceToken, pointsToken) },
                enabled = !isLoading && deviceToken.isNotBlank(),
            ) {
                AppText(text = "立即登录")
            }
        }
    }
}