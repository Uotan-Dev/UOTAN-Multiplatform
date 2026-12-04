package com.gustate.uotan.uotan_multiplatform.section.detail

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.delete
import io.ktor.client.request.forms.submitForm
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

@Serializable
data class ForumWatchData(
    val nodeId: Long,
    val watched: Boolean,
    val notify: String = "",
    val sendAlert: Boolean = false,
    val sendEmail: Boolean = false,
)

/** 版块关注仓库精确发送 notify/send_alert/send_email；取消使用 DELETE。 */
class SectionWatchRepository(
    private val request: suspend (Int, Long, Boolean, Map<String, String>) -> String = ::requestWatch,
) {
    suspend fun watch(userId: Int, nodeId: Long): ForumWatchData = decode(
        request(userId, nodeId, false, mapOf("notify" to "thread", "send_alert" to "1", "send_email" to "0")),
    )

    suspend fun unwatch(userId: Int, nodeId: Long): ForumWatchData = decode(
        request(userId, nodeId, true, emptyMap()),
    )

    private fun decode(body: String): ForumWatchData {
        val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(body)
        if (envelope.status != BasicStatus.SUCCESS) {
            val error = runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(envelope.data) }.getOrNull()
            throw SectionWatchApiException(error?.errorCode ?: "unknown_error", error?.message ?: "版块关注接口返回失败")
        }
        return ApiJson.decodeFromJsonElement(envelope.data)
    }
}

class SectionWatchApiException(val errorCode: String, override val message: String) : Exception(message)

/** 旧版块详情没有可用关注动作；这里用 app-forums 原生状态替换网页操作。 */
private suspend fun requestWatch(userId: Int, nodeId: Long, delete: Boolean, parameters: Map<String, String>): String {
    val client = KtorClient.getUserClient(userId)
    val url = "${Utils.baseApiUrl}/app-forums/$nodeId/watch"
    return if (delete) client.delete(url).bodyAsText() else client.submitForm(
        url = url,
        formParameters = Parameters.build { parameters.forEach { (name, value) -> append(name, value) } },
    ).bodyAsText()
}
