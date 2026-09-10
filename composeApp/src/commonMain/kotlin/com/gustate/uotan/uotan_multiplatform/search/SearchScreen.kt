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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import dev.chrisbanes.haze.HazeState

/** 原生搜索入口与历史；结果暂由官方网页承接，避免把网页解析伪装成 API。 */
@Composable
fun SearchScreen(
    navController: NavController,
    hazeState: HazeState,
    viewModel: SearchViewModel = viewModel { SearchViewModel() },
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            if (effect is SearchEffect.OpenWebSearch) {
                openUrl("${Utils.baseUrl}/search/search?keywords=${encodeQuery(effect.keyword)}")
            }
        }
    }
    Box(Modifier.fillMaxSize().background(uotanColors.background)) {
        SearchContent(state, viewModel::onIntent)
        TopAppBar(
            hazeState = hazeState,
            topBarState = rememberTopBarState(),
            title = "搜索",
            expandHeight = scrollableHeight,
            onLeftIconClick = { navController.popBackStack() },
        )
    }
}

@Composable
private fun SearchContent(state: SearchUiState, onIntent: (SearchIntent) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, top = scrollableHeight, end = 12.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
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
                Button(onClick = { onIntent(SearchIntent.Search) }, enabled = !state.isSubmitting, modifier = Modifier.padding(start = 8.dp)) { Text("搜索") }
            }
        }
        state.error?.let { error -> item("error") { Text(error, color = androidx.compose.material3.MaterialTheme.colorScheme.error) } }
        item("heading") {
            Row(modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("搜索历史", fontWeight = FontWeight.SemiBold, color = uotanColors.onBackgroundPrimary)
                if (state.history.isNotEmpty()) TextButton(onClick = { onIntent(SearchIntent.ClearHistory) }) { Text("清空") }
            }
        }
        item("state") {
            AnimatedContent(targetState = state.loginState) { login ->
                when (login) {
                    SearchLoginState.Checking -> CircularProgressIndicator()
                    SearchLoginState.Guest -> Text("登录后可同步搜索历史", color = uotanColors.onBackgroundSecondary)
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

/** 仅编码 URL 查询值中的保留字符，避免关键词改变官方搜索 URL 结构。 */
internal fun encodeQuery(value: String): String = buildString {
    value.encodeToByteArray().forEach { byte ->
        val number = byte.toInt() and 0xff
        val safe = number in 'a'.code..'z'.code || number in 'A'.code..'Z'.code || number in '0'.code..'9'.code || number in listOf('-'.code, '_'.code, '.'.code, '~'.code)
        if (safe) append(number.toChar()) else append('%').append(number.toString(16).uppercase().padStart(2, '0'))
    }
}
