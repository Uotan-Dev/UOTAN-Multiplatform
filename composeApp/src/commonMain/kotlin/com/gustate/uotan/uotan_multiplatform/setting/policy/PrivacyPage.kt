package com.gustate.uotan.uotan_multiplatform.setting.policy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.thread.content.UotanContent
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import dev.chrisbanes.haze.HazePositionStrategy
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.stringResource

/**
 * 反正没几个人看, 写个什么注释啊啊啊啊!
 * 这个页面迟早得重构, 我说的
 */
@Composable
fun PrivacyPage(
    modifier: Modifier = Modifier,
    navController: NavController,
    privacyType: PrivacyType
) {
    /*val webContent = /*rememberWebContent(url = privacyType.url)*/"1111"
    
    val hazeState = rememberHazeState(
        positionStrategy = HazePositionStrategy.Local
    )
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val systemTopBarHeight = with(receiver = density) {
        WindowInsets.systemBars.getTop(density).toDp()
    }
    val systemBottomBarHeight = with(receiver = density) {
        WindowInsets.systemBars.getBottom(density).toDp()
    }
    val systemLeftBarHeight = with(receiver = density) {
        WindowInsets.systemBars.getLeft(
            density = density,
            layoutDirection = layoutDirection
        ).toDp()
    }
    val systemRightBarHeight = with(receiver = density) {
        WindowInsets.systemBars.getRight(
            density = density,
            layoutDirection = layoutDirection
        ).toDp()
    }
    val topBarState = rememberTopBarState()
    
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        when {
            webContent.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = uotanColors.background),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = uotanColors.filledButton
                    )
                }
            }
            webContent.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = uotanColors.background),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Text(
                        text = "加载失败: ${webContent.error}",
                        color = uotanColors.errorCard
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .hazeSource(state = hazeState)
                        .fillMaxSize()
                        .nestedScroll(connection = topBarState.nestedScrollConnection)
                ) {
                    UotanContent(
                        modifier = Modifier,
                        fontSize = 14.sp,
                        htmlString = webContent.content,
                        contentPadding = PaddingValues(
                            top = scrollableHeight + systemTopBarHeight,
                            bottom = systemBottomBarHeight,
                            start = systemLeftBarHeight + 28.dp,
                            end = systemRightBarHeight + 28.dp
                        )
                    )
                }
            }
        }
        
        TopAppBar(
            hazeState = hazeState,
            topBarState = topBarState,
            title = stringResource(resource = privacyType.titleRes),
            expandHeight = scrollableHeight,
            onLeftIconClick = { navController.popBackStack() }
        )
    }*/
}