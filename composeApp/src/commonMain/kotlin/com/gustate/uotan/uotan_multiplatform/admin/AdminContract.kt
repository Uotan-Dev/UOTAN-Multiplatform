package com.gustate.uotan.uotan_multiplatform.admin

import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import kotlinx.serialization.Serializable

/** 管理面板状态严格区分登录、权限、队列分页与写操作。 */
data class AdminUiState(
    val access: AdminAccess = AdminAccess.Checking,
    val items: List<ModerationItem> = emptyList(),
    val selectedType: String = "",
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val error: String? = null,
    val processingIds: Set<Long> = emptySet(),
    val banUserId: String = "",
    val banEndDate: String = "0",
    val banReason: String = "",
    val isUpdatingBan: Boolean = false,
)

sealed interface AdminAccess {
    data object Checking : AdminAccess
    data object Guest : AdminAccess
    data object Denied : AdminAccess
    data class Granted(val userId: Int, val canBan: Boolean) : AdminAccess
}

sealed interface AdminIntent {
    data object Retry : AdminIntent
    data object LoadMore : AdminIntent
    data class SelectType(val type: String) : AdminIntent
    data class Review(val item: ModerationItem, val approve: Boolean, val reason: String = "") : AdminIntent
    data class UpdateBanUserId(val value: String) : AdminIntent
    data class UpdateBanEndDate(val value: String) : AdminIntent
    data class UpdateBanReason(val value: String) : AdminIntent
    data object Ban : AdminIntent
    data object Unban : AdminIntent
}

sealed interface AdminEffect {
    data class Message(val text: String) : AdminEffect
}

@Serializable
data class ModerationItem(
    val type: String,
    val contentId: Long,
    val userId: Long,
    val username: String,
    val title: String,
    val contentDate: Long,
    val nodeId: Long? = null,
    val categoryId: Long? = null,
    val state: String,
)

@Serializable
data class ModerationQueueData(
    val page: ContentPageInfo,
    val items: List<ModerationItem>,
)

@Serializable
data class ReviewResult(
    val type: String,
    val contentId: Long,
    val action: String,
    val processed: Boolean,
)

@Serializable
data class BanResult(
    val userId: Long,
    val banned: Boolean,
    val endDate: Long? = null,
)
