package com.gustate.uotan.uotan_multiplatform.search

import com.gustate.uotan.uotan_multiplatform.net.api.ApiResp
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.ErrorData
import com.gustate.uotan.uotan_multiplatform.net.api.json
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

/** 搜索历史仓库；实际结果接口尚不存在，因此不解析网页或猜 API。 */
class SearchRepository(
    private val request: suspend (Int, String, Map<String, String>) -> String = ::requestSearchHistory,
) {
    suspend fun history(userId: Int): List<SearchHistoryItem> = decode(request(userId, "history", emptyMap()))

    suspend fun add(userId: Int, keyword: String) {
        decodeEmpty(request(userId, "add", mapOf("keyword" to keyword)))
    }

    suspend fun clear(userId: Int) {
        decodeEmpty(request(userId, "clear", emptyMap()))
    }

    private fun decodeEmpty(body: String) {
        decodeEnvelope(body)
    }

    private inline fun <reified T> decode(body: String): T = json.decodeFromJsonElement(decodeEnvelope(body))

    private fun decodeEnvelope(body: String): JsonElement {
        val envelope = json.decodeFromString<ApiResp<JsonElement>>(body)
        if (envelope.status != BasicStatus.SUCCESS) {
            val error = runCatching { json.decodeFromJsonElement<ErrorData>(envelope.data) }.getOrNull()
            throw SearchApiException(error?.errorCode ?: "unknown_error", error?.message ?: "搜索接口返回失败")
        }
        return envelope.data
    }
}

class SearchApiException(val errorCode: String, override val message: String) : Exception(message)

/** 历史三个 action 与 SearchController 的 GET/POST 路由逐一对应。 */
private suspend fun requestSearchHistory(userId: Int, operation: String, parameters: Map<String, String>): String {
    val client = KtorClient.getUserClient(userId)
    val response = when (operation) {
        "history" -> client.get("$baseApiUrl/app-search/history")
        "add" -> client.submitForm(
            url = "$baseApiUrl/app-search/history",
            formParameters = Parameters.build { append("keyword", parameters.getValue("keyword")) },
        )
        "clear" -> client.submitForm(url = "$baseApiUrl/app-search/clear-history", formParameters = Parameters.Empty)
        else -> error("Unsupported search operation")
    }
    return response.bodyAsText()
}
