package com.gustate.uotan.uotan_multiplatform.utils.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.gustate.uotan.uotan_multiplatform.AppModeViewModel
import com.gustate.uotan.uotan_multiplatform.admin.AdminScreen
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
import com.gustate.uotan.uotan_multiplatform.section.SectionPage
import com.gustate.uotan.uotan_multiplatform.section.detail.SectionDetailScreen
import com.gustate.uotan.uotan_multiplatform.setting.SettingScreen
import com.gustate.uotan.uotan_multiplatform.setting.SettingType
import com.gustate.uotan.uotan_multiplatform.setting.about.AboutScreen
import com.gustate.uotan.uotan_multiplatform.setting.account.AccountScreen
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingsManager
import com.gustate.uotan.uotan_multiplatform.setting.domain.DomainScreen
import com.gustate.uotan.uotan_multiplatform.setting.policy.AgreementPolicyScreen
import com.gustate.uotan.uotan_multiplatform.setting.policy.PrivacyPage
import com.gustate.uotan.uotan_multiplatform.setting.policy.PrivacyType
import com.gustate.uotan.uotan_multiplatform.setting.theme.ThemeScreen
import com.gustate.uotan.uotan_multiplatform.setting.updater.UpdaterScreen
import com.gustate.uotan.uotan_multiplatform.setting.updater.createUpdaterViewModel
import com.gustate.uotan.uotan_multiplatform.thread.detail.ThreadDetailScreen
import com.gustate.uotan.uotan_multiplatform.thread.detail.ThreadDetailViewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.startup.login.LoginPage
import com.gustate.uotan.uotan_multiplatform.startup.login.LoginViewModel
import com.gustate.uotan.uotan_multiplatform.startup.login.TwoStepPage
import com.gustate.uotan.uotan_multiplatform.startup.welcome.WelcomePage
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Composable
fun NavigateHost(
    navController: NavHostController,
    startDestination: NavDestination,
    settingsManager: SettingsManager,
    hazeState: HazeState
) {
    val pageModifier = Modifier
        .fillMaxSize()
        .background(color = uotanColors.background)
        .hazeSource(state = hazeState)
        .fillMaxSize()
        .statusBarsPadding()
    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = Modifier
            .background(color = uotanColors.background)
            .hazeSource(state = hazeState),
        // 原导航未设置转场；追加统一淡入淡出，避免设置层级切换突兀。
        enterTransition = { androidx.compose.animation.fadeIn() },
        exitTransition = { androidx.compose.animation.fadeOut() },
        popEnterTransition = { androidx.compose.animation.fadeIn() },
        popExitTransition = { androidx.compose.animation.fadeOut() },
    ) {
        composable(route = NavDestination.Welcome.route) {
            val viewModel = viewModel { AppModeViewModel() }
            WelcomePage(
                modifier = pageModifier,
                viewModel = viewModel,
                navController = navController,
                hazeState = hazeState
            )
        }
        composable(route = NavDestination.Login.route) {
            val viewModel = viewModel { LoginViewModel() }
            LoginPage(
                modifier = pageModifier,
                viewModel = viewModel,
                navController = navController,
                hazeState = hazeState
            )
        }
        composable(route = NavDestination.LoginTwoStep.route) {
            val parentEntry = remember {
                navController.getBackStackEntry(NavDestination.Login.route)
            }
            val viewModel: LoginViewModel = viewModel(viewModelStoreOwner = parentEntry)
            TwoStepPage(
                modifier = pageModifier,
                viewModel = viewModel,
                navController = navController,
                hazeState = hazeState
            )
        }

        composable(route = NavDestination.Settings.route) {
            SettingScreen(
                hazeState = hazeState,
                navController
            )
        }
        composable<NavDestination.Setting> { backStackEntry ->
            val args = backStackEntry.toRoute<NavDestination.Setting>()
            val settingType = SettingType.fromRoute(args.type) ?: return@composable
            when (settingType) {
                SettingType.ABOUT -> AboutScreen(navController = navController, hazeState = hazeState)
                SettingType.THEME -> ThemeScreen(
                    settingsManager = settingsManager,
                    navController = navController,
                    hazeState = hazeState,
                )
                SettingType.UPDATER -> UpdaterScreen(
                    navController = navController,
                    hazeState = hazeState,
                    viewModel = viewModel { createUpdaterViewModel() },
                )
                SettingType.PRIVACY -> AgreementPolicyScreen(
                    navController = navController,
                    hazeState = hazeState,
                )
                SettingType.USER -> AccountScreen(
                    navController = navController,
                    hazeState = hazeState,
                )
                SettingType.DOMAIN -> DomainScreen(
                    navController = navController,
                    hazeState = hazeState,
                )
            }
        }

        composable<NavDestination.Privacy> { backStackEntry ->
            // 从路由参数中获取 type 参数
            val args = backStackEntry.toRoute<NavDestination.Privacy>()
            val privacyType = PrivacyType.fromRoute(args.type) ?: return@composable
            PrivacyPage(
                navController = navController,
                hazeState = hazeState,
                privacyType = privacyType,
            )
        }
        composable(route = NavDestination.Home.route) {
            MainScreen(
                navController = navController
            )
        }
        composable(route = NavDestination.Post.route) {
            val viewModel = viewModel { PostViewModel() }
            PostScreen(
                navController = navController,
                hazeState = hazeState,
                viewModel = viewModel,
            )
        }
        /** 旧资源列表曾直接打开网页；这里改接原生详情以闭环评论与权限动作。 */
        composable<NavDestination.ResourceDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<NavDestination.ResourceDetail>()
            ResourceDetailScreen(
                navController = navController,
                hazeState = hazeState,
                viewModel = viewModel(key = "resource-${args.resourceId}") {
                    ResourceDetailViewModel(resourceId = args.resourceId)
                },
            )
        }
        /** 发布页独立持有表单 ViewModel，成功后替换为新资源详情。 */
        composable(route = NavDestination.ResourcePublish.route) {
            ResourcePublishScreen(
                navController = navController,
                hazeState = hazeState,
                viewModel = viewModel { ResourcePublishViewModel() },
            )
        }
        // 搜索结果现由 UotanExtra 原生 search_id 分页承接，不再打开网页搜索页。
        composable(route = NavDestination.Search.route) {
            SearchScreen(navController = navController, hazeState = hazeState)
        }
        composable(route = NavDestination.Messages.route) {
            MessageScreen(modifier = pageModifier, viewModel = viewModel { MessageViewModel() })
        }
        composable<NavDestination.ThreadDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<NavDestination.ThreadDetail>()
            ThreadDetailScreen(
                navController = navController,
                hazeState = hazeState,
                viewModel = viewModel(key = "thread-${args.threadId}") {
                    ThreadDetailViewModel(threadId = args.threadId)
                },
            )
        }
        composable<NavDestination.SectionDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<NavDestination.SectionDetail>()
            SectionDetailScreen(
                navController = navController,
                hazeState = hazeState,
                nodeId = args.nodeId,
                title = args.title,
                onOpenThread = { threadId ->
                    navController.navigate(NavDestination.ThreadDetail(threadId = threadId))
                },
            )
        }
        // 管理面板是新增独立纵向功能；追加路由而不改变既有页面返回栈语义。
        composable(route = NavDestination.Admin.route) {
            AdminScreen(navController = navController, hazeState = hazeState)
        }
    }
}
