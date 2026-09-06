package com.gustate.uotan.uotan_multiplatform.content.model

import kotlinx.serialization.Serializable

/** UotanExtra 返回的分页元数据；页大小必须在同一 PagingSource 中保持不变。 */
@Serializable
data class ContentPageInfo(
    val currentPage: Int,
    val lastPage: Int,
    val perPage: Int,
    val shown: Int,
    val total: Int,
    val hasMore: Boolean
)

/** 单次请求的有限页，不代表服务端全部内容。 */
data class ContentPage<T : Any>(val items: List<T>, val page: ContentPageInfo)

/** 资源公开字段，不含受下载权限保护的文件地址。 */
@Serializable
data class ResourceItem(
    val resourceId: Long,
    val categoryId: Long,
    val userId: Long,
    val username: String,
    val title: String,
    val tagLine: String,
    val type: String,
    val resourceDate: Long,
    val downloadCount: Long,
    val ratingCount: Long,
    val ratingAverage: Double,
    val url: String,
    val score: Double = 0.0
)

/** 分类保留父 ID；弹层按服务端顺序分页，不递归全量抓取。 */
@Serializable
data class ResourceCategory(
    val categoryId: Long,
    val parentId: Long,
    val title: String,
    val description: String
)

/** 资源列表响应，仅消费文档明确提供的 camelCase 字段。 */
@Serializable
internal data class ResourcePageData(val page: ContentPageInfo, val resources: List<ResourceItem>)

/** 分类列表响应；存储类型与分类是两个不同维度。 */
@Serializable
internal data class ResourceCategoryPageData(
    val page: ContentPageInfo,
    val categories: List<ResourceCategory>,
    val types: List<String>
)
