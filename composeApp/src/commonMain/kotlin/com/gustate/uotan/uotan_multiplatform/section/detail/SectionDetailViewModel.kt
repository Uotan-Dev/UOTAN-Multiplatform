package com.gustate.uotan.uotan_multiplatform.section.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 版块详情分页状态持有者；刷新与追加互斥，失败保留已加载主题。 */
class SectionDetailViewModel(
    nodeId: Long,
    title: String,
    private val repository: SectionDetailRepository = SectionDetailRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(SectionDetailUiState(nodeId = nodeId, title = title))
    val uiState = _uiState.asStateFlow()
    private var nextPage = 1

    init { load(refresh = true) }

    fun onIntent(intent: SectionDetailIntent) {
        when (intent) {
            SectionDetailIntent.Retry -> load(refresh = _uiState.value.threads.isEmpty())
            SectionDetailIntent.LoadMore -> load(refresh = false)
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
