package com.gustate.uotan.uotan_multiplatform.search

import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** 搜索页同时持有既有历史与 UotanExtra 1.0.13 原生结果分页。 */
data class SearchUiState(
    val loginState: SearchLoginState = SearchLoginState.Checking,
    val query: String = "",
    val history: List<SearchHistoryItem> = emptyList(),
    val results: List<NativeSearchResult> = emptyList(),
    val searchId: Long? = null,
    val hasSearched: Boolean = false,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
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
    data object LoadMore : SearchIntent
    data object ClearHistory : SearchIntent
    data object Retry : SearchIntent
    data class UseHistory(val keyword: String) : SearchIntent
}

@Serializable
data class SearchHistoryItem(
    @SerialName("user_id") val userId: Int,
    val keyword: String,
    @SerialName("search_at") val searchAt: Long,
)

/** XF Search 返回 type/id/result 三层包装；实体字段随 content type 变化，原样保留。 */
@Serializable
data class NativeSearchResult(val type: String, val id: Long, val result: JsonObject)

@Serializable
data class NativeSearchRecord(val searchId: Long, val resultCount: Int, val searchQuery: String)

@Serializable
data class NativeSearchPageData(
    val search: NativeSearchRecord? = null,
    val results: List<NativeSearchResult>,
    val page: ContentPageInfo,
)
