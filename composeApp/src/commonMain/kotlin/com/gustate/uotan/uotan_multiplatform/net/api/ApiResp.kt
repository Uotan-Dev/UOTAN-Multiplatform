package com.gustate.uotan.uotan_multiplatform.net.api

import com.gustate.uotan.uotan_multiplatform.utils.model.UserId
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

@Serializable
data class ApiResp<T>(
    val status: String,
    val userId: UserId,
    val data: T
)

@Serializable
data class ErrorData(
    val httpCode: Int,
    val errorCode: String,
    val message: String
)

val json = Json {
    ignoreUnknownKeys = true
}