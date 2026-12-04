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

import com.gustate.uotan.uotan_multiplatform.utils.model.UserId
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * UotanExtra Api 数据响应模型
 * @property status 响应状态
 * @property userId 该数据所属用户的 id
 * @property data 相关数据 (泛型)
 */
@Serializable
data class ApiResponse<T>(
    val status: String,
    val userId: UserId,
    val data: T
)