package com.deerlu.app.ui.page.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.deerlu.app.copyToClipboard
import com.deerlu.app.data.model.Account
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.showToast
import com.deerlu.app.ui.component.AccountAvatar
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.ConfirmDialog
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import kotlinx.coroutines.launch
import com.deerlu.app.ui.component.AppButton
import com.deerlu.app.ui.component.AppCard
import com.deerlu.app.ui.component.AppClickRow
import com.deerlu.app.ui.component.AppRadioRow
import com.deerlu.app.ui.component.AppScaffold
import com.deerlu.app.ui.component.AppSectionTitle
import com.deerlu.app.ui.component.AppText
import com.deerlu.app.ui.component.AppTextField
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Import

private enum class CredentialField(
    val key: String,
    val title: String,
) {
    APP_TOKEN("appToken", "设备控制"),
    TOKEN("token", "积分任务"),
    UID("uid", "用户 ID"),
}

private fun valueOf(
    account: Account,
    field: CredentialField,
): String =
    when (field) {
        CredentialField.APP_TOKEN -> account.appToken
        CredentialField.TOKEN -> account.token
        CredentialField.UID -> account.uid
    }

private fun maskCredential(value: String): String {
    if (value.length <= 8) return value
    return value.take(4) + "*".repeat(value.length - 8) + value.takeLast(4)
}

@Composable
fun AccountPage(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onLoginClick: (isAlipay: Boolean) -> Unit = {},
    onCardBagClick: () -> Unit = {},
) {
    val state = viewModel.state
    val account = state.account
    val accounts = state.accountList
    val currentIndex = state.currentAccountIndex
    val developerMode = viewModel.developerMode
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(state.appBlur)

    var editingField by remember { mutableStateOf<CredentialField?>(null) }
    var inputValue by remember { mutableStateOf("") }
    // 账号资料编辑：昵称与交易密码共用同一个弹窗状态机
    var editingProfile by remember { mutableStateOf<ProfileEdit?>(null) }
    var submitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // 进入页面时校验其它账号有效性，过期的自动移除
    LaunchedEffect(Unit) {
        viewModel.validateAccounts()
    }

    AppScaffold(
        topBar = { BlurredTopAppBar("账号管理", blurBackdrop, scrollBehavior, onBack = onBack) },
    ) { paddingValues ->
        PageScrollColumn(blurBackdrop, scrollBehavior, paddingValues) {
            if (accounts.isNotEmpty()) {
                AppSectionTitle(text = "账号资料")
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        AppClickRow(
                            title = "昵称",
                            summary = state.accountInfo.name.ifEmpty { "未设置" },
                            onClick = { editingProfile = ProfileEdit.Name },
                        )
                        AppClickRow(
                            title = "交易密码",
                            summary = "修改账户钱包支付时使用的密码",
                            onClick = { editingProfile = ProfileEdit.PayPassword },
                        )
                        AppClickRow(
                            title = "卡包",
                            summary = "查看已绑定的云卡",
                            onClick = onCardBagClick,
                        )
                    }
                }

                AppSectionTitle(text = "账号列表")
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        accounts.forEachIndexed { index, entry ->
                            val isCurrent = index == currentIndex
                            val acc = if (isCurrent) account else entry.account
                            val info =
                                if (isCurrent) {
                                    state.accountInfo
                                        .takeIf { it.name.isNotEmpty() || it.img.isNotEmpty() || it.pn.isNotEmpty() }
                                        ?: entry.info
                                } else {
                                    entry.info
                                }
                            AppRadioRow(
                                title = info.name.ifEmpty { acc.phone }.ifEmpty { "-" },
                                summary = info.pn.ifEmpty { acc.phone }.ifEmpty { "-" },
                                selected = isCurrent,
                                onClick = { viewModel.switchAccount(index) },
                                startAction = { AccountAvatar(info.img, 40.dp) },
                            )
                        }
                    }
                }

                AppButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onLoginClick(false) },
                ) {
                    Icon(
                        imageVector = MiuixIcons.Import,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AppText(text = "登录其它账号")
                }

            }

            if (developerMode) {
                AppSectionTitle(text = "账号凭据")
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        CredentialField.entries.forEach { field ->
                            val value = valueOf(account, field)
                            val display = if (value.isEmpty()) "-" else maskCredential(value)
                            AppClickRow(
                                title = field.title,
                                summary = "${field.key}: $display",
                                onClick = {
                                    when {
                                        value.isNotEmpty() -> {
                                            copyToClipboard(value, "已复制 ${field.key}")
                                        }

                                        field != CredentialField.UID -> {
                                            inputValue = ""
                                            editingField = field
                                        }
                                    }
                                },
                            )
                        }
                    }
                }

                AppCard(modifier = Modifier.fillMaxWidth()) {
                    AppText(
                        text = "设备控制/积分任务为空时点击输入，有值时点击复制，用户 ID 有值时点击复制。",
                        fontWeight = FontWeight.SemiBold,
                        color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }

    val currentEditing = editingField
    if (currentEditing != null) {
        ConfirmDialog(
            title = "填写 ${currentEditing.key}",
            appBlur = state.appBlur,
            onDismiss = { editingField = null },
            onConfirm = {
                val input = inputValue.trim()
                if (input.isNotEmpty()) viewModel.updateAccountField(currentEditing.key, input)
                editingField = null
            },
        ) {
            AppTextField(
                value = inputValue,
                onValueChange = { inputValue = it },
                label = currentEditing.key,
            )
        }
    }

    val currentProfile = editingProfile
    if (currentProfile != null) {
        var nameInput by remember(currentProfile) {
            mutableStateOf(
                if (currentProfile == ProfileEdit.Name) state.accountInfo.name else "",
            )
        }
        var oriPwdInput by remember(currentProfile) { mutableStateOf("") }
        var newPwdInput by remember(currentProfile) { mutableStateOf("") }
        ConfirmDialog(
            title = currentProfile.title,
            appBlur = state.appBlur,
            confirmText = if (submitting) "提交中…" else "确定",
            confirmEnabled = !submitting,
            cancelEnabled = !submitting,
            onDismiss = { if (!submitting) editingProfile = null },
            onConfirm = {
                if (submitting) return@ConfirmDialog
                submitting = true
                scope.launch {
                    val result =
                        when (currentProfile) {
                            ProfileEdit.Name -> viewModel.modifyAccountName(nameInput)
                            ProfileEdit.PayPassword -> viewModel.changePayPassword(oriPwdInput, newPwdInput)
                        }
                    submitting = false
                    if (result.success) {
                        editingProfile = null
                    } else {
                        showToast(result.message.ifEmpty { "操作失败，请稍后再试" })
                    }
                }
            },
        ) {
            if (currentProfile == ProfileEdit.Name) {
                AppTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = "昵称",
                )
            } else {
                AppTextField(
                    value = oriPwdInput,
                    onValueChange = { oriPwdInput = it },
                    label = "原交易密码",
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = newPwdInput,
                    onValueChange = { newPwdInput = it },
                    label = "新交易密码",
                )
            }
        }
    }
}

private enum class ProfileEdit(
    val title: String,
) {
    Name("修改昵称"),
    PayPassword("修改交易密码"),
}