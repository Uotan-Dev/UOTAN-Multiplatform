package com.gustate.uotan.uotan_multiplatform.section.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 版块详情分页状态持有者；刷新与追加互斥，失败保留已加载主题。 */
class SectionDetailViewModel(
    nodeId: Long,
    title: String,
    private val repository: SectionDetailRepository = SectionDetailRepository(),
    private val watchRepository: SectionWatchRepository = SectionWatchRepository(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SectionDetailUiState(nodeId = nodeId, title = title))
    val uiState = _uiState.asStateFlow()
    private var nextPage = 1

    init { load(refresh = true) }

    fun onIntent(intent: SectionDetailIntent) {
        when (intent) {
            SectionDetailIntent.Retry -> load(refresh = _uiState.value.threads.isEmpty())
            SectionDetailIntent.LoadMore -> load(refresh = false)
            SectionDetailIntent.ToggleWatch -> toggleWatch()
        }
    }

    /** 原页面没有关注入口；真实接口上线后由 ViewModel 串行切换服务端最终状态。 */
    private fun toggleWatch() {
        val state = _uiState.value
        if (state.isWatching) return
        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 }
            if (userId == null) {
                _uiState.update { it.copy(error = "请先登录后关注版块") }
                return@launch
            }
            _uiState.update { it.copy(isWatching = true, error = null) }
            runCatching {
                if (state.watched) watchRepository.unwatch(userId, state.nodeId)
                else watchRepository.watch(userId, state.nodeId)
            }.fold(
                onSuccess = { result -> _uiState.update { it.copy(watched = result.watched, isWatching = false) } },
                onFailure = { error -> _uiState.update { it.copy(isWatching = false, error = error.message ?: "网络请求失败") } },
            )
        }
    }

    private fun load(refresh: Boolean) {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || (!refresh && !state.hasMore)) return
        val page = if (refresh) 1 else nextPage
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = refresh, isLoadingMore = !refresh, error = null) }
            runCatching { repository.threads(state.nodeId, page) }.fold(
                onSuccess = { result ->
                    nextPage = page + 1
                    _uiState.update {
                        it.copy(
                            threads = (if (refresh) result.threads else it.threads + result.threads).distinctBy(SectionThread::threadId),
                            hasMore = result.page.hasMore,
                            isLoading = false,
                            isLoadingMore = false,
                        )
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isLoading = false, isLoadingMore = false, error = error.message ?: "网络请求失败") } },
            )
        }
    }
}
