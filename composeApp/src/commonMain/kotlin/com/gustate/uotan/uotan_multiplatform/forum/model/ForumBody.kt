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
package com.gustate.uotan.uotan_multiplatform.forum.model

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiPageInfo
import kotlinx.serialization.Serializable

/**
 * 版块目录通用分页容器
 * T 为 [ForumsNode] 及其子类
 * @property nodes 当前页节点列表
 * @property page 分页元信息
 */
@Serializable
data class ForumBody<T : ForumsNode>(
    val nodes: List<T>,
    val page: ApiPageInfo
)