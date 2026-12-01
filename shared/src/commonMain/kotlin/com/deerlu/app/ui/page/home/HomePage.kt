package com.deerlu.app.ui.page.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deerlu.app.data.model.DeviceDisplayStatus
import com.deerlu.app.data.model.HomeDeviceType
import com.deerlu.app.data.model.deviceDisplayStatus
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.fusion.WashFusion
import com.deerlu.app.fusion.WashMachine
import com.deerlu.app.ui.component.AppPullToRefresh
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.ui.component.DeviceIcon
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.component.SectionList
import com.deerlu.app.ui.component.StatusPill
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import com.deerlu.app.util.formatMoney
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Add
import top.yukonga.miuix.kmp.icon.extended.More
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 首页重写：
 * - 顶部一张「今日花费」主卡（昨日 / 本月日均作陪衬），替代原来三张并排小卡；
 * - 热水、洗衣统一成同一种分区卡：标题 + 副标题 + 操作、圆角图标行、状态胶囊；
 * - 未登录 / 加载中 / 空态都在卡内给一句话，卡片不再看起来"缺一块"。
 */
@Composable
fun HomePage(
    viewModel: AppViewModel,
    onDeviceAddClick: () -> Unit = {},
    onDeviceClick: (String) -> Unit = {},
    onWashGoodsClick: (Int) -> Unit = {},
    onSpendingClick: () -> Unit = {},
    bottomPadding: Dp,
) {
    val state = viewModel.state
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(state.appBlur)

    Scaffold(
        topBar = { BlurredTopAppBar("首页", blurBackdrop, scrollBehavior) },
    ) { paddingValues ->
        AppPullToRefresh(viewModel.homeRefreshing, { viewModel.refreshHome() }, scrollBehavior, paddingValues) {
            PageScrollColumn(
                blurBackdrop = blurBackdrop,
                scrollBehavior = scrollBehavior,
                contentPadding = paddingValues,
                bottomPadding = bottomPadding,
            ) {
                val stats = viewModel.spendingStats
                val washLoggedIn = WashFusion.isLoggedIn()
                val isLoggedIn = state.account.hasAnyToken || washLoggedIn
                LaunchedEffect(washLoggedIn) {
                    if (washLoggedIn) viewModel.loadSpendingStats()
                }

                SectionList {
                    SpendingHero(
                        today = stats.today,
                        isLoggedIn = isLoggedIn,
                        washLoggedIn = washLoggedIn,
                        onClick = onSpendingClick,
                    )

                    HotWaterSection(
                        viewModel = viewModel,
                        onDeviceAddClick = onDeviceAddClick,
                        onDeviceClick = onDeviceClick,
                    )

                    WashSection(viewModel = viewModel, onWashGoodsClick = onWashGoodsClick)
                }
            }
        }
    }
}

@Composable
private fun SpendingHero(
    today: Double,
    isLoggedIn: Boolean,
    washLoggedIn: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MiuixTheme.colorScheme
    val sourceText =
        when {
            !isLoggedIn -> "未登录"
            washLoggedIn -> "热水 + 洗衣"
            else -> "热水"
        }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(scheme.surfaceContainer)
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "今日花费", style = MiuixTheme.textStyles.body2, color = scheme.onSurfaceVariantSummary)
            Text(text = sourceText, style = MiuixTheme.textStyles.body2, color = scheme.onSurfaceVariantSummary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isLoggedIn) "\u00a5" + formatMoney(today) else "\u00a5--",
            color = scheme.onSurface,
            fontSize = 34.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MiuixTheme.colorScheme
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(16.dp))
                .background(scheme.surfaceContainerHigh)
                .border(
                    width = 1.dp,
                    color = scheme.onSurface.copy(alpha = 0.07f),
                    shape = RoundedCornerShape(16.dp),
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(text = label, style = MiuixTheme.textStyles.body2, color = scheme.onSurfaceVariantSummary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = scheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    action: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val scheme = MiuixTheme.colorScheme
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(scheme.surfaceContainer)
                .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(text = title, color = scheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, style = MiuixTheme.textStyles.body2, color = scheme.onSurfaceVariantSummary)
            }
            if (action != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    action()
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun HotWaterSection(
    viewModel: AppViewModel,
    onDeviceAddClick: () -> Unit,
    onDeviceClick: (String) -> Unit,
) {
    val allDevices = viewModel.state.devices
    val homeType = viewModel.homeDeviceType
    val devices = remember(allDevices, homeType) { allDevices.filter { homeType.matches(it.dtype) } }
    val isLoggedIn = viewModel.state.account.hasAnyToken
    val scheme = MiuixTheme.colorScheme
    val subtitle = if (devices.isEmpty()) "常用设备" else "常用设备 · " + devices.size

    val deviceTypeEntry =
        remember(viewModel.homeDeviceType) {
            DropdownEntry(
                items =
                    HomeDeviceType.entries.map { type ->
                        DropdownItem(
                            text = type.label,
                            selected = viewModel.homeDeviceType == type,
                            onClick = { viewModel.selectHomeDeviceType(type) },
                        )
                    },
            )
        }

    SectionCard(
        title = "热水",
        subtitle = subtitle,
    ) {
        when {
            !isLoggedIn -> CardHint("未登录慧生活，去「我的」登录后即可查看热水")
            devices.isEmpty() ->
                CardHint(
                    if (allDevices.isNotEmpty()) {
                        "当前分类没有匹配设备"
                    } else {
                        "还没有收藏设备"
                    },
                )
            else ->
                devices.forEachIndexed { index, device ->
                    if (index > 0) RowDivider()
                    val name = device.name.ifEmpty { device.id }
                    val alias = viewModel.deviceAlias(device.id)
                    val note = viewModel.deviceNote(device.id)
                    DeviceRow(
                        dtype = device.dtype,
                        title = alias.ifEmpty { name },
                        subtitle = note.ifEmpty { if (alias.isNotEmpty() && alias != name) name else device.enterpriseName },
                        status = deviceDisplayStatus(device.deviceStatus, device.geneStatus, device.dtype),
                        onClick = { onDeviceClick(device.id) },
                    )
                }
        }
    }
}

@Composable
private fun WashSection(viewModel: AppViewModel, onWashGoodsClick: (Int) -> Unit) {
    var loggedIn by remember { mutableStateOf(false) }
    var machines by remember { mutableStateOf<List<WashMachine>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loggedIn = WashFusion.isLoggedIn()
        if (loggedIn) {
            machines = WashFusion.latestUsedMachines()
            // 后台预取每台洗衣机详情写入缓存：这样第一次点开也能秒开、不转圈
            machines.forEach { runCatching { WashFusion.prefetchGoodsDetail(it.goodsId) } }
        }
        loading = false
    }

    SectionCard(
        title = "洗衣",
        subtitle = if (loggedIn && machines.isNotEmpty()) "常用设备 · " + machines.size else "常用设备",
    ) {
        when {
            !loggedIn -> CardHint("未登录胖乖生活，去「我的」登录后即可用洗衣机")
            loading -> CardHint("加载中…")
            machines.isEmpty() -> CardHint("暂无常用洗衣机，可在底栏「扫码」直接扫机身码")
            else ->
                machines.forEachIndexed { index, machine ->
                    if (index > 0) RowDivider()
                    val washKey = "wash_goods_" + machine.goodsId
                    val name = machine.name.ifEmpty { "洗衣机" }
                    val alias = viewModel.deviceAlias(washKey)
                    val note = viewModel.deviceNote(washKey)
                    DeviceRow(
                        dtype = 10,
                        title = alias.ifEmpty { name },
                        subtitle = note.ifEmpty { if (alias.isNotEmpty() && alias != name) name else machine.orgName.orEmpty() },
                        status = if (machine.isIdle) DeviceDisplayStatus.Online else DeviceDisplayStatus.Running,
                        onClick = { onWashGoodsClick(machine.goodsId) },
                    )
                }
        }
    }
}

@Composable
private fun DeviceRow(
    dtype: Int,
    title: String,
    subtitle: String,
    status: DeviceDisplayStatus,
    onClick: () -> Unit,
) {
    val scheme = MiuixTheme.colorScheme
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(scheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            DeviceIcon(dtype = dtype, size = 26.dp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = scheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, style = MiuixTheme.textStyles.body2, color = scheme.onSurfaceVariantSummary)
            }
        }
        StatusPill(status)
    }
}

@Composable
private fun RowDivider() {
    Spacer(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 56.dp)
                .height(1.dp)
                .background(MiuixTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
    )
}

@Composable
private fun CardHint(text: String) {
    Text(
        text = text,
        style = MiuixTheme.textStyles.body2,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        modifier = Modifier.padding(vertical = 6.dp),
    )
}
