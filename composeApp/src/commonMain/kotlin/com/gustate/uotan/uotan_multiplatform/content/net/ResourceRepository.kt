package com.gustate.uotan.uotan_multiplatform.content.net

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.gustate.uotan.uotan_multiplatform.content.model.ContentPage
import com.gustate.uotan.uotan_multiplatform.content.model.ResourceCategory
import com.gustate.uotan.uotan_multiplatform.content.model.ResourceCategoryPageData
import com.gustate.uotan.uotan_multiplatform.content.model.ResourceItem
import com.gustate.uotan.uotan_multiplatform.content.model.ResourcePageData
import com.gustate.uotan.uotan_multiplatform.content.paging.ContentPagingSource
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** UotanExtra 资源入口，复用现有客户端；请求函数可注入用于离线契约测试。 */
class ResourceRepository(
    private val request: suspend (String, Map<String, String>) -> JsonElement = ::requestContent
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** 推荐与最新各自创建独立 Pager；筛选不改变已经存在的 PagingSource。 */
    fun resources(sort: String, categoryId: Long? = null): Pager<Int, ResourceItem> = Pager(
        config = pagingConfig(),
        pagingSourceFactory = {
            ContentPagingSource { page, perPage ->
                val parameters = buildMap {
                    put(key = "page", value = page.toString())
                    put(key = "per_page", value = perPage.toString())
                    put(key = "sort", value = sort)
                    categoryId?.let { put(key = "category_id", value = it.toString()) }
                }
                val data = json.decodeFromJsonElement(
                    deserializer = ResourcePageData.serializer(),
                    element = request("resources", parameters)
                )
                ContentPage(items = data.resources, page = data.page)
            }
        }
    )

    /** 分类弹层也通过 Paging 3 按需加载，禁止一次性抓取全部分类。 */
    fun categories(): Pager<Int, ResourceCategory> = Pager(
        config = pagingConfig(),
        pagingSourceFactory = {
            ContentPagingSource { page, perPage ->
                val data = json.decodeFromJsonElement(
                    deserializer = ResourceCategoryPageData.serializer(),
                    element = request("resource-types", mapOf("page" to "$page", "per_page" to "$perPage"))
                )
                ContentPage(items = data.categories, page = data.page)
            }
        }
    )

    /** 页大小不随初次加载放大；有限内存窗口由 Paging 3 管理。 */
    private fun pagingConfig() = PagingConfig(
        pageSize = 20,
        initialLoadSize = 20,
        prefetchDistance = 5,
        enablePlaceholders = false,
        maxSize = 100
    )
}

/** 读取统一响应；不向界面泄漏可能含服务器细节的原始错误正文。 */
internal fun decodeContentResponse(statusCode: Int, body: String): JsonElement {
    check(statusCode in 200..299) { "内容加载失败（HTTP $statusCode）" }
    val envelope = Json.parseToJsonElement(string = body).jsonObject
    check(envelope["status"]?.jsonPrimitive?.content == "success") { "内容接口返回失败" }
    return checkNotNull(envelope["data"]) { "内容接口缺少 data" }
}

/** 所有 URL 均使用项目 API 根路径，不抓取页面、不创建独立认证实现。 */
private suspend fun requestContent(path: String, parameters: Map<String, String>): JsonElement {
    val userId = Utils.userId
    val client = if (userId > 0) KtorClient.getUserClient(userId = userId) else KtorClient.publicClient
    val response = client.get(urlString = "${Utils.baseApiUrl}/app-threads/$path") {
        parameters.forEach { (name, value) -> parameter(key = name, value = value) }
    }
    return decodeContentResponse(statusCode = response.status.value, body = response.bodyAsText())
}
