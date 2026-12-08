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
package com.gustate.uotan.uotan_multiplatform.net.api

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiErrorBody
import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiResponse
import com.gustate.uotan.uotan_multiplatform.utils.net.ApiException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

/*
 * 全局共享的 API JSON 解析器
 * 忽略服务端新增的未知字段, 保证客户端向后兼容
 */
val ApiJson = Json {
    ignoreUnknownKeys = true
}

/**
 * 服务端返回标准 error 信封时的业务异常
 * 在挂起调用和 Paging 3 的 LoadResult.Error 中完整保留后端 errorCode
 * @property errorCode 后端返回的业务错误码常量
 * @property httpCode 后端返回的 HTTP 状态码
 * @property message 后端返回的可读错误信息
 */
class ApiBusinessException(
    val errorCode: String,
    val httpCode: Int,
    override val message: String
) : Exception(message)

/**
 * 解包 UotanExtra 标准 API 响应体
 * 成功时反序列化 data 为 [T]
 * 业务错误时抛出 [ApiBusinessException]
 * 协议异常时抛出 [ApiException]
 * @return 反序列化后的业务数据 [T]
 * @see ApiResponse
 * @see ApiErrorBody
 */
suspend inline fun <reified T> HttpResponse.decodeApiData(): T {
    val body = bodyAsText()
    // 先解析外层标准信封, 若返回非标准内容 (如网关 HTML 错误页) 则转为协议异常
    val envelope = try {
        ApiJson.decodeFromString<ApiResponse<JsonObject>>(string = body)
    } catch (_: SerializationException) {
        throw ApiException(
            errorCode = ApiException.UNKNOWN_STATUS,
            response = this,
            cachedResponseText = body
        )
    }
    return when (envelope.status) {
        BasicStatus.SUCCESS -> ApiJson
            .decodeFromJsonElement<T>(json = envelope.data)
        BasicStatus.ERROR -> {
            val error = ApiJson
                .decodeFromJsonElement<ApiErrorBody>(json = envelope.data)
            throw ApiBusinessException(
                errorCode = error.errorCode,
                httpCode = error.httpCode,
                message = error.message
            )
        }
        else -> throw ApiException(
            errorCode = ApiException.UNKNOWN_STATUS,
            response = this,
            cachedResponseText = body
        )
    }
}