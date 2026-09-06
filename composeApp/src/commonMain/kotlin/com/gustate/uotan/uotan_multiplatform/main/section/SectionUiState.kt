package com.gustate.uotan.uotan_multiplatform.main.section

/** 版块页的单向状态；切换根分类时保留根列表，仅替换右侧子节点流。 */
data class SectionUiState(
    val roots: List<SectionNode> = emptyList(),
    val selectedRoot: SectionNode? = null,
    val isLoadingRoots: Boolean = true,
    val rootError: String? = null,
)
