package com.gustate.uotan.uotan_multiplatform.search

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

/** 搜索仓库保留历史 API，并用 XF 原生 search_id 接续结果分页。 */
class SearchRepository(
    private val request: suspend (Int, String, Map<String, String>) -> String = ::requestSearch,
) {
    suspend fun history(userId: Int): List<SearchHistoryItem> = decode(request(userId, "history", emptyMap()))

    suspend fun add(userId: Int, keyword: String) {
        decodeEnvelope(request(userId, "add", mapOf("keyword" to keyword)))
    }

    suspend fun clear(userId: Int) {
        decodeEnvelope(request(userId, "clear", emptyMap()))
    }

    suspend fun search(userId: Int, keywords: String, page: Int = 1, perPage: Int = 20): NativeSearchPageData = decode(
        request(
            userId,
            "results",
            mapOf(
                "keywords" to keywords,
                "order" to "relevance",
                "page" to page.toString(),
                "per_page" to perPage.toString(),
            ),
        ),
    )

    suspend fun results(userId: Int, searchId: Long, page: Int, perPage: Int = 20): NativeSearchPageData = decode(
        request(userId, "page/$searchId", mapOf("page" to page.toString(), "per_page" to perPage.toString())),
    )

    private inline fun <reified T> decode(body: String): T = ApiJson.decodeFromJsonElement(decodeEnvelope(body))

    private fun decodeEnvelope(body: String): JsonElement {
        val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(body)
        if (envelope.status != BasicStatus.SUCCESS) {
            val error = runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(envelope.data) }.getOrNull()
            throw SearchApiException(error?.errorCode ?: "unknown_error", error?.message ?: "搜索接口返回失败")
        }
        return envelope.data
    }
}

class SearchApiException(val errorCode: String, override val message: String) : Exception(message)

/** 旧逻辑只保存 history 后打开网页；results/page 改接原生索引结果且请求字段保持 snake_case。 */
private suspend fun requestSearch(userId: Int, operation: String, parameters: Map<String, String>): String {
    val client = KtorClient.getUserClient(userId)
    val response = when {
        operation == "history" -> client.get("$baseApiUrl/app-search/history")
        operation == "add" -> client.submitForm(
            url = "$baseApiUrl/app-search/history",
            formParameters = Parameters.build { append("keyword", parameters.getValue("keyword")) },
        )
        operation == "clear" -> client.submitForm(url = "$baseApiUrl/app-search/clear-history", formParameters = Parameters.Empty)
        operation == "results" -> client.submitForm(
            url = "$baseApiUrl/app-search/results",
            formParameters = Parameters.build { parameters.forEach { (name, value) -> append(name, value) } },
        )
        operation.startsWith("page/") -> client.get("$baseApiUrl/app-search-results/${operation.substringAfter('/')}") {
            parameters.forEach { (name, value) -> parameter(name, value) }
        }
        else -> error("Unsupported search operation")
    }
    return response.bodyAsText()
}
