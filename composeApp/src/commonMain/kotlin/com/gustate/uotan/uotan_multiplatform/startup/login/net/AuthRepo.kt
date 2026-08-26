package com.gustate.uotan.uotan_multiplatform.startup.login.net

import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginResult
import com.gustate.uotan.uotan_multiplatform.startup.login.model.TwoFactorInfo
import com.gustate.uotan.uotan_multiplatform.startup.login.model.TwoFactorResult
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceId
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceName
import com.gustate.uotan.uotan_multiplatform.utils.getDeviceOS
import com.gustate.uotan.uotan_multiplatform.utils.model.AllTokenResp
import com.gustate.uotan.uotan_multiplatform.utils.model.AuthError
import com.gustate.uotan.uotan_multiplatform.utils.model.BasicResp
import com.gustate.uotan.uotan_multiplatform.utils.model.ErrorResp
import com.gustate.uotan.uotan_multiplatform.utils.model.TFAToken
import com.gustate.uotan.uotan_multiplatform.utils.model.UserId
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.utils.io.ConnectionClosedException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

object AuthRepo {

    /**
     * 登录账户 履行完整鉴权
     * @param account 账户名 (支持邮箱/用户名)
     * @param password 密码
     * @return LoginResult 对象
     */
    suspend fun login(
        account: String,
        password: String
    ): LoginResult = withContext(context = Dispatchers.IO) {

        // 使用临时 Client
        val client = KtorClient.publicClient

        try {

            /**
             * POST 鉴权
             * - 文档 [鉴权体系 - 完整登录](https://github.com/JiaGuZhuangZhi/UOTAN-API/blob/main/UOTAN%20API%20%E9%89%B4%E6%9D%83.md#%E5%AE%8C%E6%95%B4%E7%99%BB%E5%BD%95)
             * - 负责人 [@Gustate](https://github.com/JiaGuZhuangZhi)
             */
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

            // 检查网络层
            if (response.status != HttpStatusCode.OK) {
                return@withContext LoginResult.Error(
                    exception = ConnectionClosedException(
                        "HTTP Error: ${response.status}\ndeviceId: ${getDeviceId()}\ndeviceName: ${getDeviceName()}\ndeviceOS: ${getDeviceOS()}\nbody: ${response.bodyAsText()}"
                    )
                )
            }

            // 解析响应
            response.bodyAsText().let { responseBody ->
                val json = Json { ignoreUnknownKeys = true }
                val jsonObject = json.decodeFromString<JsonObject>(responseBody)
                val status = jsonObject[BasicResp.STATUS]?.jsonPrimitive?.content
                when (status) {
                    BasicResp.SUCCESS -> {
                        val success = json.decodeFromString<AllTokenResp>(responseBody)
                        BearerTokensStorage.putUserTokens(
                            userId = success.userId,
                            bearerTokens = BearerTokens(
                                accessToken = success.token,
                                refreshToken = success.token
                            )
                        )
                        return@withContext LoginResult.Success
                    }
                    AuthError.TFA_REQUIRED -> {
                        val tfaJson = json.decodeFromString<TFAToken>(responseBody)
                        return@withContext LoginResult.TwoFactor(
                            info = TwoFactorInfo(
                                userId = tfaJson.userId,
                                tfaToken = tfaJson.tfaToken,
                                tfaProvider = tfaJson.tfaType
                            )
                        )
                    }
                    else -> {
                        val error = json.runCatching {
                            decodeFromString<ErrorResp>(responseBody)
                        }.getOrElse {
                            return@withContext LoginResult.Error(
                                exception = IllegalArgumentException(
                                    "API returns incorrect JSON format."
                                )
                            )
                        }
                        return@withContext LoginResult.Failure(
                            code = error.errors[0].code,
                            message = error.errors[0].message
                        )
                    }
                }
            }
        } catch (e: Exception) {
            return@withContext LoginResult.Error(exception = e)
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
        code: String,
        uuid: String? = null,
    ): TwoFactorResult = withContext(context = Dispatchers.IO) {

        // 使用临时 Client
        val client = KtorClient.publicClient

        try {

            /**
             * POST 鉴权
             * - 文档 [鉴权体系 - 两步验证登录](https://github.com/JiaGuZhuangZhi/UOTAN-API/blob/main/UOTAN%20API%20%E9%89%B4%E6%9D%83.md#%E4%B8%A4%E6%AD%A5%E9%AA%8C%E8%AF%81%E7%99%BB%E5%BD%95)
             * - 负责人 [@Gustate](https://github.com/JiaGuZhuangZhi)
             */
            // 拼接并 POST 两步验证接口
            val response = client.submitForm(
                url = "$baseApiUrl/app-auth/tfa",
                formParameters = Parameters.build {
                    append(name = "token", value = info.tfaToken)
                    append(name = "provider", value = info.tfaProvider)
                    append(name = "code", value = code)
                    append(name = "device_id", value = getDeviceId())
                    append(name = "device_name", value = getDeviceName())
                    append(name = "device_os", value = getDeviceOS())
                    if (info.tfaProvider == "authy") {
                        append(name = "uuid", value = uuid ?: "")
                    }
                }
            )

            // 检查网络层
            if (response.status != HttpStatusCode.OK) {
                return@withContext TwoFactorResult.Error(
                    exception = ConnectionClosedException(
                        "HTTP Error: ${response.status} + ${response.status.description}"
                    )
                )
            }

            // 解析响应
            response.bodyAsText().let { responseBody ->
                // 解析响应
                val json = Json { ignoreUnknownKeys = true }
                val jsonObject = json.decodeFromString<JsonObject>(responseBody)
                val status = jsonObject[BasicResp.STATUS]?.jsonPrimitive?.content
                when (status) {
                    BasicResp.SUCCESS -> {
                        val success = json.decodeFromString<AllTokenResp>(responseBody)
                        BearerTokensStorage.putUserTokens(
                            userId = success.userId,
                            bearerTokens = BearerTokens(
                                accessToken = success.token,
                                refreshToken = success.token
                            )
                        )
                        return@withContext TwoFactorResult.Success
                    }
                    else -> {
                        val error = json.runCatching {
                            decodeFromString<ErrorResp>(responseBody)
                        }.getOrElse {
                            return@withContext TwoFactorResult.Error(
                                exception = IllegalArgumentException(
                                    "API returns incorrect JSON format."
                                )
                            )
                        }
                        return@withContext TwoFactorResult.Failure(
                            code = error.errors[0].code,
                            message = error.errors[0].message
                        )
                    }
                }
            }
        } catch (e: Exception) {
            return@withContext TwoFactorResult.Error(exception = e)
        }
    }

    suspend fun refreshTokens(oldTokens: BearerTokens): BearerTokens? {

        // 使用临时 Client
        val client = KtorClient.publicClient

        try {

            /**
             * POST 鉴权
             * - 文档 [鉴权体系 - 刷新 Token](https://github.com/JiaGuZhuangZhi/UOTAN-API/blob/main/UOTAN%20API%20%E9%89%B4%E6%9D%83.md#%E5%88%B7%E6%96%B0-token)
             * - 负责人 [@Gustate](https://github.com/JiaGuZhuangZhi)
             */
            // 拼接并 POST 刷新接口
            val response = client.post(urlString = "$baseApiUrl/app-auth/refresh") {
                header(key = "Authorization", value = "Bearer ${oldTokens.refreshToken}")
            }

            // 检查网络层
            if (response.status != HttpStatusCode.OK) return null

            // 解析响应
            response.bodyAsText().let { responseBody ->
                // 解析响应
                val json = Json { ignoreUnknownKeys = true }
                val jsonObject = json.decodeFromString<JsonObject>(responseBody)
                val status = jsonObject[BasicResp.STATUS]?.jsonPrimitive?.content
                when (status) {
                    BasicResp.SUCCESS -> {
                        val success = json.decodeFromString<AllTokenResp>(responseBody)
                        return BearerTokens(
                            accessToken = success.token,
                            refreshToken = success.token
                        )
                    }
                    else -> return null
                }
            }
        } catch (e: Exception) {
            return null
        }
    }
}