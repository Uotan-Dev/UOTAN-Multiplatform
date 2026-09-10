package com.gustate.uotan.uotan_multiplatform.main.section

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.gustate.uotan.uotan_multiplatform.content.model.ContentPage
import com.gustate.uotan.uotan_multiplatform.content.net.decodeContentResponse
import com.gustate.uotan.uotan_multiplatform.content.paging.ContentPagingSource
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/** 版块目录入口；服务端按 parent_id 返回一层，客户端不猜测或递归抓完整树。 */
class SectionRepository(
    private val request: suspend (Map<String, String>) -> JsonElement = ::requestNodes,
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** 根节点数量有限但仍遵循真实分页元信息。 */
    suspend fun roots(page: Int = 1, perPage: Int = 100): ContentPage<SectionNode> {
        return nodes(parentId = 0, page = page, perPage = perPage)
    }

    /** 指定根节点的直属子节点使用 Paging 3，避免将深层目录一次性全部拉入内存。 */
    fun children(parentId: Long): Pager<Int, SectionNode> = Pager(
        config = PagingConfig(
            pageSize = 20,
            initialLoadSize = 20,
            prefetchDistance = 5,
            enablePlaceholders = false,
            maxSize = 100,
        ),
        pagingSourceFactory = { childrenPagingSource(parentId) },
    )

    /** 供测试直接驱动分页，不依赖 Pager 的内部实现。 */
    internal fun childrenPagingSource(parentId: Long) = ContentPagingSource { page, perPage ->
        nodes(parentId = parentId, page = page, perPage = perPage)
    }

    /** 解码单层节点；parent_id 始终显式发送，避免后端默认值歧义。 */
    private suspend fun nodes(parentId: Long, page: Int, perPage: Int): ContentPage<SectionNode> {
        val data = json.decodeFromJsonElement(
            deserializer = SectionNodePageData.serializer(),
            element = request(
                mapOf(
                    "parent_id" to parentId.toString(),
                    "page" to page.toString(),
                    "per_page" to perPage.toString(),
                ),
            ),
        )
        return ContentPage(items = data.nodes, page = data.page)
    }
}

/** 版块读取复用已有公开/Token 客户端与统一响应，不接触 HTML。 */
private suspend fun requestNodes(parameters: Map<String, String>): JsonElement {
    val userId = Utils.userId
    val client = if (userId > 0) KtorClient.getUserClient(userId = userId) else KtorClient.publicClient
    val response = client.get(urlString = "${Utils.baseApiUrl}/app-threads/nodes") {
        parameters.forEach { (name, value) -> parameter(key = name, value = value) }
    }
    return decodeContentResponse(statusCode = response.status.value, body = response.bodyAsText())
}
