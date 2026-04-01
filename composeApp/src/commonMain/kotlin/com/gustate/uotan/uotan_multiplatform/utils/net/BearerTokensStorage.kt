package com.gustate.uotan.uotan_multiplatform.utils.net

import io.ktor.client.plugins.auth.providers.BearerTokens

/**
 * Bearer Token 存储
 */
expect class BearerTokensStorage {

    /**
     * 获取指定用户的 Token
     * @param userId 用户 ID
     * @return BearerTokens 对象
     * @see UserId 用户 ID 的类型别名
     * @see BearerTokens Bearer Token 对象
     */
    suspend fun getUserTokens(userId: UserId): BearerTokens?

    /**
     * 保存指定用户的 Token
     * @param userId 用户 ID
     * @param bearerTokens Bearer Token 对象
     */
    suspend fun putUserTokens(userId: UserId, bearerTokens: BearerTokens)

    /**
     * 删除指定用户的 Token
     * @param userId 用户 ID
     */
    suspend fun removeUserTokens(userId: UserId)

    /**
     * 获取所有用户的 Token
     * @return [List] Token 列表
     * @see UserId 用户 ID 的类型别名
     * @see BearerTokens Bearer Token 对象
     */
    suspend fun getAllTokens(): List<Map<UserId, BearerTokens>>

}