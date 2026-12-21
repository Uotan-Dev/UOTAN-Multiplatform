package com.gustate.uotan.uotan_multiplatform.resource.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceDetail
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceReview
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.BaseDialog
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.DialogButtonConfig
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.kyant.capsule.ContinuousRoundedRectangle

/** 资源详情页覆盖加载、失败、内容、评论空态和宽屏双栏。 */
@Composable
fun ResourceDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: ResourceDetailViewModel,
    navBackStack: UotanNavBackStack
) {
    val state by viewModel.uiState.collectAsState()
    val screenShadingContext = rememberShadingContext()
    val topBarState = rememberTopBarState()
    LaunchedEffect(key1 = viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ResourceDetailEffect.OpenUrl ->
                    openUrl(effect.url)
                is ResourceDetailEffect.RequireLogin ->
                    navBackStack.addSingleTop(
                        destination = UotanNavDestination.Login
                    )
                is ResourceDetailEffect.Message ->
                    SnackbarManager
                        .show(message = effect.text)
            }
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color = uotanColors.background)
            .shadingSource(context = screenShadingContext)
    ) {
        val contentShadingContext = rememberShadingContext()
        AnimatedContent(
            modifier = Modifier
                .shadingSource(
                    context = contentShadingContext
                ),
            targetState = state.resource to state.loadError,
            label = "resource-detail-state"
        ) { [resource, error] ->
            when {
                resource != null -> ResourceDetailContent(state, viewModel)
                state.isLoading -> CenterState { CircularProgressIndicator() }
                else -> CenterState {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(error ?: "资源加载失败", color = MaterialTheme.colorScheme.error)
                        Button(onClick = viewModel::refresh) { Text("重试") }
                    }
                }
            }
        }
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = topBarState,
            title = state.resource?.title ?: "资源详情",
            expandHeight = scrollableHeight,
            onLeftIconClick = { navBackStack.popBack() },
        )
    }
    if (state.isReviewEditorVisible) {
        BaseDialog(
            title = "发布评论",
            buttons = listOf(
                DialogButtonConfig(
                    text = "取消",
                    onClick = viewModel::closeReviewEditor,
                ),
                DialogButtonConfig(
                    text = if (state.isSubmittingReview) "发布中" else "发布",
                    onClick = viewModel::submitReview,
                ),
            ),
            shadingContext = screenShadingContext,
            onDismissRequest = viewModel::closeReviewEditor,
        ) {
            ReviewEditor(state, viewModel)
        }
    }
}

/** 宽屏将正文与动作/评论分栏，窄屏保持单列并限制内容最大宽度。 */
@Composable
private fun ResourceDetailContent(state: ResourceDetailUiState, viewModel: ResourceDetailViewModel) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = scrollableHeight + 12.dp, end = 16.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item("content") {
                val resource = checkNotNull(state.resource)
                if (wide) {
                    Row(modifier = Modifier.widthIn(max = 1180.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1.35f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ResourceSummary(resource)
                            ResourceDescription(resource.description)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ResourceActions(resource, viewModel)
                            ReviewsHeader(resource, viewModel)
                            ReviewsContent(state, viewModel)
                        }
                    }
                } else {
                    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResourceSummary(resource)
                        ResourceActions(resource, viewModel)
                        ResourceDescription(resource.description)
                        ReviewsHeader(resource, viewModel)
                        ReviewsContent(state, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResourceSummary(resource: ResourceDetail) = ResourceCard {
    Text(resource.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = uotanColors.onCardPrimary)
    Text(resource.tagLine, color = uotanColors.onCardSecondary)
    Text("${resource.username} · ${resource.detailedType}", color = uotanColors.onCardSecondary)
    Text("下载 ${resource.downloadCount} · 浏览 ${resource.viewCount} · 评分 ${resource.ratingAverage}（${resource.ratingCount}）", color = uotanColors.onCardSecondary)
    resource.currentVersion?.let { Text("当前版本 ${it.versionString} · ${it.fileCount} 个文件", color = uotanColors.onCardSecondary) }
}

@Composable
private fun ResourceActions(resource: ResourceDetail, viewModel: ResourceDetailViewModel) = ResourceCard {
    val actionText = when {
        resource.purchase != null -> listOfNotNull(resource.price?.toString(), resource.currency).joinToString(" ").ifBlank { "购买" }
        resource.permissions.canDownload -> if (resource.currentVersion?.hasDownloaded == true) "再次下载" else "下载"
        else -> "不可下载"
    }
    Button(onClick = viewModel::performPrimaryAction, enabled = resource.permissions.canDownload || resource.purchase != null, modifier = Modifier.fillMaxWidth(), colors = filledButtonColors()) {
        Text(actionText)
    }
    resource.externalUrl?.let { TextButton(onClick = { openUrl(it) }) { Text("项目主页") } }
    resource.supportUrl?.let { TextButton(onClick = { openUrl(it) }) { Text("支持页面") } }
}

@Composable
private fun ResourceDescription(description: String) = ResourceCard {
    Text("资源说明", style = MaterialTheme.typography.titleMedium, color = uotanColors.onCardPrimary)
    if (description.isBlank()) Text("暂无说明", color = uotanColors.onCardSecondary)
    else Text(description, modifier = Modifier.animateContentSize(), color = uotanColors.onCardPrimary)
}

@Composable
private fun ReviewsHeader(resource: ResourceDetail, viewModel: ResourceDetailViewModel) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("评论（${resource.reviewCount}）", style = MaterialTheme.typography.titleMedium, color = uotanColors.onBackgroundPrimary)
        TextButton(onClick = viewModel::openReviewEditor) { Text(if (resource.permissions.canReview) "写评论" else "评论权限") }
    }
}

@Composable
private fun ReviewsContent(state: ResourceDetailUiState, viewModel: ResourceDetailViewModel) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    if (state.reviews.isEmpty() && !state.isLoadingMore && state.reviewsError == null) Text("暂无评论", color = uotanColors.onBackgroundSecondary)
    state.reviews.forEach { ReviewCard(it) }
    if (state.isLoadingMore) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).size(24.dp), strokeWidth = 2.dp)
    state.reviewsError?.let { error ->
        Row(verticalAlignment = Alignment.CenterVertically) { Text(error, color = MaterialTheme.colorScheme.error); TextButton(onClick = viewModel::loadMoreReviews) { Text("重试") } }
    }
    if (state.nextReviewPage != null && !state.isLoadingMore) TextButton(onClick = viewModel::loadMoreReviews, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("加载更多评论") }
}

@Composable
private fun ReviewCard(review: ResourceReview) = ResourceCard {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(if (review.isAnonymous) "匿名用户" else review.username ?: "用户", fontWeight = FontWeight.SemiBold, color = uotanColors.onCardPrimary)
        Text("★ ${review.rating}", color = uotanColors.onCardSecondary)
    }
    Text(review.message, color = uotanColors.onCardPrimary)
    Text(review.versionString, color = uotanColors.onCardSecondary)
}

@Composable
private fun ReviewEditor(state: ResourceDetailUiState, viewModel: ResourceDetailViewModel) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row { (1..5).forEach { rating -> TextButton(onClick = { viewModel.updateReviewRating(rating) }) { Text(if (rating <= state.reviewRating) "★" else "☆") } } }
    OutlinedTextField(value = state.reviewMessage, onValueChange = viewModel::updateReviewMessage, modifier = Modifier.fillMaxWidth(), label = { Text("评论内容") }, minLines = 4, enabled = !state.isSubmittingReview)
    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = state.reviewAnonymous, onCheckedChange = viewModel::updateReviewAnonymous); Text("匿名评论") }
    state.reviewSubmitError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

@Composable
private fun ResourceCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().animateContentSize(), colors = CardDefaults.cardColors(containerColor = uotanColors.card), shape = ContinuousRoundedRectangle(18.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun CenterState(content: @Composable () -> Unit) = Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
