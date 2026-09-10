package com.gustate.uotan.uotan_multiplatform.search

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** 搜索页只管理后端真实提供的历史；提交后交由现有站点搜索完成结果查询。 */
data class SearchUiState(
    val loginState: SearchLoginState = SearchLoginState.Checking,
    val query: String = "",
    val history: List<SearchHistoryItem> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
)

sealed interface SearchLoginState {
    data object Checking : SearchLoginState
    data object Guest : SearchLoginState
    data class Authenticated(val userId: Int) : SearchLoginState
}

sealed interface SearchIntent {
    data class UpdateQuery(val value: String) : SearchIntent
    data object Search : SearchIntent
    data object ClearHistory : SearchIntent
    data object Retry : SearchIntent
    data class UseHistory(val keyword: String) : SearchIntent
}

sealed interface SearchEffect {
    data class OpenWebSearch(val keyword: String) : SearchEffect
}

@Serializable
data class SearchHistoryItem(
    @SerialName("user_id") val userId: Int,
    val keyword: String,
    @SerialName("search_at") val searchAt: Long,
)
