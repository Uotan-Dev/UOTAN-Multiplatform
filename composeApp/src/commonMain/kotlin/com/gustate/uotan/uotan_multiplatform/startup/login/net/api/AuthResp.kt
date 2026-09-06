package com.gustate.uotan.uotan_multiplatform.startup.login.net.api

import kotlinx.serialization.Serializable

/**
 * 完整鉴权 API 响应模型
 * @param accessToken 当期令牌 JWT
 * @param refreshToken 刷新令牌 JWT
 * @param accessExpires 当期令牌过期时间
 * @param refreshExpires 刷新令牌过期时间
 */
@Serializable
data class AuthTokenData(
    val accessToken: String,
    val refreshToken: String,
    val accessExpires: Long,
    val refreshExpires: Long
)

@Serializable
data class TfaData(
    val tfaType: List<String>,
    val tfaToken: String
)