package com.gustate.uotan.uotan_multiplatform.admin

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.delete
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

/** 管理接口仓库；请求参数逐项对应 AdminController 的真实 filter。 */
class AdminRepository(
    private val request: suspend (Int, String, String, Map<String, String>) -> String = ::requestAdmin,
) {
    suspend fun queue(userId: Int, type: String, page: Int): ModerationQueueData = decode(
        request(
            userId,
            "GET",
            "queue",
            mapOf("type" to type, "direction" to "asc", "page" to page.toString(), "per_page" to "20"),
        ),
    )

    suspend fun review(
        userId: Int,
        item: ModerationItem,
        approve: Boolean,
        reason: String,
    ): ReviewResult = decode(
        request(
            userId,
            "POST",
            "review",
            mapOf(
                "type" to item.type,
                "content_id" to item.contentId.toString(),
                "action" to if (approve) "approve" else "reject",
                "reason" to reason,
            ),
        ),
    )

    suspend fun ban(userId: Int, targetUserId: Long, endDate: Long, reason: String): BanResult = decode(
        request(
            userId,
            "POST",
            "ban",
            mapOf("user_id" to targetUserId.toString(), "end_date" to endDate.toString(), "reason" to reason),
        ),
    )

    suspend fun unban(userId: Int, targetUserId: Long): BanResult = decode(
        request(userId, "DELETE", "ban", mapOf("user_id" to targetUserId.toString())),
    )

    private inline fun <reified T> decode(body: String): T {
        val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(body)
        if (envelope.status != BasicStatus.SUCCESS) {
            val error = runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(envelope.data) }.getOrNull()
            throw AdminApiException(error?.errorCode ?: "unknown_error", error?.message ?: "管理接口返回失败")
        }
        return ApiJson.decodeFromJsonElement(envelope.data)
    }
}

class AdminApiException(val errorCode: String, override val message: String) : Exception(message)

/** Ktor 写操作使用表单正文，删除操作仅携带后端要求的 user_id。 */
private suspend fun requestAdmin(
    userId: Int,
    method: String,
    action: String,
    parameters: Map<String, String>,
): String {
    val client = KtorClient.getUserClient(userId)
    val url = "$baseApiUrl/app-admin/$action"
    val response = when (method) {
        "GET" -> client.get(url) { parameters.forEach { (key, value) -> parameter(key, value) } }
        "POST" -> client.submitForm(
            url = url,
            formParameters = Parameters.build { parameters.forEach { (key, value) -> append(key, value) } },
        )
        "DELETE" -> client.delete(url) { parameters.forEach { (key, value) -> parameter(key, value) } }
        else -> error("Unsupported method")
    }
    return response.bodyAsText()
}
