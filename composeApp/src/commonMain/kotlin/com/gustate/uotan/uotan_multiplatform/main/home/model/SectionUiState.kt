package com.gustate.uotan.uotan_multiplatform.main.home.model

import com.gustate.uotan.uotan_multiplatform.section.net.Categories

sealed interface SectionUiState {
    object Idle : SectionUiState
    object Loading : SectionUiState
    data class Success(val list: List<Categories>) : SectionUiState
    data class Error(val msg: String) : SectionUiState
}