package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeTab
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeThread
import com.gustate.uotan.uotan_multiplatform.main.home.ui.HomeTaskBar
import com.gustate.uotan.uotan_multiplatform.main.home.ui.sheet.PinnedForumsEditSheet
import com.gustate.uotan.uotan_multiplatform.main.home.ui.top.HomeTopBar
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.card.Thread
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.LocalImmersiveScrollState
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.UotanScaffold
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.rememberImmersiveScrollState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.network_request_failed
import uotan_multiplatform.composeapp.generated.resources.none_post
import uotan_multiplatform.composeapp.generated.resources.retry

/**
 * 首页信息流页面, 托管推荐、最新及用户固定版块的横向分页列表
 * 统一接入 [UotanScaffold] 自动测量顶栏与底部悬浮工具栏高度, 彻底告别硬编码魔法数字避让
 * @param viewModel 首页分页与固定版块状态管理器
 * @param contentPadding 来自外层全局导航脚手架的避让内边距
 * @param onPost 点击发帖入口回调
 * @param onSearch 点击搜索入口回调
 * @param onOpenThread 点击帖子卡片回调, 参数为帖子 ID
 */
@Composable
fun HomePage(
    viewModel: HomeViewModel,
    contentPadding: PaddingValues,
    onPost: () -> Unit,
    onSearch: () -> Unit,
    onOpenThread: (Long) -> Unit,
) {
    val tabs by viewModel.tabs.collectAsState()
    val pinnedForums by viewModel.pinnedForums.collectAsState()
    val editorUiState by viewModel.editorUiState.collectAsState()
    val latest = viewModel.latest.collectAsLazyPagingItems()
    val recommended = viewModel.recommended.collectAsLazyPagingItems()
    val pagerState = rememberPagerState(
        initialPage = 1,
        pageCount = { tabs.size.coerceAtLeast(minimumValue = 1) }
    )
    val topBarState = rememberTopBarState()
    val immersiveScrollState = LocalImmersiveScrollState.current ?: rememberImmersiveScrollState()
    val isIosTheme = uotanThemes.themeType is ThemeType.Ios
    var showEditPinnedSheet by remember { mutableStateOf(value = false) }
    val scope = rememberCoroutineScope()
    val layoutDirection = LocalLayoutDirection.current
    val topPadding = contentPadding.calculateTopPadding()
    val bottomPadding = contentPadding.calculateBottomPadding()
    val startPadding = contentPadding.calculateStartPadding(layoutDirection = layoutDirection)
    val endPadding = contentPadding.calculateEndPadding(layoutDirection = layoutDirection)

    // 取消固定导致 Tab 数量减少时, 将越界的 currentPage 拉回最后一页
    LaunchedEffect(key1 = tabs.size) {
        if (tabs.isNotEmpty() && pagerState.currentPage >= tabs.size) {
            pagerState.scrollToPage(page = tabs.lastIndex)
        }
    }

    // 切换首页子 Tab 或主题时统一恢复顶栏与悬浮玻璃展开态
    LaunchedEffect(key1 = pagerState.currentPage, key2 = isIosTheme) {
        topBarState.reset()
        immersiveScrollState.expand()
    }

    // 以屏幕高度的三分之一作为下滑进入沉浸态的阈值
    val scaffoldModifier = Modifier
        .fillMaxSize()
        .onSizeChanged { size ->
            immersiveScrollState
                .updateViewportHeight(
                    heightPx = size.height / 2
                )
        }
        .nestedScroll(
            connection = immersiveScrollState
                .nestedScrollConnection
        )
        .then(
            other = if (isIosTheme) {
                Modifier
                    .nestedScroll(
                        connection = topBarState
                            .nestedScrollConnection
                    )
            } else {
                Modifier
            }
        )

    UotanScaffold(
        modifier = scaffoldModifier,
        outerContentPadding = contentPadding,
        // 全局 NavigationScaffold 已把安全区打进 contentPadding, 这里清零防止宽屏侧栏重复避让
        contentWindowInsets = WindowInsets(
            left = 0.dp,
            top = 0.dp,
            right = 0.dp,
            bottom = 0.dp
        ),
        topBar = { shadingContext ->
            HomeTopBar(
                modifier = Modifier.padding(
                    start = startPadding,
                    end = endPadding
                ),
                shadingContext = shadingContext,
                paddingValues = PaddingValues(top = topPadding),
                topBarState = topBarState,
                isHeaderHidden = immersiveScrollState.isImmersed,
                tabs = tabs,
                selectedTabIndex = pagerState.currentPage,
                onSearchClick = onSearch,
                onNewPostClick = onPost,
                onTabChange = { index ->
                    scope.launch {
                        pagerState.animateScrollToPage(page = index)
                    }
                },
                onEditPinnedClick = {
                    viewModel.refreshPinnedForums()
                    viewModel.loadForumDirectory()
                    showEditPinnedSheet = true
                }
            )
        },
        bottomBar = { shadingContext ->
            if (isIosTheme) {
                HomeTaskBar(
                    modifier = Modifier.padding(
                        start = startPadding + 14.dp,
                        end = endPadding + 14.dp,
                        bottom = bottomPadding + 8.dp,
                    ),
                    backdrop = shadingContext.backdrop,
                    isCompact = immersiveScrollState.isImmersed,
                    onSearchBoxClick = onSearch,
                    onPostButtonClick = onPost,
                )
            }
        },
        overlay = { shadingContext ->
            if (showEditPinnedSheet) {
                PinnedForumsEditSheet(
                    shadingContext = shadingContext,
                    pinnedForums = pinnedForums,
                    editorUiState = editorUiState,
                    onDismissRequest = { showEditPinnedSheet = false },
                    onRetryLoadCatalog = { viewModel.loadForumDirectory(forceRefresh = true) },
                    onPinForumAt = viewModel::pinForumAt,
                    onMovePinnedForum = viewModel::movePinnedForum,
                    onUnpinForum = viewModel::unpinForum,
                    onClearNotice = viewModel::clearEditorNotice
                )
            }
        }
    ) { scaffoldPadding ->
        // 绑定每页身份, 防止增删固定版块时错页复用状态
        HorizontalPager(
            modifier = Modifier.fillMaxSize(),
            state = pagerState,
            key = { index ->
                when (val tab = tabs.getOrNull(index = index)) {
                    HomeTab.Latest -> "latest"
                    HomeTab.Recommended -> "recommended"
                    is HomeTab.PinnedForum -> "forum_${tab.forum.nodeId}"
                    null -> "empty_$index"
                }
            }
        ) { page ->
            val isCurrentPage = page == pagerState.currentPage
            when (val tab = tabs.getOrNull(index = page)) {
                HomeTab.Latest -> HomeThreadList(
                    items = latest,
                    contentPadding = scaffoldPadding,
                    modifier = Modifier.fillMaxSize(),
                    onOpenThread = onOpenThread,
                    onReachTop = {
                        if (isCurrentPage) immersiveScrollState.expand()
                    }
                )
                HomeTab.Recommended -> HomeThreadList(
                    items = recommended,
                    contentPadding = scaffoldPadding,
                    modifier = Modifier.fillMaxSize(),
                    onOpenThread = onOpenThread,
                    onReachTop = {
                        if (isCurrentPage) immersiveScrollState.expand()
                    }
                )
                is HomeTab.PinnedForum -> {
                    val forumItems = remember(key1 = tab.forum.nodeId) {
                        viewModel.pinnedForumThreads(nodeId = tab.forum.nodeId)
                    }.collectAsLazyPagingItems()
                    HomeThreadList(
                        items = forumItems,
                        contentPadding = scaffoldPadding,
                        modifier = Modifier.fillMaxSize(),
                        onOpenThread = onOpenThread,
                        onReachTop = {
                            if (isCurrentPage) immersiveScrollState.expand()
                        }
                    )
                }
                null -> Unit
            }
        }
    }
}

/**
 * 首页瀑布流帖子列表, 统一承载首次加载、空态、追加分页与触顶恢复回调
 * @param items Paging 3 帖子分页数据流
 * @param contentPadding 来自 [UotanScaffold] 的合并安全区与顶底栏避让内边距
 * @param modifier 外部修饰符
 * @param onOpenThread 点击帖子卡片回调
 * @param onReachTop 列表通过惯性快速滚回最顶部时的兜底回调, 确保沉浸态不会卡死
 */
@Composable
private fun HomeThreadList(
    items: LazyPagingItems<HomeThread>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onOpenThread: (Long) -> Unit,
    onReachTop: () -> Unit = {}
) {
    val gridState = rememberLazyStaggeredGridState()
    LaunchedEffect(key1 = gridState.canScrollBackward) {
        if (!gridState.canScrollBackward) {
            onReachTop()
        }
    }

    LazyVerticalStaggeredGrid(
        modifier = modifier,
        state = gridState,
        columns = StaggeredGridCells
            .Adaptive(minSize = 280.dp),
        horizontalArrangement = Arrangement
            .spacedBy(space = 12.dp),
        verticalItemSpacing = 12.dp,
        contentPadding = contentPadding
    ) {
        item(
            key = "refresh-state",
            span = StaggeredGridItemSpan.FullLine
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (items.loadState.refresh) {
                    is LoadState.Loading -> HomeLoadingState()
                    is LoadState.Error -> HomeErrorState(onRetry = items::retry)
                    is LoadState.NotLoading -> if (items.itemCount == 0) {
                        Text(
                            text = stringResource(resource = Res.string.none_post),
                            modifier = Modifier.padding(all = 32.dp),
                            color = uotanColors.onBackgroundSecondary,
                        )
                    }
                }
            }
        }
        items(
            count = items.itemCount,
            key = items.itemKey { item -> item.threadId },
        ) { index ->
            items[index]?.let { item ->
                Thread(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .animateItem(
                            placementSpec = spring(
                                dampingRatio = 0.82f,
                                stiffness = 380f,
                                visibilityThreshold = IntOffset.VisibilityThreshold
                            )
                        ),
                    title = item.title,
                    description = item.description,
                    coverUrl = item.coverUrl,
                    images = item.images,
                    imageTotal = item.imageTotal,
                    author = item.author,
                    avatarUrls = item.avatarUrls,
                    timestamp = item.timestamp,
                    viewCount = item.viewCount.toString(),
                    replyCount = item.replyCount.toString(),
                    onThreadClick = { onOpenThread(item.threadId) },
                )
            }
        }
        item(
            key = "append-state",
            span = StaggeredGridItemSpan.FullLine
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (items.loadState.append) {
                    is LoadState.Loading -> HomeLoadingState()
                    is LoadState.Error -> HomeErrorState(onRetry = items::retry)
                    is LoadState.NotLoading -> Spacer(modifier = Modifier.height(height = 8.dp))
                }
            }
        }
    }
}

/** 首页加载反馈只占用列表局部，不遮挡可继续浏览的旧页内容。 */
@Composable
private fun HomeLoadingState() {
    Row(
        modifier = Modifier.padding(all = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(size = 22.dp))
        Text(
            text = stringResource(resource = Res.string.loading),
            color = uotanColors.onBackgroundSecondary,
        )
    }
}

/** 首页错误反馈保留已加载内容，并允许 Paging 3 重试失败的原页。 */
@Composable
private fun HomeErrorState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.padding(all = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(resource = Res.string.network_request_failed),
            color = uotanColors.onBackgroundSecondary,
        )
        Button(onClick = onRetry) {
            Text(text = stringResource(resource = Res.string.retry))
        }
    }
}
