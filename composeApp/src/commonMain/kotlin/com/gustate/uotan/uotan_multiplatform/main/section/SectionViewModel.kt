package com.gustate.uotan.uotan_multiplatform.main.section

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.section.net.CategoriesParse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SectionViewModel: ViewModel() {

    private val _uiState = MutableStateFlow(value = SectionUiState())
    val uiState = _uiState.asStateFlow()

    init {
        selectTab(0)
        load()
    }

    fun load() {
        if (_uiState.value.isLoaded) return

        viewModelScope.launch {
            CategoriesParse.parseCollapseSectionItemList(
                onSuccess = { list ->
                    _uiState.update {
                        it.copy(
                            categories = list,
                            isLoaded = true
                        )
                    }
                },
                onException = {

                }
            )
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(currentTab = index) }

        if (index == 0 && !_uiState.value.followLoaded) {
            loadFollow()
        }
    }

    private fun loadFollow() {
        viewModelScope.launch {
            CategoriesParse.parseCategoriesSectionList(
                section = "/watched/forums",
                onSuccess = { list ->
                    _uiState.update {
                        it.copy(
                            followList = list,
                            followLoaded = true
                        )
                    }
                },
                onException = {

                }
            )
        }
    }
}