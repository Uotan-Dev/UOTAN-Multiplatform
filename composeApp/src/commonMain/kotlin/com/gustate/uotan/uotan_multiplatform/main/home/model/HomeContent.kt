package com.gustate.uotan.uotan_multiplatform.main.home.model

import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** 首页统一展示模型；最新主题和推荐主题在 Repository 中映射到同一 UI 契约。 */
data class HomeThread(
    val threadId: Long,
    val title: String,
    val description: String? = null,
    val coverUrl: String? = null,
    val author: String,
    val avatarUrl: String? = null,
    val timestamp: Long,
    val viewCount: Long,
    val replyCount: Long,
    val url: String,
)

/** app-threads/threads 的公开主题字段。 */
@Serializable
internal data class LatestThreadDto(
    val threadId: Long,
    val username: String,
    val title: String,
    val postDate: Long,
    val viewCount: Long,
    val replyCount: Long,
    val url: String,
)

/** app-threads/threads 最新主题分页响应。 */
@Serializable
internal data class LatestThreadPageData(
    val page: ContentPageInfo,
    val threads: List<LatestThreadDto>,
)

/** 推荐流作者字段；头像由后端按当前访客权限生成。 */
@Serializable
internal data class RecommendedAuthorDto(
    val username: String,
    val avatar: String? = null,
)

/** 推荐流统计字段。 */
@Serializable
internal data class RecommendedStatsDto(
    val views: Long,
    val replies: Long,
)

/** app-recommend/feed 的卡片字段。 */
@Serializable
internal data class RecommendedThreadDto(
    @SerialName("thread_id") val threadId: Long,
    val title: String,
    val excerpt: String = "",
    val date: Long,
    val cover: String? = null,
    val author: RecommendedAuthorDto,
    val stats: RecommendedStatsDto,
    val url: String,
)

/** app-recommend/feed 推荐主题分页响应。 */
@Serializable
internal data class RecommendedThreadPageData(
    val page: ContentPageInfo,
    val feed: List<RecommendedThreadDto>,
)
