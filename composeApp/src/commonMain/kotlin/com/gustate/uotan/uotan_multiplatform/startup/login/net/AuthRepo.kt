package com.gustate.uotan.uotan_multiplatform.startup.login.net

import com.gustate.uotan.uotan_multiplatform.net.api.BasicStatus
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginResult
import com.gustate.uotan.uotan_multiplatform.startup.login.model.TwoFactorInfo
import com.gustate.uotan.uotan_multiplatform.startup.login.model.TwoFactorResult
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthStatus
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceId
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceName
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceOS
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.ApiJson
import com.gustate.uotan.uotan_multiplatform.startup.login.model.RefreshTokenResult
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthTokenData
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.TfaData
import com.gustate.uotan.uotan_multiplatform.utils.net.ApiException
import com.gustate.uotan.uotan_multiplatform.utils.net.ApiException.Companion.UNKNOWN_STATUS
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.forms.submitForm
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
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
}
