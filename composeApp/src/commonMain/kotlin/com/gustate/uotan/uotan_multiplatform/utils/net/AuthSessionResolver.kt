/**
 * Copyright 2026 Gurtal(Zhuangzhi Meng) And Uotan-Dev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.gustate.uotan.uotan_multiplatform.utils.net

import com.gustate.uotan.uotan_multiplatform.utils.Utils
import io.ktor.client.plugins.auth.providers.BearerTokens

/**
 * 启动期登录态检测与会话恢复工具
 * 负责在应用冷启动进入导航图前校验本地持久化的当前用户与 Bearer Token,
 * 并在命中有效登录态时同步恢复全局 [Utils.userId]
 */
object AuthSessionResolver {

    /**
     * 检测本地是否存在有效的已登录账号并恢复全局登录态
     * 优先校验 [BearerTokensStorage.getCurrentUserId] 对应的 Token,
     * 若当前用户指针缺失或凭证不完整, 则回退扫描 [BearerTokensStorage.getAllTokens] 中首个可用账号并修正当前用户指针
     * @param getCurrentUserId 读取当前活跃用户 ID 的挂起函数
     * @param getUserTokens 按用户 ID 读取 [BearerTokens] 的挂起函数
     * @param getAllTokens 读取全部已存储账号 Token 列表的挂起函数
     * @param setCurrentUserId 修正当前活跃用户 ID 的挂起函数
     * @param onResolvedUserId 会话状态解析完成后的全局同步回调 (未登录时传入 -1)
     * @return 已登录的有效 [UserId], 无可用本地凭证时返回 null
     */
    suspend fun resolveLoggedInUserId(
        getCurrentUserId: suspend () -> UserId? = BearerTokensStorage::getCurrentUserId,
        getUserTokens: suspend (UserId) -> BearerTokens? = BearerTokensStorage::getUserTokens,
        getAllTokens: suspend () -> List<Map<UserId, BearerTokens>> = BearerTokensStorage::getAllTokens,
        setCurrentUserId: suspend (UserId) -> Unit = BearerTokensStorage::setCurrentUserId,
        onResolvedUserId: (UserId) -> Unit = { resolvedId -> Utils.userId = resolvedId }
    ): UserId? {
        // 1. 优先检查当前记录的活跃用户是否具备可用令牌
        val currentUserId = runCatching { getCurrentUserId() }
            .getOrNull()
            ?.takeIf { it > 0 }
        if (currentUserId != null) {
            val tokens = runCatching { getUserTokens(currentUserId) }.getOrNull()
            if (tokens.hasUsableCredentials()) {
                onResolvedUserId(currentUserId)
                return currentUserId
            }
        }

        // 2. 当前用户指针丢失或失效时, 回退检索其他已持久化且令牌完整的账号
        val fallbackUserId = runCatching { getAllTokens() }
            .getOrDefault(defaultValue = emptyList())
            .asSequence()
            .flatMap { it.entries.asSequence() }
            .firstOrNull { (userId, tokens) ->
                userId > 0 && tokens.hasUsableCredentials()
            }
            ?.key

        if (fallbackUserId != null) {
            runCatching { setCurrentUserId(fallbackUserId) }
            onResolvedUserId(fallbackUserId)
            return fallbackUserId
        }

        // 3. 本地无任何有效凭证, 复位为游客态
        onResolvedUserId(-1)
        return null
    }

    /**
     * 判断 [BearerTokens] 是否至少包含非空的访问令牌或刷新令牌
     * @return 具备有效凭证时返回 true, 否则返回 false
     */
    private fun BearerTokens?.hasUsableCredentials(): Boolean =
        this != null && (accessToken.isNotBlank() || !refreshToken.isNullOrBlank())
}
