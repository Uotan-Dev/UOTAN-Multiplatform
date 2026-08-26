package com.gustate.uotan.uotan_multiplatform.main.section

import com.gustate.uotan.uotan_multiplatform.section.net.Categories
import com.gustate.uotan.uotan_multiplatform.section.net.SectionItem

data class SectionUiState(
    val categories: List<Categories> = emptyList(),
    val followList: List<SectionItem> = emptyList(),
    val currentTab: Int = 0,
    val isLoaded: Boolean = false,
    val followLoaded: Boolean = false
) {
    val currentList: List<SectionItem>
        get() =
            if (currentTab == 0) followList
            else categories.getOrNull(index = currentTab)?.sectionList ?: emptyList()
}