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
}