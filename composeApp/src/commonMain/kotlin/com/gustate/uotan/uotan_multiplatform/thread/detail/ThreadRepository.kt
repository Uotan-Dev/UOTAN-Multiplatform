package com.gustate.uotan.uotan_multiplatform.thread.detail

import com.gustate.uotan.uotan_multiplatform.net.api.ApiResp
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.ErrorData
import com.gustate.uotan.uotan_multiplatform.net.api.json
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
    suspend fun detail(threadId: Long, page: Int, perPage: Int = 20): ThreadPageData = decodeThreadData(
        request("GET", "$threadId", mapOf("page" to page.toString(), "per_page" to perPage.toString()), null),
    )

    suspend fun posts(threadId: Long, page: Int, perPage: Int = 20): ThreadPageData = decodeThreadData(
        request("GET", "$threadId/posts", mapOf("page" to page.toString(), "per_page" to perPage.toString()), null),
    )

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

    suspend fun react(postId: Long, unlike: Boolean): ThreadReactionData = decodeThreadData(
        request(if (unlike) "DELETE" else "POST", "posts/$postId/like", emptyMap(), null),
    )

    /** 首个文件随 attachment-key 上传，key 由服务端绑定当前用户与精确 thread_id。 */
    suspend fun createReplyAttachmentKey(threadId: Long, upload: ResourceUpload): ThreadAttachmentKeyData =
        decodeThreadData(
            request(
                "MULTIPART_KEY",
                "attachment-key",
                mapOf("purpose" to "reply", "context_id" to threadId.toString()),
                upload,
            ),
        )

    suspend fun uploadAttachment(attachmentKey: String, upload: ResourceUpload): ThreadUploadData = decodeThreadData(
        request("MULTIPART", "attachment", mapOf("attachment_key" to attachmentKey), upload),
    )
}

class ThreadApiException(val errorCode: String, override val message: String) : Exception(message)

internal inline fun <reified T> decodeThreadData(body: String): T {
    val envelope = json.decodeFromString<ApiResp<JsonElement>>(body)
    if (envelope.status != BasicStatus.SUCCESS) {
        val error = runCatching { json.decodeFromJsonElement<ErrorData>(envelope.data) }.getOrNull()
        throw ThreadApiException(error?.errorCode ?: "unknown_error", error?.message ?: "主题接口返回失败")
    }
    return json.decodeFromJsonElement(envelope.data)
}

/** 根据公开读取/鉴权写入语义选择客户端，不把 Cookie 当 JWT。 */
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
    val url = if (path.startsWith("posts/")) "${Utils.baseApiUrl}/app-thread-$path" else "$root/$path"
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
