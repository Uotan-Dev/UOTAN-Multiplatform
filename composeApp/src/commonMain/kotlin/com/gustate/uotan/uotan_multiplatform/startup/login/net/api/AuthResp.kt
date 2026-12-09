package com.gustate.uotan.uotan_multiplatform.startup.login.net.api

import com.gustate.uotan.uotan_multiplatform.forum.model.Forum
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * 完整鉴权 API 响应模型
 * @property accessToken 当期令牌 JWT
 * @property refreshToken 刷新令牌 JWT
 * @property accessExpires 当期令牌过期时间
 * @property refreshExpires 刷新令牌过期时间
 */
@Serializable
data class AuthTokenData(
    val accessToken: String,
    val refreshToken: String,
    val accessExpires: Long,
    val refreshExpires: Long
)

/**
 * 两步验证发起响应模型
 * @property tfaType 当前账号可用的两步验证方式列表
 * @property tfaToken 两步验证临时令牌
 */
@Serializable
data class TfaData(
    val tfaType: List<String>,
    val tfaToken: String
)

/**
 * 应用启动期会话校验与初始数据聚合响应模型
 * GET /api/app-auth/bootstrap
 * @property tokenValid 当前 Access Token 是否有效
 * @property accessExpires Access Token 实际过期时间戳 (秒)
 * @property refreshExpires Refresh Token 实际过期时间戳 (秒)
 * @property serverTime 服务端当前时间戳 (秒)
 * @property user 当前登录用户完整资料包
 * @property pinnedForums 当前用户首页固定的可见版块列表
 */
@Serializable
data class AuthBootstrapData(
    val tokenValid: Boolean = false,
    val accessExpires: Long = 0L,
    val refreshExpires: Long = 0L,
    val serverTime: Long = 0L,
    val user: JsonObject? = null,
    val pinnedForums: List<Forum> = emptyList()
)