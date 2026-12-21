package com.gustate.uotan.uotan_multiplatform.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack

/** 原生管理员面板；界面仅分发意图，不直接执行任何网络请求。 */
@Composable
fun AdminScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminViewModel,
    navBackStack: UotanNavBackStack
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(key1 = viewModel) {
        viewModel.effects.collect { effect ->
            if (effect is AdminEffect.Message) SnackbarManager.show(effect.text)
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(color = uotanColors.background)
    ) {
        val contentShadingContext = rememberShadingContext()
        AnimatedContent(
            modifier = Modifier
                .shadingSource(
                    context = contentShadingContext
                ),
            targetState = state.access
        ) { access ->
            when (access) {
                AdminAccess.Checking -> CenteredMessage("正在检查权限…", true)
                AdminAccess.Guest -> CenteredMessage("请先登录后使用管理员面板")
                AdminAccess.Denied -> CenteredMessage("当前账号没有版主权限")
                is AdminAccess.Granted -> AdminContent(state, access.canBan, viewModel::onIntent)
            }
        }
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = rememberTopBarState(),
            title = "管理员面板",
            expandHeight = scrollableHeight,
            onLeftIconClick = {
                navBackStack.popBack()
            }
        )
    }
}

@Composable
private fun AdminContent(state: AdminUiState, canBan: Boolean, onIntent: (AdminIntent) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, top = scrollableHeight, end = 12.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item("filters") {
            Row(modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("" to "全部", "thread" to "主题", "resource" to "资源").forEach { [type, label] ->
                    FilterChip(selected = state.selectedType == type, onClick = { onIntent(AdminIntent.SelectType(type)) }, label = { Text(label) })
                }
            }
        }
        if (canBan) item("ban") { BanCard(state, onIntent) }
        state.error?.let { error -> item("error") { ErrorCard(error) { onIntent(AdminIntent.Retry) } } }
        if (state.isLoading && state.items.isEmpty()) item("loading") { CircularProgressIndicator() }
        if (!state.isLoading && state.items.isEmpty() && state.error == null) item("empty") { Text("审核队列为空", color = uotanColors.onBackgroundSecondary, modifier = Modifier.padding(28.dp)) }
        items(state.items, key = { "${it.type}-${it.contentId}" }) { item ->
            ModerationCard(item, item.contentId in state.processingIds, onIntent)
        }
        if (state.hasMore) item("more") {
            TextButton(onClick = { onIntent(AdminIntent.LoadMore) }, enabled = !state.isLoadingMore) {
                if (state.isLoadingMore) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("加载更多")
            }
        }
    }
}

@Composable
private fun ModerationCard(item: ModerationItem, processing: Boolean, onIntent: (AdminIntent) -> Unit) {
    Card(modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = uotanColors.card)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(item.title, color = uotanColors.onCardPrimary, fontWeight = FontWeight.SemiBold)
            Text("${if (item.type == "thread") "主题" else "资源"} #${item.contentId} · ${item.username} (#${item.userId})", color = uotanColors.onCardSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onIntent(AdminIntent.Review(item, true)) }, enabled = !processing) { Text("批准") }
                TextButton(onClick = { onIntent(AdminIntent.Review(item, false)) }, enabled = !processing) { Text("拒绝") }
            }
        }
    }
}

@Composable
private fun BanCard(state: AdminUiState, onIntent: (AdminIntent) -> Unit) {
    Card(modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = uotanColors.card)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("用户封禁", fontWeight = FontWeight.SemiBold, color = uotanColors.onCardPrimary)
            OutlinedTextField(state.banUserId, { onIntent(AdminIntent.UpdateBanUserId(it)) }, modifier = Modifier.fillMaxWidth(), label = { Text("用户 ID") }, singleLine = true)
            OutlinedTextField(state.banEndDate, { onIntent(AdminIntent.UpdateBanEndDate(it)) }, modifier = Modifier.fillMaxWidth(), label = { Text("结束 Unix 时间戳（永久填 0）") }, singleLine = true)
            OutlinedTextField(state.banReason, { onIntent(AdminIntent.UpdateBanReason(it)) }, modifier = Modifier.fillMaxWidth(), label = { Text("原因") })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onIntent(AdminIntent.Ban) }, enabled = !state.isUpdatingBan) { Text("封禁") }
                TextButton(onClick = { onIntent(AdminIntent.Unban) }, enabled = !state.isUpdatingBan) { Text("解封") }
            }
        }
    }
}

@Composable private fun ErrorCard(message: String, retry: () -> Unit) { Card(colors = CardDefaults.cardColors(containerColor = uotanColors.card)) { Column(Modifier.padding(16.dp)) { Text(message, color = MaterialTheme.colorScheme.error); TextButton(onClick = retry) { Text("重试") } } } }
@Composable private fun CenteredMessage(message: String, loading: Boolean = false) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) { if (loading) CircularProgressIndicator(); Text(message, color = uotanColors.onBackgroundSecondary) } } }
