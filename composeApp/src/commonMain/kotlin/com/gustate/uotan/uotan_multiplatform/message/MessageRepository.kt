package com.gustate.uotan.uotan_multiplatform.message

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

/** 消息仓库严格覆盖提醒读取/标记和私信会话摘要，不提供 1.0.13 不存在的私信正文或发送。 */
class MessageRepository(
    private val request: suspend (Int, String, Map<String, String>) -> String = ::requestMessages,
) {
    suspend fun alerts(userId: Int, page: Int, perPage: Int = 20): AlertPageData = decodeMessageData(
        request(userId, "alerts", mapOf("page" to page.toString(), "per_page" to perPage.toString())),
    )

    suspend fun conversations(userId: Int, page: Int, perPage: Int = 20): ConversationPageData = decodeMessageData(
        request(userId, "conversations", mapOf("page" to page.toString(), "per_page" to perPage.toString())),
    )

    suspend fun markAlert(userId: Int, alertId: Long): AlertMarkData = decodeMessageData(
        request(userId, "mark/$alertId", mapOf("read" to "1", "viewed" to "1")),
    )

    suspend fun markAllAlerts(userId: Int) {
        decodeMessageEnvelope(request(userId, "mark-all", mapOf("read" to "1", "viewed" to "1")))
    }
}

class MessageApiException(val errorCode: String, override val message: String) : Exception(message)

internal inline fun <reified T> decodeMessageData(body: String): T = ApiJson.decodeFromJsonElement(decodeMessageEnvelope(body))

private fun decodeMessageEnvelope(body: String): JsonElement {
    val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(body)
    if (envelope.status != BasicStatus.SUCCESS) {
        val error = runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(envelope.data) }.getOrNull()
        throw MessageApiException(error?.errorCode ?: "unknown_error", error?.message ?: "消息接口返回失败")
    }
    return envelope.data
}

/** 旧消息卡片打开网页；这里将相同入口替换为 app-messages/app-alerts 的 JWT 请求。 */
private suspend fun requestMessages(userId: Int, operation: String, parameters: Map<String, String>): String {
    val client = KtorClient.getUserClient(userId)
    val response = when {
        operation == "alerts" -> client.get("${Utils.baseApiUrl}/app-messages/alerts") {
            parameters.forEach { (name, value) -> parameter(name, value) }
        }
        operation == "conversations" -> client.get("${Utils.baseApiUrl}/app-messages/conversations") {
            parameters.forEach { (name, value) -> parameter(name, value) }
        }
        operation.startsWith("mark/") -> client.submitForm(
            url = "${Utils.baseApiUrl}/app-alerts/${operation.substringAfter('/')}/mark",
            formParameters = Parameters.build { parameters.forEach { (name, value) -> append(name, value) } },
        )
        operation == "mark-all" -> client.submitForm(
            url = "${Utils.baseApiUrl}/app-messages/alerts-mark-all",
            formParameters = Parameters.build { parameters.forEach { (name, value) -> append(name, value) } },
        )
        else -> error("Unsupported message operation")
    }
    return response.bodyAsText()
}
