package com.gustate.uotan.uotan_multiplatform.setting.policy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.fleeksoft.ksoup.Ksoup
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*data class WebContentState(
    val isLoading: Boolean = true,
    val content: String = "",
    val error: String? = null
)

@Composable
fun rememberWebContent(url: String): WebContentState {
    val state = remember { mutableStateOf(WebContentState()) }

    LaunchedEffect(key1 = url) {
        state.value = WebContentState(isLoading = true)
        try {
            val content = loadWebContent(url)
            state.value = WebContentState(isLoading = false, content = content, error = null)
        } catch (e: Exception) {
            state.value = WebContentState(
                isLoading = false,
                content = "",
                error = e.message ?: "网络加载失败"
            )
        }
    }

    return state.value
}

private suspend fun loadWebContent(url: String): String = withContext(Dispatchers.Default) {
    try {
        val client = KtorClient()[Utils.userId]
        val response = client.get(urlString = "${Utils.baseUrl}$url")
        val document = Ksoup.parse(html = response.bodyAsText())
        val htmlContent = document
            .getElementsByClass(className = "block-body block-row")
            .first()
            ?.html()
            ?: ""
        return@withContext htmlContent
    } catch (e: Exception) {
        throw e
    }
}*/
