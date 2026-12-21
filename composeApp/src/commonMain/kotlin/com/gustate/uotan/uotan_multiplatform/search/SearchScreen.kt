package com.gustate.uotan.uotan_multiplatform.search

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
import androidx.compose.material3.OutlinedTextField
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
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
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
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.longOrNull

/** 旧搜索页提交后打开官方网页；现由 app-search/results 与 search_id 原生分页替换。 */
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel,
    navBackStack: UotanNavBackStack
) {
    val state by viewModel.uiState.collectAsState()
    Box(Modifier.fillMaxSize().background(uotanColors.background)) {
        val contentShadingContext = rememberShadingContext()
        SearchContent(
            state = state,
            shadingContext = contentShadingContext,
            onIntent = viewModel::onIntent,
            onOpenThread = {
                navBackStack.addSingleTop(
                    destination = UotanNavDestination
                        .ThreadDetail(
                            threadId = it
                        )
                )
            },
        )
        TopAppBar(
            shadingContext = contentShadingContext,
            topBarState = rememberTopBarState(),
            title = "搜索",
            expandHeight = scrollableHeight,
            onLeftIconClick = {
                navBackStack.popBack()
            },
        )
    }
}

@Composable
private fun SearchContent(
    state: SearchUiState,
    shadingContext: ShadingContext,
    onIntent: (SearchIntent) -> Unit,
    onOpenThread: (Long) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .shadingSource(
                context = shadingContext,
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
        item("input") {
            Row(modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = { onIntent(SearchIntent.UpdateQuery(it)) },
                    modifier = Modifier.weight(1f),
                    label = { Text("搜索全站内容") },
                    singleLine = true,
                    enabled = !state.isSubmitting,
                )
                Button(onClick = { onIntent(SearchIntent.Search) }, enabled = !state.isSubmitting, modifier = Modifier.padding(start = 8.dp)) {
                    if (state.isSubmitting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("搜索")
                }
            }
        }
        state.error?.let { error -> item("error") { Text(error, color = androidx.compose.material3.MaterialTheme.colorScheme.error) } }
        if (state.results.isNotEmpty()) {
            item("results-heading") { Heading("搜索结果", null) }
            items(state.results, key = { "${it.type}-${it.id}" }) { item ->
                SearchResultCard(item, onOpenThread)
            }
            if (state.hasMore) item("more") {
                Button(onClick = { onIntent(SearchIntent.LoadMore) }, enabled = !state.isLoadingMore) {
                    Text(if (state.isLoadingMore) "加载中…" else "加载更多")
                }
            }
        } else if (!state.isSubmitting && state.hasSearched) {
            item("empty-result") { Text("没有找到相关内容", color = uotanColors.onBackgroundSecondary) }
        }
        item("history-heading") {
            Heading("搜索历史", if (state.history.isNotEmpty()) ({ onIntent(SearchIntent.ClearHistory) }) else null)
        }
        item("login-state") {
            AnimatedContent(targetState = state.loginState) { login ->
                when (login) {
                    SearchLoginState.Checking -> CircularProgressIndicator()
                    SearchLoginState.Guest -> Text("请先登录后使用原生搜索", color = uotanColors.onBackgroundSecondary)
                    is SearchLoginState.Authenticated -> when {
                        state.isLoading -> CircularProgressIndicator()
                        state.history.isEmpty() -> Text("暂无搜索历史", color = uotanColors.onBackgroundSecondary)
                        else -> Box {}
                    }
                }
            }
        }
        items(state.history, key = { "${it.keyword}-${it.searchAt}" }) { item ->
            Card(
                modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = uotanColors.card),
                onClick = { onIntent(SearchIntent.UseHistory(item.keyword)) },
            ) { Text(item.keyword, modifier = Modifier.fillMaxWidth().padding(16.dp), color = uotanColors.onCardPrimary) }
        }
    }
}

@Composable
private fun Heading(title: String, onClear: (() -> Unit)?) {
    Row(modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.SemiBold, color = uotanColors.onBackgroundPrimary)
        onClear?.let { TextButton(onClick = it) { Text("清空") } }
    }
}

/** 搜索实体按 type 读取已核实的 XF verbose 公共字段，不臆造统一 DTO。 */
@Composable
private fun SearchResultCard(item: NativeSearchResult, onOpenThread: (Long) -> Unit) {
    val result = item.result
    val title = (result["title"] as? JsonPrimitive)?.content
        ?: (result["message"] as? JsonPrimitive)?.content
        ?: "${item.type} #${item.id}"
    val username = (result["username"] as? JsonPrimitive)?.content.orEmpty()
    val threadId = (result["threadId"] as? JsonPrimitive)?.longOrNull
        ?: if (item.type == "thread") item.id else null
    val clickable = threadId != null && ((result["canView"] as? JsonPrimitive)?.booleanOrNull != false)
    Card(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        enabled = clickable,
        onClick = { threadId?.let(onOpenThread) },
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = uotanColors.onCardPrimary, fontWeight = FontWeight.Medium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(listOf(item.type, username).filter(String::isNotBlank).joinToString(" · "), color = uotanColors.onCardSecondary)
        }
    }
}
