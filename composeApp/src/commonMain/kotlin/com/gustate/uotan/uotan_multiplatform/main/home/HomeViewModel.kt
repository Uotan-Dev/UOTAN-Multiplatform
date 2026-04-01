package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeTab
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeUiState
import com.gustate.uotan.uotan_multiplatform.main.home.model.SectionUiState
import com.gustate.uotan.uotan_multiplatform.main.home.net.LatestParse
import com.gustate.uotan.uotan_multiplatform.main.home.net.RecommendParse
import com.gustate.uotan.uotan_multiplatform.section.net.CategoriesParse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(value = HomeUiState())
    val uiState = _uiState.asStateFlow()

    private val _sheetState = MutableStateFlow<SectionUiState>(value = SectionUiState.Idle)
    val sheetState = _sheetState.asStateFlow()

    private val _homeTabList = MutableStateFlow(
        value = mutableListOf(
            HomeTab(label = "最新", uri = "latest"),
            HomeTab(label = "推荐", uri = "recommend"),
            HomeTab(label = "Xiaomi 14", uri = "https://www.uotan.cn/forums/Xiaomi14/"),
            HomeTab(label = "Xiaomi 17 Pro", uri = "https://www.uotan.cn/forums/Xiaomi17Pro/")
        )
    )
    val homeTabList = _homeTabList.asStateFlow()

    private var recommendCurrentPage = 1

    init {
        loadInitialRecommend(isRefresh = true)
        loadLatest(isRefresh = true)
    }

    /**
     * 修改 Pager 页码
     * @param page 页码或 position
     */
    fun changePager(page: Int) {
        _uiState.update {
            it.copy(pagerPage = page)
        }
    }

    /**
     * 加载/刷新初始推荐内容
     * @param isRefresh 是否为刷新时调用
     */
    fun loadInitialRecommend(isRefresh: Boolean) {
        if (isRefresh) {
            recommendCurrentPage = 1
            _uiState.update {
                it.copy(
                    recommendList = emptyList(),
                    isRecommendLastPage = false
                )
            }
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingRecommend = true)
            }
            RecommendParse.parseRecommend(
                page = recommendCurrentPage,
                onSuccess = { recommend ->
                    recommendCurrentPage++
                    _uiState.update {
                        it.copy(
                            recommendList = recommend.items,
                            isRecommendLastPage = recommendCurrentPage > recommend.totalPage,
                            isLoadingRecommend = false,
                            error = null
                        )
                    }
                },
                onException = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoadingRecommend = false,
                            error = exception.message
                        )
                    }
                }
            )
        }
    }

    fun loadMoreRecommend() {
        val state = _uiState.value
        if (state.isRecommendLastPage || state.isLoadingRecommend) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingRecommend = true)
            }
            RecommendParse.parseRecommend(
                page = recommendCurrentPage,
                onSuccess = { recommend ->
                    recommendCurrentPage++
                    _uiState.update {
                        it.copy(
                            recommendList = it.recommendList + recommend.items,
                            isRecommendLastPage = recommendCurrentPage > recommend.totalPage,
                            isLoadingRecommend = false
                        )
                    }
                },
                onException = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoadingRecommend = false,
                            error = exception.message
                        )
                    }
                }
            )
        }
    }

    /**
     * 加载最新帖子
     * @param isRefresh 是否为刷新时调用
     */
    fun loadLatest(isRefresh: Boolean) {
        val state = _uiState.value
        if (!isRefresh && state.isLoadingLatest) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingLatest = true)
            }
            LatestParse.parseLatest(
                onSuccess = { latest ->
                    _uiState.update {
                        it.copy(
                            latestList = latest,
                            isLoadingLatest = false
                        )
                    }
                },
                onException = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoadingRecommend = false,
                            error = exception.message
                        )
                    }
                }
            )
        }
    }


    fun loadSheetOnce() {
        if (_sheetState.value !is SectionUiState.Idle) return

        viewModelScope.launch {
            _sheetState.value = SectionUiState.Loading
            val data = CategoriesParse.parseCollapseSectionItemList(
                onSuccess = { categories ->
                    _sheetState.value = SectionUiState.Success(list = categories)
                },
                onException = { e ->
                    _sheetState.value = SectionUiState.Error(msg = e.message ?: "")
                }
            )

        }
    }

}