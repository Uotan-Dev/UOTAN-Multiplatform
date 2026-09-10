package com.gustate.uotan.uotan_multiplatform.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 搜索历史 UDF 状态持有者；登录用户写历史，游客仍可转到公开站点搜索。 */
class SearchViewModel(
    private val repository: SearchRepository = SearchRepository(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()
    private val _effects = Channel<SearchEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init { resolveLogin() }

    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.UpdateQuery -> _uiState.update { it.copy(query = intent.value, error = null) }
            is SearchIntent.UseHistory -> _uiState.update { it.copy(query = intent.keyword) }
            SearchIntent.Search -> submit()
            SearchIntent.ClearHistory -> clear()
            SearchIntent.Retry -> loadHistory()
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
        val userId = (_uiState.value.loginState as? SearchLoginState.Authenticated)?.userId ?: return
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.history(userId) }.fold(
                onSuccess = { items -> _uiState.update { it.copy(history = items.sortedByDescending(SearchHistoryItem::searchAt), isLoading = false) } },
                onFailure = { error -> _uiState.update { it.copy(isLoading = false, error = error.displayMessage()) } },
            )
        }
    }

    /** 保存真实历史后发出一次性网页搜索效果；缺少结果 API 时不伪造原生结果。 */
    private fun submit() {
        val keyword = _uiState.value.query.trim()
        if (keyword.isEmpty() || _uiState.value.isSubmitting) {
            if (keyword.isEmpty()) _uiState.update { it.copy(error = "请输入搜索内容") }
            return
        }
        val userId = (_uiState.value.loginState as? SearchLoginState.Authenticated)?.userId
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val result = if (userId == null) Result.success(Unit) else runCatching { repository.add(userId, keyword) }
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effects.send(SearchEffect.OpenWebSearch(keyword))
                    if (userId != null) loadHistory()
                },
                onFailure = { error -> _uiState.update { it.copy(isSubmitting = false, error = error.displayMessage()) } },
            )
        }
    }

    private fun clear() {
        val userId = (_uiState.value.loginState as? SearchLoginState.Authenticated)?.userId ?: return
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            runCatching { repository.clear(userId) }.fold(
                onSuccess = { _uiState.update { it.copy(history = emptyList(), isSubmitting = false) } },
                onFailure = { error -> _uiState.update { it.copy(isSubmitting = false, error = error.displayMessage()) } },
            )
        }
    }
}

private fun Throwable.displayMessage() = message?.takeIf(String::isNotBlank) ?: "网络请求失败"
