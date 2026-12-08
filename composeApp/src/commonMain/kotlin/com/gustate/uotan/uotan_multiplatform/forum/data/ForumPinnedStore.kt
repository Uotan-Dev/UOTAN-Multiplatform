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
package com.gustate.uotan.uotan_multiplatform.forum.data

import com.gustate.uotan.uotan_multiplatform.forum.model.Forum
import com.gustate.uotan.uotan_multiplatform.utils.model.UserId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 全局固定版块共享状态容器
 * 负责在版块详情页与首页 TabRow 之间同步固定版块列表
 */
object PinnedForumStore {

    /** 服务端允许单个用户固定的版块数量上限 (与 ForumService.php 保持一致) */
    const val MAX_PINNED_FORUMS = 10

    private val _pinnedForums = MutableStateFlow<List<Forum>>(value = emptyList())

    /** 当前用户的固定版块热流 */
    val pinnedForums: StateFlow<List<Forum>> = _pinnedForums.asStateFlow()

    /**
     * 按当前用户刷新固定版块列表 (游客传 0 时直接清空)
     * @param userId 当前用户 ID
     * @param repository 版块数据仓库
     */
    suspend fun refresh(
        userId: UserId,
        repository: ForumRepository
    ) {
        if (userId <= 0) {
            _pinnedForums.value = emptyList()
            return
        }
        runCatching {
            repository.getPinnedForums(userId = userId)
        }.onSuccess { forums ->
            _pinnedForums.value = forums
        }
    }

    /**
     * 乐观更新本地固定版块顺序并规范化 displayOrder (从 0 递增)
     * @param forums 新的有序固定版块列表
     */
    fun updateLocal(forums: List<Forum>) {
        _pinnedForums.value = forums.mapIndexed { index, forum ->
            if (forum.displayOrder == index) forum
            else forum.copy(displayOrder = index)
        }
    }

    /**
     * 清空本地缓存的固定版块列表 (退出登录时调用)
     */
    fun clear() {
        _pinnedForums.value = emptyList()
    }
}