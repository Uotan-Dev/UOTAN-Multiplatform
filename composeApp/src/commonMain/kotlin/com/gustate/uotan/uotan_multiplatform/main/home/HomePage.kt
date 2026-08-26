package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeTab
import com.gustate.uotan.uotan_multiplatform.main.home.model.SectionUiState
import com.gustate.uotan.uotan_multiplatform.main.home.model.ThreadItem
import com.gustate.uotan.uotan_multiplatform.section.SectionInfo
import com.gustate.uotan.uotan_multiplatform.section.net.Categories
import com.gustate.uotan.uotan_multiplatform.ui.theme.basicButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanBlurStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.card.Thread
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavDestination
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.blurEffect
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.edit
import uotan_multiplatform.composeapp.generated.resources.search
import uotan_multiplatform.composeapp.generated.resources.search_all
import uotan_multiplatform.composeapp.generated.resources.search_bar_icon
import uotan_multiplatform.composeapp.generated.resources.search_bar_new
import uotan_multiplatform.composeapp.generated.resources.search_bar_tab_edit_icon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    viewModel: HomeViewModel,
    navController: NavHostController,
    scope: CoroutineScope
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetUiState by viewModel.sheetState.collectAsState()
    val hazeState = rememberHazeState()
    val sheetState = rememberModalBottomSheetState()
    val pagerState = rememberPagerState(initialPage = 1) { viewModel.homeTabList.value.size }
    var isShowTopTabSheet by rememberSaveable { mutableStateOf(value = false) }
    val systemPadding = WindowInsets.systemBars.asPaddingValues()
    val layoutDirection = LocalLayoutDirection.current

    val topBarBlurProgressive = uotanBlurStyles.topBarBlurProgressive()

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .hazeSource(hazeState)
                .fillMaxWidth()
        ) { page ->
            when (viewModel.homeTabList.value[page].uri) {
                "latest" -> {
                    ThreadColumn(
                        threadList = uiState.latestList,
                        systemPadding = systemPadding,
                        appBarPadding = appBarHeight,
                        navBarPadding = 120.dp
                    )
                }
                "recommend" -> {
                    ThreadColumn(
                        threadList = uiState.recommendList,
                        systemPadding = systemPadding,
                        appBarPadding = appBarHeight,
                        navBarPadding = 120.dp
                    )
                }
                else -> {
                    SectionInfo(
                        appBarPadding = appBarHeight
                    )
                }
            }
        }
        TopSearchBar(
            modifier = Modifier,
            viewModel = viewModel,
            hazeState = hazeState,
            paddingValues = systemPadding,
            searchContent = "",
            selectedTabIndex = pagerState.currentPage,
            onNewPostClick = {
                navController.navigate(route = NavDestination.Settings.route)
            },
            onTabChange = { tabIndex ->
                scope.launch {
                    pagerState.scrollToPage(tabIndex)
                }
            },
            onTabEditClick = {
                isShowTopTabSheet = true
                viewModel.loadSheetOnce()
            }
        )
        if (isShowTopTabSheet) {
            ModalBottomSheet(
                modifier = Modifier,
                onDismissRequest = { isShowTopTabSheet = false },
                sheetState = sheetState,
                containerColor = Color.Transparent,
                dragHandle = null,
                contentWindowInsets = {
                    WindowInsets(
                        left = systemPadding.calculateLeftPadding(layoutDirection = layoutDirection),
                        top = systemPadding.calculateTopPadding() + appBarHeight,
                        right = systemPadding.calculateRightPadding(layoutDirection = layoutDirection),
                        bottom = 0.dp,
                    )
                }
            ) {

                val bottomSheetBlurStyle = uotanBlurStyles.sheetBlurStyle()
                val topBarBlurStyle = uotanBlurStyles.topBarBlurStyle()
                    .copy(backgroundColor = Color.Transparent)

                Column(
                    modifier = Modifier
                        .clip(shape = ContinuousRoundedRectangle(topStart = 36.dp, topEnd = 36.dp))
                        .hazeEffect(state = hazeState) {
                            blurEffect {
                                style = bottomSheetBlurStyle
                            }
                        }
                        .fillMaxSize(),
                ) {
                    val sheetHazeState = rememberHazeState()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .hazeEffect(state = sheetHazeState) {
                                blurEffect {
                                    style = topBarBlurStyle
                                    progressive = topBarBlurProgressive
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 9.dp)
                                .align(Alignment.CenterHorizontally)
                                .size(width = 68.dp, height = 3.6.dp)
                                .background(
                                    color = uotanColors.onCardSecondary.copy(alpha = 0.16f),
                                    shape = ContinuousRoundedRectangle(size = 99.dp)
                                )
                        )
                        Text(
                            modifier = Modifier
                                .height(height = 60.dp)
                                .align(Alignment.CenterHorizontally)
                                .wrapContentHeight(Alignment.CenterVertically),
                            text = "首页展示版块",
                            fontSize = 20.sp,
                            color = uotanColors.onBackgroundPrimary
                        )
                    }
                    if (sheetUiState is SectionUiState.Success) {
                        Categories(
                            modifier = Modifier
                                .hazeSource(state = sheetHazeState),
                            homeTabList = viewModel.homeTabList.value,
                            categories = (sheetUiState as SectionUiState.Success).list
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopSearchBar(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    hazeState: HazeState,
    paddingValues: PaddingValues,
    searchContent: String = "",
    selectedTabIndex: Int = 0,
    onNewPostClick: () -> Unit = {},
    onTabChange: (Int) -> Unit = {},
    onTabEditClick: () -> Unit = {},
) {

    val topBarBlurStyle = uotanBlurStyles.topBarBlurStyle()
    val topBarBlurProgressive = uotanBlurStyles.topBarBlurProgressive()
    val cardBlurStyle = uotanBlurStyles.cardBlurStyle()
    val filledButtonBlurStyle = uotanBlurStyles.filledButtonBlurStyle()

    Box(
        modifier = modifier
            .background(color = uotanColors.background)
            .fillMaxWidth()
            .hazeSource(state = hazeState, zIndex = 1f)
            .hazeEffect(state = hazeState) {
                blurEffect {
                    style = topBarBlurStyle
                    progressive = topBarBlurProgressive
                }
            }
    ) {
        Column(
            modifier = Modifier
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = 6.dp,
                    start = 12.dp,
                    end = 12.dp
                )
        ) {
            Row {
                Row(
                    modifier = Modifier
                        .height(height = 48.dp)
                        .weight(weight = 1f)
                        .clip(shape = ContinuousRoundedRectangle(size = 16.dp))
                        .hazeEffect(state = hazeState) {
                            blurEffect {
                                style = cardBlurStyle
                            }
                        }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(resource = Res.drawable.search_bar_icon),
                        modifier = Modifier
                            .padding(end = 12.dp),
                        contentDescription = stringResource(resource = Res.string.search),
                        tint = uotanColors.onBackgroundSecondary
                    )
                    Text(
                        text = searchContent.ifEmpty {
                            stringResource(resource = Res.string.search_all)
                        },
                        modifier = Modifier
                            .fillMaxWidth(),
                        color =
                            if (searchContent.isNotEmpty())
                                uotanColors.onBackgroundPrimary
                            else
                                uotanColors.onBackgroundSecondary,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .size(size = 48.dp)
                        .clip(shape = ContinuousRoundedRectangle(size = 16.dp))
                        .hazeEffect(state = hazeState) {
                            blurEffect {
                                style = filledButtonBlurStyle
                            }
                        }
                        .clickable {
                            onNewPostClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(resource = Res.drawable.search_bar_new),
                        contentDescription = null,
                        tint = uotanColors.onFilledButton
                    )
                }
            }
            Row(
               verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryScrollableTabRow(
                    modifier = Modifier
                        .height(height = 38.dp)
                        .weight(1f),
                    selectedTabIndex = selectedTabIndex,
                    containerColor = Color.Transparent,
                    edgePadding = 6.dp,
                    indicator = { },
                    divider = { },
                    minTabWidth = 0.dp
                ) {
                    viewModel.homeTabList.value.forEachIndexed { index, tab ->
                        val selected = index == selectedTabIndex
                        val interactionSource = remember { MutableInteractionSource() }
                        Tab(
                            modifier = Modifier
                                .clip(shape = ContinuousRoundedRectangle(size = 12.dp))
                                .indication(
                                    interactionSource = interactionSource,
                                    indication = ripple(bounded = false)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            selected = selected,
                            interactionSource = interactionSource,
                            onClick = {
                                onTabChange(index)
                            }
                        ) {
                            Text(
                                text = tab.label,
                                color =
                                    if (selected) uotanColors.onBackgroundPrimary
                                    else uotanColors.onBackgroundSecondary,
                                fontSize = 16.sp,
                                fontWeight =
                                    if (selected) FontWeight(weight = 600)
                                    else FontWeight(weight = 400)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onTabEditClick
                ) {
                    Icon(
                        painter = painterResource(resource = Res.drawable.search_bar_tab_edit_icon),
                        contentDescription = stringResource(resource = Res.string.edit),
                        tint = uotanColors.onBackgroundPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreadColumn(
    modifier: Modifier = Modifier,
    threadList: List<ThreadItem>,
    systemPadding: PaddingValues,
    appBarPadding: Dp,
    navBarPadding: Dp
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .overscroll(overscrollEffect = rememberOverscrollEffect()),
    ) {
        item {
            Spacer(
                modifier = Modifier
                    .height(height = appBarPadding)
                    .padding(paddingValues = systemPadding)
            )
        }
        items(count = threadList.size) { index ->
            val content = threadList[index]
            Thread(
                modifier = Modifier,
                title = content.title,
                description = content.description,
                coverUrl = content.coverUrl,
                author = content.author,
                avatarUrl = content.userId,
                timestamp = content.timestamp,
                topic = content.topic,
                viewCount = content.viewCount,
                replyCount = content.replyCount,
            ) {

            }
        }
        item {
            Spacer(
                modifier = Modifier
                    .height(height = navBarPadding)
                    .padding(paddingValues = systemPadding)
            )
        }
    }
}

@Composable
fun Categories(
    modifier: Modifier = Modifier,
    homeTabList: List<HomeTab>,
    categories: List<Categories>
) {
    LazyColumn {
        item {
            Column(
                modifier = modifier
                    .padding(
                        start = 12.dp,
                        end = 12.dp,
                        bottom = 8.dp
                    )
            ) {
                Text(
                    modifier = Modifier
                        .padding(start = 16.dp, bottom = 4.dp),
                    text = "已添加",
                    fontSize = 14.sp,
                    color = uotanColors.onBackgroundSubtitle
                )
                FlowRow {
                    homeTabList.forEach { section ->
                        Button(
                            modifier = Modifier
                                .padding(horizontal = 4.dp),
                            colors = basicButtonColors(),
                            shape = ContinuousRoundedRectangle(size = 14.dp),
                            onClick = {

                            }
                        ) {
                            Text(text = section.label)
                        }
                    }
                }
            }
        }
        categories.forEach { category ->
            item {
                Column(
                    modifier = modifier
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            bottom = 8.dp
                        )
                ) {
                    Text(
                        modifier = Modifier
                            .padding(start = 16.dp, bottom = 4.dp),
                        text = category.title,
                        fontSize = 14.sp,
                        color = uotanColors.onBackgroundSubtitle
                    )
                    FlowRow {
                        category.sectionList.forEach { section ->
                            Button(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp),
                                colors = basicButtonColors(),
                                shape = ContinuousRoundedRectangle(size = 14.dp),
                                onClick = {

                                }
                            ) {
                                Text(text = section.title)
                            }
                        }
                    }
                }
            }
        }
    }
}

val appBarHeight = 140.dp