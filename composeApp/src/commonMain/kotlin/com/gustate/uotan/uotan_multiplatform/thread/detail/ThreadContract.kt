package com.gustate.uotan.uotan_multiplatform.thread.detail

import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload
import kotlinx.serialization.Serializable

/** 主题详情状态严格承载 app-thread 的 thread、posts 与 page。 */
data class ThreadDetailUiState(
    val threadId: Long,
    val thread: ThreadDetail? = null,
    val posts: List<ThreadPost> = emptyList(),
    val reply: String = "",
    val attachmentKey: String = "",
    val uploadedFiles: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isReplying: Boolean = false,
    val isUploading: Boolean = false,
    val hasMore: Boolean = false,
    val error: String? = null,
)

sealed interface ThreadDetailIntent {
    data object Retry : ThreadDetailIntent
    data object LoadMore : ThreadDetailIntent
    data class UpdateReply(val value: String) : ThreadDetailIntent
    data object Reply : ThreadDetailIntent
    data class Like(val postId: Long, val unlike: Boolean) : ThreadDetailIntent
    data class Upload(val upload: ResourceUpload) : ThreadDetailIntent
}

@Serializable
data class ThreadDetail(
    val threadId: Long,
    val nodeId: Long,
    val title: String,
    val replyCount: Long,
    val viewCount: Long,
    val userId: Long,
    val username: String,
    val postDate: Long,
    val discussionOpen: Boolean,
    val prefixId: Long = 0,
    val prefix: String? = null,
    val canReply: Boolean = false,
    val viewUrl: String,
)

/** 帖子字段来自 XF Post verbose API 经 ApiDataService camelize 后的输出。 */
@Serializable
data class ThreadPost(
    val postId: Long,
    val threadId: Long,
    val userId: Long,
    val username: String,
    val postDate: Long,
    val message: String,
    val messageParsed: String,
    val position: Long,
    val reactionScore: Long,
    val isReactedTo: Boolean = false,
    val visitorReactionId: Long? = null,
    val canReact: Boolean = false,
    val viewUrl: String,
    val attachments: List<ThreadAttachment> = emptyList(),
)

@Serializable
data class ThreadAttachment(
    val attachmentId: Long,
    val filename: String,
    val fileSize: Long,
    val directUrl: String,
    val thumbnailUrl: String? = null,
)

@Serializable
data class ThreadPageData(
    val thread: ThreadDetail,
    val posts: List<ThreadPost>,
    val page: ContentPageInfo,
)

@Serializable
data class ThreadReplyData(val post: ThreadPost, val state: String)

@Serializable
data class ThreadReactionData(val postId: Long, val liked: Boolean, val reactionId: Long? = null)

@Serializable
data class ThreadAttachmentKeyData(
    val attachmentKey: String,
    val contentType: String,
    val context: Map<String, Long>,
    val attachment: ThreadAttachment? = null,
)

@Serializable
data class ThreadUploadData(val attachmentKey: String, val attachment: ThreadAttachment)
