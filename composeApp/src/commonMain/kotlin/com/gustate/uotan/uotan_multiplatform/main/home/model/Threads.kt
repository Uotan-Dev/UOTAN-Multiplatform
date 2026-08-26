package com.gustate.uotan.uotan_multiplatform.main.home.model

data class Threads(
    val items: List<ThreadItem>,
    val totalPage: Int
)

data class ThreadItem(
    val title: String,
    val description: String?,
    val coverUrl: String?,
    val userId: String,
    val author: String,
    val timestamp: Long,
    val topic: String?,
    val viewCount: String,
    val replyCount: String,
    val url: String
)