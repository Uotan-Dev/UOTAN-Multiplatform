package com.gustate.uotan.uotan_multiplatform.main.home.model

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiPageInfo
import com.gustate.uotan.uotan_multiplatform.ui.widget.user.UserAvatarUrls
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 首页统一展示模型, 最新主题与推荐主题在 Repository 中映射到同一 UI 契约
 * @property threadId 主题 ID
 * @property title 主题标题
 * @property description 主题摘要, 无摘要时为 null
 * @property coverUrl 显式指定的大封面链接, 非大封面模式时为 null
 * @property images 未设大封面时的首楼全部可预览图片列表, 卡片网格最多展示前 9 张
 * @property imageTotal 首楼真实图片总数, 用于网格超出展示数量时的角标提示
 * @property author 作者用户名
 * @property avatarUrls 作者多尺寸头像地址组, 供 [com.gustate.uotan.uotan_multiplatform.ui.widget.user.UserAvatar] 按屏幕密度自动选档
 * @property timestamp 发布秒级时间戳
 * @property viewCount 浏览量
 * @property replyCount 回复数
 * @property url 主题规范链接
 */
data class HomeThread(
    val threadId: Long,
    val title: String,
    val description: String? = null,
    val coverUrl: String? = null,
    val images: List<String> = emptyList(),
    val imageTotal: Int = 0,
    val author: String,
    val avatarUrls: UserAvatarUrls? = null,
    val timestamp: Long,
    val viewCount: Long,
    val replyCount: Long,
    val url: String,
)

/** app-threads/threads 的公开主题字段 */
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

/** app-threads/threads 最新主题分页响应 */
@Serializable
internal data class LatestThreadPageData(
    val page: ApiPageInfo,
    val threads: List<LatestThreadDto>,
)

/** 推荐流作者字段, 统一消费走 /api/app-users/{id}/avatar 出口的多尺寸 avatar_urls */
@Serializable
internal data class RecommendedAuthorDto(
    val username: String,
    @SerialName("avatar_urls") val avatarUrls: UserAvatarUrls? = null,
)

/** 推荐流统计字段 */
@Serializable
internal data class RecommendedStatsDto(
    val views: Long,
    val replies: Long,
)

/** app-recommend/feed 的卡片字段 */
@Serializable
internal data class RecommendedThreadDto(
    @SerialName("thread_id") val threadId: Long,
    val title: String,
    val excerpt: String = "",
    val date: Long,
    @SerialName("image_mode") val imageMode: String = "none",
    val cover: String? = null,
    val images: List<String> = emptyList(),
    @SerialName("image_total") val imageTotal: Int = 0,
    val author: RecommendedAuthorDto,
    val stats: RecommendedStatsDto,
    val url: String,
)

/** app-recommend/feed 推荐主题分页响应 */
@Serializable
internal data class RecommendedThreadPageData(
    val page: ApiPageInfo,
    val feed: List<RecommendedThreadDto>,
)
