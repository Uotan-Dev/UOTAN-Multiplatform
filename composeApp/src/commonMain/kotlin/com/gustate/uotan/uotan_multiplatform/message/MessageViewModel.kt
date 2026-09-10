package com.gustate.uotan.uotan_multiplatform.message

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.user.net.MineRepository
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 消息状态持有者；列表接口缺失时只读取 app-threads/me 的权威未读计数。 */
class MessageViewModel(
    private val repository: MineRepository = MineRepository(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MessageUiState())
    val uiState = _uiState.asStateFlow()

    init { resolveLogin() }

    fun onIntent(intent: MessageIntent) {
        if (intent == MessageIntent.Retry) load()
    }

    private fun resolveLogin() {
        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 }
            _uiState.update { it.copy(loginState = userId?.let(MessageLoginState::Authenticated) ?: MessageLoginState.Guest) }
            if (userId != null) load()
        }
    }

    private fun load() {
        val userId = (_uiState.value.loginState as? MessageLoginState.Authenticated)?.userId ?: return
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.profile(userId).profile }.fold(
                onSuccess = { profile -> _uiState.update { it.copy(alertsUnread = profile.alertsUnread, conversationsUnread = profile.conversationsUnread, isLoading = false) } },
                onFailure = { error -> _uiState.update { it.copy(isLoading = false, error = error.message ?: "网络请求失败") } },
            )
        }
    }
}
