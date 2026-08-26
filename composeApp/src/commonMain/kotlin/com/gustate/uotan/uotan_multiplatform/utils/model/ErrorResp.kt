package com.gustate.uotan.uotan_multiplatform.utils.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ErrorResp(
    val errors: List<ErrorElement>
)

@Serializable
data class ErrorElement(
    val code: String,
    val message: String,
    val params: JsonElement?
)

/**
 * 基础错误常量类
 * 定义了基础的错误代码
 * 便于在代码中统一使用和维护
 */
object BasicError {
    // 缺少参数错误代码
    const val MISSING_PARAMS = "missing_params"
    // 无效 Token 错误代码
    const val INVALID_TOKEN = "invalid_token"
    // 资源未找到错误代码
    const val NOT_FOUND = "not_found"
    // 内部服务器错误代码
    const val INTERNAL_ERROR = "internal_error"
}