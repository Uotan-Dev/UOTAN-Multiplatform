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

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 版块目录节点公共父类
 * 使用 type 字段自动区分 [Category]、[Forum]
 * @property nodeId 版块或分区的节点的 id
 * @property parentId 版块或分区的父分区的节点的 id
 * @property title 当前版块或分区的标题
 * @property description 当前版块或分区的简介
 * @property displayOrder 当前版块或分区的展示顺序
 */
@Serializable
sealed interface ForumsNode {
    val nodeId: Long
    val parentId: Long
    val title: String
    val description: String
    val displayOrder: Int
}

/**
 * 分区节点
 * @property nodeId 分区的节点的 id
 * @property parentId 分区的父分区的节点的 id
 * @property title 当前分区的标题
 * @property description 当前分区的简介
 * @property displayOrder 分区的展示顺序
 */
@Serializable
@SerialName("Category")
data class Category(
    override val nodeId: Long,
    override val parentId: Long,
    override val title: String,
    override val description: String,
    override val displayOrder: Int
) : ForumsNode

/**
 * 版块节点
 * @property nodeId 版块的节点的 id
 * @property parentId 版块的父分区的节点的 id
 * @property title 当前版块的标题
 * @property description 当前版块的简介
 * @property displayOrder 当前版块的展示顺序
 */
@Serializable
@SerialName("Forum")
data class Forum(
    override val nodeId: Long,
    override val parentId: Long,
    override val title: String,
    override val description: String,
    override val displayOrder: Int
) : ForumsNode