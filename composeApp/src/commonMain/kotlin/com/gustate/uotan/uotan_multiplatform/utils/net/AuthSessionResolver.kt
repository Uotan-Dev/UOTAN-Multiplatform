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

import com.gustate.uotan.uotan_multiplatform.forum.data.PinnedForumStore
import com.gustate.uotan.uotan_multiplatform.startup.login.net.AuthRepo
import com.gustate.uotan.uotan_multiplatform.startup.login.net.StartupSessionCheckResult
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import io.ktor.client.plugins.auth.providers.BearerTokens

/**
 * 启动期登录态检测与会话恢复工具
 * 负责在应用冷启动进入导航图前校验本地持久化的当前用户与 Bearer Token,
 * 并通过启动校验接口向服务端确认令牌真实有效性 (无效时自动清理本地失效令牌)
 */
object AuthSessionResolver {

    /**
     * 检测本地是否存在有效的已登录账号并向服务端校验 Token 有效性
     * 按「当前活跃用户 -> 其他已存账号」顺序逐一校验:
     * - 远端确认有效: 修正当前活跃用户指针与全局 [Utils.userId] 并返回该用户 ID
     * - 远端明确判定无效/过期/封禁: 关闭对应客户端并清理失效本地 Token 后继续检查下一候选账号
     * - 离线或网络超时: 保留本地凭证不误踢下线, 恢复本地会话
     * @param getCurrentUserId 读取当前活跃用户 ID 的挂起函数
     * @param getUserTokens 按用户 ID 读取 [BearerTokens] 的挂起函数
     * @param getAllTokens 读取全部已存储账号 Token 列表的挂起函数
     * @param setCurrentUserId 修正当前活跃用户 ID 的挂起函数
     * @param removeUserTokens 清理失效账号本地 Token 的挂起函数
     * @param closeClient 关闭失效账号对应 HttpClient 缓存的挂起函数
     * @param verifyRemoteSession 向服务端校验指定账号 Token 有效性的挂起函数
     * @param onClearSessionCaches 失效账号被清理时的关联缓存清理回调
     * @param onResolvedUserId 会话状态解析完成后的全局同步回调 (未登录时传入 -1)
     * @return 校验通过的有效 [UserId], 无可用已登录账号时返回 null
     */
    suspend fun resolveLoggedInUserId(
        getCurrentUserId: suspend () -> UserId? = BearerTokensStorage::getCurrentUserId,
        getUserTokens: suspend (UserId) -> BearerTokens? = BearerTokensStorage::getUserTokens,
        getAllTokens: suspend () -> List<Map<UserId, BearerTokens>> = BearerTokensStorage::getAllTokens,
        setCurrentUserId: suspend (UserId) -> Unit = BearerTokensStorage::setCurrentUserId,
        removeUserTokens: suspend (UserId) -> Unit = BearerTokensStorage::removeUserTokens,
        closeClient: suspend (UserId) -> Unit = KtorClient::close,
        verifyRemoteSession: suspend (UserId) -> StartupSessionCheckResult = AuthRepo::verifySessionOnStartup,
        onClearSessionCaches: () -> Unit = PinnedForumStore::clear,
        onResolvedUserId: (UserId) -> Unit = { resolvedId -> Utils.userId = resolvedId }
    ): UserId? {
        // 1. 收集本地具备非空令牌的候选账号 (当前活跃账号优先)
        val currentUserId = runCatching { getCurrentUserId() }
            .getOrNull()
            ?.takeIf { it > 0 }
        val candidates = LinkedHashSet<UserId>()

        if (currentUserId != null) {
            val currentTokens = runCatching { getUserTokens(currentUserId) }.getOrNull()
            if (currentTokens.hasUsableCredentials()) {
                candidates.add(element = currentUserId)
            }
        }

        runCatching { getAllTokens() }
            .getOrDefault(defaultValue = emptyList())
            .asSequence()
            .flatMap { it.entries.asSequence() }
            .forEach { (userId, tokens) ->
                if (userId > 0 && tokens.hasUsableCredentials()) {
                    candidates.add(element = userId)
                }
            }

        // 2. 逐个使用真实 Token 向服务端发起启动校验 (Access 过期时 Ktor 会自动尝试 Refresh)
        for (candidateUserId in candidates) {
            when (verifyRemoteSession(candidateUserId)) {
                is StartupSessionCheckResult.Valid,
                is StartupSessionCheckResult.NetworkOrUnavailable -> {
                    if (candidateUserId != currentUserId) {
                        runCatching { setCurrentUserId(candidateUserId) }
                    }
                    onResolvedUserId(candidateUserId)
                    return candidateUserId
                }

                is StartupSessionCheckResult.Invalid -> {
                    // 服务端明确拒绝该账号令牌, 立即清理失效会话避免带无效 Token 进入首页
                    runCatching { closeClient(candidateUserId) }
                    runCatching { removeUserTokens(candidateUserId) }
                    onClearSessionCaches()
                }
            }
        }

        // 3. 本地无任何有效凭证或全部凭证均已失效, 复位为游客态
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
