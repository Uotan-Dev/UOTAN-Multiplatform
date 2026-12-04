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
 * UotanExtra Api 返回的页码信息
 * @property currentPage 当前页面页码
 * @property lastPage 最后一页页面页码
 * @property perPage 每页最多返回数据条数
 * @property shown 当前页面实际返回条数
 * @property total 当前信息流站点内总条数
 * @property hasMore 是否有更多条数 (存在下一页)
 */
@Serializable
data class ApiPageInfo(
    val currentPage: Int,
    val lastPage: Int,
    val perPage: Int,
    val shown: Int,
    val total: Int,
    val hasMore: Boolean
)