package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeThread
import com.gustate.uotan.uotan_multiplatform.main.home.ui.HomeTaskBar
import com.gustate.uotan.uotan_multiplatform.main.home.ui.top.NormalTopBar
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.card.Thread
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.network_request_failed
import uotan_multiplatform.composeapp.generated.resources.none_post
import uotan_multiplatform.composeapp.generated.resources.retry

/** 首页保留两条有真实数据源的分页流，并让顶部、底部操作与当前页面行为一致。 */
@Composable
fun HomePage(
    viewModel: HomeViewModel,
    contentPadding: PaddingValues,
    onPost: () -> Unit,
    onSearch: () -> Unit,
    onOpenThread: (Long) -> Unit,
) {
    val shadingContext = rememberShadingContext()
    val latest = viewModel.latest.collectAsLazyPagingItems()
    val recommended = viewModel.recommended.collectAsLazyPagingItems()
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val layoutDirection = LocalLayoutDirection.current
    val topPadding = contentPadding.calculateTopPadding()
    val bottomPadding = contentPadding.calculateBottomPadding()
    val startPadding = contentPadding.calculateStartPadding(layoutDirection)

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            modifier = Modifier
                .fillMaxSize()
                .shadingSource(context = shadingContext),
            state = pagerState
        ) { page ->
            HomeThreadList(
                items = if (page == 0) latest else recommended,
                contentPadding = PaddingValues(
                    top = topPadding + 98.dp,
                    bottom = bottomPadding + 72.dp,
                    start = startPadding,
                ),
                modifier = Modifier.fillMaxSize(),
                onOpenThread = onOpenThread,
            )
        }
        NormalTopBar(
            modifier = Modifier.padding(start = startPadding),
            shadingContext = shadingContext,
            paddingValues = PaddingValues(top = topPadding),
            selectedTabIndex = pagerState.currentPage,
            onSearchClick = onSearch,
            onNewPostClick = onPost,
            onTabChange = { index ->
                scope.launch { pagerState.animateScrollToPage(page = index) }
            },
        )
        HomeTaskBar(
            modifier = Modifier
                .padding(
                    start = startPadding + 14.dp,
                    end = 14.dp,
                    bottom = bottomPadding + 8.dp,
                )
                .align(Alignment.BottomCenter),
            backdrop = shadingContext.backdrop,
            onSearchBoxClick = onSearch,
            onPostButtonClick = onPost,
        )
    }
}

/** 显示统一主题卡片，并分别处理首次加载、空态、追加加载及可重试错误。 */
@Composable
private fun HomeThreadList(
    items: LazyPagingItems<HomeThread>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onOpenThread: (Long) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "refresh-state") {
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
        items(
            count = items.itemCount,
            key = items.itemKey { item -> item.threadId },
        ) { index ->
            items[index]?.let { item ->
                Thread(
                    modifier = Modifier.widthIn(max = 960.dp),
                    title = item.title,
                    description = item.description,
                    coverUrl = item.coverUrl,
                    author = item.author,
                    avatarUrl = item.avatarUrl.orEmpty(),
                    timestamp = item.timestamp,
                    viewCount = item.viewCount.toString(),
                    replyCount = item.replyCount.toString(),
                    // 旧首页主题卡片打开 canonical 网页；改用稳定 threadId 进入原生详情。
                    onThreadClick = { onOpenThread(item.threadId) },
                )
            }
        }
        item(key = "append-state") {
            when (items.loadState.append) {
                is LoadState.Loading -> HomeLoadingState()
                is LoadState.Error -> HomeErrorState(onRetry = items::retry)
                is LoadState.NotLoading -> Spacer(modifier = Modifier.height(height = 8.dp))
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
