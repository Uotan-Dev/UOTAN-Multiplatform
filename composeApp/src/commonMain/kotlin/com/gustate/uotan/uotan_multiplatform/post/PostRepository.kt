package com.gustate.uotan.uotan_multiplatform.post

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.gustate.uotan.uotan_multiplatform.content.model.ContentPage
import com.gustate.uotan.uotan_multiplatform.content.net.decodeContentResponse
import com.gustate.uotan.uotan_multiplatform.content.paging.ContentPagingSource
import com.gustate.uotan.uotan_multiplatform.main.section.SectionNode
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingStorage
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

/** 发布主题仓库；版块读取与写操作都复用 UotanExtra 和现有 JWT Client。 */
class PostRepository(
    private val nodeRequest: suspend (Map<String, String>) -> JsonElement = ::requestPostNodes,
    private val createRequest: suspend (Int, Map<String, String>) -> String = ::requestCreateThread,
    private val forumRequest: suspend (Int, Long) -> String = ::requestPrefixes,
    private val attachmentRequest: suspend (Int, String, Map<String, String>, ResourceUpload) -> String = ::requestPostAttachment,
) {
    private val decoder = Json { ignoreUnknownKeys = true }

    /** 每一层节点均独立分页，选择器不会一次性抓取整棵目录。 */
    fun nodes(parentId: Long): Pager<Int, SectionNode> = Pager(
        config = PagingConfig(
            pageSize = 20,
            initialLoadSize = 20,
            prefetchDistance = 5,
            enablePlaceholders = false,
            maxSize = 100,
        ),
        pagingSourceFactory = { nodesPagingSource(parentId) },
    )

    /** 供测试直接验证分层请求和固定页长，不读取 Pager 私有状态。 */
    internal fun nodesPagingSource(parentId: Long) = ContentPagingSource { page, perPage ->
                val data = decoder.decodeFromJsonElement(
                    deserializer = PostNodePageData.serializer(),
                    element = nodeRequest(
                        mapOf(
                            "parent_id" to parentId.toString(),
                            "page" to page.toString(),
                            "per_page" to perPage.toString(),
                        ),
                    ),
                )
                ContentPage(items = data.nodes, page = data.page)
            }

    suspend fun prefixes(userId: Int, nodeId: Long): ThreadPrefixData = decodePostData(forumRequest(userId, nodeId))

    /** 创建 thread purpose Key 时首文件一并上传，并由服务端锁定 node_id 上下文。 */
    suspend fun createAttachmentKey(userId: Int, nodeId: Long, upload: ResourceUpload): PostAttachmentKeyData = decodePostData(
        attachmentRequest(userId, "attachment-key", mapOf("purpose" to "thread", "context_id" to nodeId.toString()), upload),
    )

    suspend fun uploadAttachment(userId: Int, attachmentKey: String, upload: ResourceUpload): PostAttachmentData = decodePostData(
        attachmentRequest(userId, "attachment", mapOf("attachment_key" to attachmentKey), upload),
    )

    /** 发布追加 prefix_id/attachment_key；空值不发送，保持 Creator 原生默认语义。 */
    suspend fun createThread(
        userId: Int,
        nodeId: Long,
        title: String,
        message: String,
        prefixId: Long = 0,
        attachmentKey: String = "",
    ): CreateThreadData = decodeCreateThreadResponse(
        body = createRequest(
            userId,
            buildMap {
                put("node_id", nodeId.toString())
                put("title", title)
                put("message", message)
                prefixId.takeIf { it > 0 }?.let { put("prefix_id", it.toString()) }
                attachmentKey.takeIf(String::isNotBlank)?.let { put("attachment_key", it) }
            },
        ),
    )
}

/** 发布接口的统一错误保留后端稳定错误码与安全业务文案。 */
class PostApiException(
    val errorCode: String,
    override val message: String,
) : Exception(message)

/** 解码 POST app-threads/threads 的统一响应与真实 data 字段。 */
internal fun decodeCreateThreadResponse(body: String): CreateThreadData = decodePostData(body)

internal inline fun <reified T> decodePostData(body: String): T {
    val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(string = body)
    if (envelope.status != BasicStatus.SUCCESS) {
        val error = runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(json = envelope.data) }.getOrNull()
        throw PostApiException(
            errorCode = error?.errorCode ?: "unknown_error",
            message = error?.message ?: "发布接口返回失败",
        )
    }
    return ApiJson.decodeFromJsonElement(json = envelope.data)
}

/** 节点读取允许游客响应，但登录用户仍复用带 Token 的客户端。 */
private suspend fun requestPostNodes(parameters: Map<String, String>): JsonElement {
    val userId = BearerTokensStorage.getCurrentUserId()
    val client = userId?.takeIf { it > 0 }?.let { KtorClient.getUserClient(userId = it) }
        ?: KtorClient.publicClient
    val response = client.get(urlString = "${Utils.baseApiUrl}/app-threads/nodes") {
        parameters.forEach { (name, value) -> parameter(key = name, value = value) }
    }
    return decodeContentResponse(statusCode = response.status.value, body = response.bodyAsText())
}

/**
 * 写操作使用表单正文
 * 避免标题和正文出现在 URL 查询参数中
 */
private suspend fun requestCreateThread(
    userId: Int,
    parameters: Map<String, String>
): String {
    val response = KtorClient
        .getUserClient(userId = userId)
        .submitForm(
            url = "$baseApiUrl/app-threads/threads",
            formParameters = Parameters.build {
                parameters.forEach { (name, value) ->
                    append(name, value)
                }
            }
        )
    return response.bodyAsText()
}

/** 前缀读取与附件 multipart 都要求 JWT，文件仅以内存字节上传。 */
private suspend fun requestPrefixes(userId: Int, nodeId: Long): String = KtorClient.getUserClient(userId)
    .get("$baseApiUrl/app-forums/$nodeId/prefixes").bodyAsText()

private suspend fun requestPostAttachment(
    userId: Int,
    path: String,
    parameters: Map<String, String>,
    upload: ResourceUpload,
): String = KtorClient.getUserClient(userId).submitFormWithBinaryData(
    url = "$baseApiUrl/app-thread/$path",
    formData = formData {
        parameters.forEach { (name, value) -> append(name, value) }
        append(
            "attachment",
            upload.bytes,
            Headers.build {
                append(HttpHeaders.ContentType, upload.contentType)
                append(HttpHeaders.ContentDisposition, "filename=\"${upload.fileName.replace("\"", "")}\"")
            },
        )
    },
).bodyAsText()

/** 发布草稿适配现有跨平台设置存储。 */
class PostDraftStorage(private val storage: SettingStorage = SettingStorage()) {
    /** 读取上次未发布草稿；无有效 nodeId 时不恢复伪造节点。 */
    fun load(): PostDraft {
        val nodeId = storage.getString(key = KEY_NODE_ID, defaultValue = "").toLongOrNull()
        return PostDraft(
            title = storage.getString(key = KEY_TITLE, defaultValue = ""),
            message = storage.getString(key = KEY_MESSAGE, defaultValue = ""),
            nodeId = nodeId,
            nodeTitle = storage.getString(key = KEY_NODE_TITLE, defaultValue = "").takeIf { it.isNotBlank() },
            nodeType = storage.getString(key = KEY_NODE_TYPE, defaultValue = "").takeIf { it.isNotBlank() },
        )
    }

    /** 每次表单变化同步保存，进程退出后仍可继续编辑。 */
    fun save(draft: PostDraft) {
        storage.saveString(key = KEY_TITLE, value = draft.title)
        storage.saveString(key = KEY_MESSAGE, value = draft.message)
        storage.saveString(key = KEY_NODE_ID, value = draft.nodeId?.toString().orEmpty())
        storage.saveString(key = KEY_NODE_TITLE, value = draft.nodeTitle.orEmpty())
        storage.saveString(key = KEY_NODE_TYPE, value = draft.nodeType.orEmpty())
    }

    /** 发布成功后删除全部草稿键，不影响其他应用设置。 */
    fun clear() {
        listOf(KEY_TITLE, KEY_MESSAGE, KEY_NODE_ID, KEY_NODE_TITLE, KEY_NODE_TYPE).forEach(storage::remove)
    }

    private companion object {
        const val KEY_TITLE = "post_draft_title"
        const val KEY_MESSAGE = "post_draft_message"
        const val KEY_NODE_ID = "post_draft_node_id"
        const val KEY_NODE_TITLE = "post_draft_node_title"
        const val KEY_NODE_TYPE = "post_draft_node_type"
    }
}
