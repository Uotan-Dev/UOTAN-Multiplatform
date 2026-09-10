package com.gustate.uotan.uotan_multiplatform.message

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 消息状态持有者；原 profile 未读计数网页兜底由提醒/会话原生分页替换。 */
class MessageViewModel(
    private val repository: MessageRepository = MessageRepository(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MessageUiState())
    val uiState = _uiState.asStateFlow()
    private var nextAlertPage = 2
    private var nextConversationPage = 2

    init { resolveLogin() }

    fun onIntent(intent: MessageIntent) {
        when (intent) {
            MessageIntent.Retry -> load(refresh = true)
            MessageIntent.LoadMore -> loadMore()
            is MessageIntent.SelectTab -> _uiState.update { it.copy(selectedTab = intent.tab, error = null) }
            is MessageIntent.MarkAlert -> markAlert(intent.alertId)
            MessageIntent.MarkAllAlerts -> markAll()
        }
    }

    private fun resolveLogin() {
        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 }
            _uiState.update { it.copy(loginState = userId?.let(MessageLoginState::Authenticated) ?: MessageLoginState.Guest) }
            if (userId != null) load(refresh = true)
        }
    }

    private fun load(refresh: Boolean) {
        val userId = authenticatedUserId() ?: return
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val alerts = runCatching { repository.alerts(userId, if (refresh) 1 else nextAlertPage) }
            val conversations = runCatching { repository.conversations(userId, if (refresh) 1 else nextConversationPage) }
            alerts.onSuccess { data ->
                nextAlertPage = data.page.currentPage + 1
                _uiState.update {
                    it.copy(
                        alerts = data.alerts,
                        alertsUnread = data.unreadCount,
                        alertsUnviewed = data.unviewedCount,
                        hasMoreAlerts = data.page.hasMore,
                    )
                }
            }
            conversations.onSuccess { data ->
                nextConversationPage = data.page.currentPage + 1
                _uiState.update {
                    it.copy(
                        conversations = data.conversations,
                        conversationsUnread = data.unreadCount,
                        hasMoreConversations = data.page.hasMore,
                    )
                }
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = listOfNotNull(alerts.exceptionOrNull()?.message, conversations.exceptionOrNull()?.message)
                        .takeIf(List<String>::isNotEmpty)?.joinToString("；"),
                )
            }
        }
    }

    private fun loadMore() {
        val state = _uiState.value
        val userId = authenticatedUserId() ?: return
        if (state.isLoadingMore) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, error = null) }
            val result = when (state.selectedTab) {
                MessageTab.Alerts -> runCatching { repository.alerts(userId, nextAlertPage) }.map { data ->
                    nextAlertPage += 1
                    _uiState.update { it.copy(alerts = (it.alerts + data.alerts).distinctBy(UserAlert::alertId), hasMoreAlerts = data.page.hasMore, alertsUnread = data.unreadCount, alertsUnviewed = data.unviewedCount) }
                }
                MessageTab.Conversations -> runCatching { repository.conversations(userId, nextConversationPage) }.map { data ->
                    nextConversationPage += 1
                    _uiState.update { it.copy(conversations = (it.conversations + data.conversations).distinctBy(Conversation::conversationId), hasMoreConversations = data.page.hasMore, conversationsUnread = data.unreadCount) }
                }
            }
            _uiState.update { it.copy(isLoadingMore = false, error = result.exceptionOrNull()?.message) }
        }
    }

    private fun markAlert(alertId: Long) {
        val userId = authenticatedUserId() ?: return
        if (_uiState.value.isMarking) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMarking = true, error = null) }
            runCatching { repository.markAlert(userId, alertId) }.fold(
                onSuccess = { data ->
                    _uiState.update { state ->
                        val old = state.alerts.firstOrNull { it.alertId == data.alertId }
                        state.copy(
                            alerts = state.alerts.map { alert -> if (alert.alertId == data.alertId) alert.copy(readDate = if (data.read) 1 else alert.readDate, viewDate = if (data.viewed) 1 else alert.viewDate) else alert },
                            alertsUnread = (state.alertsUnread - if (old?.readDate == 0L) 1 else 0).coerceAtLeast(0),
                            alertsUnviewed = (state.alertsUnviewed - if (old?.viewDate == 0L) 1 else 0).coerceAtLeast(0),
                            isMarking = false,
                        )
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isMarking = false, error = error.message) } },
            )
        }
    }

    private fun markAll() {
        val userId = authenticatedUserId() ?: return
        if (_uiState.value.isMarking) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMarking = true, error = null) }
            runCatching { repository.markAllAlerts(userId) }.fold(
                onSuccess = { _uiState.update { state -> state.copy(alerts = state.alerts.map { it.copy(readDate = 1, viewDate = 1) }, alertsUnread = 0, alertsUnviewed = 0, isMarking = false) } },
                onFailure = { error -> _uiState.update { it.copy(isMarking = false, error = error.message) } },
            )
        }
    }

    private fun authenticatedUserId() = (_uiState.value.loginState as? MessageLoginState.Authenticated)?.userId
}
