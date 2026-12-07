package com.gustate.uotan.uotan_multiplatform.net.api

/**
 * 基础错误代码常量
 * 与后端 BasicError.php 保持一致
 * 便于统一解析业务错误码
 */
object BasicError {
    // 缺少参数错误代码
    const val MISSING_PARAMS = "missing_params"
    // 无效参数错误代码
    const val INVALID_PARAMS = "invalid_params"
    // 无效 Token 错误代码
    const val INVALID_TOKEN = "invalid_token"
    // 需要登录错误代码
    const val LOGIN_REQUIRED = "login_required"
    // 无权限错误代码
    const val FORBIDDEN = "forbidden"
    // 资源未找到错误代码
    const val NOT_FOUND = "not_found"
    // 用户不存在错误代码
    const val USER_NOT_FOUND = "user_not_found"
    // 内部服务器错误代码
    const val INTERNAL_ERROR = "internal_error"
}