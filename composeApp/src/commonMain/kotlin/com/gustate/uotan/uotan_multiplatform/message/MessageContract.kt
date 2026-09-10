package com.gustate.uotan.uotan_multiplatform.message

import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import kotlinx.serialization.Serializable

/** 消息页并列展示提醒与私信会话，两条分页链路失败时互不清空。 */
data class MessageUiState(
    val loginState: MessageLoginState = MessageLoginState.Checking,
    val alerts: List<UserAlert> = emptyList(),
    val conversations: List<Conversation> = emptyList(),
    val alertsUnread: Long = 0,
    val alertsUnviewed: Long = 0,
    val conversationsUnread: Long = 0,
    val selectedTab: MessageTab = MessageTab.Alerts,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isMarking: Boolean = false,
    val hasMoreAlerts: Boolean = false,
    val hasMoreConversations: Boolean = false,
    val error: String? = null,
)

enum class MessageTab { Alerts, Conversations }

sealed interface MessageLoginState {
    data object Checking : MessageLoginState
    data object Guest : MessageLoginState
    data class Authenticated(val userId: Int) : MessageLoginState
}

sealed interface MessageIntent {
    data object Retry : MessageIntent
    data object LoadMore : MessageIntent
    data class SelectTab(val tab: MessageTab) : MessageIntent
    data class MarkAlert(val alertId: Long) : MessageIntent
    data object MarkAllAlerts : MessageIntent
}

/** 字段来自 UserAlert verbose API；alertText/alertUrl 由 XF handler 权限化生成。 */
@Serializable
data class UserAlert(
    val alertId: Long,
    val userId: Long,
    val username: String,
    val contentType: String,
    val contentId: Long,
    val action: String,
    val eventDate: Long,
    val viewDate: Long,
    val readDate: Long,
    val alertText: String? = null,
    val alertUrl: String? = null,
)

@Serializable
data class AlertPageData(
    val alerts: List<UserAlert>,
    val page: ContentPageInfo,
    val unreadCount: Long,
    val unviewedCount: Long,
)

/** 会话列表只使用 1.0.13 暴露的 Conversation verbose 摘要，不假装可读正文或回复。 */
@Serializable
data class Conversation(
    val conversationId: Long,
    val title: String,
    val userId: Long,
    val username: String,
    val startDate: Long,
    val replyCount: Long,
    val lastMessageDate: Long,
    val lastMessageId: Long,
    val isStarred: Boolean,
    val isUnread: Boolean,
    val viewUrl: String,
)

@Serializable
data class ConversationPageData(
    val conversations: List<Conversation>,
    val page: ContentPageInfo,
    val unreadCount: Long,
)

@Serializable
data class AlertMarkData(val alertId: Long, val read: Boolean, val viewed: Boolean)
