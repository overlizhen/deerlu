package com.deerlu.app.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.deerlu.app.AppLifecycle
import com.deerlu.app.data.viewmodel.AppViewModel
import com.deerlu.app.fusion.WashAccount
import com.deerlu.app.fusion.WashFusion
import com.deerlu.app.showToast
import kotlinx.coroutines.launch
import com.deerlu.app.ui.page.account.AccountPage
import com.deerlu.app.ui.page.bill.BillDetailPage
import com.deerlu.app.ui.page.bill.BillPage
import com.deerlu.app.ui.page.device.DeviceAddPage
import com.deerlu.app.ui.page.device.DeviceDetailPage
import com.deerlu.app.ui.page.device.QrScannerPage
import com.deerlu.app.ui.page.home.HomePage
import com.deerlu.app.ui.page.license.LicensePage
import com.deerlu.app.ui.page.login.LoginMethodPage
import com.deerlu.app.ui.page.login.LoginPage
import com.deerlu.app.ui.page.login.WashLoginPage
import com.deerlu.app.ui.page.login.TokenLoginPage
import com.deerlu.app.ui.page.me.CardBagPage
import com.deerlu.app.ui.page.me.MePage
import com.deerlu.app.ui.page.score.ScorePage
import com.deerlu.app.ui.page.tasks.TasksPage
import com.deerlu.app.ui.theme.appBarBlur
import com.deerlu.app.ui.theme.blurAppBarColor
import com.deerlu.app.ui.theme.captureForBlur
import com.deerlu.app.ui.theme.rememberAppBlurBackdrop
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.basic.rememberNavigationRailState
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.icon.extended.Home
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.extended.Scan
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import top.yukonga.miuix.kmp.nav.runtime.NavChange
import top.yukonga.miuix.kmp.nav.transition.NavGesture
import top.yukonga.miuix.kmp.nav.transition.NavMotion
import top.yukonga.miuix.kmp.nav.transition.NavRole
import top.yukonga.miuix.kmp.nav.transition.NavSettle
import top.yukonga.miuix.kmp.nav.transition.NavSettleSpec
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.navGraphicsTransition
import top.yukonga.miuix.kmp.theme.MiuixTheme

// 主 pager 的页序：首页 / 扫码 / 任务 / 我的 —— 底栏第 2 项「扫码」直接就是相机页，不再压详情路由
private const val SCAN_PAGE = 1

private val tabs =
    listOf(
        NavigationItem("首页", MiuixIcons.Home),
        NavigationItem("扫码", MiuixIcons.Scan),
        NavigationItem("任务", MiuixIcons.ListView),
        NavigationItem("我的", MiuixIcons.Contacts),
    )

// 宽屏阈值：达到该宽度时改用 NavigationRail 侧边导航
private val WIDE_SCREEN_MIN_WIDTH = 600.dp

// 宽屏二级页面动效：从中心放大进入、缩小退出
private val WideScaleTransition: NavTransition =
    navGraphicsTransition(
        opaqueDepth = 2f,
        motion =
            NavMotion(
                commit = NavSettleSpec.Tween(200, FastOutSlowInEasing),
                cancel = NavSettleSpec.Tween(200, FastOutSlowInEasing),
                programmatic = NavSettleSpec.Tween(200, FastOutSlowInEasing),
            ),
    ) { scope ->
        val depth = scope.relativeDepth
        if (depth <= 0f) {
            val progress = (-depth).coerceIn(0f, 1f)
            val scale = 1f - 0.12f * progress
            scaleX = scale
            scaleY = scale
            alpha = 1f - 0.2f * progress
        }
    }

// 跳过条件：MultiPop 扫出，或从添加页进入详情后的手势预览
private fun shouldSkipDeviceAdd(
    scope: NavTransitionScope,
    skipArmed: Boolean,
): Boolean = scope.change is NavChange.MultiPop || (skipArmed && scope.gesture != null)

// 跳过时覆盖层深度前移一层(d-1)使揭示页跟手；仅 depth>0 生效
private class SkippedDepthScope(
    private val delegate: NavTransitionScope,
    private val skipping: () -> Boolean,
) : NavTransitionScope {
    override val relativeDepth: Float
        get() {
            val raw = delegate.relativeDepth
            return if (raw > 0f && skipping()) (raw - 1f).coerceAtLeast(0f) else raw
        }

    override val role: NavRole get() = delegate.role

    override val change: NavChange get() = delegate.change

    override val gesture: NavGesture? get() = delegate.gesture

    override val settle: NavSettle? get() = delegate.settle

    override val layoutSize: IntSize get() = delegate.layoutSize

    override val layoutDirection: LayoutDirection get() = delegate.layoutDirection

    override val density: Density get() = delegate.density
}

// DeviceAdd 路由：跳过时前移深度 + scrim 归零；opaqueDepth=2 保证 Home 在 depth 2 不被窗口裁掉
private fun NavTransition.withDeviceAddSkip(isSkipping: (NavTransitionScope) -> Boolean): NavTransition =
    object : NavTransition {
        private val base = this@withDeviceAddSkip

        override fun Modifier.transformEntry(scope: NavTransitionScope): Modifier {
            val modifier = this
            val shifted = SkippedDepthScope(scope) { isSkipping(scope) }
            return with(base) { modifier.transformEntry(shifted) }
        }

        override val opaqueDepth: Float = 2f

        override val dismissDirection: NavSwipeDirection get() = base.dismissDirection

        override val motion: NavMotion get() = base.motion

        override fun scrimFraction(scope: NavTransitionScope): Float = if (isSkipping(scope)) 0f else base.scrimFraction(scope)
    }

@Composable
private fun NavBarContent(
    floatingNav: Boolean,
    navBarBackdrop: LayerBackdrop?,
    pagerState: PagerState,
    selectedPage: Int,
    onSelect: (Int) -> Unit,
    onScan: () -> Unit = {},
) {
    val blurActive = navBarBackdrop != null
    // 悬浮底栏：AGSL RuntimeShader 液态玻璃胶囊（API33+），不支持时回退半透明描边
    if (floatingNav) {
        val containerColor = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)
        val accent = MiuixTheme.colorScheme.primary
        val inactive = MiuixTheme.colorScheme.onSurfaceVariantActions
        IosFloatingTabBar(
            containerColor = containerColor,
            accent = accent,
            inactive = inactive,
            selectedIndex = selectedPage,
            onSelect = onSelect,
            onScan = null,
            blurBackdrop = if (blurActive) navBarBackdrop else null,
        )
        return
    }
    NavigationBar(
        color = blurAppBarColor(navBarBackdrop),
        modifier = Modifier.appBarBlur(navBarBackdrop),
    ) {
        tabs.forEachIndexed { index, tab ->
            NavigationBarItem(
                selected = selectedPage == index,
                onClick = { onSelect(index) },
                icon = tab.icon,
                label = tab.label,
            )
        }
    }
}

/**
 * 悬浮标签栏：液态玻璃胶囊（AGSL 圆角 SDF + 边缘折射/菲涅耳/顶部镜面高光）+ FlClash 风格弹簧镜头/按压吸附。
 * 左右各留 40dp、底部 12dp；玻璃层叠 miuix textureBlur 做真实背景模糊。
 */
@Composable
private fun IosFloatingTabBar(
    containerColor: Color,
    accent: Color,
    inactive: Color,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onScan: (() -> Unit)?,
    blurBackdrop: LayerBackdrop?,
) {
    val dockItems =
        remember(tabs) {
            tabs.map { com.deerlu.app.ui.component.LiquidGlassDockItem(it.label, it.icon) }
        }
    com.deerlu.app.ui.component.LiquidGlassDock(
        items = dockItems,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        accent = accent,
        inactive = inactive,
        onScan = onScan,
        backdrop = blurBackdrop,
        modifier =
            Modifier
                .padding(horizontal = 40.dp)
                // 底部留白 = 12dp 视觉间距 + 系统导航栏(三键/手势)高度，避免胶囊被虚拟导航栏压住
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                .padding(bottom = 12.dp),
    )
}

@Composable
private fun HomePagerContent(
    viewModel: AppViewModel,
    pagerState: PagerState,
    navigate: (Page) -> Unit,
    bottomPadding: Dp,
    blurBackdrop: LayerBackdrop?,
    wideScreen: Boolean,
    camMountPage: Int,
) {
    val pagerModifier =
        Modifier
            .fillMaxSize()
            .captureForBlur(blurBackdrop)
    val scope = rememberCoroutineScope()
    val backToHome: () -> Unit = { scope.launch { pagerState.animateScrollToPage(0) } }
    // 扫码结果分流：NQT → 洗衣机商品详情；其他 → 热水器设备解析；处理完回首页
    val onScanResult: (String) -> Unit = { raw ->
        val nqt = extractNqt(raw)
        if (nqt != null) {
            // 洗衣机码：未登录胖乖生活时先提示并引导登录（与慧生活未登录一致），不报「解析失败」
            if (!WashFusion.isLoggedIn()) {
                showToast("请先登录胖乖生活")
                navigate(Page.WashLogin)
            } else {
                scope.launch {
                    val goodsId = WashFusion.resolveGoodsIdFromNqt(nqt)
                    if (goodsId != null) {
                        runCatching { WashFusion.prefetchGoodsDetail(goodsId.toIntOrNull() ?: -1) }
                        navigate(Page.WashGoods(goodsId.toIntOrNull() ?: -1))
                    } else {
                        // 拿不到 goodsId 多因登录态失效：引导重新登录，而非报「解析失败」
                        showToast("请先登录胖乖生活")
                        navigate(Page.WashLogin)
                    }
                }
            }
        } else {
            // 热水器/设备二维码：未登录慧生活先提示并引导登录
            if (!viewModel.state.account.hasAnyToken) {
                showToast("请先登录慧生活")
                navigate(Page.LoginMethod)
            } else {
                viewModel.submitScannedRaw(raw)
            }
        }
        backToHome()
    }
    val pageContent: @Composable (Int) -> Unit = { page ->
        HomePagerPage(
            viewModel = viewModel,
            page = page,
            navigate = navigate,
            bottomPadding = bottomPadding,
            wideScreen = wideScreen,
            // 用「目标页 selectedPage」而不是 currentPage：点底栏的瞬间就挂相机开始预热，
            // 滑动动画期间相机已就绪，落到扫码页时直接有画面，不再先黑一帧
            isActive = page == camMountPage,
            onScanBack = backToHome,
            onScanResult = onScanResult,
        )
    }
    // 扫码页开着相机，横滑容易误触发翻页，这一页禁掉 pager 手势（底栏照常可切）
    val scrollEnabled = pagerState.currentPage != SCAN_PAGE
    if (wideScreen) {
        VerticalPager(
            state = pagerState,
            userScrollEnabled = scrollEnabled,
            beyondViewportPageCount = 1,
            modifier = pagerModifier,
        ) { page -> pageContent(page) }
    } else {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = scrollEnabled,
            beyondViewportPageCount = 1,
            modifier = pagerModifier,
        ) { page -> pageContent(page) }
    }
}

@Composable
private fun HomePagerPage(
    viewModel: AppViewModel,
    page: Int,
    navigate: (Page) -> Unit,
    bottomPadding: Dp,
    wideScreen: Boolean,
    isActive: Boolean,
    onScanBack: () -> Unit,
    onScanResult: (String) -> Unit,
) {
    when (page) {
        0 -> {
            HomePage(
                viewModel = viewModel,
                onDeviceAddClick = { navigate(Page.DeviceAdd()) },
                onDeviceClick = { navigate(Page.DeviceDetail(it)) },
                onWashGoodsClick = {
                    // 点击即预取详情，详情页打开时命中缓存直接显示，不再转圈
                    runCatching { WashFusion.prefetchGoodsDetail(it) }
                    navigate(Page.WashGoods(it))
                },
                onSpendingClick = { navigate(Page.BillCombined) },
                bottomPadding = bottomPadding,
            )
        }

        1 -> {
            // 扫码页就在 pager 里，底栏选中即扫；只有它是当前页时才挂相机，离开即解绑
            if (isActive) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            // 先铺表面色再留底栏内边距，避免底栏上方露出背景色形成灰带/画面割裂
                            .background(MiuixTheme.colorScheme.surface)
                            .padding(bottom = bottomPadding),
                ) {
                    QrScannerPage(onBack = onScanBack, onResult = onScanResult)
                }
            } else {
                Box(modifier = Modifier.fillMaxSize().background(MiuixTheme.colorScheme.surface))
            }
        }

        2 -> {
            TasksPage(
                viewModel = viewModel,
                onLoginClick = { navigate(Page.Login()) },
                bottomPadding = bottomPadding,
            )
        }

        3 -> {
            MePage(
                viewModel = viewModel,
                onLoginClick = {
                    com.deerlu.app.ui.page.me.NeedRefreshKey.bump()
                    navigate(Page.LoginMethod)
                },
                needRefresh = com.deerlu.app.ui.page.me.NeedRefreshKey.revision,
                onScoreClick = { navigate(Page.Score) },
                onAccountClick = { navigate(Page.Account) },
                onBillClick = { navigate(Page.Bill) },
                onCardBagClick = { navigate(Page.CardBag) },
                onWashAccountClick = { navigate(Page.WashAccount) },
                onWashOrderClick = { navigate(Page.WashOrder) },
                onWashLoginClick = { navigate(Page.WashLogin) },
                onLicenseClick = { navigate(Page.License) },
                bottomPadding = bottomPadding,
                wideScreen = wideScreen,
            )
        }
    }
}

@Composable
private fun NavEntry(
    interceptPredictiveBack: Boolean,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val state = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = state,
        isBackEnabled = interceptPredictiveBack,
        onBackCompleted = onBack,
    )
    content()
}

@Composable
fun MainScaffold(viewModel: AppViewModel) {
    val navBackStack = rememberNavBackStack<Page>(Page.Home)

    // 增删查用 MutableList 视图，避免 IDE 在 commonMain 解析 SnapshotStateList（Android 实现 Parcelable）
    val backStack: MutableList<NavKey> = navBackStack
    val floatingNav = viewModel.state.floatingNav
    // 系统导航栏(三键/手势)底部高度：内容留白需把它算进去，避免被底栏/导航栏遮挡
    val navBarBottom = with(LocalDensity.current) {
        WindowInsets.navigationBars.getBottom(this).toDp()
    }
    val appIsDark =
        when (viewModel.state.themeMode) {
            com.deerlu.app.data.model.ThemeMode.Light -> false
            com.deerlu.app.data.model.ThemeMode.Dark -> true
            com.deerlu.app.data.model.ThemeMode.System -> isSystemInDarkTheme()
        }
    // 已从添加页压入详情：本次返回（含手势预览）跳过添加页
    val skipDeviceAdd = rememberSaveable { mutableStateOf(false) }


    val onBack: () -> Unit =
        remember(backStack) {
            {
                val skipAdd =
                    backStack.size >= 2 &&
                        backStack.last() is Page.DeviceDetail &&
                        backStack[backStack.lastIndex - 1] == Page.DeviceAdd()
                backStack.removeLastOrNull()
                if (skipAdd) {
                    backStack.removeLastOrNull()
                }
            }
        }

    // 防止连点重复压入相同路由（Navigation 3 不允许重复 key）
    val navigate: (Page) -> Unit =
        remember(backStack) {
            { page ->
                if (page is Page.DeviceAdd) skipDeviceAdd.value = false
                if (backStack.lastOrNull() != page) backStack.add(page)
            }
        }

    val clearToRoot: () -> Unit =
        remember(backStack) {
            { while (backStack.size > 1) backStack.removeLastOrNull() }
        }

    // 预测性返回动画已改为按系统能力自动启用（见 Platform.supportsPredictiveBack），不再提供开关，
    // 且不再用手动拦截替换系统预测性返回，实现真正的「滑动前预览」。backStack==1 时的 Tab 归位仍单独处理。
    val interceptPredictiveBack = false

    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()
    val mainPagerState = rememberMainPagerState(pagerState, coroutineScope)
    val navBarBackdrop = rememberAppBlurBackdrop(viewModel.state.appBlur)
    val navRailState = rememberNavigationRailState()

    // 扫码/NFC 解析完成：自动收藏，清栈回首页并打开对应设备详情页
    val scannedDeviceId = viewModel.scannedDeviceId
    LaunchedEffect(scannedDeviceId) {
        if (scannedDeviceId == null) return@LaunchedEffect
        viewModel.consumeScannedDeviceId()
        viewModel.addDevice(scannedDeviceId)
        clearToRoot()
        mainPagerState.animateToPage(0)
        navigate(Page.DeviceDetail(scannedDeviceId))
    }

    // 主动校验登录态：启动后一次 + 每次回到前台一次，避免被挤下线后仍因本地缓存显示已登录。
    LaunchedEffect(Unit) { viewModel.verifySessionValidity() }
    LaunchedEffect(AppLifecycle.resumeCount) { viewModel.verifySessionValidity() }
    LaunchedEffect(Unit) { viewModel.verifyWashSession() }
    LaunchedEffect(AppLifecycle.resumeCount) { viewModel.verifyWashSession() }
    LaunchedEffect(Unit) { viewModel.syncWasherCountdown() }
    LaunchedEffect(AppLifecycle.resumeCount) { viewModel.syncWasherCountdown() }

    // 平台 Intent/快捷方式/通知触发的导航与操作
    AppIntentEffects(
        viewModel = viewModel,
        mainPagerState = mainPagerState,
        navigate = navigate,
        clearToRoot = clearToRoot,
    )

    LaunchedEffect(pagerState.currentPage) {
        mainPagerState.syncPage()
        when (pagerState.currentPage) {
            0 -> {
                viewModel.loadDeviceInfo()
                viewModel.loadScoreInfo()
                viewModel.loadSpendingStats()
            }

            2 -> {
                viewModel.loadMissions()
            }

            3 -> {
                viewModel.loadAccountInfo()
            }
        }
    }

    // 回到上一层：在非首个 Tab 时先回到首个 Tab
    val isPagerBackHandlerEnabled by remember {
        androidx.compose.runtime.derivedStateOf {
            backStack.size == 1 && mainPagerState.selectedPage != 0
        }
    }
    val pagerBackEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = pagerBackEventState,
        isBackEnabled = isPagerBackHandlerEnabled,
        onBackCompleted = { mainPagerState.animateToPage(0) },
    )

    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.background),
    ) {
        val wideScreen = maxWidth >= WIDE_SCREEN_MIN_WIDTH
        val wideCornerRadius = rememberNavSystemCornerRadius()
        val detailTransition = if (wideScreen) WideScaleTransition else null
        val deviceAddTransition =
            remember(detailTransition) {
                (detailTransition ?: NavTransitions.MiuixDefault)
                    .withDeviceAddSkip { scope -> shouldSkipDeviceAdd(scope, skipDeviceAdd.value) }
            }
        NavDisplay(
            backStack = navBackStack,
            onBack = onBack,
            transition = NavTransitions.MiuixDefault,
            effects =
                NavDisplayEffects(
                    // 仅宽屏启用圆角裁切动画；手机端关闭，避免进入二级页时顶部圆角在浅色下“闪一下再合并”
                    enableCornerClip = wideScreen,
                    cornerClipRadius = wideCornerRadius,
                    cornerClipMode = if (wideScreen) NavCornerClipMode.All else NavCornerClipMode.Leading,
                    dimAmount = if (wideScreen) 0.5f else 0f,
                    backdropColor = MiuixTheme.colorScheme.background,
                    blockInputDuringTransition = false,
                ),
        ) {
            entry<Page.Home> {
                NavEntry(interceptPredictiveBack, onBack) {
                    if (wideScreen) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NavigationRail(state = navRailState, showDivider = false) {
                                tabs.forEachIndexed { index, tab ->
                                    NavigationRailItem(
                                        selected = pagerState.currentPage == index,
                                        onClick = { mainPagerState.animateToPage(index) },
                                        icon = tab.icon,
                                        label = tab.label,
                                    )
                                }
                            }
                            VerticalDivider(
                                modifier =
                                    Modifier
                                        .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top)),
                            )
                            HomePagerContent(
                                viewModel = viewModel,
                                pagerState = pagerState,
                                navigate = navigate,
                                bottomPadding = 16.dp,
                                blurBackdrop = null,
                                wideScreen = true,
                                camMountPage = mainPagerState.selectedPage,
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            HomePagerContent(
                                viewModel = viewModel,
                                pagerState = pagerState,
                                navigate = navigate,
                                // 悬浮玻璃底栏高 62dp + 底部留白 12dp，再留一点余量，内容才不会被压在底栏下
                                bottomPadding = (if (floatingNav) 104.dp else 80.dp) + navBarBottom,
                                blurBackdrop = navBarBackdrop,
                                wideScreen = false,
                                camMountPage = mainPagerState.selectedPage,
                            )
                            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                                NavBarContent(
                                    floatingNav = floatingNav,
                                    // 扫码页的相机只是中部一小块(取景卡)，底栏背后是纯 surface 背景，
                                    // 模糊采样的是底栏那块区域，不会采到相机 Surface，所以底栏始终保留毛玻璃。
                                    navBarBackdrop = navBarBackdrop,
                                    // 用「目标页」而不是 currentPage：程序化跳页时 currentPage 会逐页跳变，
                                    // 镜头会被这串中间值拽着逐格弹，表现就是「跨过扫码键就跳」
                                    pagerState = pagerState,
                                    selectedPage = mainPagerState.selectedPage,
                                    onSelect = { mainPagerState.animateToPage(it) },
                                )
                            }
                        }
                    }
                }
            }
            entry<Page.Login>(transition = detailTransition) { key ->
                NavEntry(interceptPredictiveBack, onBack) {
                    LoginPage(
                        viewModel = viewModel,
                        switchAccount = key.switchAccount,
                        prefillPhone = key.prefillPhone,
                        onBack = onBack,
                    )
                }
            }
            entry<Page.LoginMethod>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    LoginMethodPage(
                        viewModel = viewModel,
                        onPhoneLogin = { navigate(Page.Login(switchAccount = true)) },
                        onCredentialLogin = { navigate(Page.TokenLogin()) },
                        onBack = onBack,
                    )
                }
            }
            entry<Page.WashLogin>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    WashLoginPage(
                        appBlur = viewModel.state.appBlur,
                        onBack = onBack,
                        onLoggedIn = {
                            com.deerlu.app.ui.page.me.NeedRefreshKey.bump()
                            onBack()
                        },
                    )
                }
            }
            entry<Page.TokenLogin>(transition = detailTransition) { key ->
                NavEntry(interceptPredictiveBack, onBack) {
                    TokenLoginPage(
                        viewModel = viewModel,
                        initialAppToken = key.initialAppToken,
                        onBack = onBack,
                    )
                }
            }
            entry<Page.Score>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    ScorePage(
                        viewModel = viewModel,
                        onBack = onBack,
                    )
                }
            }
            entry<Page.Account>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    AccountPage(
                        viewModel = viewModel,
                        onBack = onBack,
                        onLoginClick = { navigate(Page.LoginMethod) },
                        onCardBagClick = { navigate(Page.CardBag) },
                    )
                }
            }
            entry<Page.Bill>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    BillPage(
                        viewModel = viewModel,
                        onBack = onBack,
                        onRecordClick = { navigate(Page.BillDetail(it)) },
                    )
                }
            }
            entry<Page.BillCombined>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    com.deerlu.app.ui.page.bill.CombinedBillsPage(
                        viewModel = viewModel,
                        onBack = onBack,
                        onOrderClick = { navigate(Page.WashOrderDetail(it)) },
                        onRecordClick = { navigate(Page.BillDetail(it)) },
                    )
                }
            }
            entry<Page.BillDetail>(transition = detailTransition) { key ->
                NavEntry(interceptPredictiveBack, onBack) {
                    BillDetailPage(
                        viewModel = viewModel,
                        billId = key.billId,
                        onBack = onBack,
                    )
                }
            }
            entry<Page.DeviceAdd>(transition = deviceAddTransition) { key ->
                NavEntry(interceptPredictiveBack, onBack) {
                    val scope = LocalNavTransitionScope.current
                    Box(
                        Modifier.graphicsLayer {
                            if (shouldSkipDeviceAdd(scope, skipDeviceAdd.value)) {
                                alpha = 0f
                                translationX = scope.layoutSize.width.toFloat()
                            }
                        },
                    ) {
                        DeviceAddPage(
                            viewModel = viewModel,
                            prefillId = key.prefillId,
                            onBack = onBack,
                            onNavigateToDevice = { id ->
                                // 压入详情以保留进入动画；跳过添加页见 onBack 与视觉层
                                skipDeviceAdd.value = true
                                navigate(Page.DeviceDetail(id))
                            },
                        )
                    }
                }
            }
            entry<Page.DeviceScan>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    QrScannerPage(
                        onBack = onBack,
                        onResult = { raw ->
                            if (!viewModel.state.account.hasAnyToken) {
                                showToast("请先登录慧生活")
                                navigate(Page.LoginMethod)
                            } else {
                                viewModel.submitScannedRaw(raw)
                            }
                            onBack()
                        },
                    )
                }
            }
            entry<Page.CardBag>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    CardBagPage(
                        viewModel = viewModel,
                        onScannerRequest = { navigate(Page.CardScan) },
                        onBack = onBack,
                    )
                }
            }
            entry<Page.CardScan>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    QrScannerPage(
                        onBack = onBack,
                        onResult = { raw ->
                            viewModel.submitCardScannedRaw(raw)
                            onBack()
                        },
                    )
                }
            }
            entry<Page.DeviceDetail>(transition = detailTransition) { key ->
                val closeDetail: () -> Unit = {
                    viewModel.onDeviceDetailClosed(key.deviceId)
                    onBack()
                }
                NavEntry(interceptPredictiveBack, closeDetail) {
                    DeviceDetailPage(
                        viewModel = viewModel,
                        deviceId = key.deviceId,
                        onBack = closeDetail,
                    )
                }
            }
            entry<Page.WashGoods>(transition = detailTransition) { key ->
                NavEntry(interceptPredictiveBack, onBack) {
                    val washKey = "wash_goods_${key.goodsId}"
                    var showAlias by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                    var showNote by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                    var aliasVer by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
                    com.deerlu.app.ui.page.wash.WashGoodsDetailPage(
                        goodsId = key.goodsId,
                        onBack = onBack,
                        isDark = appIsDark,
                        alias = androidx.compose.runtime.remember(aliasVer) { viewModel.deviceAlias(washKey) },
                        note = androidx.compose.runtime.remember(aliasVer) { viewModel.deviceNote(washKey) },
                        onEditAlias = { showAlias = true },
                        onEditNote = { showNote = true },
                    )
                    if (showAlias) {
                        com.deerlu.app.ui.page.device.DeviceAliasEditDialog(
                            deviceId = washKey,
                            initialText = viewModel.deviceAlias(washKey),
                            appBlur = viewModel.state.appBlur,
                            onDismiss = { showAlias = false },
                            onConfirm = { text ->
                                viewModel.updateDeviceAlias(washKey, text)
                                showAlias = false
                                aliasVer++
                            },
                        )
                    }
                    if (showNote) {
                        com.deerlu.app.ui.page.device.DeviceNoteEditDialog(
                            deviceId = washKey,
                            initialText = viewModel.deviceNote(washKey),
                            appBlur = viewModel.state.appBlur,
                            onDismiss = { showNote = false },
                            onConfirm = { text ->
                                viewModel.updateDeviceNote(washKey, text)
                                showNote = false
                                aliasVer++
                            },
                        )
                    }
                }
            }
            entry<Page.WashAccount>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    com.deerlu.app.ui.page.me.WashAccountPage(
                        appBlur = viewModel.state.appBlur,
                        onBack = onBack,
                        onWashLoginClick = { navigate(Page.WashLogin) },
                        needRefresh = com.deerlu.app.ui.page.me.NeedRefreshKey.revision,
                    )
                }
            }
            entry<Page.WashOrder>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    com.deerlu.app.ui.page.wash.WashOrdersPage(
                        appBlur = viewModel.state.appBlur,
                        onBack = onBack,
                        onOrderClick = { navigate(Page.WashOrderDetail(it)) },
                    )
                }
            }
            entry<Page.WashOrderDetail>(transition = detailTransition) { key ->
                NavEntry(interceptPredictiveBack, onBack) {
                    com.deerlu.app.ui.page.wash.WashOrderDetailPage(
                        appBlur = viewModel.state.appBlur,
                        orderId = key.orderId,
                        onBack = onBack,
                    )
                }
            }
            entry<Page.License>(transition = detailTransition) {
                NavEntry(interceptPredictiveBack, onBack) {
                    LicensePage(
                        viewModel = viewModel,
                        onBack = onBack,
                    )
                }
            }

        }
    }
}

/**
 * 从扫码原文中提取洗衣机（胖乖生活）的 NQT 参数。
 * 洗衣机码形如 https://.../?NQT=xxx ；热水器设备码不含 NQT 返回 null，交回 ilife 设备解析。
 */
private fun extractNqt(raw: String): String? {
    Regex("[?&]NQT=([^&]+)").find(raw)?.let { return it.groupValues[1].ifEmpty { null } }
    val trimmed = raw.trim()
    if (trimmed.contains("NQT", ignoreCase = true)) {
        val idx = trimmed.indexOf("NQT", ignoreCase = true)
        val after = trimmed.substring(idx + 3).trimStart('=', ':')
        val v = after.takeWhile { it != '&' && !it.isWhitespace() }
        if (v.isNotEmpty()) return v
    }
    return null
}