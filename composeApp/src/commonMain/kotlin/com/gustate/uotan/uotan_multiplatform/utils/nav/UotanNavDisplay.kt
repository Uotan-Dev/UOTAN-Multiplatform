package com.gustate.uotan.uotan_multiplatform.utils.nav

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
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

/**
 * UOTAN 全局 Navigation 3 路由显示容器
 * 负责托管全局 [UotanNavBackStack] 渲染、页面级 [ViewModel] 与状态保存装饰器, 并按模块拼装全部路由入口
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
    NavDisplay(
        modifier = modifier,
        backStack = navBackStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        onBack = { navBackStack.popBack() },
        entryProvider = entryProvider {
            startupEntries(
                navBackStack = navBackStack,
                loginViewModelOwner = hostViewModelStoreOwner
            )
            mainEntries(
                navBackStack = navBackStack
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

/**
 * 注册启动引导、登录认证及协议页路由
 * @param navBackStack 全局导航返回栈
 * @param loginViewModelOwner 供登录页与二步验证共享 [LoginViewModel] 的作用域持有者
 */
fun UotanEntryProviderScope.startupEntries(
    navBackStack: NavBackStack<UotanNavDestination>,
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
 * 注册社区主干页面路由
 * @param navBackStack 全局导航返回栈
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
fun UotanEntryProviderScope.mainEntries(
    navBackStack: UotanNavBackStack
) {
    entry<UotanNavDestination.Home>(
        metadata = ListDetailSceneStrategy.listPane()
    ) {
        MainScreen(
            modifier = Modifier
                .fillMaxSize(),
            navBackStack = navBackStack
        )
    }

    entry<UotanNavDestination.ThreadDetail>(
        metadata = ListDetailSceneStrategy.detailPane()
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
fun EntryProviderScope<UotanNavDestination>.systemEntries(
    navBackStack: NavBackStack<UotanNavDestination>,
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
fun EntryProviderScope<UotanNavDestination>.resourceEntries(
    navBackStack: NavBackStack<UotanNavDestination>
) {
    entry<UotanNavDestination.ResourceDetail> { args ->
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
 * 将 [NavBackStack] 的泛型收口为 [UotanNavDestination]
 * 避免各业务页面满屏复读长类型声明
 * @see NavBackStack
 * @see UotanNavDestination
 */
typealias UotanNavBackStack = NavBackStack<UotanNavDestination>

/**
 * UOTAN 导航页面注册作用域类型别名
 * 将 [EntryProviderScope] 的路由泛型收口为 [UotanNavDestination]
 * 方便按业务模块拆分 entry 注册扩展函数
 * @see EntryProviderScope
 * @see UotanNavDestination
 */
typealias UotanEntryProviderScope = EntryProviderScope<UotanNavDestination>

/**
 * 压入目标页
 * 若栈顶已是同一个目的地则忽略连点
 * @param destination 新的根页面
 */
fun UotanNavBackStack.addSingleTop(
    destination: UotanNavDestination
) {
    if (lastOrNull() != destination)
        add(destination)
}

/**
 * 安全返回上一页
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
 * 回退至指定目的地后再压入新页面, 平替 Nav2 的 popUpTo 语义
 * 若栈中不存在 [popUpTo], 则保留原栈并直接压入 [destination]
 * @param destination 目标页面
 * @param popUpTo 需定位回退的祖先页面
 * @param inclusive 是否连同 [popUpTo] 本身一并弹出
 */
fun UotanNavBackStack.navigateAndPopUpTo(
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
): NavBackStack<UotanNavDestination> {
    return rememberSerializable(
        serializer = NavBackStackSerializer(
            elementSerializer = UotanNavDestination.serializer()
        )
    ) { NavBackStack(*elements) }
}