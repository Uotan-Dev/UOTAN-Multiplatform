package com.gustate.uotan.uotan_multiplatform.startup.login.net

import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginResult
import com.gustate.uotan.uotan_multiplatform.startup.login.model.RefreshTokenResult
import com.gustate.uotan.uotan_multiplatform.startup.login.model.TwoFactorInfo
import com.gustate.uotan.uotan_multiplatform.startup.login.model.TwoFactorResult
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthBootstrapData
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthError
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthStatus
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthTokenData
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.TfaData
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceId
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceName
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceOS
import com.gustate.uotan.uotan_multiplatform.utils.net.ApiException
import com.gustate.uotan.uotan_multiplatform.utils.net.ApiException.Companion.UNKNOWN_STATUS
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

object AuthRepo {

    /**
     * 登录账户 履行完整鉴权
     * POST - /api/app-auth/login
     * @param account 账户名 (支持邮箱/用户名)
     * @param password 密码
     * @return LoginResult 对象
     */
    suspend fun login(
        account: String,
        password: String
    ): LoginResult {

        // 使用临时 Client
        val client = KtorClient.publicClient

        try {

            // 构造请求并获取响应体
            val response = client.submitForm(
                url = "$baseApiUrl/app-auth/login",
                formParameters = Parameters.build {
                    append(name = "account", value = account)
                    append(name = "password", value = password)
                    append(name = "device_id", value = getDeviceId())
                    append(name = "device_name", value = getDeviceName())
                    append(name = "device_os", value = getDeviceOS())
                }
            )

            // 解析响应体
            response.bodyAsText().let { responseBody ->
                val respJson = ApiJson
                    .decodeFromString<ApiResponse<JsonObject>>(
                        string = responseBody
                    )
                val respData = respJson.data
                when (respJson.status) {
                    BasicStatus.SUCCESS -> {
                        val success = ApiJson
                            .decodeFromJsonElement<AuthTokenData>(
                                json = respData
                            )
                        val bearerTokens = BearerTokens(
                            accessToken = success.accessToken,
                            refreshToken = success.refreshToken
                        )
                        BearerTokensStorage.putUserTokens(
                            userId = respJson.userId,
                            bearerTokens = bearerTokens
                        )
                        BearerTokensStorage.setCurrentUserId(userId = respJson.userId)
                        Utils.userId = respJson.userId
                        return LoginResult.Success
                    }
                    AuthStatus.TFA_REQUIRED -> {
                        val tfa = ApiJson
                            .decodeFromJsonElement<TfaData>(
                                json = respData
                            )
                        return LoginResult.TwoFactor(
                            info = TwoFactorInfo(
                                userId = respJson.userId,
                                tfaToken = tfa.tfaToken,
                                tfaProviders = tfa.tfaType
                            )
                        )
                    }
                    BasicStatus.ERROR -> {
                        val error =
                            ApiJson.decodeFromJsonElement<ApiErrorBody>(
                                json = respData
                            )
                        return LoginResult.Failure(
                            code = error.errorCode,
                            message = error.message
                        )
                    }
                    else -> {
                        return LoginResult.Error(
                            exception = ApiException(
                                errorCode = UNKNOWN_STATUS,
                                response = response,
                                cachedResponseText = responseBody
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            return LoginResult.Error(exception = e)
        }
    }

    /**
     * 处理两步验证
     * @param info 两步验证基础信息
     * @param code 两步验证代码
     * @param uuid 用于 Authy 两步验证, 可为空
     * @return TwoFactorResult 对象
     */
    suspend fun checkTwoFactor(
        info: TwoFactorInfo,
        provider: String,
        code: String,
        uuid: String? = null,
    ): TwoFactorResult {

        // 使用临时 Client
        val client = KtorClient.publicClient

        try {

            // 拼接并 POST 两步验证接口
            val response = client.submitForm(
                url = "$baseApiUrl/app-auth/tfa",
                formParameters = Parameters.build {
                    append(name = "provider", value = provider)
                    append(name = "code", value = code)
                    append(name = "device_id", value = getDeviceId())
                    append(name = "device_name", value = getDeviceName())
                    append(name = "device_os", value = getDeviceOS())
                    if (provider == "authy") {
                        append(name = "uuid", value = uuid ?: "")
                    }
                }
            ) {
                bearerAuth(token = info.tfaToken)
            }

            // 解析响应
            response.bodyAsText().let { responseBody ->
                // 解析响应
                val respJson = ApiJson
                    .decodeFromString<ApiResponse<JsonObject>>(
                        string = responseBody
                    )
                val respData = respJson.data
                when (respJson.status) {
                    BasicStatus.SUCCESS -> {
                        val success = ApiJson
                            .decodeFromJsonElement<AuthTokenData>(
                                json = respData
                            )
                        val bearerTokens = BearerTokens(
                            accessToken = success.accessToken,
                            refreshToken = success.refreshToken
                        )
                        BearerTokensStorage.putUserTokens(
                            userId = respJson.userId,
                            bearerTokens = bearerTokens
                        )
                        BearerTokensStorage.setCurrentUserId(userId = respJson.userId)
                        Utils.userId = respJson.userId
                        return TwoFactorResult.Success
                    }
                    BasicStatus.ERROR -> {
                        val error =
                            ApiJson.decodeFromJsonElement<ApiErrorBody>(
                                json = respData
                            )
                        return TwoFactorResult.Failure(
                            code = error.errorCode,
                            message = error.message
                        )
                    }
                    else -> {
                        return TwoFactorResult.Error(
                            exception = ApiException(
                                errorCode = UNKNOWN_STATUS,
                                response = response,
                                cachedResponseText = responseBody
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            return TwoFactorResult.Error(exception = e)
        }
    }

    suspend fun handleRefreshResponse(
        response: HttpResponse
    ): RefreshTokenResult {
        try {
            // 解析响应
            response.bodyAsText().let { responseBody ->
                // 解析响应
                val respJson = ApiJson
                    .decodeFromString<ApiResponse<JsonObject>>(
                        string = responseBody
                    )
                val respData = respJson.data
                when (respJson.status) {
                    BasicStatus.SUCCESS -> {
                        val success = ApiJson
                            .decodeFromJsonElement<AuthTokenData>(
                                json = respData
                            )
                        val bearerTokens = BearerTokens(
                            accessToken = success.accessToken,
                            refreshToken = success.refreshToken
                        )
                        BearerTokensStorage.putUserTokens(
                            userId = respJson.userId,
                            bearerTokens = bearerTokens
                        )
                        return RefreshTokenResult.Success(
                            bearerTokens = bearerTokens
                        )
                    }
                    BasicStatus.ERROR -> {
                        val error =
                            ApiJson.decodeFromJsonElement<ApiErrorBody>(
                                json = respData
                            )
                        return RefreshTokenResult.Failure(
                            code = error.errorCode,
                            message = error.message
                        )
                    }
                    else -> {
                        return RefreshTokenResult.Error(
                            exception = ApiException(
                                errorCode = UNKNOWN_STATUS,
                                response = response,
                                cachedResponseText = responseBody
                            )
                        )
                    }
                }
            }
        } catch (exception: Exception) {
            return RefreshTokenResult.Error(
                exception = exception
            )
        }
    }

    /**
     * 启动期使用当前账号 Token 请求服务端校验会话有效性
     * 优先调用 GET /api/app-auth/bootstrap (若远端尚未部署该路由返回 404, 则自动回退调用 GET /api/app-users/me)
     * 借助 [KtorClient.getUserClient] 的 Bearer Auth 插件, Access Token 过期时会自动先尝试 Refresh 再重试
     * @param userId 待校验的本地用户 ID
     * @return [StartupSessionCheckResult] 远端校验结果
     */
    suspend fun verifySessionOnStartup(userId: UserId): StartupSessionCheckResult {
        return try {
            val client = KtorClient.getUserClient(userId = userId)
            val bootstrapResp = client.get(urlString = "$baseApiUrl/app-auth/bootstrap")

            // 若后端尚未部署 bootstrap 路由, 回退调用受相同 AccessToken 管线保护的 app-users/me
            if (bootstrapResp.status == HttpStatusCode.NotFound) {
                val meResp = client.get(urlString = "$baseApiUrl/app-users/me")
                return parseFallbackMeResponse(response = meResp)
            }

            parseBootstrapResponse(response = bootstrapResp)
        } catch (exception: Exception) {
            StartupSessionCheckResult.NetworkOrUnavailable(throwable = exception)
        }
    }

    /**
     * 解析 GET /api/app-auth/bootstrap 响应为启动期会话校验结果
     * @param response Ktor HTTP 响应对象
     * @return [StartupSessionCheckResult] 校验结果
     */
    private suspend fun parseBootstrapResponse(
        response: HttpResponse
    ): StartupSessionCheckResult {
        val statusCode = response.status.value
        val responseBody = response.bodyAsText()
        val envelope = runCatching {
            ApiJson.decodeFromString<ApiResponse<JsonObject>>(string = responseBody)
        }.getOrNull()

        if (statusCode == HttpStatusCode.Unauthorized.value || statusCode == HttpStatusCode.Forbidden.value) {
            val errorCode = envelope
                ?.takeIf { it.status == BasicStatus.ERROR }
                ?.let { runCatching { ApiJson.decodeFromJsonElement<ApiErrorBody>(json = it.data) }.getOrNull() }
                ?.errorCode
                ?: AuthError.TOKEN_INVALID
            return StartupSessionCheckResult.Invalid(reason = errorCode)
        }

        if (envelope == null) {
            return StartupSessionCheckResult.NetworkOrUnavailable(throwable = null)
        }

        return when (envelope.status) {
            BasicStatus.SUCCESS -> {
                val data = runCatching {
                    ApiJson.decodeFromJsonElement<AuthBootstrapData>(json = envelope.data)
                }.getOrNull()
                when {
                    data == null -> StartupSessionCheckResult.NetworkOrUnavailable(throwable = null)
                    data.tokenValid -> StartupSessionCheckResult.Valid(data = data)
                    else -> StartupSessionCheckResult.Invalid(reason = AuthError.TOKEN_INVALID)
                }
            }

            BasicStatus.ERROR -> {
                val error = runCatching {
                    ApiJson.decodeFromJsonElement<ApiErrorBody>(json = envelope.data)
                }.getOrNull()
                if (error != null && isAuthRejectionErrorCode(errorCode = error.errorCode)) {
                    StartupSessionCheckResult.Invalid(reason = error.errorCode)
                } else {
                    StartupSessionCheckResult.NetworkOrUnavailable(throwable = null)
                }
            }

            else -> StartupSessionCheckResult.NetworkOrUnavailable(throwable = null)
        }
    }

    /**
     * 解析旧版后端回退接口 GET /api/app-users/me 的响应结果
     * @param response Ktor HTTP 响应对象
     * @return [StartupSessionCheckResult] 校验结果
     */
    private suspend fun parseFallbackMeResponse(
        response: HttpResponse
    ): StartupSessionCheckResult {
        val statusCode = response.status.value
        val responseBody = response.bodyAsText()
        val envelope = runCatching {
            ApiJson.decodeFromString<ApiResponse<JsonObject>>(string = responseBody)
        }.getOrNull()

        if (statusCode == HttpStatusCode.Unauthorized.value || statusCode == HttpStatusCode.Forbidden.value) {
            return StartupSessionCheckResult.Invalid(reason = AuthError.TOKEN_INVALID)
        }
        if (envelope == null) {
            return StartupSessionCheckResult.NetworkOrUnavailable(throwable = null)
        }

        return when (envelope.status) {
            BasicStatus.SUCCESS -> StartupSessionCheckResult.Valid(
                data = AuthBootstrapData(
                    tokenValid = true,
                    user = envelope.data["user"] as? JsonObject
                )
            )

            BasicStatus.ERROR -> {
                val error = runCatching {
                    ApiJson.decodeFromJsonElement<ApiErrorBody>(json = envelope.data)
                }.getOrNull()
                if (error != null && isAuthRejectionErrorCode(errorCode = error.errorCode)) {
                    StartupSessionCheckResult.Invalid(reason = error.errorCode)
                } else {
                    StartupSessionCheckResult.NetworkOrUnavailable(throwable = null)
                }
            }

            else -> StartupSessionCheckResult.NetworkOrUnavailable(throwable = null)
        }
    }

    /**
     * 判断业务错误码是否表示服务端明确拒绝了当前登录凭证
     * @param errorCode 后端返回的 errorCode
     * @return 属于凭证失效或账号不可用错误时返回 true
     */
    private fun isAuthRejectionErrorCode(errorCode: String): Boolean = errorCode in setOf(
        AuthError.TOKEN_REQUIRED,
        AuthError.TOKEN_INVALID,
        AuthError.ACCOUNT_UNAVAILABLE,
        AuthError.INVALID_REFRESH_TOKEN,
        AuthError.MISSING_REFRESH_TOKEN
    )
}

/**
 * 启动期远端 Token 校验结果
 */
sealed interface StartupSessionCheckResult {

    /** 服务端确认 Token 有效并返回启动聚合数据 */
    data class Valid(val data: AuthBootstrapData) : StartupSessionCheckResult

    /** 服务端明确判定 Token 无效、过期或账号不可用, 需清理本地凭证 */
    data class Invalid(val reason: String) : StartupSessionCheckResult

    /** 网络离线、超时或服务端临时不可用, 保留本地凭证不误踢下线 */
    data class NetworkOrUnavailable(val throwable: Throwable?) : StartupSessionCheckResult
}
