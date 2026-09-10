package com.gustate.uotan.uotan_multiplatform.post

import androidx.paging.PagingData
import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import com.gustate.uotan.uotan_multiplatform.main.section.SectionNode
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/** 发布页表单与提交状态；草稿字段由 ViewModel 统一持有。 */
data class PostUiState(
    val title: String = "",
    val message: String = "",
    val selectedNode: SectionNode? = null,
    val nodePath: List<SectionNode> = emptyList(),
    val isNodeSelectorVisible: Boolean = false,
    val prefixes: List<ThreadPrefix> = emptyList(),
    val selectedPrefixId: Long = 0,
    val prefixRequired: Boolean = false,
    val attachmentKey: String = "",
    val uploadedFiles: List<String> = emptyList(),
    val isLoadingConfig: Boolean = false,
    val isUploading: Boolean = false,
    val isSubmitting: Boolean = false,
    val titleError: String? = null,
    val messageError: String? = null,
    val nodeError: String? = null,
    val submitError: String? = null,
)

/** 发布成功是一次性事件，页面消费后返回上一页。 */
sealed interface PostEffect {
    data class Published(val threadUrl: String, val state: String) : PostEffect
}

/** 可注入的版块分页来源，便于 ViewModel 测试与替换真实仓库。 */
fun interface PostNodePager {
    fun nodes(parentId: Long): Flow<PagingData<SectionNode>>
}

/** 服务端创建成功返回的主题白名单字段。 */
@Serializable
data class CreatedThread(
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

/** POST app-threads/threads 的实际 data 包裹层。 */
@Serializable
data class CreateThreadData(
    val thread: CreatedThread,
    val state: String,
)

/** 前缀字段来自 ThreadPrefix verbose API，并附加服务端 groupId。 */
@Serializable
data class ThreadPrefix(
    val prefixId: Long,
    val prefixGroupId: Long,
    val displayOrder: Long,
    val title: String,
    val description: String = "",
    val usageHelp: String = "",
    val isUsable: Boolean,
    val groupId: Long,
)

@Serializable
data class ThreadPrefixData(
    val nodeId: Long,
    val required: Boolean,
    val defaultPrefixId: Long,
    val prefixes: List<ThreadPrefix>,
)

@Serializable
data class PostAttachmentKeyData(
    val attachmentKey: String,
    val contentType: String,
    val context: Map<String, Long>,
    val attachment: PostAttachment? = null,
)

@Serializable
data class PostAttachmentData(
    val attachmentKey: String,
    val attachment: PostAttachment,
)

@Serializable
data class PostAttachment(
    val attachmentId: Long,
    val filename: String,
    val fileSize: Long,
)

/** 发布选择器消费 app-threads/nodes 的单层分页响应。 */
@Serializable
internal data class PostNodePageData(
    val page: ContentPageInfo,
    val nodes: List<SectionNode>,
)

/** 发布草稿只保存真实可恢复字段，不持久化提交和错误状态。 */
data class PostDraft(
    val title: String = "",
    val message: String = "",
    val nodeId: Long? = null,
    val nodeTitle: String? = null,
    val nodeType: String? = null,
)
