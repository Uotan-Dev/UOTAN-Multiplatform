package com.gustate.uotan.uotan_multiplatform.setting.updater

import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val UPDATE_METADATA_URL =
    "https://raw.githubusercontent.com/Uotan-Dev/UOTAN-for-Android/refs/heads/main/update.json"

/** 旧版 GitHub update.json 的真实更新契约。 */
@Serializable
data class UpdateMetadata(
    @SerialName("latest_version_name") val latestVersionName: String,
    @SerialName("latest_version_code") val latestVersionCode: Long,
    @SerialName("latest_version_download_url") val downloadUrl: String,
    @SerialName("version_channel") val channel: String,
    @SerialName("versions") val versions: List<UpdateVersion>,
    @SerialName("min_support_version") val minSupportedVersion: Long,
    @SerialName("force_update_versions") val forceUpdateVersions: List<Long>,
)

/** update.json 中单个历史版本及其更新日志。 */
@Serializable
data class UpdateVersion(
    @SerialName("version_name") val versionName: String,
    @SerialName("version_code") val versionCode: Long,
    @SerialName("update_date") val releaseDate: String,
    @SerialName("update_log") val changelog: List<UpdateLog>,
)

/** 更新日志分组。 */
@Serializable
data class UpdateLog(
    @SerialName("type") val category: String,
    @SerialName("content") val description: String,
)

/** 只使用无鉴权 Client 读取公开元数据，避免向 GitHub 附带站点 Token。 */
class UpdateRepository(
    private val request: suspend () -> String = ::requestUpdateMetadata,
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    /** 获取并解析真实更新元数据，同时拒绝被元数据重定向到非 HTTPS 下载。 */
    suspend fun fetchMetadata(): UpdateMetadata {
        return json.decodeFromString<UpdateMetadata>(request()).also { metadata ->
            require(isSafeDownloadUrl(metadata.downloadUrl)) { "更新下载地址不安全" }
        }
    }
}

/** 更新包只允许使用 HTTPS，且限定为项目当前实际发布源 GitHub。 */
internal fun isSafeDownloadUrl(url: String): Boolean {
    val normalized = url.trim()
    if (!normalized.startsWith(prefix = "https://", ignoreCase = true)) return false
    val hostAndPath = normalized.substringAfter(delimiter = "://")
    val host = hostAndPath.substringBefore(delimiter = '/').substringBefore(delimiter = ':').lowercase()
    return host == "github.com" && hostAndPath.substringAfter(delimiter = '/', missingDelimiterValue = "")
        .startsWith(prefix = "Uotan-Dev/UOTAN-for-Android/releases/download/")
}

/** 公开更新检查不读取登录态，也不复用任何用户 HttpClient。 */
private suspend fun requestUpdateMetadata(): String {
    return KtorClient.publicClient.get(urlString = UPDATE_METADATA_URL).bodyAsText()
}
