package com.gustate.uotan.uotan_multiplatform.section.detail

import com.gustate.uotan.uotan_multiplatform.content.net.decodeContentResponse
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

/** 版块主题仓库复用 app-threads/threads 的 node_id 与标准分页。 */
class SectionDetailRepository(
    private val request: suspend (Map<String, String>) -> JsonElement = ::requestSectionThreads,
) {
    private val decoder = Json { ignoreUnknownKeys = true }

    internal suspend fun threads(nodeId: Long, page: Int): SectionThreadPageData = decoder.decodeFromJsonElement(
        request(mapOf("node_id" to nodeId.toString(), "page" to page.toString(), "per_page" to "20", "sort" to "latest")),
    )
}

private suspend fun requestSectionThreads(parameters: Map<String, String>): JsonElement {
    val userId = BearerTokensStorage.getCurrentUserId()
    val client = userId?.takeIf { it > 0 }?.let { KtorClient.getUserClient(it) } ?: KtorClient.publicClient
    val response = client.get("${Utils.baseApiUrl}/app-threads/threads") {
        parameters.forEach { (key, value) -> parameter(key, value) }
    }
    return decodeContentResponse(response.status.value, response.bodyAsText())
}
