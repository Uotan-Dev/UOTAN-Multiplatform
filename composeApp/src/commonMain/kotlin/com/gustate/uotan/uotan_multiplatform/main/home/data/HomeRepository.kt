package com.gustate.uotan.uotan_multiplatform.main.home.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.gustate.uotan.uotan_multiplatform.content.model.ContentPage
import com.gustate.uotan.uotan_multiplatform.content.net.decodeContentResponse
import com.gustate.uotan.uotan_multiplatform.content.paging.ContentPagingSource
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeThread
import com.gustate.uotan.uotan_multiplatform.main.home.model.LatestThreadPageData
import com.gustate.uotan.uotan_multiplatform.main.home.model.RecommendedThreadPageData
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/** 首页真实内容入口；最新与推荐各自维持独立 PagingSource。 */
class HomeRepository(
    private val request: suspend (String, Map<String, String>) -> JsonElement = ::requestHomeContent,
) {
    private val json = Json { ignoreUnknownKeys = true }

    /** 最新主题按发布时间分页，页面下拉刷新与尾部加载均由 Paging 3 接管。 */
    fun latest(): Pager<Int, HomeThread> = Pager(
        config = pagingConfig(),
        pagingSourceFactory = ::latestPagingSource,
    )

    /** 暴露稳定的内部测试入口，避免依赖 Paging 的 Pager 私有 factory。 */
    internal fun latestPagingSource() = ContentPagingSource { page, perPage ->
        val data = json.decodeFromJsonElement(
            deserializer = LatestThreadPageData.serializer(),
            element = request(
                "app-threads/threads",
                mapOf(
                    "page" to page.toString(),
                    "per_page" to perPage.toString(),
                    "sort" to "latest",
                ),
            ),
        )
        ContentPage(
            items = data.threads.map { item ->
                HomeThread(
                    threadId = item.threadId,
                    title = item.title,
                    author = item.username,
                    timestamp = item.postDate,
                    viewCount = item.viewCount,
                    replyCount = item.replyCount,
                    url = item.url,
                )
            },
            page = data.page,
        )
    }

    /** 推荐主题保留服务端摘要、封面及头像，不在客户端复算推荐顺序。 */
    fun recommended(): Pager<Int, HomeThread> = Pager(
        config = pagingConfig(),
        pagingSourceFactory = ::recommendedPagingSource,
    )

    internal fun recommendedPagingSource() = ContentPagingSource { page, perPage ->
        val data = json.decodeFromJsonElement(
            deserializer = RecommendedThreadPageData.serializer(),
            element = request(
                "app-recommend/feed",
                mapOf(
                    "page" to page.toString(),
                    "per_page" to perPage.toString(),
                    "sort" to "recommend",
                ),
            ),
        )
        ContentPage(
            items = data.feed.map { item ->
                // 瀑布流内所有大封面模式 (cover_inline、cover_hero) 均复用同一套 cover 展示, 仅 grid 模式走多图
                val hasExplicitCover = !item.cover.isNullOrBlank() && item.imageMode != "grid"
                val gridImages = if (hasExplicitCover) emptyList() else item.images
                HomeThread(
                    threadId = item.threadId,
                    title = item.title,
                    description = item.excerpt.takeIf(String::isNotBlank),
                    coverUrl = if (hasExplicitCover) item.cover else null,
                    images = gridImages,
                    imageTotal = if (hasExplicitCover) 0 else item.imageTotal.coerceAtLeast(gridImages.size),
                    author = item.author.username,
                    avatarUrls = item.author.avatarUrls,
                    timestamp = item.date,
                    viewCount = item.stats.views,
                    replyCount = item.stats.replies,
                    url = item.url,
                )
            },
            page = data.page,
        )
    }

    /**
     * 获取指定版块的主题分页流
     * @param nodeId 版块节点 ID
     * @return [Pager] 主题分页器
     */
    fun forumThreads(nodeId: Long): Pager<Int, HomeThread> = Pager(
        config = pagingConfig(),
        pagingSourceFactory = { forumThreadsPagingSource(nodeId = nodeId) }
    )

    /**
     * 构造指定版块的主题分页源
     * @param nodeId 版块节点 ID
     * @return [ContentPagingSource] 分页数据源
     */
    internal fun forumThreadsPagingSource(nodeId: Long) = ContentPagingSource { page, perPage ->
        val data = json.decodeFromJsonElement(
            deserializer = LatestThreadPageData.serializer(),
            element = request(
                "app-threads/threads",
                mapOf(
                    "node_id" to nodeId.toString(),
                    "page" to page.toString(),
                    "per_page" to perPage.toString(),
                    "sort" to "latest"
                )
            )
        )
        ContentPage(
            items = data.threads.map { item ->
                HomeThread(
                    threadId = item.threadId,
                    title = item.title,
                    author = item.username,
                    timestamp = item.postDate,
                    viewCount = item.viewCount,
                    replyCount = item.replyCount,
                    url = item.url
                )
            },
            page = data.page
        )
    }

    /** 固定页大小，避免刷新请求放大后与页码式后端产生偏移。 */
    private fun pagingConfig() = PagingConfig(
        pageSize = 20,
        initialLoadSize = 20,
        prefetchDistance = 5,
        enablePlaceholders = false,
        maxSize = 100,
    )
}

/** 复用 Ktor Token 客户端读取 UotanExtra 统一响应。 */
private suspend fun requestHomeContent(path: String, parameters: Map<String, String>): JsonElement {
    val userId = Utils.userId
    val client = if (userId > 0) KtorClient.getUserClient(userId = userId) else KtorClient.publicClient
    val response = client.get(urlString = "${Utils.baseApiUrl}/$path") {
        parameters.forEach { (name, value) -> parameter(key = name, value = value) }
    }
    return decodeContentResponse(statusCode = response.status.value, body = response.bodyAsText())
}
