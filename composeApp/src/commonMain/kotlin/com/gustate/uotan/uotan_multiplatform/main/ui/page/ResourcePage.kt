package com.gustate.uotan.uotan_multiplatform.main.ui.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.gustate.uotan.uotan_multiplatform.content.ResourceViewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors

/**
 * 迁移旧版推荐横列、最新纵列与分类弹层，三个数据列表均由 Paging 3 按需加载。
 * 只组合现有 Material 组件和项目主题，不新增文字组件或资源卡片组件。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourcePage() {
    val viewModel = viewModel { ResourceViewModel() }
    val recommended = viewModel.recommended.collectAsLazyPagingItems()
    val resources = viewModel.resources.collectAsLazyPagingItems()
    val category by viewModel.category.collectAsState()
    var showCategories by rememberSaveable { mutableStateOf(value = false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(all = 12.dp),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        item(key = "heading") {
            Text(text = "资源", color = uotanColors.onBackgroundPrimary)
            TextButton(onClick = { recommended.refresh(); resources.refresh() }) {
                Text(text = "刷新")
            }
            Text(text = "推荐资源", color = uotanColors.onBackgroundPrimary)
        }
        item(key = "recommend-refresh") {
            when (recommended.loadState.refresh) {
                is LoadState.Loading -> CircularProgressIndicator()
                is LoadState.Error -> {
                    Text(text = "推荐资源加载失败", color = uotanColors.onBackgroundPrimary)
                    Button(onClick = { recommended.retry() }) { Text(text = "重试") }
                }
                is LoadState.NotLoading -> if (recommended.itemCount == 0) {
                    Text(text = "暂无推荐资源", color = uotanColors.onBackgroundSecondary)
                }
            }
        }
        item(key = "recommendations") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) {
                items(count = recommended.itemCount, key = recommended.itemKey { it.resourceId }) { index ->
                    val resource = recommended[index]
                    if (resource != null) {
                        Card(
                            modifier = Modifier.width(width = 240.dp),
                            colors = CardDefaults.cardColors(containerColor = uotanColors.card)
                        ) {
                            Column(modifier = Modifier.padding(all = 16.dp)) {
                                Text(text = resource.title, color = uotanColors.onCardPrimary,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(text = resource.tagLine, color = uotanColors.onCardSecondary,
                                    maxLines = 3, overflow = TextOverflow.Ellipsis)
                                Text(text = resource.username, color = uotanColors.onCardSecondary)
                            }
                        }
                    }
                }
                item(key = "append") {
                    when (recommended.loadState.append) {
                        is LoadState.Loading -> CircularProgressIndicator()
                        is LoadState.Error -> Button(onClick = { recommended.retry() }) {
                            Text(text = "加载更多失败，重试")
                        }
                        is LoadState.NotLoading -> Unit
                    }
                }
            }
        }
        item(key = "filter") {
            TextButton(onClick = { showCategories = true }) {
                Text(text = category?.title ?: "全部分类")
            }
            Text(text = "最新资源", color = uotanColors.onBackgroundPrimary)
        }
        item(key = "refresh") {
            when (resources.loadState.refresh) {
                is LoadState.Loading -> CircularProgressIndicator()
                is LoadState.Error -> {
                    Text(text = "资源加载失败", color = uotanColors.onBackgroundPrimary)
                    Button(onClick = { resources.retry() }) { Text(text = "重试") }
                }
                is LoadState.NotLoading -> if (resources.itemCount == 0) {
                    Text(text = "该分类暂无资源", color = uotanColors.onBackgroundSecondary)
                }
            }
        }
        items(count = resources.itemCount, key = resources.itemKey { it.resourceId }) { index ->
            val resource = resources[index]
            if (resource != null) {
                ListItem(
                    headlineContent = { Text(text = resource.title) },
                    supportingContent = {
                        Text(text = "${resource.tagLine}\n${resource.username} · 下载 ${resource.downloadCount} · 评分 ${resource.ratingAverage}")
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = uotanColors.card,
                        headlineColor = uotanColors.onCardPrimary,
                        supportingColor = uotanColors.onCardSecondary
                    )
                )
            }
        }
        item(key = "append") {
            when (resources.loadState.append) {
                is LoadState.Loading -> CircularProgressIndicator()
                is LoadState.Error -> Button(onClick = { resources.retry() }) {
                    Text(text = "加载更多失败，重试")
                }
                is LoadState.NotLoading -> Unit
            }
        }
    }
    if (showCategories) {
        // 仅打开弹层时订阅分类流，不在资源页启动时预抓所有分类。
        val categories = viewModel.categories.collectAsLazyPagingItems()
        ModalBottomSheet(
            onDismissRequest = { showCategories = false },
            containerColor = uotanColors.background
        ) {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item(key = "all") {
                    TextButton(onClick = {
                        viewModel.selectCategory(category = null)
                        showCategories = false
                    }) { Text(text = "全部分类") }
                    TextButton(onClick = { categories.refresh() }) { Text(text = "刷新分类") }
                }
                item(key = "refresh") {
                    when (categories.loadState.refresh) {
                        is LoadState.Loading -> CircularProgressIndicator()
                        is LoadState.Error -> Button(onClick = { categories.retry() }) {
                            Text(text = "分类加载失败，重试")
                        }
                        is LoadState.NotLoading -> if (categories.itemCount == 0) {
                            Text(text = "暂无分类", color = uotanColors.onBackgroundSecondary)
                        }
                    }
                }
                items(count = categories.itemCount, key = categories.itemKey { it.categoryId }) { index ->
                    val item = categories[index]
                    if (item != null) {
                        TextButton(onClick = {
                            viewModel.selectCategory(category = item)
                            showCategories = false
                        }) { Text(text = item.title) }
                    }
                }
                item(key = "append") {
                    when (categories.loadState.append) {
                        is LoadState.Loading -> CircularProgressIndicator()
                        is LoadState.Error -> Button(onClick = { categories.retry() }) {
                            Text(text = "加载更多分类失败，重试")
                        }
                        is LoadState.NotLoading -> Unit
                    }
                }
            }
        }
    }
}