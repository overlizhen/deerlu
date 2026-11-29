package com.srap.wash.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

fun sendSmsCode(navController: NavController, viewModel: LoginViewModel, phone: String) {
    viewModel.sendSmsCode(phone) {
        navController.navigate("login/code/$phone")
    }
}

@Composable
fun LoginScreen(navController: NavController) {
    var phone by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var timerText by remember { mutableStateOf("60秒") }
    val viewModel: LoginViewModel = viewModel()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(2f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "登录胖乖生活",
                style = MiuixTheme.textStyles.title2,
                modifier = Modifier.padding(top = 32.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(3f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            TextField(
                value = phone,
                onValueChange = { value -> phone = value },
                label = "请输入手机号",
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                onClick = {
                    if (isLoading) return@Button
                    isLoading = true
                    timerText = "60秒"
                    sendSmsCode(navController, viewModel, phone)
                    coroutineScope.launch {
                        for (i in 60 downTo 1) {
                            timerText = "${i}秒"
                            delay(1000)
                        }
                        isLoading = false
                    }
                },
                colors = ButtonDefaults.buttonColorsPrimary(),
            ) {
                Text(if (isLoading) timerText else "登录")
            }
        }
    }
}
