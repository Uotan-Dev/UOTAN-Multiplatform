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

import io.ktor.client.plugins.auth.providers.BearerTokens
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * [AuthSessionResolver] 启动期登录态检测单元测试
 */
class AuthSessionResolverTest {

    /** 当前活跃用户存在有效 Token 时直接返回该用户并同步全局 userId */
    @Test
    fun resolvesCurrentUserWhenTokenIsValid() = runTest {
        var syncedUserId = -1
        var updatedCurrentUserId: UserId? = null

        val result = AuthSessionResolver.resolveLoggedInUserId(
            getCurrentUserId = { 42 },
            getUserTokens = { userId ->
                if (userId == 42) BearerTokens(accessToken = "acc", refreshToken = "ref") else null
            },
            getAllTokens = { emptyList() },
            setCurrentUserId = { updatedCurrentUserId = it },
            onResolvedUserId = { syncedUserId = it }
        )

        assertEquals(expected = 42, actual = result)
        assertEquals(expected = 42, actual = syncedUserId)
        assertNull(actual = updatedCurrentUserId)
    }

    /** 当前活跃用户指针缺失时自动回退至本地已存储的有效账号并修复指针 */
    @Test
    fun fallsBackToStoredAccountWhenCurrentUserIdIsMissing() = runTest {
        var syncedUserId = -1
        var updatedCurrentUserId: UserId? = null

        val result = AuthSessionResolver.resolveLoggedInUserId(
            getCurrentUserId = { null },
            getUserTokens = { null },
            getAllTokens = {
                listOf(
                    mapOf(99 to BearerTokens(accessToken = "acc_99", refreshToken = "ref_99"))
                )
            },
            setCurrentUserId = { updatedCurrentUserId = it },
            onResolvedUserId = { syncedUserId = it }
        )

        assertEquals(expected = 99, actual = result)
        assertEquals(expected = 99, actual = syncedUserId)
        assertEquals(expected = 99, actual = updatedCurrentUserId)
    }

    /** 本地无可用 Token 或 Token 均为空白时返回 null 并复位游客态 */
    @Test
    fun returnsNullAndResetsGuestWhenNoValidTokensExist() = runTest {
        var syncedUserId = 100

        val result = AuthSessionResolver.resolveLoggedInUserId(
            getCurrentUserId = { 100 },
            getUserTokens = { BearerTokens(accessToken = "   ", refreshToken = "") },
            getAllTokens = {
                listOf(
                    mapOf(100 to BearerTokens(accessToken = " ", refreshToken = null))
                )
            },
            setCurrentUserId = {},
            onResolvedUserId = { syncedUserId = it }
        )

        assertNull(actual = result)
        assertEquals(expected = -1, actual = syncedUserId)
    }
}
