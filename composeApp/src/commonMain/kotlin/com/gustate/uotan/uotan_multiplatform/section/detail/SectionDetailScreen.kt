package com.gustate.uotan.uotan_multiplatform.section.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack

/** 原生版块详情展示真实主题分页；旧 canonical 网页点击改接主题详情路由。 */
@Composable
fun SectionDetailScreen(
    modifier: Modifier = Modifier,
    nodeId: Long,
    title: String,
    navBackStack: UotanNavBackStack
) {
    val viewModel = viewModel(
        key = "section-$nodeId"
    ) {
        SectionDetailViewModel(
            nodeId = nodeId,
            title = title
        )
    }
    val state by viewModel.uiState.collectAsState()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = uotanColors.background
            )
    ) {
        val contentShadingContext = rememberShadingContext()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .shadingSource(
                    context = contentShadingContext
                ),
            contentPadding = PaddingValues(
                start = 12.dp,
                top = scrollableHeight,
                end = 12.dp,
                bottom = 32.dp
            ),
            horizontalAlignment = Alignment
                .CenterHorizontally,
            verticalArrangement = Arrangement
                .spacedBy(space = 10.dp),
        ) {
            if (state.isLoading && state.threads.isEmpty()) item("loading") { CircularProgressIndicator() }
            if (!state.isLoading && state.threads.isEmpty() && state.error == null) item("empty") { Text("该版块暂无主题", color = uotanColors.onBackgroundSecondary, modifier = Modifier.padding(28.dp)) }
            items(state.threads, key = SectionThread::threadId) { thread ->
                Card(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = uotanColors.card),
                    onClick = {
                        navBackStack.addSingleTop(
                            destination = UotanNavDestination
                                .ThreadDetail(
                                    threadId = thread.threadId
                                )
                        )
                    },
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(thread.title, color = uotanColors.onCardPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${thread.username} · ${thread.viewCount} 浏览 · ${thread.replyCount} 回复", color = uotanColors.onCardSecondary)
                    }
                }
            }
            state.error?.let { error -> item("error") { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(error, color = uotanColors.onBackgroundSecondary); TextButton(onClick = { viewModel.onIntent(SectionDetailIntent.Retry) }) { Text("重试") } } } }
            if (state.hasMore) item("more") {
                Button(onClick = { viewModel.onIntent(SectionDetailIntent.LoadMore) }, enabled = !state.isLoadingMore) {
                    if (state.isLoadingMore) { CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp); Text(" 加载中") } else Text("加载更多")
                }
            }
            item("watch") {
                TextButton(onClick = { viewModel.onIntent(SectionDetailIntent.ToggleWatch) }, enabled = !state.isWatching) {
                    Text(if (state.isWatching) "处理中…" else if (state.watched) "取消关注版块" else "关注版块")
                }
            }
        }
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = rememberTopBarState(),
            title = state.title,
            expandHeight = scrollableHeight,
            onLeftIconClick = {
                navBackStack.popBack()
            }
        )
    }
}
