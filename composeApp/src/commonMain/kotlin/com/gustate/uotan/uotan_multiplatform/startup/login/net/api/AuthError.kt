package com.gustate.uotan.uotan_multiplatform.startup.login.net.api

/**
 * 登录错误代码常量类
 * 定义了登录过程中可能出现的错误代码
 * 便于在代码中统一使用和维护
 */
object AuthError {
    // 登录
    // 登录次数过多错误代码
    const val LOGIN_LIMITED = "login_limited"
    // 无效凭证错误代码 (账号或密码错误)
    const val INVALID_CREDENTIALS = "invalid_credentials"
    // 缺少凭证错误代码 (缺少账号或密码)
    const val MISSING_CREDENTIALS = "missing_credentials"
    // 缺少设备信息错误代码
    const val MISSING_DEVICE_INFO = "missing_device_info"

    // 刷新 Token 错误
    // 缺少刷新 Token 错误代码
    const val MISSING_REFRESH_TOKEN = "missing_refresh_token"
    // 无效刷新 Token 错误代码
    const val INVALID_REFRESH_TOKEN = "invalid_refresh_token"

    // TFA 验证
    // TFA Token 无效错误代码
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
    // 缺少 TFA 凭证错误代码 (缺少验证方式、验证码或 Tfa Token 任意一项)
    // 与登录阶段的 MISSING_CREDENTIALS 共用同一错误码 missing_credentials
    const val MISSING_TFA_CREDENTIALS = "missing_credentials"
    // 缺少 Authy 验证所需的 UUID 参数
    const val MISSING_AUTHY_UUID = "missing_authy_uuid"
    // 缺少设备信息错误代码 missing_device_info 已在「登录」中定义，TFA 阶段直接复用

    // Access Token 访问管线
    // 缺少 Access Token 错误代码
    const val TOKEN_REQUIRED = "token_required"
    // Access Token 无效、过期或类型错误代码
    const val TOKEN_INVALID = "token_invalid"
    // 账号不可用错误代码 (封禁、未激活等)
    const val ACCOUNT_UNAVAILABLE = "account_unavailable"
}