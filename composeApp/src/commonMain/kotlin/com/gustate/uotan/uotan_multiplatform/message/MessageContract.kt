package com.gustate.uotan.uotan_multiplatform.message

/** 消息页状态仅展示本人资料接口真实返回的未读状态。 */
data class MessageUiState(
    val loginState: MessageLoginState = MessageLoginState.Checking,
    val alertsUnread: Long = 0,
    val conversationsUnread: Long = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
)

sealed interface MessageLoginState {
    data object Checking : MessageLoginState
    data object Guest : MessageLoginState
    data class Authenticated(val userId: Int) : MessageLoginState
}

sealed interface MessageIntent {
    data object Retry : MessageIntent
}
