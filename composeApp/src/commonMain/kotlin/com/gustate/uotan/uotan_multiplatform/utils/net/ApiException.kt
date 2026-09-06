package com.gustate.uotan.uotan_multiplatform.utils.net

import androidx.compose.runtime.Composable
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.HttpResponse

/**
 * UOTAN-Multiplatform 的 API 异常类
 * 用于处理业务逻辑之外的异常
 * @see ResponseException
 */
class ApiException(
    val errorCode: String,
    response: HttpResponse,
    cachedResponseText: String,
) : ResponseException(
    response = response,
    cachedResponseText = cachedResponseText
) {
    companion object {
        const val UNKNOWN_STATUS = "UNKNOWN_STATUS"
    }
    /*@Composable
    fun ErrorTitleString(): String {
        when (errorCode) {

        }
    }*/
}