package com.gustate.uotan.uotan_multiplatform.main.section

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 版块页状态持有者；根目录用 StateFlow，所选目录的直属子项由 Paging 3 提供。 */
@OptIn(ExperimentalCoroutinesApi::class)
class SectionViewModel(
    private val repository: SectionRepository = SectionRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = SectionUiState())
    val uiState = _uiState.asStateFlow()

    val children = uiState.flatMapLatest { state ->
        state.selectedRoot?.let { root -> repository.children(parentId = root.nodeId).flow }
            ?: flowOf(value = PagingData.empty())
    }.cachedIn(scope = viewModelScope)

    init {
        refreshRoots()
    }

    /** 重新获取根目录；失败时保留原目录，避免刷新错误清空可浏览内容。 */
    fun refreshRoots() {
        if (_uiState.value.isLoadingRoots && _uiState.value.roots.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { state -> state.copy(isLoadingRoots = true, rootError = null) }
            runCatching { repository.roots() }
                .onSuccess { page ->
                    _uiState.update { state ->
                        val selected = state.selectedRoot
                            ?.let { old -> page.items.firstOrNull { item -> item.nodeId == old.nodeId } }
                            ?: page.items.firstOrNull()
                        state.copy(
                            roots = page.items,
                            selectedRoot = selected,
                            isLoadingRoots = false,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { state ->
                        state.copy(
                            isLoadingRoots = false,
                            rootError = error.message ?: "版块加载失败",
                        )
                    }
                }
        }
    }

    /** 根分类切换只改变选中 ID，flatMapLatest 会取消旧子目录请求。 */
    fun selectRoot(root: SectionNode) {
        _uiState.update { state ->
            if (state.selectedRoot?.nodeId == root.nodeId) state else state.copy(selectedRoot = root)
        }
    }
}
