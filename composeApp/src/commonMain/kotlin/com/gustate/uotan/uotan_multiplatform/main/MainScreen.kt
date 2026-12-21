package com.gustate.uotan.uotan_multiplatform.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation.HOME
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation.ME
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation.MESSAGE
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation.RES
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation.SECTION
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation.entries
import com.gustate.uotan.uotan_multiplatform.main.home.HomePage
import com.gustate.uotan.uotan_multiplatform.main.home.HomeViewModel
import com.gustate.uotan.uotan_multiplatform.main.section.SectionViewModel
import com.gustate.uotan.uotan_multiplatform.main.ui.page.MinePage
import com.gustate.uotan.uotan_multiplatform.main.ui.page.ResourcePage
import com.gustate.uotan.uotan_multiplatform.main.ui.page.SectionPage
import com.gustate.uotan.uotan_multiplatform.message.MessageScreen
import com.gustate.uotan.uotan_multiplatform.message.MessageViewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.user.MineViewModel
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.gustate.uotan.uotan_multiplatform.utils.nav.openDetail

/**
 * 社区主页面内容容器 (纯 Tab 分页层)
 * 导航脚手架已提级至全局 [com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDisplay],
 *     本组件只负责托管五个一级 Tab 的分页状态与列表内容, 方便在宽屏下自然退居 ListDetail 左侧列表窗格
 * @param modifier 外部修饰符
 * @param selectedTabIndex 当前由全局导航脚手架控制的选中 Tab 下标
 * @param contentPadding 来自全局导航脚手架的避让内边距 (手机端含底栏高度, 平板侧栏端 start 已由外层消费)
 * @param navBackStack 全局导航返回栈
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    selectedTabIndex: Int,
    contentPadding: PaddingValues,
    navBackStack: UotanNavBackStack
) {
    val homeViewModel = viewModel { HomeViewModel() }
    val sectionViewModel = viewModel { SectionViewModel() }
    val messageViewModel = viewModel { MessageViewModel() }
    val mineViewModel = viewModel { MineViewModel() }
    val safeIndex = selectedTabIndex.coerceIn(range = entries.indices)
    val pagerState = rememberPagerState(initialPage = safeIndex) { entries.size }

    // 连续切换 Tab 会自动取消上一段滚动动画, 防止多个协程打架回弹
    LaunchedEffect(key1 = safeIndex) {
        if (pagerState.currentPage != safeIndex) {
            pagerState.animateScrollToPage(page = safeIndex)
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier
            .background(color = uotanColors.background)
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
                    navBackStack.openDetail(
                        destination = UotanNavDestination.ThreadDetail(threadId = threadId)
                    )
                }
            )

            SECTION -> SectionPage(
                modifier = Modifier.padding(paddingValues = contentPadding),
                viewModel = sectionViewModel,
                navBackStack = navBackStack
            )

            MESSAGE -> MessageScreen(
                modifier = Modifier.padding(paddingValues = contentPadding),
                viewModel = messageViewModel
            )

            RES -> ResourcePage(
                modifier = Modifier.padding(paddingValues = contentPadding),
                onOpenResource = { resourceId ->
                    navBackStack.openDetail(
                        destination = UotanNavDestination.ResourceDetail(
                            resourceId = resourceId
                        )
                    )
                },
                onPublishResource = {
                    navBackStack.addSingleTop(
                        destination = UotanNavDestination.ResourcePublish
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
