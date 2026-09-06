package com.gustate.uotan.uotan_multiplatform.main.ui.page

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.gustate.uotan.uotan_multiplatform.main.section.SectionNode
import com.gustate.uotan.uotan_multiplatform.main.section.SectionViewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.network_request_failed
import uotan_multiplatform.composeapp.generated.resources.none_post
import uotan_multiplatform.composeapp.generated.resources.retry
import uotan_multiplatform.composeapp.generated.resources.section

/**
 * 将旧版左侧大类/右侧版块布局映射为单向状态：根节点稳定保留，子节点按所选根节点分页。
 * API 尚未提供“我的关注”，因此不伪造首项；论坛节点点击使用后端 nodeId 形成标准站内入口。
 */
@Composable
fun SectionPage(
    modifier: Modifier,
    viewModel: SectionViewModel,
) {
    val state by viewModel.uiState.collectAsState()
    val children = viewModel.children.collectAsLazyPagingItems()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Text(
            text = stringResource(resource = Res.string.section),
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            color = uotanColors.onBackgroundPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        when {
            state.isLoadingRoots && state.roots.isEmpty() -> SectionLoadingState()
            state.rootError != null && state.roots.isEmpty() -> SectionErrorState(
                message = state.rootError.orEmpty(),
                onRetry = viewModel::refreshRoots,
            )
            state.roots.isEmpty() -> SectionEmptyState()
            else -> Row(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .width(width = 120.dp)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(start = 10.dp, end = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(space = 6.dp),
                ) {
                    items(
                        items = state.roots,
                        key = { root -> root.nodeId },
                    ) { root ->
                        val selected = state.selectedRoot?.nodeId == root.nodeId
                        Text(
                            text = root.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (selected) uotanColors.card else uotanColors.background,
                                )
                                .clickable { viewModel.selectRoot(root = root) }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            color = if (selected) {
                                uotanColors.onCardPrimary
                            } else {
                                uotanColors.onBackgroundSecondary
                            },
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(end = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(space = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    item(key = "refresh-state") {
                        when (children.loadState.refresh) {
                            is LoadState.Loading -> SectionLoadingState()
                            is LoadState.Error -> SectionErrorState(
                                message = stringResource(resource = Res.string.network_request_failed),
                                onRetry = children::retry,
                            )
                            is LoadState.NotLoading -> if (children.itemCount == 0) {
                                SectionEmptyState()
                            }
                        }
                    }
                    items(
                        count = children.itemCount,
                        key = children.itemKey { node -> node.nodeId },
                    ) { index ->
                        children[index]?.let { node ->
                            SectionNodeCard(
                                node = node,
                                onClick = { openSectionNode(node = node) },
                            )
                        }
                    }
                    item(key = "append-state") {
                        when (children.loadState.append) {
                            is LoadState.Loading -> SectionLoadingState()
                            is LoadState.Error -> SectionErrorState(
                                message = stringResource(resource = Res.string.network_request_failed),
                                onRetry = children::retry,
                            )
                            is LoadState.NotLoading -> Unit
                        }
                    }
                }
            }
        }
    }
}

/** 版块卡片直接组合 Material 组件，不为普通文字增加包装组件。 */
@Composable
private fun SectionNodeCard(
    node: SectionNode,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = node.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            supportingContent = node.description.takeIf(String::isNotBlank)?.let { description ->
                {
                    Text(
                        text = description,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            trailingContent = if (node.childCount > 0) {
                { Text(text = node.childCount.toString()) }
            } else {
                null
            },
            colors = ListItemDefaults.colors(
                containerColor = uotanColors.card,
                headlineColor = uotanColors.onCardPrimary,
                supportingColor = uotanColors.onCardSecondary,
                trailingIconColor = uotanColors.onCardSecondary,
            ),
        )
    }
}

/** 论坛节点可直接浏览；分类容器也使用 XenForo 标准 nodes 路径，不猜 slug。 */
private fun openSectionNode(node: SectionNode) {
    val path = if (node.type.equals(other = "Forum", ignoreCase = true)) "forums" else "nodes"
    openUrl(url = "${Utils.baseUrl}/$path/${node.nodeId}/")
}

/** 根目录或子目录加载反馈。 */
@Composable
private fun SectionLoadingState() {
    Row(
        modifier = Modifier.padding(all = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(resource = Res.string.loading),
            color = uotanColors.onBackgroundSecondary,
        )
    }
}

/** 错误保留在对应列表区域，并允许重试原请求。 */
@Composable
private fun SectionErrorState(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(all = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = message, color = uotanColors.onBackgroundSecondary)
        Button(onClick = onRetry) {
            Text(text = stringResource(resource = Res.string.retry))
        }
    }
}

/** 空目录是合法业务状态，不与网络失败混淆。 */
@Composable
private fun SectionEmptyState() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(all = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(resource = Res.string.none_post),
            color = uotanColors.onBackgroundSecondary,
        )
    }
}
