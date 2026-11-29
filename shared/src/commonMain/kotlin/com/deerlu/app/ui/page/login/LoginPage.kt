package com.deerlu.app.ui.page.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import kotlinx.coroutines.delay
import com.deerlu.app.ui.component.AppButton
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppText
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Community
import top.yukonga.miuix.kmp.icon.extended.Lock
import top.yukonga.miuix.kmp.icon.extended.Phone
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LoginPage(
    viewModel: AppViewModel,
    isAlipay: Boolean = false,
    switchAccount: Boolean = false,
    prefillPhone: String? = null,
    onBack: () -> Unit,
) {
    val account = viewModel.state.account
    val accountInfo = viewModel.state.accountInfo
    var phone by remember {
        // 优先用链接带来的手机号；切换账号时不回填当前账号手机号
        val initial =
            prefillPhone?.takeIf { it.isNotBlank() }
                ?: if (switchAccount) {
                    ""
                } else {
                    account.phone.ifEmpty { accountInfo.pn }
                }
        mutableStateOf(TextFieldValue(text = initial, selection = TextRange(initial.length)))
    }
    var graphCode by remember { mutableStateOf("") }
    var smsCode by remember { mutableStateOf("") }
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val captchaImage = viewModel.captchaImage
    val smsSent = viewModel.smsSent
    val dynamicColor = viewModel.state.dynamicColor
    val phoneFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    // 倒计时状态（协程由 LaunchedEffect 承载，随页面离开自动取消）
    var smsCountdown by remember { mutableIntStateOf(0) }

    // 进入时的账号快照：切换账号模式下登录前后账号有变化即视为登录成功
    val initialAccount = remember { account }
    val loginDone =
        if (switchAccount) {
            account != initialAccount
        } else {
            if (isAlipay) account.pointsLoginDone else account.appToken.isNotEmpty()
        }

    LaunchedEffect(loginDone) {
        if (loginDone) onBack()
    }

    LaunchedEffect(Unit) {
        viewModel.loadCaptcha()
    }

    // 验证码刷新后清空旧输入
    LaunchedEffect(viewModel.captchaKey) {
        if (viewModel.captchaKey.isNotEmpty()) graphCode = ""
    }

    // 已有一次登录（本页或另一渠道）时，自动回填手机号，仅在输入框为空时填充，光标置于末尾
    LaunchedEffect(account.phone, accountInfo.pn) {
        if (switchAccount) return@LaunchedEffect
        if (phone.text.isEmpty()) {
            val saved = account.phone.ifEmpty { accountInfo.pn }
            if (saved.isNotEmpty()) {
                phone = TextFieldValue(text = saved, selection = TextRange(saved.length))
            }
        }
    }

    val enterTick = remember { viewModel.smsSendSuccessTick }
    LaunchedEffect(viewModel.smsSendSuccessTick) {
        if (viewModel.smsSendSuccessTick <= enterTick) return@LaunchedEffect
        smsCountdown = 60
        while (smsCountdown > 0) {
            delay(1000.milliseconds)
            smsCountdown--
        }
        smsCountdown = 0
    }

    // 进入页面自动聚焦手机号输入框并弹出键盘
    LaunchedEffect(Unit) {
        phoneFocusRequester.requestFocus()
        keyboardController?.show()
    }

    val title = if (isAlipay) "积分登录" else "慧生活登录"
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(viewModel.state.appBlur)

    AppScaffold(
        topBar = {
            BlurredTopAppBar(
                title = title,
                blurBackdrop = blurBackdrop,
                scrollBehavior = scrollBehavior,
                onBack = {
                    viewModel.clearError()
                    viewModel.resetCaptcha()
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
                Modifier
                    .pointerInput(Unit) {
                        detectTapGestures {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                    },
        ) {
            TextField(
                value = phone,
                onValueChange = { new ->
                    if (new.text.length <= 11 && new.text.all { c -> c.isDigit() }) phone = new
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .focusRequester(phoneFocusRequester),
                label = "请输入手机号",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(
                        imageVector = MiuixIcons.Phone,
                        contentDescription = null,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextField(
                    value = graphCode,
                    onValueChange = { if (it.length <= 5 && it.all { c -> c.isDigit() }) graphCode = it },
                    modifier = Modifier.weight(1f),
                    label = "请输入验证码",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(
                            imageVector = MiuixIcons.Lock,
                            contentDescription = null,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    },
                )
                if (captchaImage != null) {
                    Image(
                        bitmap = captchaImage,
                        contentDescription = "图形验证码",
                        modifier =
                            Modifier
                                .size(width = 120.dp, height = 50.dp)
                                .clickable { viewModel.loadCaptcha() },
                    )
                } else {
                    AppCard(
                        modifier =
                            Modifier
                                .size(width = 120.dp, height = 50.dp)
                                .clickable { viewModel.loadCaptcha() },
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            AppText(
                                text = "获取验证码",
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextField(
                    value = smsCode,
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) smsCode = it },
                    modifier = Modifier.weight(1f),
                    label = "请输入短信验证码",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(
                            imageVector = MiuixIcons.Community,
                            contentDescription = null,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    },
                )
                AppButton(
                    modifier = Modifier.width(120.dp),
                    onClick = {
                        viewModel.sendSmsCode(phone.text, graphCode, isAlipay)
                    },
                    enabled = phone.text.length == 11 && graphCode.isNotBlank() && smsCountdown <= 0,
                ) {
                    AppText(
                        text = if (smsCountdown > 0) "${smsCountdown}s" else "发送验证码",
                    )
                }
            }

            if (errorMessage != null) {
                AppText(
                    text = errorMessage,
                    color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.error,
                )
            }

            AppButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.login(phone.text, smsCode, isAlipay) },
                enabled = !isLoading && smsCode.isNotEmpty() && smsSent,
            ) {
                AppText(text = "立即登录")
            }
        }
    }
}