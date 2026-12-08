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
import com.gustate.uotan.uotan_multiplatform.forum.data.ForumError
import com.gustate.uotan.uotan_multiplatform.forum.data.ForumRepository
import com.gustate.uotan.uotan_multiplatform.forum.data.PinnedForumStore
import com.gustate.uotan.uotan_multiplatform.forum.model.Forum
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumCategorySection
import com.gustate.uotan.uotan_multiplatform.main.home.data.HomeRepository
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeTab
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeThread
import com.gustate.uotan.uotan_multiplatform.net.api.ApiBusinessException
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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

    // 串行化固定/重排/删除的网络同步, 防止连续快速拖拽时服务端乱序覆盖
    private val pinSyncMutex = Mutex()

    /** 当前用户固定版块列表热流 */
    val pinnedForums: StateFlow<List<Forum>> = PinnedForumStore.pinnedForums

    private val _editorUiState = MutableStateFlow(value = PinnedForumEditorUiState())

    /** 固定版块编辑弹窗 UI 状态热流 */
    val editorUiState: StateFlow<PinnedForumEditorUiState> = _editorUiState.asStateFlow()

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

    /**
     * 加载编辑固定版块弹窗所需的全部「分区 -> 版块」目录
     * @param forceRefresh 是否忽略内存缓存强制重拉
     */
    fun loadForumDirectory(forceRefresh: Boolean = false) {
        val current = _editorUiState.value
        if (current.isLoading) return
        if (!forceRefresh && current.sections.isNotEmpty()) return

        _editorUiState.update {
            it.copy(
                isLoading = true,
                loadError = null
            )
        }
        viewModelScope.launch {
            val userId = BearerTokensStorage.getCurrentUserId() ?: 0
            runCatching {
                forumRepository.getAllForumSections(userId = userId)
            }.onSuccess { sections ->
                _editorUiState.update {
                    it.copy(
                        sections = sections,
                        isLoading = false,
                        loadError = null
                    )
                }
            }.onFailure { throwable ->
                _editorUiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = throwable.message ?: ""
                    )
                }
            }
        }
    }

    /**
     * 将版块固定到指定位置 (若已固定则自动转为排序移动)
     * 采用乐观更新 + 互斥串行同步后端, 保证拖拽松手即刻生效且服务端顺序一致
     * @param forum 目标版块
     * @param targetIndex 从 0 开始的目标插入下标
     */
    fun pinForumAt(
        forum: Forum,
        targetIndex: Int
    ) {
        val current = PinnedForumStore.pinnedForums.value
        if (current.any { it.nodeId == forum.nodeId }) {
            movePinnedForum(
                forum = forum,
                targetIndex = targetIndex
            )
            return
        }
        if (current.size >= PinnedForumStore.MAX_PINNED_FORUMS) {
            postEditorNotice(
                notice = PinnedForumNotice.LimitReached(
                    maxCount = PinnedForumStore.MAX_PINNED_FORUMS
                )
            )
            return
        }

        viewModelScope.launch {
            val userId = BearerTokensStorage.getCurrentUserId() ?: 0
            if (userId <= 0) {
                postEditorNotice(notice = PinnedForumNotice.LoginRequired)
                return@launch
            }

            pinSyncMutex.withLock {
                val latest = PinnedForumStore.pinnedForums.value
                if (latest.any { it.nodeId == forum.nodeId }) return@withLock
                if (latest.size >= PinnedForumStore.MAX_PINNED_FORUMS) {
                    postEditorNotice(
                        notice = PinnedForumNotice.LimitReached(
                            maxCount = PinnedForumStore.MAX_PINNED_FORUMS
                        )
                    )
                    return@withLock
                }

                // 乐观插入并规范化排序
                val clampedIndex = targetIndex.coerceIn(0, latest.size)
                val updated = latest.toMutableList().apply {
                    add(index = clampedIndex, element = forum)
                }
                PinnedForumStore.updateLocal(forums = updated)

                runCatching {
                    forumRepository.pinForum(
                        userId = userId,
                        nodeId = forum.nodeId,
                        displayOrder = clampedIndex
                    )
                }.onFailure { error ->
                    handlePinSyncError(userId = userId, error = error)
                }
            }
        }
    }

    /**
     * 将已固定版块移动到新的排序位置
     * @param forum 已固定的目标版块
     * @param targetIndex 移除自身后的目标插入下标 (从 0 开始, 与后端 array_splice 语义对齐)
     */
    fun movePinnedForum(
        forum: Forum,
        targetIndex: Int
    ) {
        viewModelScope.launch {
            val userId = BearerTokensStorage.getCurrentUserId() ?: 0
            if (userId <= 0) {
                postEditorNotice(notice = PinnedForumNotice.LoginRequired)
                return@launch
            }

            pinSyncMutex.withLock {
                val latest = PinnedForumStore.pinnedForums.value
                val fromIndex = latest.indexOfFirst { it.nodeId == forum.nodeId }
                if (fromIndex < 0) return@withLock

                val remaining = latest.filterNot { it.nodeId == forum.nodeId }
                val clampedIndex = targetIndex.coerceIn(0, remaining.size)
                if (clampedIndex == fromIndex) return@withLock

                // 乐观调整顺序并规范化 displayOrder
                val updated = remaining.toMutableList().apply {
                    add(index = clampedIndex, element = forum)
                }
                PinnedForumStore.updateLocal(forums = updated)

                runCatching {
                    forumRepository.pinForum(
                        userId = userId,
                        nodeId = forum.nodeId,
                        displayOrder = clampedIndex
                    )
                }.onFailure { error ->
                    handlePinSyncError(userId = userId, error = error)
                }
            }
        }
    }

    /**
     * 取消固定指定版块并同步后端
     * @param forum 要移除的已固定版块
     */
    fun unpinForum(forum: Forum) {
        viewModelScope.launch {
            val userId = BearerTokensStorage.getCurrentUserId() ?: 0
            if (userId <= 0) {
                postEditorNotice(notice = PinnedForumNotice.LoginRequired)
                return@launch
            }

            pinSyncMutex.withLock {
                val latest = PinnedForumStore.pinnedForums.value
                if (latest.none { it.nodeId == forum.nodeId }) return@withLock

                // 乐观移除并保持其余版块相对顺序递增
                PinnedForumStore.updateLocal(
                    forums = latest.filterNot { it.nodeId == forum.nodeId }
                )

                runCatching {
                    forumRepository.unpinForum(
                        userId = userId,
                        nodeId = forum.nodeId
                    )
                }.onFailure { error ->
                    handlePinSyncError(userId = userId, error = error)
                }
            }
        }
    }

    /**
     * 清空固定版块编辑弹窗中的一次性提示信息
     */
    fun clearEditorNotice() {
        _editorUiState.update { it.copy(notice = null) }
    }

    /**
     * 更新编辑弹窗提示消息
     * @param notice 提示类型实例
     */
    private fun postEditorNotice(notice: PinnedForumNotice) {
        _editorUiState.update { it.copy(notice = notice) }
    }

    /**
     * 固定/重排/删除同步失败时的回滚与错误提示处理
     * @param userId 当前登录用户 ID
     * @param error 捕获的异常对象
     */
    private suspend fun handlePinSyncError(
        userId: Int,
        error: Throwable
    ) {
        val notice = when {
            error is ApiBusinessException && error.errorCode == ForumError.PINNED_LIMIT_EXCEEDED ->
                PinnedForumNotice.LimitReached(maxCount = PinnedForumStore.MAX_PINNED_FORUMS)

            else -> PinnedForumNotice.OperationFailed(message = error.message.orEmpty())
        }
        postEditorNotice(notice = notice)
        PinnedForumStore.refresh(
            userId = userId,
            repository = forumRepository
        )
    }

    companion object {
        private val DEFAULT_TABS: List<HomeTab> = listOf(
            HomeTab.Latest,
            HomeTab.Recommended
        )
    }
}

/**
 * 首页固定版块编辑弹窗的 UI 状态
 * @property sections 按分区聚合的可见版块目录列表
 * @property isLoading 目录是否正在加载中
 * @property loadError 目录加载失败时的错误信息
 * @property notice 编辑过程中的一次性提示消息 (如达到上限、未登录或网络错误)
 */
data class PinnedForumEditorUiState(
    val sections: List<ForumCategorySection> = emptyList(),
    val isLoading: Boolean = false,
    val loadError: String? = null,
    val notice: PinnedForumNotice? = null
)

/**
 * 固定版块编辑弹窗内的轻提示事件
 */
sealed interface PinnedForumNotice {

    /** 当前为游客态, 需要先登录 */
    data object LoginRequired : PinnedForumNotice

    /** 已达到固定数量上限 */
    data class LimitReached(val maxCount: Int) : PinnedForumNotice

    /** 服务端同步失败 */
    data class OperationFailed(val message: String) : PinnedForumNotice
}
