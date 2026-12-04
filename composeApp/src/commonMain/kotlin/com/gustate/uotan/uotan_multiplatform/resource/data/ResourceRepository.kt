package com.gustate.uotan.uotan_multiplatform.resource.data

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.utils.Utils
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
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

/** 资源纵向业务仓库；所有请求复用现有 JWT Client 与统一响应包裹层。 */
class ResourceFeatureRepository(
    private val readRequest: suspend (String, Map<String, String>) -> String = ::requestResourceGet,
    private val formRequest: suspend (String, Map<String, String>) -> String = ::requestResourceForm,
    private val multipartRequest: suspend (String, Map<String, String>, ResourceUpload) -> String = ::requestResourceMultipart,
) {
    /** 详情公开可读，登录状态仅影响后端返回的权限与下载元数据。 */
    suspend fun detail(resourceId: Long): ResourceDetail = decodeResourceData<ResourceDetailData>(
        body = readRequest(resourceId.toString(), emptyMap()),
    ).resource

    /** 评论按后端 page/per_page 契约分页，上限留给服务端裁剪。 */
    suspend fun reviews(resourceId: Long, page: Int, perPage: Int = 20): ResourceReviewPageData =
        decodeResourceData(
            body = readRequest(
                "$resourceId/reviews",
                mapOf("page" to page.toString(), "per_page" to perPage.toString()),
            ),
        )

    /** 评论写操作仅发送 rating、message、is_anonymous。 */
    suspend fun review(resourceId: Long, rating: Int, message: String, anonymous: Boolean): ResourceReview =
        decodeResourceData<ResourceReviewData>(
            body = formRequest(
                "$resourceId/reviews",
                mapOf(
                    "rating" to rating.toString(),
                    "message" to message,
                    "is_anonymous" to if (anonymous) "1" else "0",
                ),
            ),
        ).review

    /** 选择分类后读取真实允许类型及两类附件能力。 */
    suspend fun attachmentConfig(categoryId: Long): ResourceAttachmentConfig = decodeResourceData(
        body = readRequest("attachment-config", mapOf("category_id" to categoryId.toString())),
    )

    /** 创建 Key 可携带首个附件，避免先创建后上传之间产生无用 Key。 */
    suspend fun createAttachmentKey(
        categoryId: Long,
        kind: String,
        upload: ResourceUpload,
    ): ResourceAttachmentKey = decodeResourceData(
        body = multipartRequest(
            "attachment-key",
            mapOf("category_id" to categoryId.toString(), "kind" to kind),
            upload,
        ),
    )

    /** 已有 Key 上追加文件，attachment_key 放 multipart 正文。 */
    suspend fun uploadAttachment(
        attachmentKey: String,
        upload: ResourceUpload,
    ): UploadedResourceAttachment = decodeResourceData(
        body = multipartRequest("attachment", mapOf("attachment_key" to attachmentKey), upload),
    )

    /** 发布按 Controller 的 snake_case 输入构造表单；空可选字段也保持原生过滤语义。 */
    suspend fun publish(request: PublishResourceRequest): PublishedResourceData = decodeResourceData(
        body = formRequest(
            "",
            buildMap {
                put("category_id", request.categoryId.toString())
                put("title", request.title)
                put("tag_line", request.tagLine)
                put("description", request.description)
                put("resource_type", request.resourceType)
                put("version_string", request.versionString)
                put("prefix_id", request.prefixId.toString())
                request.customFields.forEach { (name, value) -> put("custom_fields[$name]", value) }
                request.tags.forEachIndexed { index, tag -> put("tags[$index]", tag) }
                put("external_url", request.externalUrl)
                put("support_url", request.supportUrl)
                put("external_download_url", request.externalDownloadUrl)
                put("external_purchase_url", request.externalPurchaseUrl)
                put("price", request.price.toString())
                put("currency", request.currency)
                put("description_attachment_key", request.descriptionAttachmentKey)
                put("version_attachment_key", request.versionAttachmentKey)
            },
        ),
    )
}

/** 资源 API 错误保留稳定错误码及安全业务文案供页面呈现。 */
class ResourceApiException(
    val errorCode: String,
    val httpCode: Int?,
    override val message: String,
) : Exception(message)

/** 解码 AbstractUotanController 的 status/userId/data 响应。 */
internal inline fun <reified T> decodeResourceData(body: String): T {
    val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(string = body)
    if (envelope.status != BasicStatus.SUCCESS) {
        val error = runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(json = envelope.data) }.getOrNull()
        throw ResourceApiException(
            errorCode = error?.errorCode ?: "unknown_error",
            httpCode = error?.httpCode,
            message = error?.message ?: "资源接口返回失败",
        )
    }
    return ApiJson.decodeFromJsonElement(json = envelope.data)
}

/** 读取请求在游客与登录客户端间切换，不用 Cookie 代替 JWT。 */
private suspend fun requestResourceGet(path: String, parameters: Map<String, String>): String {
    val client = currentResourceClient(requireLogin = false)
    return client.get(urlString = resourceUrl(path = path)) {
        parameters.forEach { (name, value) -> parameter(key = name, value = value) }
    }.bodyAsText()
}

/** 写请求强制要求本地当前 JWT 用户，并将正文作为表单发送。 */
private suspend fun requestResourceForm(path: String, parameters: Map<String, String>): String {
    val client = currentResourceClient(requireLogin = true)
    return client.submitForm(
        url = resourceUrl(path = path),
        formParameters = Parameters.build {
            parameters.forEach { (name, value) -> append(name, value) }
        },
    ).bodyAsText()
}

/** multipart 只上传内存字节、文件名和 MIME，不发送客户端路径。 */
private suspend fun requestResourceMultipart(
    path: String,
    parameters: Map<String, String>,
    upload: ResourceUpload,
): String {
    val client = currentResourceClient(requireLogin = true)
    return client.submitFormWithBinaryData(
        url = resourceUrl(path = path),
        formData = formData {
            parameters.forEach { (name, value) -> append(name, value) }
            append(
                key = "attachment",
                value = upload.bytes,
                headers = Headers.build {
                    append(HttpHeaders.ContentType, upload.contentType)
                    append(HttpHeaders.ContentDisposition, "filename=\"${upload.fileName.replace("\"", "")}\"")
                },
            )
        },
    ).bodyAsText()
}

/** 根据调用语义返回客户端；写操作无登录态时在网络前失败。 */
private suspend fun currentResourceClient(requireLogin: Boolean) =
    BearerTokensStorage.getCurrentUserId()?.takeIf { it > 0 }?.let { KtorClient.getUserClient(userId = it) }
        ?: if (requireLogin) throw ResourceApiException("token_required", 401, "请先登录后再操作")
        else KtorClient.publicClient

/** 空路径对应集合 POST，其余路径均位于 app-resources 下。 */
private fun resourceUrl(path: String): String =
    "${Utils.baseApiUrl}/app-resources" + path.takeIf(String::isNotEmpty)?.let { "/$it" }.orEmpty()
