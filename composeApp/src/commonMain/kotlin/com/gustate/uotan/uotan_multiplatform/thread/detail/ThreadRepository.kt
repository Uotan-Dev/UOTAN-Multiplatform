package com.gustate.uotan.uotan_multiplatform.thread.detail

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.delete
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

/** 主题纵向仓库：详情、分页、回复、默认点赞及 reply 附件均走 UotanExtra 1.0.13。 */
class ThreadRepository(
    private val request: suspend (String, String, Map<String, String>, ResourceUpload?) -> String = ::requestThread,
) {
    /** 请求主题首屏详情及首批帖子。 */
    suspend fun detail(threadId: Long, page: Int, perPage: Int = 20): ThreadPageData = decodeThreadData(
        request("GET", "$threadId", mapOf("page" to page.toString(), "per_page" to perPage.toString()), null),
    )

    /** 请求主题后续帖子分页。 */
    suspend fun posts(threadId: Long, page: Int, perPage: Int = 20): ThreadPageData = decodeThreadData(
        request("GET", "$threadId/posts", mapOf("page" to page.toString(), "per_page" to perPage.toString()), null),
    )

    /** 提交主题回复并返回服务端生成的帖子。 */
    suspend fun reply(threadId: Long, message: String, attachmentKey: String = ""): ThreadReplyData = decodeThreadData(
        request(
            "POST",
            "$threadId/reply",
            buildMap {
                put("message", message)
                attachmentKey.takeIf(String::isNotBlank)?.let { put("attachment_key", it) }
            },
            null,
        ),
    )

    /** 点赞或取消点赞指定帖子。 */
    suspend fun react(postId: Long, unlike: Boolean): ThreadReactionData = decodeThreadData(
        request(if (unlike) "DELETE" else "POST", "posts/$postId/like", emptyMap(), null),
    )

    /** 更新帖子收藏状态。 */
    suspend fun bookmark(postId: Long, remove: Boolean): ThreadBookmarkData = decodeThreadData(
        request(
            if (remove) "DELETE" else "POST",
            "posts/$postId/bookmark",
            emptyMap(),
            null,
        ),
    )

    /** 更新作者关注状态。 */
    /** 关注或取消关注主题作者。 */
    suspend fun follow(userId: Long, follow: Boolean): ThreadFollowData = decodeThreadData(
        request(
            if (follow) "POST" else "DELETE",
            "app-users/$userId/follow",
            emptyMap(),
            null,
        ),
    )

    /** 向 XenForo 举报服务提交帖子举报原因。 */
    suspend fun report(postId: Long, message: String): ThreadReportData = decodeThreadData(
        request("POST", "posts/$postId/report", mapOf("message" to message), null),
    )

    /** 首个文件随 attachment-key 上传，key 由服务端绑定当前用户与精确 thread_id。 */
    /** 创建回复附件上下文并上传首个文件。 */
    suspend fun createReplyAttachmentKey(threadId: Long, upload: ResourceUpload): ThreadAttachmentKeyData =
        decodeThreadData(
            request(
                "MULTIPART_KEY",
                "attachment-key",
                mapOf("purpose" to "reply", "context_id" to threadId.toString()),
                upload,
            ),
        )

    /** 向已有回复附件上下文追加文件。 */
    suspend fun uploadAttachment(attachmentKey: String, upload: ResourceUpload): ThreadUploadData = decodeThreadData(
        request("MULTIPART", "attachment", mapOf("attachment_key" to attachmentKey), upload),
    )
}

class ThreadApiException(val errorCode: String, override val message: String) : Exception(message)

internal inline fun <reified T> decodeThreadData(body: String): T {
    val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(body)
    if (envelope.status != BasicStatus.SUCCESS) {
        val error = runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(envelope.data) }.getOrNull()
        throw ThreadApiException(error?.errorCode ?: "unknown_error", error?.message ?: "主题接口返回失败")
    }
    return ApiJson.decodeFromJsonElement(envelope.data)
}

/** 根据公开读取/鉴权写入语义选择客户端，不把 Cookie 当 JWT。 */
/** 按路径选择主题接口、帖子操作接口或用户关注接口并发起请求。 */
private suspend fun requestThread(
    method: String,
    path: String,
    parameters: Map<String, String>,
    upload: ResourceUpload?,
): String {
    val userId = BearerTokensStorage.getCurrentUserId()?.takeIf { it > 0 }
    val requireLogin = method != "GET"
    val client = userId?.let { KtorClient.getUserClient(it) }
        ?: if (requireLogin) throw ThreadApiException("token_required", "请先登录后再操作") else KtorClient.publicClient
    val root = "${Utils.baseApiUrl}/app-thread"
    val url = when {
        path.startsWith("posts/") -> "${Utils.baseApiUrl}/app-thread-$path"
        path.startsWith("app-users/") -> "${Utils.baseApiUrl}/$path"
        else -> "$root/$path"
    }
    val response = when (method) {
        "GET" -> client.get(url) { parameters.forEach { (name, value) -> parameter(name, value) } }
        "POST" -> client.submitForm(url, Parameters.build { parameters.forEach { (name, value) -> append(name, value) } })
        "DELETE" -> client.delete(url)
        "MULTIPART_KEY", "MULTIPART" -> client.submitFormWithBinaryData(
            url = url,
            formData = formData {
                parameters.forEach { (name, value) -> append(name, value) }
                val file = checkNotNull(upload)
                append(
                    "attachment",
                    file.bytes,
                    Headers.build {
                        append(HttpHeaders.ContentType, file.contentType)
                        append(HttpHeaders.ContentDisposition, "filename=\"${file.fileName.replace("\"", "")}\"")
                    },
                )
            },
        )
        else -> error("Unsupported thread operation")
    }
    return response.bodyAsText()
}
