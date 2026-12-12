package com.gustate.uotan.uotan_multiplatform.utils.net

import com.gustate.uotan.uotan_multiplatform.startup.login.net.AuthRepo
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.startup.login.model.RefreshTokenResult
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.http.HttpHeaders
import io.ktor.util.appendIfNameAbsent
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object KtorClient {

    private val cacheMutex = Mutex()
    private val cache = mutableMapOf<UserId, HttpClient>()

    suspend fun getUserClient(userId: UserId): HttpClient {
        // 使用互斥锁保护对缓存的访问
        cacheMutex.withLock {
            return cache.getOrPut(key = userId) {
                HttpClient {
                    // 为请求添加默认 User-Agent
                    install(plugin = DefaultRequest) {
                        header("User-Agent", Utils.USER_AGENT)
                    }
                    // 为 Client 添加鉴权逻辑
                    install(plugin = Auth) {
                        // UOTAN-API 采用 Bearer Token 鉴权方式
                        bearer {
                            // 关闭 Token 缓存
                            cacheTokens = false
                            // 加载令牌
                            loadTokens {
                                // 在本地中查找令牌
                                // 若不存在当前账户令牌, 返回空令牌或触发登录逻辑
                                BearerTokensStorage
                                    .getUserTokens(userId = userId)
                            }
                            // Access 令牌过期时, 触发刷新令牌逻辑
                            refreshTokens {
                                println("触发 Token 刷新程序")
                                val refreshToken = oldTokens
                                    ?.refreshToken
                                    ?: return@refreshTokens null
                                try {
                                    /**
                                     * 刷新请求必须使用不带 Auth 插件的客户端
                                     * Bearer Provider 会移除请求中已有的 Authorization
                                     * 导致携带 Refresh Token 的刷新请求被后端判定为缺少令牌
                                     */
                                    val response = publicClient.post(
                                        urlString = "$baseApiUrl/app-auth/refresh"
                                    ) {
                                        bearerAuth(token = refreshToken)
                                    }
                                    val refreshResult = AuthRepo
                                        .handleRefreshResponse(response = response)
                                    when (refreshResult) {
                                        is RefreshTokenResult.Success -> {
                                            println(
                                                "Token 刷新成功"
                                            )
                                            refreshResult.bearerTokens
                                        }

                                        is RefreshTokenResult.Failure -> {
                                            // TODO 判断问题
                                            println(
                                                "Token 刷新程序发生错误: " +
                                                        refreshResult.message
                                            )
                                            println(
                                                "refreshToken: ${oldTokens?.refreshToken}" +
                                                        refreshResult.message
                                            )
                                            return@refreshTokens null
                                        }

                                        is RefreshTokenResult.Error -> {
                                            // TODO 交给错误UI统一处理
                                            return@refreshTokens null
                                        }
                                    }
                                } catch (e: Exception) {
                                    // TODO 交给错误UI统一处理
                                    return@refreshTokens null
                                }
                            }
                        }
                    }
                    // 安装超时插件
                    install(plugin = HttpTimeout) {
                        connectTimeoutMillis = 10_000
                        requestTimeoutMillis = 10_000
                        socketTimeoutMillis = 10_000
                    }
                }
            }
        }
    }

    // 专门用于登录/注册的“裸”客户端，不安装 Auth 插件
    val publicClient = HttpClient {
        // 为请求添加默认 User-Agent
        install(plugin = DefaultRequest) {
            header("User-Agent", Utils.USER_AGENT)
        }
        // 安装超时插件
        install(plugin = HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 10_000
            socketTimeoutMillis = 10_000
        }
    }

    /**
     * 关闭指定账户的 HttpClient 并释放资源
     */
    suspend fun close(accountId: UserId) {
        // 使用互斥锁保护对缓存的访问
        cacheMutex.withLock {
            cache.remove(key = accountId)?.close()
        }
    }

    /**
     * 关闭所有账户的 HttpClient
     */
    suspend fun closeAll() {
        // 使用互斥锁保护对缓存的访问
        cacheMutex.withLock {
            cache.values.forEach { it.close() }
            cache.clear()
        }
    }
}
