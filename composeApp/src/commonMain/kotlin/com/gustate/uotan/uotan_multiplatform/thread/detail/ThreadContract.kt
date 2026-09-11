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
    val isUpdatingBookmark: Boolean = false,
    val isUpdatingFollow: Boolean = false,
    val isReporting: Boolean = false,
    val isBookmarked: Boolean = false,
    val isAuthorFollowed: Boolean = false,
    val bookmarkingPostIds: Set<Long> = emptySet(),
    val hasMore: Boolean = false,
    val error: String? = null,
)

sealed interface ThreadDetailIntent {
    data object Retry : ThreadDetailIntent
    data object LoadMore : ThreadDetailIntent
    data class UpdateReply(val value: String) : ThreadDetailIntent
    data object Reply : ThreadDetailIntent
    data class Like(val postId: Long, val unlike: Boolean) : ThreadDetailIntent
    data object ToggleBookmark : ThreadDetailIntent
    data class TogglePostBookmark(val postId: Long) : ThreadDetailIntent
    data object ToggleAuthorFollow : ThreadDetailIntent
    data class Report(val postId: Long, val message: String) : ThreadDetailIntent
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
    val isBookmarked: Boolean = false,
    val canBookmark: Boolean = false,
    val authorFollowed: Boolean = false,
    val authorCanFollow: Boolean = false,
    val author: ThreadAuthor? = null,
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
    val canBookmark: Boolean = false,
    val isBookmarked: Boolean = false,
    val canReport: Boolean = false,
    val author: ThreadAuthor? = null,
)

/** 帖子作者的资料入口与头像信息。 */
@Serializable
data class ThreadAuthor(
    val userId: Long,
    val username: String,
    val viewUrl: String = "",
    val userTitle: String = "",
    val avatarUrls: ThreadAvatarUrls = ThreadAvatarUrls(),
)

/** 作者头像的多尺寸地址。 */
@Serializable
data class ThreadAvatarUrls(
    val s: String? = null,
    val m: String? = null,
    val l: String? = null,
    val o: String? = null,
    val h: String? = null,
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

/** 帖子收藏状态更新结果。 */
@Serializable
data class ThreadBookmarkData(val postId: Long, val bookmarked: Boolean)

/** 作者关注状态更新结果。 */
@Serializable
data class ThreadFollowData(val userId: Long, val following: Boolean)

/** 帖子举报提交结果。 */
@Serializable
data class ThreadReportData(val postId: Long, val reported: Boolean)

@Serializable
data class ThreadAttachmentKeyData(
    val attachmentKey: String,
    val contentType: String,
    val context: Map<String, Long>,
    val attachment: ThreadAttachment? = null,
)

@Serializable
data class ThreadUploadData(val attachmentKey: String, val attachment: ThreadAttachment)
