package com.gustate.uotan.uotan_multiplatform.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation.*
import com.gustate.uotan.uotan_multiplatform.main.home.HomePage
import com.gustate.uotan.uotan_multiplatform.main.home.HomeViewModel
import com.gustate.uotan.uotan_multiplatform.main.section.SectionViewModel
import com.gustate.uotan.uotan_multiplatform.main.ui.page.MinePage
import com.gustate.uotan.uotan_multiplatform.message.MessageScreen
import com.gustate.uotan.uotan_multiplatform.message.MessageViewModel
import com.gustate.uotan.uotan_multiplatform.main.ui.page.ResourcePage
import com.gustate.uotan.uotan_multiplatform.main.ui.page.SectionPage
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavDestination
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.NavigationItem
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 保持主页面与分页状态稳定，窗口调整仅切换导航容器和对应导航项 */
@Composable
fun MainScreen(
    navController: NavHostController
) {
    val homeViewModel = viewModel { HomeViewModel() }
    val sectionViewModel = viewModel { SectionViewModel() }
    val messageViewModel = viewModel { MessageViewModel() }
    val pagerState =
        rememberPagerState(initialPage = 0) { entries.size }
    val navigationSuiteType = NavigationSuiteScaffoldDefaults.navigationSuiteType(
        adaptiveInfo = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)
    )
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(value = pagerState.currentPage) }
    // 连续点选会取消旧的分页动画，避免多个协程争抢 Pager 并回跳。
    LaunchedEffect(key1 = selectedTabIndex) {
        pagerState.animateScrollToPage(page = selectedTabIndex)
    }
    val hazeState = rememberHazeState()
    val containerColor = uotanColors.background
    val backdrop = rememberLayerBackdrop {
        drawRect(containerColor)
        drawContent()
    }
    MainNavigationScaffold(
        containerColor = containerColor,
        navigationSuiteType = navigationSuiteType,
        navigationItems = {
            entries.forEachIndexed { index, navigate ->
                val isSelected = selectedTabIndex == index
                NavigationItem(
                    modifier = Modifier,
                    selected = isSelected,
                    navigationSuiteType = navigationSuiteType,
                    icon = painterResource(resource = navigate.icon),
                    contentDestination = stringResource(resource = navigate.label),
                    label = stringResource(resource = navigate.label),
                    onClick = {
                        selectedTabIndex = index
                    }
                )
            }
        },
        modifier = Modifier
            .background(color = uotanColors.background)
            .fillMaxSize(),
        state = rememberNavigationSuiteScaffoldState(),
        selectedTabIndex = { selectedTabIndex },
        onTabSelected = { index ->
            if (index in entries.indices) selectedTabIndex = index
        },
        backdrop = backdrop,
        hazeState = hazeState,
        tabsCount = entries.size
    ) { contentPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .hazeSource(hazeState)
                .layerBackdrop(backdrop)
                .fillMaxSize(),
            userScrollEnabled = false
        ) { page ->
            when (entries[page]) {
                HOME -> HomePage(
                    viewModel = homeViewModel,
                    contentPadding = contentPadding,
                    hazeState = hazeState,
                    onPost = {
                        navController.navigate(route = NavDestination.Post.route)
                    },
                    // 原入口直接打开网页；现在先进入原生历史与输入页，再由真实能力承接结果。
                    onSearch = {
                        navController.navigate(route = NavDestination.Search.route)
                    },
                    onOpenThread = { threadId ->
                        navController.navigate(route = NavDestination.ThreadDetail(threadId = threadId))
                    },
                )

                SECTION -> SectionPage(
                    modifier = Modifier.padding(paddingValues = contentPadding),
                    viewModel = sectionViewModel,
                    navController = navController,
                )

                // 原网页消息卡片已替换为提醒和会话原生分页。
                MESSAGE -> MessageScreen(
                    modifier = Modifier.padding(paddingValues = contentPadding),
                    viewModel = messageViewModel,
                )
                RES -> ResourcePage(
                    modifier = Modifier.padding(paddingValues = contentPadding),
                    // 旧逻辑由 ResourcePage 内部 openUrl 打开网页；改为上提导航事件以接入原生详情与发布页。
                    onOpenResource = { resourceId ->
                        navController.navigate(route = NavDestination.ResourceDetail(resourceId = resourceId))
                    },
                    onPublishResource = {
                        navController.navigate(route = NavDestination.ResourcePublish.route)
                    },
                )
                ME -> MinePage(
                    navController = navController,
                    modifier = Modifier.padding(paddingValues = contentPadding),
                )
            }
        }
    }

    /*Box(
        modifier = Modifier
            .background(color = uotanColors.background)
            .fillMaxSize()
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .hazeSource(hazeState)
                .layerBackdrop(backdrop)
                .fillMaxSize(),
            userScrollEnabled = false
        ) { page ->
            when (entries[page]) {
                HOME -> HomePage(viewModel = homeViewModel)
                SECTION -> SectionPage(
                    modifier = Modifier,
                    viewModel = sectionViewModel
                )
                MESSAGE -> MessagePage()
                RES -> ResourcePage()
                ME -> MinePage(navController = navController)
            }
        }
        NavigationBar(
            modifier = Modifier
                .align(Alignment.BottomCenter),
            selectedTabIndex = { pagerState.currentPage },
            onTabSelected = {
                scope.launch {
                    pagerState.animateScrollToPage(page = it)
                }
            },
            backdrop = backdrop,
            hazeState = hazeState,
            tabsCount = entries.size,
            paddingValues = WindowInsets.systemBars.asPaddingValues()
        ) {
            entries.forEachIndexed { index, navigate ->
                val isSelected = pagerState.currentPage == index
                NavigationItem(
                    modifier = Modifier,
                    selected = isSelected,
                    icon = painterResource(resource = navigate.icon),
                    contentDestination = stringResource(resource = navigate.label),
                    label = stringResource(resource = navigate.label),
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(page = index)
                        }
                    }
                )
            }
        }
    }*/
}
