package com.gustate.uotan.uotan_multiplatform.main.ui.page

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.gustate.uotan.uotan_multiplatform.content.ResourceViewModel
import com.gustate.uotan.uotan_multiplatform.content.model.ResourceItem
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.all_categories
import uotan_multiplatform.composeapp.generated.resources.category_load_failed
import uotan_multiplatform.composeapp.generated.resources.download_and_rating
import uotan_multiplatform.composeapp.generated.resources.filter_categories
import uotan_multiplatform.composeapp.generated.resources.latest_resources
import uotan_multiplatform.composeapp.generated.resources.load_more_failed
import uotan_multiplatform.composeapp.generated.resources.no_categories
import uotan_multiplatform.composeapp.generated.resources.no_recommended_resources
import uotan_multiplatform.composeapp.generated.resources.no_resources_in_category
import uotan_multiplatform.composeapp.generated.resources.recommended_resources
import uotan_multiplatform.composeapp.generated.resources.refresh
import uotan_multiplatform.composeapp.generated.resources.refresh_categories
import uotan_multiplatform.composeapp.generated.resources.resource
import uotan_multiplatform.composeapp.generated.resources.resource_load_failed
import uotan_multiplatform.composeapp.generated.resources.retry

/**
 * 对照旧 ResFragment 保留推荐横列、最新列表和分类底部弹层。
 * 手机使用紧凑列表，宽屏使用自适应网格；三组数据都由 Paging 3 独立管理状态。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourcePage(
    modifier: Modifier = Modifier,
    onOpenResource: (Long) -> Unit,
    onPublishResource: () -> Unit,
) {
    val viewModel = viewModel { ResourceViewModel() }
    val recommended = viewModel.recommended.collectAsLazyPagingItems()
    val resources = viewModel.resources.collectAsLazyPagingItems()
    val category by viewModel.category.collectAsState()
    var showCategories by rememberSaveable { mutableStateOf(value = false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize().statusBarsPadding()) {
        val wide = maxWidth >= 600.dp
        if (wide) {
            WideResourceContent(
                recommended = recommended,
                resources = resources,
                categoryTitle = category?.title,
                onRefresh = { recommended.refresh(); resources.refresh() },
                onFilter = { showCategories = true },
                onOpenResource = onOpenResource,
                onPublishResource = onPublishResource,
            )
        } else {
            CompactResourceContent(
                recommended = recommended,
                resources = resources,
                categoryTitle = category?.title,
                onRefresh = { recommended.refresh(); resources.refresh() },
                onFilter = { showCategories = true },
                onOpenResource = onOpenResource,
                onPublishResource = onPublishResource,
            )
        }
    }

    if (showCategories) {
        val categories = viewModel.categories.collectAsLazyPagingItems()
        ModalBottomSheet(
            onDismissRequest = { showCategories = false },
            containerColor = uotanColors.background,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(space = 4.dp),
            ) {
                item(key = "all") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = {
                            viewModel.selectCategory(category = null)
                            showCategories = false
                        }) { Text(text = stringResource(Res.string.all_categories)) }
                        TextButton(onClick = { categories.refresh() }) {
                            Text(text = stringResource(Res.string.refresh_categories))
                        }
                    }
                }
                item(key = "refresh-state") {
                    PagingState(
                        loadState = categories.loadState.refresh,
                        isEmpty = categories.itemCount == 0,
                        emptyText = stringResource(Res.string.no_categories),
                        errorText = stringResource(Res.string.category_load_failed),
                        onRetry = categories::retry,
                    )
                }
                items(count = categories.itemCount, key = categories.itemKey { it.categoryId }) { index ->
                    categories[index]?.let { item ->
                        ListItem(
                            modifier = Modifier.clickable {
                                viewModel.selectCategory(category = item)
                                showCategories = false
                            },
                            headlineContent = { Text(text = item.title) },
                            supportingContent = item.description.takeIf(String::isNotBlank)?.let { description ->
                                { Text(text = description, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                            },
                            colors = resourceListItemColors(),
                        )
                    }
                }
                item(key = "append-state") {
                    AppendState(loadState = categories.loadState.append, onRetry = categories::retry)
                }
            }
        }
    }
}

/** 手机布局延续旧版推荐横列与最新纵列，筛选状态直接显示在按钮上。 */
@Composable
private fun CompactResourceContent(
    recommended: LazyPagingItems<ResourceItem>,
    resources: LazyPagingItems<ResourceItem>,
    categoryTitle: String?,
    onRefresh: () -> Unit,
    onFilter: () -> Unit,
    onOpenResource: (Long) -> Unit,
    onPublishResource: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(all = 12.dp),
        verticalArrangement = Arrangement.spacedBy(space = 10.dp),
    ) {
        item(key = "header") { ResourceHeader(onRefresh = onRefresh, onPublish = onPublishResource) }
        item(key = "recommended-title") { SectionTitle(text = stringResource(Res.string.recommended_resources)) }
        item(key = "recommended-state") {
            PagingState(
                loadState = recommended.loadState.refresh,
                isEmpty = recommended.itemCount == 0,
                emptyText = stringResource(Res.string.no_recommended_resources),
                errorText = stringResource(Res.string.resource_load_failed),
                onRetry = recommended::retry,
            )
        }
        item(key = "recommended") { RecommendedResources(items = recommended, onOpenResource = onOpenResource) }
        item(key = "filter") { FilterHeader(categoryTitle = categoryTitle, onFilter = onFilter) }
        item(key = "resource-state") {
            PagingState(
                loadState = resources.loadState.refresh,
                isEmpty = resources.itemCount == 0,
                emptyText = stringResource(Res.string.no_resources_in_category),
                errorText = stringResource(Res.string.resource_load_failed),
                onRetry = resources::retry,
            )
        }
        items(count = resources.itemCount, key = resources.itemKey { it.resourceId }) { index ->
            resources[index]?.let { ResourceListItem(resource = it, onOpenResource = onOpenResource) }
        }
        item(key = "append-state") { AppendState(resources.loadState.append, resources::retry) }
    }
}

/** 宽屏将最新资源改为自适应网格，同时保持推荐区和筛选区横跨整行。 */
@Composable
private fun WideResourceContent(
    recommended: LazyPagingItems<ResourceItem>,
    resources: LazyPagingItems<ResourceItem>,
    categoryTitle: String?,
    onRefresh: () -> Unit,
    onFilter: () -> Unit,
    onOpenResource: (Long) -> Unit,
    onPublishResource: () -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(all = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) { ResourceHeader(onRefresh = onRefresh, onPublish = onPublishResource) }
        item(key = "recommended-title", span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle(text = stringResource(Res.string.recommended_resources))
        }
        item(key = "recommended-state", span = { GridItemSpan(maxLineSpan) }) {
            PagingState(
                loadState = recommended.loadState.refresh,
                isEmpty = recommended.itemCount == 0,
                emptyText = stringResource(Res.string.no_recommended_resources),
                errorText = stringResource(Res.string.resource_load_failed),
                onRetry = recommended::retry,
            )
        }
        item(key = "recommended", span = { GridItemSpan(maxLineSpan) }) {
            RecommendedResources(items = recommended, onOpenResource = onOpenResource)
        }
        item(key = "filter", span = { GridItemSpan(maxLineSpan) }) {
            FilterHeader(categoryTitle = categoryTitle, onFilter = onFilter)
        }
        item(key = "resource-state", span = { GridItemSpan(maxLineSpan) }) {
            PagingState(
                loadState = resources.loadState.refresh,
                isEmpty = resources.itemCount == 0,
                emptyText = stringResource(Res.string.no_resources_in_category),
                errorText = stringResource(Res.string.resource_load_failed),
                onRetry = resources::retry,
            )
        }
        items(count = resources.itemCount, key = resources.itemKey { it.resourceId }) { index ->
            resources[index]?.let { ResourceCard(resource = it, onOpenResource = onOpenResource) }
        }
        item(key = "append-state", span = { GridItemSpan(maxLineSpan) }) {
            AppendState(resources.loadState.append, resources::retry)
        }
    }
}

@Composable
private fun ResourceHeader(onRefresh: () -> Unit, onPublish: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.resource),
            color = uotanColors.onBackgroundPrimary,
            style = MaterialTheme.typography.headlineSmall,
        )
        Row {
            TextButton(onClick = onRefresh) { Text(text = stringResource(Res.string.refresh)) }
            TextButton(onClick = onPublish) { Text(text = "发布资源") }
        }
    }
}

@Composable
private fun FilterHeader(categoryTitle: String?, onFilter: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionTitle(text = stringResource(Res.string.latest_resources))
        TextButton(onClick = onFilter) {
            Text(text = categoryTitle ?: stringResource(Res.string.filter_categories))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, color = uotanColors.onBackgroundPrimary, style = MaterialTheme.typography.titleMedium)
}

/** 推荐横列保留旧版发现入口，并在尾部独立呈现追加加载与错误。 */
@Composable
private fun RecommendedResources(items: LazyPagingItems<ResourceItem>, onOpenResource: (Long) -> Unit) {
    if (items.itemCount == 0) return
    LazyRow(horizontalArrangement = Arrangement.spacedBy(space = 10.dp)) {
        items(count = items.itemCount, key = items.itemKey { it.resourceId }) { index ->
            items[index]?.let { resource -> ResourceCard(resource = resource, onOpenResource = onOpenResource, modifier = Modifier.width(260.dp)) }
        }
        item(key = "append-state") { AppendState(items.loadState.append, items::retry) }
    }
}

@Composable
private fun ResourceListItem(resource: ResourceItem, onOpenResource: (Long) -> Unit) {
    ListItem(
        // 旧逻辑直接打开 resource.url，无法承载评论、权限和下载闭环；改为原生详情导航。
        modifier = Modifier.clickable { onOpenResource(resource.resourceId) },
        headlineContent = { Text(text = resource.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(space = 3.dp)) {
                Text(text = resource.tagLine, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(text = resource.username)
                Text(text = stringResource(Res.string.download_and_rating, resource.downloadCount, resource.ratingAverage))
            }
        },
        colors = resourceListItemColors(),
    )
}

@Composable
private fun ResourceCard(resource: ResourceItem, onOpenResource: (Long) -> Unit, modifier: Modifier = Modifier) {
    Card(
        // 旧逻辑打开网页资源地址；改为传递稳定 resourceId 给类型安全导航。
        modifier = modifier.fillMaxWidth().clickable { onOpenResource(resource.resourceId) },
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        shape = ContinuousRoundedRectangle(size = 18.dp),
    ) {
        Column(modifier = Modifier.padding(all = 16.dp), verticalArrangement = Arrangement.spacedBy(space = 6.dp)) {
            Text(
                text = resource.title,
                color = uotanColors.onCardPrimary,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = resource.tagLine,
                color = uotanColors.onCardSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = resource.username, color = uotanColors.onCardSecondary)
            Text(
                text = stringResource(Res.string.download_and_rating, resource.downloadCount, resource.ratingAverage),
                color = uotanColors.onCardSecondary,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

/** 首次加载、首次错误和空态互斥，避免加载时短暂显示空态。 */
@Composable
private fun PagingState(
    loadState: LoadState,
    isEmpty: Boolean,
    emptyText: String,
    errorText: String,
    onRetry: () -> Unit,
) {
    when (loadState) {
        is LoadState.Loading -> Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
        }
        is LoadState.Error -> ErrorAction(text = errorText, onRetry = onRetry)
        is LoadState.NotLoading -> if (isEmpty) {
            Text(text = emptyText, color = uotanColors.onBackgroundSecondary)
        }
    }
}

/** 追加错误只占列表尾部，不覆盖已经成功展示的资源。 */
@Composable
private fun AppendState(loadState: LoadState, onRetry: () -> Unit) {
    when (loadState) {
        is LoadState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        is LoadState.Error -> ErrorAction(text = stringResource(Res.string.load_more_failed), onRetry = onRetry)
        is LoadState.NotLoading -> Unit
    }
}

@Composable
private fun ErrorAction(text: String, onRetry: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) {
        Text(text = text, color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry) { Text(text = stringResource(Res.string.retry)) }
    }
}

@Composable
private fun resourceListItemColors() = ListItemDefaults.colors(
    containerColor = uotanColors.card,
    headlineColor = uotanColors.onCardPrimary,
    supportingColor = uotanColors.onCardSecondary,
)
