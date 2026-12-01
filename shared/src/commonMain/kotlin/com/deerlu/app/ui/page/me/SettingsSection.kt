package com.deerlu.app.ui.page.me

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.deerlu.app.data.model.PaletteStyle
import com.deerlu.app.data.api.UpdateChecker
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.getAppVersion
import com.deerlu.app.getAppVersionCode
import com.deerlu.app.isIOS
import com.deerlu.app.showToast
import com.deerlu.app.util.openExternalUrl
import com.deerlu.app.supportsDynamicColor
import com.deerlu.app.ui.component.ConfirmDialog
import com.deerlu.app.ui.component.DisclaimerDialog
import com.deerlu.app.ui.theme.ColorSwatchPreview
import com.deerlu.app.ui.theme.PresetColors
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.preference.ArrowPreference
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.shader.isRuntimeShaderSupported

private const val SOURCE_URL = "https://github.com/overlizhen/deerlu"

@Composable
internal fun SettingsSection(
    viewModel: AppViewModel,
    wideScreen: Boolean,
    onLicenseClick: () -> Unit = {},
) {
    val state = viewModel.state
    var showDisclaimerDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateChecker.Result?>(null) }

    SmallTitle(text = "关于", insideMargin = PaddingValues(16.dp, 8.dp, 16.dp, 0.dp))
    Card(modifier = Modifier.fillMaxWidth()) {
        Column {
            BasicComponent(
                title = "版本",
                summary = "${getAppVersion()}(${getAppVersionCode()})",
            )
            val update = updateResult
            BasicComponent(
                title = "检查更新",
                summary = when {
                    checking -> "正在检查…"
                    update == null -> "点击检查 GitHub 上是否有新版本"
                    update.hasUpdate -> "发现新版本 ${update.latestTag}，点击前往下载"
                    else -> "已是最新版本"
                },
                onClick = {
                    when {
                        checking -> Unit
                        update != null && update.hasUpdate -> {
                            if (!openExternalUrl(update.releaseUrl)) {
                                showToast("无法打开浏览器")
                            }
                        }
                        else -> {
                            checking = true
                            scope.launch {
                                val r = UpdateChecker.check()
                                checking = false
                                updateResult = r
                                if (r == null) {
                                    showToast("检查更新失败，请检查网络")
                                } else if (!r.hasUpdate) {
                                    showToast("已是最新版本")
                                }
                            }
                        }
                    }
                },
            )
            BasicComponent(
                title = "查看源代码",
                summary = "在 GitHub 上查看本项目源码",
                onClick = {
                    if (!openExternalUrl(SOURCE_URL)) {
                        showToast("无法打开浏览器")
                    }
                },
            )
            BasicComponent(
                title = "开放源代码许可",
                summary = "查看应用所使用的第三方开源库以及其许可证信息",
                onClick = onLicenseClick,
            )
            BasicComponent(
                title = "免责声明",
                summary = "查看使用本应用的免责声明",
                onClick = { showDisclaimerDialog = true },
            )
        }
    }

    if (showDisclaimerDialog) {
        DisclaimerDialog(
            appBlur = state.appBlur,
            onDismiss = { showDisclaimerDialog = false },
        )
    }

}

@Composable
private fun PresetColorGrid(
    paletteStyle: PaletteStyle,
    selectedSeed: Int,
    onSelect: (Int) -> Unit,
) {
    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        val columns = (maxWidth / 80.dp).toInt().coerceAtLeast(1)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PresetColors.chunked(columns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    rowItems.forEach { preset ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            ColorSwatchPreview(
                                preset = preset,
                                paletteStyle = paletteStyle,
                                selected = selectedSeed == preset.color.toArgb(),
                                onClick = { onSelect(preset.color.toArgb()) },
                            )
                        }
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
