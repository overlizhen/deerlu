package com.deerlu.app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.deerlu.app.fusion.WashFusion
import com.deerlu.app.ui.theme.WindowBlurEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Community
import top.yukonga.miuix.kmp.icon.extended.Lock
import top.yukonga.miuix.kmp.icon.extended.Phone
import top.yukonga.miuix.kmp.theme.LocalDismissState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * 胖乖生活登录弹窗（宿主风格，与慧生活798 登录页一致的 Miuix 组件与排版）。
 * 手机号 + 短信验证码两项式；发送验证码与登录均经 [WashFusion]，
 * 登录成功后回调 [onLoggedIn]。标题「胖乖生活登录」。
 */
@Composable
fun WashLoginDialog(
    appBlur: Boolean,
    onDismiss: () -> Unit,
    onLoggedIn: () -> Unit,
) {
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var countdown by remember { mutableIntStateOf(0) }
    var sending by remember { mutableStateOf(false) }
    var loggingIn by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown -= 1
        }
    }

    WindowDialog(
        show = true,
        onDismissRequest = onDismiss,
        title = "胖乖生活登录",
        content = {
            WindowBlurEffect(useBlur = appBlur)
            DialogNoImeResize()
            val dismiss = LocalDismissState.current
            Column(
                modifier = Modifier.fillMaxWidth().imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                        // 手机号
                        TextField(
                            value = phone,
                            onValueChange = { new -> if (new.length <= 11 && new.all { it.isDigit() }) phone = new },
                            modifier = Modifier.fillMaxWidth(),
                            label = "请输入手机号",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = {
                                top.yukonga.miuix.kmp.basic.Icon(
                                    imageVector = MiuixIcons.Phone,
                                    contentDescription = null,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                )
                            },
                        )
                        // 验证码 + 发送按钮
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            TextField(
                                value = code,
                                onValueChange = { new -> if (new.length <= 6 && new.all { it.isDigit() }) code = new },
                                modifier = Modifier.weight(1f),
                                label = "验证码",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = {
                                    top.yukonga.miuix.kmp.basic.Icon(
                                        imageVector = MiuixIcons.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                    )
                                },
                            )
                            Button(
                                modifier = Modifier.width(120.dp),
                                enabled = phone.length == 11 && countdown <= 0 && !sending,
                                colors = ButtonDefaults.buttonColors(),
                                onClick = {
                                    if (sending) return@Button
                                    sending = true
                                    errorText = null
                                    scope.launch {
                                        val err = WashFusion.sendSmsCode(phone)
                                        sending = false
                                        if (err == null) {
                                            countdown = 60
                                        } else {
                                            errorText = err
                                        }
                                    }
                                },
                            ) {
                                Text(text = if (countdown > 0) "${countdown}s" else "发送验证码", fontWeight = FontWeight.Normal)
                            }
                        }
                        if (errorText != null) {
                            Text(
                                text = errorText!!,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.error,
                            )
                        }
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = phone.length == 11 && code.isNotEmpty() && !loggingIn,
                            colors = ButtonDefaults.buttonColorsPrimary(),
                            onClick = {
                                if (loggingIn) return@Button
                                loggingIn = true
                                errorText = null
                                scope.launch {
                                    val token = WashFusion.verifyLogin(phone, code)
                                    loggingIn = false
                                    if (token != null) {
                                        dismiss?.invoke()
                                        onLoggedIn()
                                    } else {
                                        errorText = "登录失败，请检查验证码"
                                    }
                                }
                            },
                        ) {
                            Text(text = if (loggingIn) "登录中…" else "立即登录")
                        }
            }
        },
    )
}

