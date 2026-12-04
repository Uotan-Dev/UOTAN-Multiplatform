package com.gustate.uotan.uotan_multiplatform.user.net

import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.user.model.AccountSettingsUpdate
import com.gustate.uotan.uotan_multiplatform.user.model.AccountUpdatedData
import com.gustate.uotan.uotan_multiplatform.user.model.ClockInRecord
import com.gustate.uotan.uotan_multiplatform.user.model.ClockInStats
import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.user.model.ProfileUpdate
import com.gustate.uotan.uotan_multiplatform.user.model.MineThread
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.decodeFromJsonElement

/**
 * 个人页 API 仓库
 */
class MineRepository(
    private val request: suspend (UserId, String, String, Map<String, String>) -> String =
        ::requestMineApi,
) {
    /** 读取当前 Token 对应用户资料。 */
    suspend fun profile(userId: UserId): MineProfileData = decodeMineProfile(
        body = request(userId, "GET", "app-users/me", emptyMap()),
    )

    /** 按用户域真实响应解码，允许本人接口返回 user、兼容迁移期 profile 夹具。 */
    private fun decodeMineProfile(body: String): MineProfileData {
        val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(string = body)
        if (envelope.status != BasicStatus.SUCCESS) {
            val error = runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(json = envelope.data) }.getOrNull()
            throw MineApiException(error?.errorCode ?: "unknown_error", error?.message ?: "用户接口返回失败")
        }
        val data = envelope.data.jsonObject
        val user = data["user"] ?: data["profile"] ?: envelope.data
        return MineProfileData(ApiJson.decodeFromJsonElement(user))
    }

    /** 按用户 ID 分页读取主题，保持旧个人页“我的帖子”语义。 */
    suspend fun threads(
        userId: UserId,
        page: Int,
        perPage: Int = 20,
    ): MineThreadsData = decodeMineResponse(
        body = request(
            userId,
            "GET",
            "app-threads/threads",
            mapOf(
                "user_id" to userId.toString(),
                "page" to page.toString(),
                "per_page" to perPage.toString(),
                "sort" to "latest",
            ),
        ),
    )

    /** 读取当前用户资源总数；只请求一项，计数来自服务端分页元数据。 */
    suspend fun resourceCount(userId: UserId): Int = decodeMineResponse<MineResourcesData>(
        body = request(
            userId,
            "GET",
            "app-threads/resources",
            mapOf(
                "user_id" to userId.toString(),
                "page" to "1",
                "per_page" to "1",
                "sort" to "latest",
            ),
        ),
    ).page.total

    /** 查询签到状态；周数据中的 today 与月数据遵循同一 04:00 分界。 */
    suspend fun clockInStats(userId: UserId): ClockInStats = decodeMineResponse(
        body = request(userId, "GET", "app-clockin/stats", emptyMap()),
    )

    /** 执行今日签到；重复签到由服务端返回明确业务错误。 */
    suspend fun clockIn(userId: UserId): ClockInRecord = decodeMineResponse(
        body = request(userId, "POST", "app-clockin/checkin", emptyMap()),
    )

    /** 更新本人资料；参数名逐项对应 PHP actionPostProfile 的过滤器。 */
    suspend fun updateProfile(userId: UserId, update: ProfileUpdate): AccountUpdatedData {
        val parameters = buildMap {
            update.location?.let { put("location", it) }
            update.website?.let { put("website", it) }
            update.about?.let { put("about", it) }
            update.signature?.let { put("signature", it) }
            update.customTitle?.let { put("custom_title", it) }
            update.birthday?.let { birthday ->
                put("birthday[day]", birthday.day.toString())
                put("birthday[month]", birthday.month.toString())
                birthday.year?.let { put("birthday[year]", it.toString()) }
            }
        }
        return decodeMineResponse(
            body = request(userId, "POST", "app-users/profile", parameters),
        )
    }

    /** 写回可由 profile 读到的账户偏好，不为服务端未返回字段构造默认值。 */
    suspend fun updateSettings(
        userId: UserId,
        update: AccountSettingsUpdate,
    ): AccountUpdatedData = decodeMineResponse(
        body = request(
            userId,
            "POST",
            "app-users/settings",
            buildMap {
                update.timezone?.let { put("timezone", it) }
                update.languageId?.let { put("language_id", it.toString()) }
                update.allowViewProfile?.let {
                    put("privacy[allow_view_profile]", it)
                }
                update.allowViewIdentities?.let {
                    put("privacy[allow_view_identities]", it)
                }
            },
        ),
    )
}

/** 用户域资料响应；兼容后端以 user 或 profile 命名的 data 包裹层。 */
data class MineProfileData(val profile: Mine)

/** 帖子列表响应 data 的实际包裹层。 */
@Serializable
data class MineThreadsData(
    val page: ContentPageInfo,
    val threads: List<MineThread>,
)

/** 资源计数响应只解码分页信息，忽略本次不展示的单项内容。 */
@Serializable
private data class MineResourcesData(val page: ContentPageInfo)

/** 解包统一响应并保留服务端业务错误文案。 */
internal inline fun <reified T> decodeMineResponse(body: String): T {
    val envelope = ApiJson.decodeFromString<ApiResponse<JsonElement>>(string = body)
    if (envelope.status != BasicStatus.SUCCESS) {
        val error = runCatching {
            ApiJson.decodeFromJsonElement<ApiErrorBody>(json = envelope.data)
        }.getOrNull()
        throw MineApiException(
            errorCode = error?.errorCode ?: "unknown_error",
            message = error?.message ?: "个人信息接口返回失败",
        )
    }
    return ApiJson.decodeFromJsonElement<T>(json = envelope.data)
}

/** 业务错误携带稳定错误码，界面只消费可展示信息。 */
class MineApiException(
    val errorCode: String,
    override val message: String,
) : Exception(message)

/** 使用当前用户 JWT Client 请求既有 API，不创建另一套 Cookie 或 Token 实现。 */
private suspend fun requestMineApi(
    userId: UserId,
    method: String,
    path: String,
    parameters: Map<String, String>,
): String {
    val client = KtorClient.getUserClient(userId = userId)
    val url = "${Utils.baseApiUrl}/$path"
    val response: HttpResponse = when (method) {
        "GET" -> client.get(urlString = url) {
            parameters.forEach { (name, value) -> parameter(key = name, value = value) }
        }
        "POST" -> client.submitForm(
            url = url,
            formParameters = Parameters.build {
                parameters.forEach { (name, value) -> append(name = name, value = value) }
            },
        )
        else -> error("Unsupported HTTP method: $method")
    }
    return response.bodyAsText()
}
