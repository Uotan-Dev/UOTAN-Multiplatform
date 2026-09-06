package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeThread
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.card.Thread
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.latest
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.network_request_failed
import uotan_multiplatform.composeapp.generated.resources.none_post
import uotan_multiplatform.composeapp.generated.resources.post
import uotan_multiplatform.composeapp.generated.resources.recommend
import uotan_multiplatform.composeapp.generated.resources.refresh
import uotan_multiplatform.composeapp.generated.resources.retry
import uotan_multiplatform.composeapp.generated.resources.search
import uotan_multiplatform.composeapp.generated.resources.search_all
import uotan_multiplatform.composeapp.generated.resources.search_bar_icon

/**
 * 迁移旧版最新/推荐双页：首页视觉仍由固定搜索头与双标签承载，数据改为真实 API 的 Paging 3 流。
 * 搜索入口暂时打开站内搜索；发布入口进入原生 Compose 发布垂直切片。
 */
@Composable
fun HomePage(
    viewModel: HomeViewModel,
    onPost: () -> Unit,
) {
    val latest = viewModel.latest.collectAsLazyPagingItems()
    val recommended = viewModel.recommended.collectAsLazyPagingItems()
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 })
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            HomeThreadList(
                items = if (page == 0) latest else recommended,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = uotanColors.background)
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, top = 6.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .height(height = 48.dp)
                        .weight(weight = 1f)
                        .background(color = uotanColors.card)
                        .clickable { openUrl(url = "${Utils.baseUrl}/search/") }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                ) {
                    Icon(
                        painter = painterResource(resource = Res.drawable.search_bar_icon),
                        contentDescription = stringResource(resource = Res.string.search),
                        tint = uotanColors.onCardSecondary,
                    )
                    Text(
                        text = stringResource(resource = Res.string.search_all),
                        color = uotanColors.onCardSecondary,
                    )
                }
                TextButton(onClick = onPost) {
                    Text(text = stringResource(resource = Res.string.post))
                }
                TextButton(
                    onClick = {
                        if (pagerState.currentPage == 0) latest.refresh() else recommended.refresh()
                    },
                ) {
                    Text(text = stringResource(resource = Res.string.refresh))
                }
            }
            SecondaryTabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = uotanColors.background,
                divider = {},
            ) {
                listOf(Res.string.latest, Res.string.recommend).forEachIndexed { index, label ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(page = index) } },
                        text = {
                            Text(
                                text = stringResource(resource = label),
                                fontWeight = if (pagerState.currentPage == index) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                            )
                        },
                    )
                }
            }
        }
    }
}

/** 显示统一主题卡片，并分别处理首次加载、空态、追加加载及可重试错误。 */
@Composable
private fun HomeThreadList(
    items: LazyPagingItems<HomeThread>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = 112.dp, bottom = 24.dp),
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
                    onThreadClick = { openUrl(url = item.url) },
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
