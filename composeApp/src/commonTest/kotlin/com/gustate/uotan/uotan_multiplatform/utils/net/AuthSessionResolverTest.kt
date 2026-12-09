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

import com.gustate.uotan.uotan_multiplatform.startup.login.net.StartupSessionCheckResult
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthBootstrapData
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthError
import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * [AuthSessionResolver] 启动期登录态与远端 Token 校验单元测试
 */
class AuthSessionResolverTest {

    /** 当前活跃用户远端校验通过时直接返回该用户并同步全局 userId */
    @Test
    fun resolvesCurrentUserWhenRemoteValidationSucceeds() = runTest {
        var syncedUserId = -1
        var updatedCurrentUserId: UserId? = null

        val result = AuthSessionResolver.resolveLoggedInUserId(
            getCurrentUserId = { 42 },
            getUserTokens = { userId ->
                if (userId == 42) BearerTokens(accessToken = "acc", refreshToken = "ref") else null
            },
            getAllTokens = { emptyList() },
            setCurrentUserId = { updatedCurrentUserId = it },
            removeUserTokens = {},
            closeClient = {},
            verifyRemoteSession = {
                StartupSessionCheckResult.Valid(
                    data = AuthBootstrapData(tokenValid = true, accessExpires = 9999999999L)
                )
            },
            onClearSessionCaches = {},
            onResolvedUserId = { syncedUserId = it }
        )

        assertEquals(expected = 42, actual = result)
        assertEquals(expected = 42, actual = syncedUserId)
        assertNull(actual = updatedCurrentUserId)
    }

    /** 当前活跃用户远端判定 Token 无效时清理本地令牌并回退至另一有效账号 */
    @Test
    fun clearsInvalidCurrentAccountAndFallsBackToNextValidAccount() = runTest {
        var syncedUserId = -1
        var updatedCurrentUserId: UserId? = null
        val removedUsers = mutableListOf<UserId>()
        val closedClients = mutableListOf<UserId>()
        var cacheCleared = false

        val result = AuthSessionResolver.resolveLoggedInUserId(
            getCurrentUserId = { 42 },
            getUserTokens = { userId ->
                if (userId == 42) BearerTokens(accessToken = "expired", refreshToken = "expired") else null
            },
            getAllTokens = {
                listOf(
                    mapOf(42 to BearerTokens(accessToken = "expired", refreshToken = "expired")),
                    mapOf(99 to BearerTokens(accessToken = "acc_99", refreshToken = "ref_99"))
                )
            },
            setCurrentUserId = { updatedCurrentUserId = it },
            removeUserTokens = { removedUsers.add(it) },
            closeClient = { closedClients.add(it) },
            verifyRemoteSession = { userId ->
                if (userId == 42) {
                    StartupSessionCheckResult.Invalid(reason = AuthError.TOKEN_INVALID)
                } else {
                    StartupSessionCheckResult.Valid(data = AuthBootstrapData(tokenValid = true))
                }
            },
            onClearSessionCaches = { cacheCleared = true },
            onResolvedUserId = { syncedUserId = it }
        )

        assertEquals(expected = 99, actual = result)
        assertEquals(expected = 99, actual = syncedUserId)
        assertEquals(expected = 99, actual = updatedCurrentUserId)
        assertEquals(expected = listOf(42), actual = removedUsers)
        assertEquals(expected = listOf(42), actual = closedClients)
        assertTrue(actual = cacheCleared)
    }

    /** 全部账号远端均判定无效时清空令牌并返回 null 复位游客态 */
    @Test
    fun returnsNullAndClearsTokensWhenRemoteRejectsAllAccounts() = runTest {
        var syncedUserId = 42
        val removedUsers = mutableListOf<UserId>()

        val result = AuthSessionResolver.resolveLoggedInUserId(
            getCurrentUserId = { 42 },
            getUserTokens = { BearerTokens(accessToken = "bad", refreshToken = "bad") },
            getAllTokens = { emptyList() },
            setCurrentUserId = {},
            removeUserTokens = { removedUsers.add(it) },
            closeClient = {},
            verifyRemoteSession = {
                StartupSessionCheckResult.Invalid(reason = AuthError.TOKEN_INVALID)
            },
            onClearSessionCaches = {},
            onResolvedUserId = { syncedUserId = it }
        )

        assertNull(actual = result)
        assertEquals(expected = -1, actual = syncedUserId)
        assertEquals(expected = listOf(42), actual = removedUsers)
    }

    /** 网络离线或超时时不误清理本地凭证, 保持离线恢复会话 */
    @Test
    fun preservesLocalSessionWhenNetworkIsUnavailable() = runTest {
        var syncedUserId = -1
        val removedUsers = mutableListOf<UserId>()

        val result = AuthSessionResolver.resolveLoggedInUserId(
            getCurrentUserId = { 77 },
            getUserTokens = { BearerTokens(accessToken = "acc_77", refreshToken = "ref_77") },
            getAllTokens = { emptyList() },
            setCurrentUserId = {},
            removeUserTokens = { removedUsers.add(it) },
            closeClient = {},
            verifyRemoteSession = {
                StartupSessionCheckResult.NetworkOrUnavailable(throwable = null)
            },
            onClearSessionCaches = {},
            onResolvedUserId = { syncedUserId = it }
        )

        assertEquals(expected = 77, actual = result)
        assertEquals(expected = 77, actual = syncedUserId)
        assertTrue(actual = removedUsers.isEmpty())
    }
}
