package com.gustate.uotan.uotan_multiplatform.section.detail

import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import kotlinx.serialization.Serializable

/** 版块详情状态由 ViewModel 持有；关注结果只采用 app-forums 返回的规范化设置。 */
data class SectionDetailUiState(
    val nodeId: Long,
    val title: String,
    val threads: List<SectionThread> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isWatching: Boolean = false,
    val watched: Boolean = false,
    val hasMore: Boolean = false,
    val error: String? = null,
)

sealed interface SectionDetailIntent {
    data object Retry : SectionDetailIntent
    data object LoadMore : SectionDetailIntent
    data object ToggleWatch : SectionDetailIntent
}

@Serializable
data class SectionThread(
    val threadId: Long,
    val nodeId: Long,
    val userId: Long,
    val username: String,
    val title: String,
    val type: String,
    val postDate: Long,
    val lastPostDate: Long,
    val viewCount: Long,
    val replyCount: Long,
    val reactionScore: Long,
    val url: String,
)

@Serializable
internal data class SectionThreadPageData(
    val page: ContentPageInfo,
    val threads: List<SectionThread>,
)
