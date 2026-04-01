package com.gustate.uotan.uotan_multiplatform.utils.net

import com.gustate.uotan.uotan_multiplatform.utils.Utils
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.header

class KtorClient {
    private val clients = mutableMapOf<UserId, HttpClient>()

    operator fun get(userId: UserId): HttpClient {
        return clients.getOrPut(key = userId) {
            HttpClient {
                engine {
                    followRedirects = true
                }
                install(plugin = DefaultRequest) {
                    //header("User-Agent", Utils.USER_AGENT)
                    header(
                        "Accept",
                        "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8"
                    )
                    header("Accept-Language", "zh-CN,zh;q=0.9")
                    header("Connection", "keep-alive")
                }
                install(plugin = HttpCookies) {
                    storage = PersistentCookiesStorage(userId)
                }
                install(plugin = HttpTimeout) {
                    connectTimeoutMillis = 30_000
                    requestTimeoutMillis = 30_000
                    socketTimeoutMillis = 30_000
                }
            }
        }
    }

    /**
     * 关闭指定账户的 HttpClient 并释放资源
     */
    suspend fun close(accountId: UserId) {
        clients.remove(accountId)?.close()
    }

    /**
     * 关闭所有账户的 HttpClient
     */
    suspend fun closeAll() {
        clients.values.forEach { it.close() }
        clients.clear()
    }
}