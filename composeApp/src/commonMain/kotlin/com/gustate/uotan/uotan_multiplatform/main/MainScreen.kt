package com.gustate.uotan.uotan_multiplatform.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.gustate.uotan.uotan_multiplatform.main.MainNavigation.*
import com.gustate.uotan.uotan_multiplatform.main.home.HomePage
import com.gustate.uotan.uotan_multiplatform.main.home.HomeViewModel
import com.gustate.uotan.uotan_multiplatform.main.section.SectionViewModel
import com.gustate.uotan.uotan_multiplatform.main.ui.page.MessagePage
import com.gustate.uotan.uotan_multiplatform.main.ui.page.MinePage
import com.gustate.uotan.uotan_multiplatform.main.ui.page.ResourcePage
import com.gustate.uotan.uotan_multiplatform.main.ui.page.SectionPage
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.navigate.NavigationBar
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.navigate.NavigationItem
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainScreen(
    navController: NavHostController
) {
    val homeViewModel = viewModel { HomeViewModel() }
    val sectionViewModel = viewModel { SectionViewModel() }
    val pagerState =
        rememberPagerState(initialPage = 0) { entries.size }
    val scope = rememberCoroutineScope()
    val hazeState = rememberHazeState()
    val containerColor = uotanColors.background
    val backdrop = rememberLayerBackdrop{
        drawRect(containerColor)
        drawContent()
    }
    Box(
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
                HOME -> HomePage(
                    viewModel = homeViewModel,
                    navController = navController,
                    scope = scope
                )
                SECTION -> SectionPage(
                    modifier = Modifier,
                    viewModel = sectionViewModel
                )
                MESSAGE -> MessagePage()
                RES -> ResourcePage()
                ME -> MinePage()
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
    }
}
