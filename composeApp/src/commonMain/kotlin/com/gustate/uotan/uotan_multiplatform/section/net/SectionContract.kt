package com.gustate.uotan.uotan_multiplatform.section.net

import com.gustate.uotan.uotan_multiplatform.main.home.model.ThreadItem

data class Categories(
    val title: String,
    val sectionList: List<SectionItem>
)

data class SectionData(
    val describe: String,
    val totalPage: Int,
    val topItemsList: List<ThreadItem>,
    val normalItemsList: List<ThreadItem>,
    val pageUrl: String
)

data class SectionItem(
    val cover: String,
    val title: String,
    val link: String
)