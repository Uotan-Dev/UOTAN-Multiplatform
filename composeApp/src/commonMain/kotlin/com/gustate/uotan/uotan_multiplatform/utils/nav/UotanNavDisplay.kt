package com.gustate.uotan.uotan_multiplatform.utils.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.ui.NavDisplay
import com.gustate.uotan.uotan_multiplatform.AppModeViewModel
import com.gustate.uotan.uotan_multiplatform.admin.AdminScreen
import com.gustate.uotan.uotan_multiplatform.admin.AdminViewModel
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation
import com.gustate.uotan.uotan_multiplatform.main.MainScreen
import com.gustate.uotan.uotan_multiplatform.message.MessageScreen
import com.gustate.uotan.uotan_multiplatform.message.MessageViewModel
import com.gustate.uotan.uotan_multiplatform.post.PostScreen
import com.gustate.uotan.uotan_multiplatform.post.PostViewModel
import com.gustate.uotan.uotan_multiplatform.resource.detail.ResourceDetailScreen
import com.gustate.uotan.uotan_multiplatform.resource.detail.ResourceDetailViewModel
import com.gustate.uotan.uotan_multiplatform.resource.publish.ResourcePublishScreen
import com.gustate.uotan.uotan_multiplatform.resource.publish.ResourcePublishViewModel
import com.gustate.uotan.uotan_multiplatform.search.SearchScreen
import com.gustate.uotan.uotan_multiplatform.search.SearchViewModel
import com.gustate.uotan.uotan_multiplatform.section.detail.SectionDetailScreen
import com.gustate.uotan.uotan_multiplatform.setting.SettingScreen
import com.gustate.uotan.uotan_multiplatform.setting.SettingType
import com.gustate.uotan.uotan_multiplatform.setting.SettingViewModel
import com.gustate.uotan.uotan_multiplatform.setting.about.AboutScreen
import com.gustate.uotan.uotan_multiplatform.setting.account.AccountScreen
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingsManager
import com.gustate.uotan.uotan_multiplatform.setting.domain.DomainScreen
import com.gustate.uotan.uotan_multiplatform.setting.policy.AgreementPolicyScreen
import com.gustate.uotan.uotan_multiplatform.setting.policy.PrivacyPage
import com.gustate.uotan.uotan_multiplatform.setting.theme.ThemeScreen
import com.gustate.uotan.uotan_multiplatform.setting.updater.UpdaterScreen
import com.gustate.uotan.uotan_multiplatform.setting.updater.createUpdaterViewModel
import com.gustate.uotan.uotan_multiplatform.startup.login.LoginPage
import com.gustate.uotan.uotan_multiplatform.startup.login.LoginViewModel
import com.gustate.uotan.uotan_multiplatform.startup.login.TwoStepPage
import com.gustate.uotan.uotan_multiplatform.startup.welcome.WelcomePage
import com.gustate.uotan.uotan_multiplatform.thread.detail.ThreadDetailScreen
import com.gustate.uotan.uotan_multiplatform.thread.detail.ThreadDetailViewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.NavigationItem
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.LocalImmersiveScrollState
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationScaffold
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationSuiteScaffoldDefaults
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationSuiteScaffoldValue
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.isNavigationBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.rememberImmersiveScrollState
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.rememberNavigationSuiteScaffoldState
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * UOTAN 全局导航与自适应分栏容器
 * @param modifier 外部修饰符
 * @param settingsManager 主题与偏好设置管理器
 * @param navBackStack 全局导航返回栈
 */
@Composable
fun UotanNavDisplay(
    modifier: Modifier,
    settingsManager: SettingsManager,
    navBackStack: UotanNavBackStack
) {
    val hostViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current)
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val navigationSuiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(
        adaptiveInfo = adaptiveInfo
    )
    val isNavigationBar = navigationSuiteType.isNavigationBar
    val mainTabs = MainNavigation.entries
    // 使用 State 对象传进 NavEntry, 防止 Nav3 缓存 entry 后把普通 Int 值拍死成旧快照
    val selectedTabIndexState = rememberSaveable { mutableIntStateOf(value = 0) }
    val selectedTabIndex by selectedTabIndexState

    // 决定全局导航栏显隐与双栏锚点态: 首页在手机沉浸下滑时联动隐藏底栏, 宽屏侧栏保持常驻避免触发瀑布流重排
    val immersiveScrollState = rememberImmersiveScrollState()
    val currentDestination = navBackStack.lastOrNull()
    val hasDetailOnTop = currentDestination is UotanNavDestination.ThreadDetail ||
        currentDestination is UotanNavDestination.ResourceDetail
    val paneSceneController = rememberUotanPaneSceneController(
        hasDetailOnTop = hasDetailOnTop
    )
    // 离开首页或切换一级 Tab 时自动退出沉浸态, 避免新页面继承旧的隐藏状态
    LaunchedEffect(key1 = currentDestination, key2 = selectedTabIndex) {
        if (currentDestination != UotanNavDestination.Home || selectedTabIndex != 0) {
            immersiveScrollState.expand()
        }
    }
    val shouldShowNavigation = when (currentDestination) {
        UotanNavDestination.Home -> !(isNavigationBar && immersiveScrollState.isImmersed)
        is UotanNavDestination.ThreadDetail,
        is UotanNavDestination.ResourceDetail -> !isNavigationBar
        else -> false
    }
    val navigationScaffoldState = rememberNavigationSuiteScaffoldState(
        initialValue = if (shouldShowNavigation) {
            NavigationSuiteScaffoldValue.Visible
        } else {
            NavigationSuiteScaffoldValue.Hidden
        }
    )
    LaunchedEffect(key1 = shouldShowNavigation) {
        if (shouldShowNavigation) {
            navigationScaffoldState.show()
        } else {
            navigationScaffoldState.hide()
        }
    }

    val navHazeState = rememberHazeState()
    val containerColor = uotanColors.background
    val navBackdrop = rememberLayerBackdrop {
        drawRect(color = containerColor)
        drawContent()
    }
    val layoutDirection = LocalLayoutDirection.current

    val onSelectMainTab: (Int) -> Unit = { index ->
        if (index in mainTabs.indices) {
            selectedTabIndexState.intValue = index
            // 宽屏侧栏从帖子/资源详情切去其他 Tab 时自动收起右侧详情, 回到干净的 Home 栈顶
            if (navBackStack.lastOrNull() != UotanNavDestination.Home) {
                navBackStack.returnToHome()
            }
        }
    }

    CompositionLocalProvider(LocalImmersiveScrollState provides immersiveScrollState) {
        NavigationScaffold(
            modifier = modifier
                .background(color = containerColor)
                .fillMaxSize(),
            containerColor = containerColor,
            navigationSuiteType = navigationSuiteType,
            navigationItems = {
                mainTabs.forEachIndexed { index, navigate ->
                    NavigationItem(
                        modifier = Modifier,
                        selected = selectedTabIndex == index,
                        navigationSuiteType = navigationSuiteType,
                        icon = painterResource(resource = navigate.icon),
                        contentDestination = stringResource(resource = navigate.label),
                        label = stringResource(resource = navigate.label),
                        onClick = { onSelectMainTab(index) }
                    )
                }
            },
            state = navigationScaffoldState,
            selectedTabIndex = { selectedTabIndex },
            onTabSelected = onSelectMainTab,
            backdrop = navBackdrop,
            hazeState = navHazeState,
            tabsCount = mainTabs.size
        ) { scaffoldPadding ->
            // 侧栏模式下由 NavDisplay 整体避让左侧宽度, 避免侧栏盖住 ListDetail 左栏; 底栏模式下保持铺满以保留毛玻璃采样
            val railStartPadding = if (isNavigationBar) {
                0.dp
            } else {
                scaffoldPadding.calculateStartPadding(layoutDirection = layoutDirection)
            }
            val mainContentPadding = if (isNavigationBar) {
                scaffoldPadding
            } else {
                PaddingValues(
                    top = scaffoldPadding.calculateTopPadding(),
                    bottom = scaffoldPadding.calculateBottomPadding(),
                    end = scaffoldPadding.calculateEndPadding(layoutDirection = layoutDirection)
                )
            }
            val mainContentPaddingState = rememberUpdatedState(newValue = mainContentPadding)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = navHazeState)
                    .layerBackdrop(backdrop = navBackdrop)
            ) {
                NavDisplay(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = railStartPadding),
                    backStack = navBackStack,
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator()
                    ),
                    sceneStrategies = listOf(paneSceneController.strategy),
                    onBack = { navBackStack.popBack() },
                    entryProvider = entryProvider {
                        startupEntries(
                            navBackStack = navBackStack,
                            loginViewModelOwner = hostViewModelStoreOwner
                        )
                        mainEntries(
                            navBackStack = navBackStack,
                            selectedTabIndexState = selectedTabIndexState,
                            mainContentPaddingState = mainContentPaddingState,
                            isPaneTransitioningState = paneSceneController.isTransitioningState
                        )
                        resourceEntries(
                            navBackStack = navBackStack
                        )
                        systemEntries(
                            navBackStack = navBackStack,
                            settingsManager = settingsManager
                        )
                    }
                )
            }
        }
    }
}

/**
 * 注册启动引导、登录认证及协议页路由
 * @param navBackStack 全局导航返回栈
 * @param loginViewModelOwner 供登录页与二步验证共享 [LoginViewModel] 的作用域持有者
 */
fun UotanEntryProviderScope.startupEntries(
    navBackStack: UotanNavBackStack,
    loginViewModelOwner: ViewModelStoreOwner
) {
    entry<UotanNavDestination.Welcome> {
        val viewModel = viewModel { AppModeViewModel() }
        WelcomePage(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel,
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.Login> {
        // 与二步验证共用同一个 Owner, 避免跳页后把登录态和验证码上下文丢进异次元
        val viewModel: LoginViewModel = viewModel(
            viewModelStoreOwner = loginViewModelOwner
        ) { LoginViewModel() }
        LoginPage(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel,
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.LoginTwoStep> {
        val viewModel: LoginViewModel = viewModel(
            viewModelStoreOwner = loginViewModelOwner
        ) { LoginViewModel() }
        TwoStepPage(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel,
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.Privacy> { args ->
        PrivacyPage(
            modifier = Modifier
                .fillMaxSize(),
            navBackStack = navBackStack,
            privacyType = args.type
        )
    }
}

/**
 * 注册社区主干页面路由 (首页列表窗格、帖子详情窗格、版块、发帖、搜索、私信)
 * @param navBackStack 全局导航返回栈
 * @param selectedTabIndexState 当前选中的全局主导航 Tab 状态 (按 [State] 透传以穿透 Nav3 的 entry 缓存)
 * @param mainContentPaddingState 供主页内容避让全局导航栏的实时内边距状态
 * @param isPaneTransitioningState 分栏拖拽与锚点过渡状态, 用于过渡期冻结子树约束免除每帧重测
 */
fun UotanEntryProviderScope.mainEntries(
    navBackStack: UotanNavBackStack,
    selectedTabIndexState: State<Int>,
    mainContentPaddingState: State<PaddingValues>,
    isPaneTransitioningState: State<Boolean>
) {
    entry<UotanNavDestination.Home>(
        metadata = ThreadResDetailSceneStrategy.listPane()
    ) {
        AdaptivePaneFreezeContainer(
            modifier = Modifier
                .fillMaxSize(),
            isTransitioning = isPaneTransitioningState.value,
            foldEdge = PaneFoldEdge.End
        ) {
            MainScreen(
                modifier = Modifier
                    .fillMaxSize(),
                selectedTabIndex = selectedTabIndexState.value,
                contentPadding = mainContentPaddingState.value,
                navBackStack = navBackStack
            )
        }
    }

    entry<UotanNavDestination.ThreadDetail>(
        metadata = ThreadResDetailSceneStrategy.detailPane()
    ) { args ->
        ThreadDetailScreen(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel(key = "thread-${args.threadId}") {
                ThreadDetailViewModel(
                    threadId = args.threadId
                )
            },
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.SectionDetail> { args ->
        SectionDetailScreen(
            modifier = Modifier
                .fillMaxSize(),
            nodeId = args.nodeId,
            title = args.title,
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.Post> {
        val viewModel = viewModel { PostViewModel() }
        PostScreen(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel,
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.Search> {
        val viewModel = viewModel { SearchViewModel() }
        SearchScreen(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel,
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.Messages> {
        val viewModel = viewModel { MessageViewModel() }
        MessageScreen(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel
        )
    }
}

/**
 * 注册设置中心、各设置子页以及管理员面板路由
 * @param navBackStack 全局导航返回栈
 * @param settingsManager 主题与偏好设置管理器
 */
fun UotanEntryProviderScope.systemEntries(
    navBackStack: UotanNavBackStack,
    settingsManager: SettingsManager
) {
    entry<UotanNavDestination.Settings> {
        SettingScreen(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel { SettingViewModel() },
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.Setting> { args ->
        when (args.type) {
            SettingType.ABOUT -> AboutScreen(
                navBackStack = navBackStack
            )
            SettingType.THEME -> ThemeScreen(
                settingsManager = settingsManager,
                navBackStack = navBackStack
            )
            SettingType.UPDATER -> UpdaterScreen(
                navBackStack = navBackStack,
                viewModel = viewModel {
                    createUpdaterViewModel()
                }
            )
            SettingType.PRIVACY -> AgreementPolicyScreen(
                navBackStack = navBackStack
            )
            SettingType.USER -> AccountScreen(
                navBackStack = navBackStack
            )
            SettingType.DOMAIN -> DomainScreen(
                navBackStack = navBackStack
            )
        }
    }

    entry<UotanNavDestination.Admin> {
        val viewModel = viewModel { AdminViewModel() }
        AdminScreen(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel,
            navBackStack = navBackStack
        )
    }
}

/**
 * 注册资源详情与资源发布路由
 * @param navBackStack 全局导航返回栈
 */
fun UotanEntryProviderScope.resourceEntries(
    navBackStack: UotanNavBackStack
) {
    entry<UotanNavDestination.ResourceDetail>(
        metadata = ThreadResDetailSceneStrategy.detailPane()
    ) { args ->
        val viewModel = viewModel(
            key = "resource-${args.resourceId}"
        ) {
            ResourceDetailViewModel(
                resourceId = args.resourceId
            )
        }
        ResourceDetailScreen(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel,
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.ResourcePublish> {
        val viewModel = viewModel { ResourcePublishViewModel() }
        ResourcePublishScreen(
            modifier = Modifier
                .fillMaxSize(),
            viewModel = viewModel,
            navBackStack = navBackStack
        )
    }
}

/**
 * UOTAN 全局导航返回栈类型别名
 * 将 [NavBackStack] 的泛型收口为 [UotanNavDestination], 避免各业务页面满屏复读长类型声明
 * @see NavBackStack
 * @see UotanNavDestination
 */
typealias UotanNavBackStack = NavBackStack<UotanNavDestination>

/**
 * UOTAN 导航页面注册作用域类型别名
 * 将 [EntryProviderScope] 的路由泛型收口为 [UotanNavDestination], 方便按业务模块拆分 entry 注册扩展函数
 * @see EntryProviderScope
 * @see UotanNavDestination
 */
typealias UotanEntryProviderScope = EntryProviderScope<UotanNavDestination>

/**
 * 压入目标页, 若栈顶已是同一个目的地则忽略连点
 * @param destination 目标页面
 */
fun UotanNavBackStack.addSingleTop(
    destination: UotanNavDestination
) {
    if (lastOrNull() != destination) {
        add(destination)
    }
}

/**
 * 回退至指定目的地后再压入新页面, 平替 Nav2 的 popUpTo 语义
 * 若栈中不存在 [popUpTo], 则保留原栈并直接压入 [destination]
 * @param destination 目标页面
 * @param popUpTo 需定位回退的祖先页面
 * @param inclusive 是否连同 [popUpTo] 本身一并弹出
 */
fun UotanNavBackStack.addAndPopUpTo(
    destination: UotanNavDestination,
    popUpTo: UotanNavDestination,
    inclusive: Boolean = false
) {
    val targetIndex = indexOfLast { it == popUpTo }
    if (targetIndex >= 0) {
        // inclusive 为 true 时连同定位页一起端走, 否则保留到定位页为止
        val keepCount = if (inclusive) targetIndex else targetIndex + 1
        while (size > keepCount) {
            removeLastOrNull()
        }
    }
    add(destination)
}

/**
 * 从列表打开详情页, 平板双栏下若右侧正在展示另一篇帖子或资源则原地替换右栏, 防止返回栈叠罗汉
 * @param destination 详情页目的地 (帖子详情或资源详情)
 */
fun UotanNavBackStack.openDetail(
    destination: UotanNavDestination
) {
    if (lastOrNull() == destination) return
    val top = lastOrNull()
    if (top is UotanNavDestination.ThreadDetail || top is UotanNavDestination.ResourceDetail) {
        removeLastOrNull()
    }
    add(destination)
}

/**
 * 回到栈中最近的 [UotanNavDestination.Home]
 * 若栈中无首页则重置为首页
 */
fun UotanNavBackStack.returnToHome() {
    val homeIndex = indexOfLast { it == UotanNavDestination.Home }
    if (homeIndex >= 0) {
        while (size > homeIndex + 1) {
            removeLastOrNull()
        }
    } else {
        replaceRoot(destination = UotanNavDestination.Home)
    }
}

/**
 * 安全返回上一页, 防止把栈底弹空导致白屏
 */
fun UotanNavBackStack.popBack() {
    if (size > 1) removeLastOrNull()
}

/**
 * 清空历史栈并切换到新的根页面
 * @param destination 新的根页面
 */
fun UotanNavBackStack.replaceRoot(
    destination: UotanNavDestination
) {
    clear()
    add(destination)
}

/**
 * 创建并持久化一个 [UotanNavBackStack]
 * 在屏幕旋转、窗口缩放甚至进程被系统杀掉重建后依然能自动续命恢复
 *
 * 底层复用 [rememberSerializable] 与 [NavBackStackSerializer], 但相比官方要求手写
 *     `SavedStateConfiguration` 与多态花名册的 `rememberNavBackStack`, 本函数直接吃下了
 *     [UotanNavDestination] 身为 `@Serializable sealed interface` 的红利, 由编译器静态生成
 *     序列化器, 零反射通杀 Android、iOS、Desktop 全平台
 *
 * 序列化约定
 * - [UotanNavDestination] 下的所有路由子类 (优先使用 `data object` 或 `data class`) 均须标注 `@Serializable`
 * - 路由携带的构造参数须支持序列化 (若传入自定义枚举如协议类型、设置分类, 记得顺手给枚举也加上 `@Serializable`)
 * - [elements] 仅在首次进入组合时写入栈底, 若首屏依赖异步登录态解析, 请等结果就绪后再调用本函数
 *
 * @param elements 返回栈的初始 [UotanNavDestination] 序列 (支持传入多个页面构造深链接初始栈)
 * @return 可跨配置变更与进程重建自动恢复的 [UotanNavBackStack] 实例
 * @see UotanNavBackStack
 * @see UotanNavDestination
 * @see NavBackStackSerializer
 */
@Composable
fun rememberUotanNavBackStack(
    vararg elements: UotanNavDestination
): UotanNavBackStack {
    return rememberSerializable(
        serializer = NavBackStackSerializer(
            elementSerializer = UotanNavDestination.serializer()
        )
    ) { NavBackStack(*elements) }
}