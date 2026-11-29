package com.deerlu.app.ui.page.device

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.showToast
import com.deerlu.app.ui.theme.captureForBlur
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import com.deerlu.app.util.DeviceLinkParser
import com.deerlu.app.ui.component.AppButton
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppText
import com.deerlu.app.ui.component.AppTextField
import com.deerlu.app.ui.component.BlurredTopAppBar
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Add
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

@Composable
fun DeviceAddPage(
    viewModel: AppViewModel,
    prefillId: String? = null,
    onBack: () -> Unit,
    onNavigateToDevice: (String) -> Unit = {},
) {
    var deviceId by remember { mutableStateOf(prefillId.orEmpty()) }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val deviceIdFocusRequester = remember { FocusRequester() }
    val scrollBehavior = MiuixScrollBehavior()

    // 进入页面自动聚焦设备编号输入框并弹出键盘
    LaunchedEffect(Unit) {
        deviceIdFocusRequester.requestFocus()
        keyboard?.show()
    }
    val dynamicColor = viewModel.state.dynamicColor
    val blurBackdrop = rememberAppBlurBackdrop(viewModel.state.appBlur)

    AppScaffold(
        topBar = {
            BlurredTopAppBar(
                title = "添加设备",
                blurBackdrop = blurBackdrop,
                scrollBehavior = scrollBehavior,
                onBack = onBack,
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .captureForBlur(blurBackdrop)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            focusManager.clearFocus()
                            keyboard?.hide()
                        }
                    }.scrollEndHaptic()
                    .overScrollVertical()
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
                    .padding(horizontal = 12.dp)
                    .padding(top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    AppTextField(
                        value = deviceId,
                        onValueChange = { deviceId = it },
                        modifier = Modifier.focusRequester(deviceIdFocusRequester),
                        label = "设备编号",
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AppButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val id = deviceId.trim()
                                if (!DeviceLinkParser.isValidDeviceId(id)) {
                                    showToast("请输入12到16位的字母和数字组成的有效设备编号")
                                } else {
                                    focusManager.clearFocus()
                                    keyboard?.hide()
                                    viewModel.addDevice(id)
                                    onNavigateToDevice(id)
                                }
                            },
                            enabled = deviceId.isNotBlank(),
                        ) {
                            Icon(
                                imageVector = MiuixIcons.Add,
                                contentDescription = "添加",
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AppText(text = "添加")
                        }
                    }
                }
            }
        }
    }
}