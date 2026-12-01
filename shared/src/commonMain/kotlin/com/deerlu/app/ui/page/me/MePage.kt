package com.deerlu.app.ui.page.me

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.deerlu.app.AppStorage
import com.deerlu.app.StorageKeys
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.ui.component.BlurredTopAppBar
import com.deerlu.app.fusion.WashAccount
import com.deerlu.app.fusion.WashFusion
import com.deerlu.app.ui.component.AccountAvatar
import com.deerlu.app.ui.component.ConfirmDialog
import com.deerlu.app.ui.component.SuperDropdown
import top.yukonga.miuix.kmp.basic.DropdownItem
import com.deerlu.app.ui.component.WashAccountDialog
import com.deerlu.app.ui.component.PageScrollColumn
import com.deerlu.app.ui.component.SectionList
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.BankCards
import top.yukonga.miuix.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.icon.extended.Create
import top.yukonga.miuix.kmp.icon.extended.Hide
import top.yukonga.miuix.kmp.icon.extended.Import
import top.yukonga.miuix.kmp.icon.extended.Notes
import top.yukonga.miuix.kmp.icon.extended.Remove
import top.yukonga.miuix.kmp.icon.extended.Show
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun MePage(
    viewModel: AppViewModel,
    onLoginClick: () -> Unit = {},
    onScoreClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onBillClick: () -> Unit = {},
    onCardBagClick: () -> Unit = {},
    onWashAccountClick: () -> Unit = {},
    onWashOrderClick: () -> Unit = {},
    onWashLoginClick: () -> Unit = {},
    onLicenseClick: () -> Unit = {},
    needRefresh: Int = 0,
    bottomPadding: Dp,
    wideScreen: Boolean,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val blurBackdrop = rememberAppBlurBackdrop(viewModel.state.appBlur)

    Scaffold(
        topBar = { BlurredTopAppBar("我的", blurBackdrop, scrollBehavior) },
    ) { paddingValues ->
        PageScrollColumn(
            blurBackdrop = blurBackdrop,
            scrollBehavior = scrollBehavior,
            contentPadding = paddingValues,
            topPadding = 4.dp,
            bottomPadding = bottomPadding,
        ) {
            SectionList {
                AccountSection(viewModel, onLoginClick, onScoreClick, onAccountClick, onBillClick, onCardBagClick, onWashAccountClick, onWashOrderClick, onWashLoginClick, needRefresh)
                SettingsSection(viewModel, wideScreen, onLicenseClick)
            }
        }
    }
}

@Composable
private fun AccountSection(
    viewModel: AppViewModel,
    onLoginClick: () -> Unit,
    onScoreClick: () -> Unit,
    onAccountClick: () -> Unit,
    onBillClick: () -> Unit,
    onCardBagClick: () -> Unit,
    onWashAccountClick: () -> Unit,
    onWashOrderClick: () -> Unit,
    onWashLoginClick: () -> Unit,
    needRefresh: Int,
) {
    val account = viewModel.state.account
    val accountInfo = viewModel.state.accountInfo
    val hasApp = account.appToken.isNotEmpty()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPhone by remember { mutableStateOf(false) }
    var showScoreMenu by remember { mutableStateOf(false) }
    // 胖乖生活账户状态（用最近一次缓存初始化，掉网也能显示上次数据）
    var washLoggedIn by remember { mutableStateOf(WashFusion.isLoggedIn()) }
    var washAccount by remember { mutableStateOf<WashAccount?>(loadCachedWashAccount()) }
    var showWashAccountDialog by remember { mutableStateOf(false) }
    var showWashLogoutConfirm by remember { mutableStateOf(false) }
    var showWashPhone by remember { mutableStateOf(false) }

    LaunchedEffect(hasApp) {
        if (hasApp) viewModel.loadAccountInfo()
    }
    LaunchedEffect(washLoggedIn, needRefresh) {
        washLoggedIn = WashFusion.isLoggedIn()
        if (washLoggedIn) {
            val fresh = WashFusion.accountInfo()
            if (fresh != null) {
                washAccount = fresh
                saveCachedWashAccount(fresh)
            } else {
                // 拉不到账号信息：可能是掉网，也可能是被挤下线(token 失效)。
                // 用 verifyLogin 区分——服务端明确失效才清本地登录态；网络失败(null)回退缓存。
                val valid = WashFusion.verifyLogin()
                if (valid == false) {
                    WashFusion.logout()
                    washLoggedIn = false
                    washAccount = null
                } else {
                    // 网络失败(如掉网)时回退到缓存，避免卡片空白
                    washAccount = washAccount ?: loadCachedWashAccount()
                }
            }
        } else {
            washAccount = null
        }
    }

    // ── 胖乖生活 账号卡（与慧生活798 同款；仅「账单」键，登录风格与上方一致）──
    SmallTitle(text = "胖乖生活", insideMargin = PaddingValues(16.dp, 16.dp, 16.dp, 0.dp))
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    // 已登录点整行进入【胖乖账号管理】页；未登录点击不响应（与慧生活卡一致）
                    .clickable(enabled = washLoggedIn) { onWashAccountClick() }
                    .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val washAvatar = washAccount?.avatar?.takeIf { it.isNotBlank() }
            AccountAvatar(img = washAvatar ?: "", size = 48.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text =
                        if (washLoggedIn) {
                            washAccount?.userName?.takeIf { it.isNotBlank() } ?: "胖乖生活"
                        } else {
                            "未登录"
                        },
                    style = MiuixTheme.textStyles.title2,
                    color = MiuixTheme.colorScheme.onSurface,
                )
                val washPhone = washAccount?.phone?.takeIf { it.isNotBlank() }
                if (washLoggedIn && washPhone != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (showWashPhone) washPhone else maskPhoneMiddle4(washPhone),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                        IconButton(
                            minHeight = 24.dp,
                            minWidth = 24.dp,
                            onClick = { showWashPhone = !showWashPhone },
                        ) {
                            Icon(
                                imageVector = if (showWashPhone) MiuixIcons.Hide else MiuixIcons.Show,
                                contentDescription = if (showWashPhone) "隐藏" else "显示",
                                modifier = Modifier.size(16.dp),
                                tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                } else {
                    Text(
                        text = if (washLoggedIn) "已登录" else "未登录胖乖生活",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
            if (washLoggedIn) {
                IconButton(
                    minHeight = 35.dp,
                    minWidth = 35.dp,
                    backgroundColor = MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                    onClick = { showWashLogoutConfirm = true },
                ) {
                    Icon(
                        imageVector = MiuixIcons.Remove,
                        contentDescription = "退出登录",
                        modifier = Modifier.size(20.dp),
                        tint = MiuixTheme.colorScheme.onSurface.copy(alpha = if (isSystemInDarkTheme()) 0.7f else 0.9f),
                    )
                }
            } else {
                IconButton(
                    minHeight = 35.dp,
                    minWidth = 35.dp,
                    backgroundColor = MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                    onClick = onWashLoginClick,
                ) {
                    Icon(
                        imageVector = MiuixIcons.Import,
                        contentDescription = "登录胖乖生活",
                        modifier = Modifier.size(20.dp),
                        tint = MiuixTheme.colorScheme.onSurface.copy(alpha = if (isSystemInDarkTheme()) 0.7f else 0.9f),
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { if (washLoggedIn) onWashOrderClick() else onWashLoginClick() },
                    colors = ButtonDefaults.buttonColors(),
                ) {
                    Icon(
                        imageVector = MiuixIcons.Notes,
                        contentDescription = "账单",
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "账单")
                }
            }
        }
    }

    SmallTitle(text = "慧生活", insideMargin = PaddingValues(16.dp, 8.dp, 16.dp, 0.dp))

    // ── 慧生活798 账号卡（左：账单；右：积分[二级菜单含卡包]）──
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        // 列表非空 ⇒ 曾有账号（已登录必有条目），未登录且无账号时仅开发者模式可进
                        if (viewModel.developerMode || viewModel.state.accountList.isNotEmpty()) {
                            Modifier.clickable { onAccountClick() }
                        } else {
                            Modifier
                        },
                    ).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (accountInfo.img.isNotEmpty()) {
                AsyncImage(
                    model = accountInfo.img,
                    contentDescription = null,
                    modifier =
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MiuixTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MiuixIcons.Contacts,
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = accountInfo.name.ifEmpty { if (account.isLoggedIn) account.phone else "未登录" },
                    style = MiuixTheme.textStyles.title2,
                    color = MiuixTheme.colorScheme.onSurface,
                )
                if (!account.isLoggedIn && accountInfo.pn.isEmpty()) {
                    Text(
                        text = "未登录慧生活798",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                if (accountInfo.pn.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (showPhone) accountInfo.pn else maskPhoneMiddle4(accountInfo.pn),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                        IconButton(
                            minHeight = 24.dp,
                            minWidth = 24.dp,
                            onClick = { showPhone = !showPhone },
                        ) {
                            Icon(
                                imageVector = if (showPhone) MiuixIcons.Hide else MiuixIcons.Show,
                                contentDescription = if (showPhone) "隐藏" else "显示",
                                modifier = Modifier.size(16.dp),
                                tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
            }
            if (hasApp) {
                IconButton(
                    minHeight = 35.dp,
                    minWidth = 35.dp,
                    backgroundColor = MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                    onClick = { showLogoutDialog = true },
                ) {
                    Icon(
                        imageVector = MiuixIcons.Remove,
                        contentDescription = "退出登录",
                        modifier = Modifier.size(20.dp),
                        tint = MiuixTheme.colorScheme.onSurface.copy(alpha = if (isSystemInDarkTheme()) 0.7f else 0.9f),
                    )
                }
            } else {
                IconButton(
                    minHeight = 35.dp,
                    minWidth = 35.dp,
                    backgroundColor = MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                    onClick = { onLoginClick() },
                ) {
                    Icon(
                        imageVector = MiuixIcons.Import,
                        contentDescription = "登录",
                        modifier = Modifier.size(20.dp),
                        tint = MiuixTheme.colorScheme.onSurface.copy(alpha = if (isSystemInDarkTheme()) 0.7f else 0.9f),
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { if (account.isLoggedIn) onBillClick() else onLoginClick() },
                    colors = ButtonDefaults.buttonColors(),
                ) {
                    Icon(
                        imageVector = MiuixIcons.Notes,
                        contentDescription = "账单",
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "账单")
                }
                // 积分入口：点击直接进入积分页（卡包已移至管理账号二级菜单）
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { if (account.isLoggedIn) onScoreClick() else onLoginClick() },
                    colors = ButtonDefaults.buttonColors(),
                ) {
                    Icon(
                        imageVector = MiuixIcons.Create,
                        contentDescription = "积分",
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "积分")
                }
            }
        }
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "退出登录",
            message = "确定要退出登录吗？",
            appBlur = viewModel.state.appBlur,
            confirmText = "退出",
            destructive = true,
            onConfirm = {
                viewModel.logout()
                showLogoutDialog = false
            },
            onDismiss = { showLogoutDialog = false },
        )
    }

    if (showWashLogoutConfirm) {
        ConfirmDialog(
            title = "退出登录",
            message = "确定要退出胖乖生活账号吗？",
            appBlur = viewModel.state.appBlur,
            confirmText = "退出",
            destructive = true,
            onConfirm = {
                WashFusion.logout()
                showWashLogoutConfirm = false
                washLoggedIn = WashFusion.isLoggedIn()
                washAccount = null
                NeedRefreshKey.bump()
            },
            onDismiss = { showWashLogoutConfirm = false },
        )
    }

    if (showWashAccountDialog) {
        WashAccountDialog(
            appBlur = viewModel.state.appBlur,
            onDismiss = {
                showWashAccountDialog = false
                washLoggedIn = WashFusion.isLoggedIn()
                NeedRefreshKey.bump()
            },
            onCardBagClick = {
                showWashAccountDialog = false
                onCardBagClick()
            },
        )
    }

}

/** 账号登录/登出后递增，用于让「我的」页账号栏感知并刷新（尤其胖乖生活登录态）。 */
object NeedRefreshKey {
    var revision by mutableStateOf(0)
        private set

    fun bump() {
        revision++
    }
}

private fun maskPhoneMiddle4(phone: String): String {
    if (phone.length < 7) return phone
    val start = (phone.length - 4) / 2
    return phone.substring(0, start) + "****" + phone.substring(start + 4)
}

// ── 胖乖账户本地缓存：网络失败/掉网时仍能展示上次账户信息 ──
private const val WASH_CACHE_SEP = "\u0001"

private fun saveCachedWashAccount(acc: WashAccount) {
    runCatching {
        val parts = listOf(
            acc.phone,
            acc.balance,
            acc.userName ?: "",
            if (acc.hasVip) "1" else "0",
            acc.userId,
            acc.avatar,
        )
        AppStorage.instance.saveString(StorageKeys.WASH_ACCOUNT, parts.joinToString(WASH_CACHE_SEP))
    }
}

private fun loadCachedWashAccount(): WashAccount? {
    return runCatching {
        val raw = AppStorage.instance.getString(StorageKeys.WASH_ACCOUNT) ?: return null
        if (raw.isBlank()) return null
        val p = raw.split(WASH_CACHE_SEP)
        if (p.size < 6) return null
        WashAccount(
            phone = p[0],
            balance = p[1],
            userName = p[2].ifBlank { null },
            hasVip = p[3] == "1",
            userId = p[4],
            avatar = p[5],
        )
    }.getOrNull()
}