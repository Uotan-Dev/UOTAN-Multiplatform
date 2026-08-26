package com.gustate.uotan.uotan_multiplatform.utils.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AllTokenResp(
    val status: String,
    @SerialName(value = "user_id")
    val userId: UserId,
    val token: String,
    @SerialName(value = "refresh_expires")
    val refreshExpires: Int,
)

@Serializable
data class TFAToken(
    val status: String,
    @SerialName(value = "user_id")
    val userId: UserId,
    @SerialName(value = "tfa_type")
    val tfaType: String,
    @SerialName(value = "tfa_token")
    val tfaToken: String
)

object AuthError {
    
    // 登录
    // 登录次数过多错误代码
    const val LOGIN_LIMITED = "login_limited"
    // 无效凭证错误代码 (账号或密码错误)
    const val INVALID_CREDENTIALS = "invalid_credentials"
    // 缺少设备信息错误代码
    const val MISSING_DEVICE_INFO = "missing_device_info"
    
    // TFA 验证
    // 需要 TFA 验证错误代码
    const val TFA_REQUIRED = "tfa_required"
    // TFA Token 无效
    const val INVALID_TFA_TOKEN = "invalid_tfa_token"
    // TFA 验证器未找到用户错误代码
    const val TFA_USER_NOT_FOUND = "tfa_user_not_found"
    // TFA 验证器未找到该验证方式错误代码
    const val INVALID_TFA_PROVIDER = "invalid_tfa_provider"
    // TFA 验证次数过多错误代码
    const val TFA_RATE_LIMITED = "tfa_limited"
    // 无效 TFA 代码错误代码
    const val INVALID_TFA_CODE = "invalid_tfa_code"
    // TFA (APP) 验证器不支持的验证方式错误代码
    const val TFA_PROVIDER_NOT_SUPPORTED = "tfa_provider_not_supported"
    
    // 刷新 Token 错误
    // 无效刷新 Token 错误代码
    const val INVALID_REFRESH_TOKEN = "invalid_refresh_token"
    
}