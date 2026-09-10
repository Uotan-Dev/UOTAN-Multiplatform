package com.gustate.uotan.uotan_multiplatform.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 搜索 UDF 状态持有者；原网页效果已由原生 search_id 分页状态替换。 */
class SearchViewModel(
    private val repository: SearchRepository = SearchRepository(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()
    private var nextPage = 2

    init { resolveLogin() }

    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.UpdateQuery -> _uiState.update { it.copy(query = intent.value, error = null) }
            is SearchIntent.UseHistory -> _uiState.update { it.copy(query = intent.keyword) }
            SearchIntent.Search -> submit()
            SearchIntent.LoadMore -> loadMore()
            SearchIntent.ClearHistory -> clear()
            SearchIntent.Retry -> if (_uiState.value.results.isEmpty()) loadHistory() else loadMore()
        }
    }

    private fun resolveLogin() {
        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 }
            _uiState.update { it.copy(loginState = userId?.let(SearchLoginState::Authenticated) ?: SearchLoginState.Guest) }
            if (userId != null) loadHistory()
        }
    }

    private fun loadHistory() {
        val userId = authenticatedUserId() ?: return
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.history(userId) }.fold(
                onSuccess = { items -> _uiState.update { it.copy(history = items.sortedByDescending(SearchHistoryItem::searchAt), isLoading = false) } },
                onFailure = { error -> _uiState.update { it.copy(isLoading = false, error = error.displayMessage()) } },
            )
        }
    }

    /** 保存既有历史后直接执行 app-search/results，不再发出打开网页的一次性效果。 */
    private fun submit() {
        val keyword = _uiState.value.query.trim()
        val userId = authenticatedUserId()
        if (keyword.isEmpty() || _uiState.value.isSubmitting) {
            if (keyword.isEmpty()) _uiState.update { it.copy(error = "请输入搜索内容") }
            return
        }
        if (userId == null) {
            _uiState.update { it.copy(error = "请先登录后搜索") }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    results = emptyList(),
                    searchId = null,
                    hasSearched = false,
                    hasMore = false,
                    error = null,
                )
            }
            runCatching { repository.search(userId, keyword) }.fold(
                onSuccess = { data ->
                    nextPage = 2
                    _uiState.update {
                        it.copy(
                            results = data.results,
                            searchId = data.search?.searchId,
                            hasSearched = true,
                            hasMore = data.page.hasMore && data.search != null,
                            isSubmitting = false,
                        )
                    }
                    // 历史是附属能力；写入失败不能吞掉已经成功返回的原生搜索结果。
                    runCatching { repository.add(userId, keyword) }
                    loadHistory()
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isSubmitting = false, hasSearched = true, error = error.displayMessage()) }
                },
            )
        }
    }

    private fun loadMore() {
        val state = _uiState.value
        val userId = authenticatedUserId() ?: return
        val searchId = state.searchId ?: return
        if (!state.hasMore || state.isLoadingMore) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, error = null) }
            runCatching { repository.results(userId, searchId, nextPage) }.fold(
                onSuccess = { data ->
                    nextPage += 1
                    _uiState.update {
                        it.copy(
                            results = (it.results + data.results).distinctBy { result -> result.type to result.id },
                            hasMore = data.page.hasMore,
                            isLoadingMore = false,
                        )
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isLoadingMore = false, error = error.displayMessage()) } },
            )
        }
    }

    private fun clear() {
        val userId = authenticatedUserId() ?: return
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            runCatching { repository.clear(userId) }.fold(
                onSuccess = { _uiState.update { it.copy(history = emptyList(), isSubmitting = false) } },
                onFailure = { error -> _uiState.update { it.copy(isSubmitting = false, error = error.displayMessage()) } },
            )
        }
    }

    private fun authenticatedUserId() = (_uiState.value.loginState as? SearchLoginState.Authenticated)?.userId
}

private fun Throwable.displayMessage() = message?.takeIf(String::isNotBlank) ?: "网络请求失败"
