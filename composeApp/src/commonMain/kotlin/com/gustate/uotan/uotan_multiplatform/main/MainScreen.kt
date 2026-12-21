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
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.NavigationItem
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationScaffold
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationSuiteScaffoldDefaults
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.rememberNavigationSuiteScaffoldState
import com.gustate.uotan.uotan_multiplatform.user.MineViewModel
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 保持主页面与分页状态稳定，窗口调整仅切换导航容器和对应导航项 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    navBackStack: UotanNavBackStack
) {
    val homeViewModel = viewModel { HomeViewModel() }
    val sectionViewModel = viewModel { SectionViewModel() }
    val messageViewModel = viewModel { MessageViewModel() }
    val mineViewModel = viewModel { MineViewModel() }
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
    NavigationScaffold(
        modifier = modifier
            .background(color = uotanColors.background)
            .fillMaxSize(),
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
                    onPost = {
                        navBackStack.addSingleTop(
                            destination = UotanNavDestination.Post
                        )
                    },
                    onSearch = {
                        navBackStack.addSingleTop(
                            destination = UotanNavDestination.Search
                        )
                    },
                    onOpenThread = { threadId ->
                        navBackStack.addSingleTop(
                            destination = UotanNavDestination
                                .ThreadDetail(threadId = threadId)
                        )
                    }
                )

                SECTION -> SectionPage(
                    modifier = Modifier.padding(paddingValues = contentPadding),
                    viewModel = sectionViewModel,
                    navBackStack = navBackStack,
                )

                MESSAGE -> MessageScreen(
                    modifier = Modifier.padding(paddingValues = contentPadding),
                    viewModel = messageViewModel,
                )

                RES -> ResourcePage(
                    modifier = Modifier
                        .padding(paddingValues = contentPadding),
                    onOpenResource = { resourceId ->
                        navBackStack.addSingleTop(
                            destination = UotanNavDestination
                                .ResourceDetail(
                                    resourceId = resourceId
                                )
                        )
                    },
                    onPublishResource = {
                        navBackStack.addSingleTop(
                            destination = UotanNavDestination
                                .ResourcePublish
                        )
                    }
                )

                ME -> MinePage(
                    modifier = Modifier,
                    viewModel = mineViewModel,
                    contentPadding = contentPadding,
                    navBackStack = navBackStack
                )
            }
        }
    }
}
