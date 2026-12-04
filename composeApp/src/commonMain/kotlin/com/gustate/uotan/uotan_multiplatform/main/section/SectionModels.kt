package com.gustate.uotan.uotan_multiplatform.main.section

import com.gustate.uotan.uotan_multiplatform.net.api.model.ApiPageInfo
import kotlinx.serialization.Serializable

/** UotanExtra 节点字段；type 用于区分可进入的论坛与仅分组容器。 */
@Serializable
data class SectionNode(
    val nodeId: Long,
    val parentId: Long,
    val title: String,
    val description: String,
    val type: String,
    val displayOrder: Int,
    val childCount: Int,
)

/** app-threads/nodes 的单层分页响应。 */
@Serializable
internal data class SectionNodePageData(
    val page: ApiPageInfo,
    val nodes: List<SectionNode>,
)
