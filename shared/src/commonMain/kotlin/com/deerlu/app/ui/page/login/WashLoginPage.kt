package com.deerlu.app.ui.page.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.deerlu.app.fusion.WashFusion
import com.deerlu.app.ui.component.AppButton
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppText
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Lock
import top.yukonga.miuix.kmp.icon.extended.Phone
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 胖乖生活登录页（独立全屏页面，样式与慧生活登录页保持一致）。
 * 手机号 + 短信验证码两项式；发送验证码与登录均经 [WashFusion]，登录成功回调 [onLoggedIn]。
 */
@Composable
fun WashLoginPage(
    appBlur: Boolean,
    onBack: () -> Unit,
    onLoggedIn: () -> Unit,
) {
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var countdown by remember { mutableIntStateOf(0) }
    var sending by remember { mutableStateOf(false) }
    var loggingIn by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val phoneFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(appBlur)

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown -= 1
        }
    }

    LaunchedEffect(Unit) {
        phoneFocusRequester.requestFocus()
        keyboardController?.show()
    }

    AppScaffold(
        topBar = {
            BlurredTopAppBar(
                title = "胖乖生活登录",
                blurBackdrop = blurBackdrop,
                scrollBehavior = scrollBehavior,
                onBack = onBack,
            )
        },
    ) { paddingValues ->
        PageScrollColumn(
            blurBackdrop = blurBackdrop,
            scrollBehavior = scrollBehavior,
            contentPadding = paddingValues,
        ) {
            // 手机号
            TextField(
                value = phone,
                onValueChange = { new -> if (new.length <= 11 && new.all { it.isDigit() }) phone = new },
                modifier = Modifier.fillMaxWidth().focusRequester(phoneFocusRequester),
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

            // 验证码 + 发送按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextField(
                    value = code,
                    onValueChange = { new -> if (new.length <= 6 && new.all { it.isDigit() }) code = new },
                    modifier = Modifier.weight(1f),
                    label = "验证码",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(
                            imageVector = MiuixIcons.Lock,
                            contentDescription = null,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    },
                )
                AppButton(
                    modifier = Modifier.width(120.dp),
                    enabled = phone.length == 11 && countdown <= 0 && !sending,
                    onClick = {
                        if (sending) return@AppButton
                        sending = true
                        errorText = null
                        scope.launch {
                            val err = WashFusion.sendSmsCode(phone)
                            sending = false
                            if (err == null) countdown = 60 else errorText = err
                        }
                    },
                ) {
                    AppText(text = if (countdown > 0) "${countdown}s" else "发送验证码")
                }
            }

            if (errorText != null) {
                AppText(
                    text = errorText!!,
                    color = MiuixTheme.colorScheme.error,
                )
            }

            AppButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = phone.length == 11 && code.isNotEmpty() && !loggingIn,
                onClick = {
                    if (loggingIn) return@AppButton
                    loggingIn = true
                    errorText = null
                    scope.launch {
                        val token = WashFusion.verifyLogin(phone, code)
                        loggingIn = false
                        if (token != null) {
                            onLoggedIn()
                        } else {
                            errorText = "登录失败，请检查验证码"
                        }
                    }
                },
            ) {
                AppText(text = if (loggingIn) "登录中…" else "立即登录")
            }
        }
    }
}
