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
package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.gustate.uotan.uotan_multiplatform.forum.data.ForumRepository
import com.gustate.uotan.uotan_multiplatform.forum.data.PinnedForumStore
import com.gustate.uotan.uotan_multiplatform.main.home.data.HomeRepository
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeTab
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeThread
import com.gustate.uotan.uotan_multiplatform.utils.model.UserId
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 首页状态与分页流管理
 * 聚合最新、推荐与用户固定版块 Tab, 内部响应会话变更, 不向 UI 暴露 userId
 * @property homeRepository 首页主题流仓库
 * @property forumRepository 版块仓库
 */
class HomeViewModel(
    private val homeRepository: HomeRepository = HomeRepository(),
    private val forumRepository: ForumRepository = ForumRepository()
) : ViewModel() {

    /** 最新主题分页流 */
    val latest: Flow<PagingData<HomeThread>> =
        homeRepository.latest().flow.cachedIn(scope = viewModelScope)

    /** 推荐主题分页流 */
    val recommended: Flow<PagingData<HomeThread>> =
        homeRepository.recommended().flow.cachedIn(scope = viewModelScope)

    // 按版块 nodeId 缓存固定版块主题流, 切 Tab 不丢滚动进度也不重拉
    private val pinnedForumFlows = mutableMapOf<Long, Flow<PagingData<HomeThread>>>()

    /**
     * 首页顶部 Tab 列表热流
     * 固定以「最新、推荐」打头, 后接当前用户的固定版块
     */
    val tabs: StateFlow<List<HomeTab>> = PinnedForumStore.pinnedForums
        .map { forums ->
            // 同步清理已取消固定的旧流缓存
            val validIds = forums.mapTo(destination = hashSetOf()) { it.nodeId }
            pinnedForumFlows.keys.retainAll(elements = validIds)

            buildList {
                add(element = HomeTab.Latest)
                add(element = HomeTab.Recommended)
                forums.forEach { forum ->
                    add(element = HomeTab.PinnedForum(forum = forum))
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L),
            initialValue = DEFAULT_TABS
        )

    init {
        // 刷新当前登录用户的固定版块列表
        refreshPinnedForums()
    }

    /**
     * 获取指定固定版块的主题分页流 (按 nodeId 懒创建并缓存在 ViewModel 中)
     * @param nodeId 版块节点 ID
     * @return [Flow] 主题分页流
     */
    fun pinnedForumThreads(nodeId: Long): Flow<PagingData<HomeThread>> =
        pinnedForumFlows.getOrPut(key = nodeId) {
            homeRepository
                .forumThreads(nodeId = nodeId)
                .flow
                .cachedIn(scope = viewModelScope)
        }

    /**
     * 刷新当前登录用户的固定版块列表
     */
    fun refreshPinnedForums() {
        viewModelScope.launch {
            // 从会话存储内部直接取当前用户 ID
            val userId = BearerTokensStorage
                .getCurrentUserId()
                ?: 0
            PinnedForumStore.refresh(
                userId = userId,
                repository = forumRepository
            )
        }
    }

    companion object {
        private val DEFAULT_TABS: List<HomeTab> = listOf(
            HomeTab.Latest,
            HomeTab.Recommended
        )
    }
}
