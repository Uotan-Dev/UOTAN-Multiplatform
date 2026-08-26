package com.gustate.uotan.uotan_multiplatform.main.home.model

data class HomeUiState(
    val pagerPage: Int = 1,
    val recommendList: List<ThreadItem> = emptyList(),
    val isRecommendLastPage: Boolean = false,
    val latestList: List<ThreadItem> = emptyList(),
    val isLoadingRecommend: Boolean = false,
    val isLoadingLatest: Boolean = false,
    val error: String? = null
)