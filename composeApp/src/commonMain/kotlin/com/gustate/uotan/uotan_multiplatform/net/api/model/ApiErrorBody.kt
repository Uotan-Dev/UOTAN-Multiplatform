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
package com.gustate.uotan.uotan_multiplatform.net.api.model

import kotlinx.serialization.Serializable

/**
 * UotanExtra Api 错误时响应体
 * @property httpCode 错误 Http 码
 * @property errorCode 错误识别码
 * @property message 错误信息
 */
@Serializable
data class ApiErrorBody(
    val httpCode: Int,
    val errorCode: String,
    val message: String
)