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

import kotlinx.serialization.Serializable

/**
 * 版块详情外层响应体
 * @property forum 版块详情数据
 */
@Serializable
data class ForumDetailBody(
    val forum: ForumDetail
)

/**
 * 版块详情及当前访客在该版块的状态
 * @property nodeId 版块节点 ID
 * @property parentId 父分区节点 ID
 * @property forumType XenForo 版块类型标识 (如 discussion、article)
 * @property title 版块标题
 * @property description 版块简介
 * @property displayOrder 展示排序权重
 * @property watched 当前用户是否已关注
 * @property pinned 当前用户是否已固定
 * @property canWatch 当前用户是否允许关注
 * @property canCreateThread 当前用户是否允许在此版块发帖
 * @property discussionCount 主题总数 (无 viewOthers 权限时为 null)
 * @property messageCount 回复消息总数 (无 viewOthers 权限时为 null)
 */
@Serializable
data class ForumDetail(
    val nodeId: Long,
    val parentId: Long,
    val forumType: String,
    val title: String,
    val description: String,
    val displayOrder: Int,
    val watched: Boolean,
    val pinned: Boolean,
    val canWatch: Boolean,
    val canCreateThread: Boolean,
    val discussionCount: Long? = null,
    val messageCount: Long? = null
)

/**
 * 用户固定版块列表响应体
 * @property nodes 按用户自定义顺序排列的可见版块列表
 */
@Serializable
data class PinnedForumsBody(
    val nodes: List<Forum>
)

/**
 * 固定版块或调整顺序的响应结果
 * @property nodeId 版块节点 ID
 * @property pinned 固定状态 (固定成功后恒为 true)
 * @property displayOrder 实际落盘的排序位置 (从 0 开始)
 */
@Serializable
data class PinForumResult(
    val nodeId: Long,
    val pinned: Boolean,
    val displayOrder: Int
)

/**
 * 取消固定版块的响应结果
 * @property nodeId 版块节点 ID
 * @property pinned 固定状态 (取消后恒为 false)
 * @property removed 本次请求是否实际删除了已有记录
 */
@Serializable
data class UnpinForumResult(
    val nodeId: Long,
    val pinned: Boolean,
    val removed: Boolean
)

/**
 * 版块关注 / 取消关注的响应结果
 * @property nodeId 版块节点 ID
 * @property watched 操作后的关注状态
 * @property notify 实际生效的通知类型 (空字符串、thread 或 message)
 * @property sendAlert 是否开启站内提醒
 * @property sendEmail 是否开启邮件通知
 */
@Serializable
data class ForumWatchResult(
    val nodeId: Long,
    val watched: Boolean,
    val notify: String = "",
    val sendAlert: Boolean = false,
    val sendEmail: Boolean = false
)

/**
 * 分区及其下属版块聚合模型
 * 用于固定版块编辑弹窗等按分区展示版块列表的场景
 * @property category 分区信息 (nodeId == 0 表示根目录无分区版块)
 * @property forums 该分区下的可见版块列表
 */
data class ForumCategorySection(
    val category: Category,
    val forums: List<Forum>
)

/**
 * 版块关注通知类型枚举
 * @property value 提交给后端的 notify 字符串值
 */
enum class ForumWatchNotify(val value: String) {
    /** 仅关注不通知 */
    NONE(value = ""),
    /** 仅新主题通知 */
    THREAD(value = "thread"),
    /** 新主题与新回复均通知 */
    MESSAGE(value = "message")
}