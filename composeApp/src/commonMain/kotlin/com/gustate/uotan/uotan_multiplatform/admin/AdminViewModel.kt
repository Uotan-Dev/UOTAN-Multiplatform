package com.gustate.uotan.uotan_multiplatform.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.user.net.MineRepository
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 管理面板 UDF 状态持有者；先读取本人权限，再允许队列或封禁操作。 */
class AdminViewModel(
    private val repository: AdminRepository = AdminRepository(),
    private val mineRepository: MineRepository = MineRepository(),
    private val currentUserId: suspend () -> Int? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState = _uiState.asStateFlow()
    private val _effects = Channel<AdminEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()
    private var nextPage = 1

    init { resolveAccess() }

    fun onIntent(intent: AdminIntent) {
        when (intent) {
            AdminIntent.Retry -> if (_uiState.value.access is AdminAccess.Granted) loadQueue(true) else resolveAccess()
            AdminIntent.LoadMore -> loadQueue(false)
            is AdminIntent.SelectType -> {
                _uiState.update { it.copy(selectedType = intent.type) }
                loadQueue(true)
            }
            is AdminIntent.Review -> review(intent.item, intent.approve, intent.reason)
            is AdminIntent.UpdateBanUserId -> _uiState.update { it.copy(banUserId = intent.value, error = null) }
            is AdminIntent.UpdateBanEndDate -> _uiState.update { it.copy(banEndDate = intent.value, error = null) }
            is AdminIntent.UpdateBanReason -> _uiState.update { it.copy(banReason = intent.value, error = null) }
            AdminIntent.Ban -> updateBan(true)
            AdminIntent.Unban -> updateBan(false)
        }
    }

    /** 游客不请求权限接口；普通用户停留在无权状态。 */
    private fun resolveAccess() {
        viewModelScope.launch {
            _uiState.update { it.copy(access = AdminAccess.Checking, error = null) }
            val userId = currentUserId()?.takeIf { it > 0 }
            if (userId == null) {
                _uiState.update { it.copy(access = AdminAccess.Guest) }
                return@launch
            }
            runCatching { mineRepository.profile(userId).profile }.fold(
                onSuccess = { profile ->
                    val access = if (profile.isModerator || profile.isAdmin) {
                        AdminAccess.Granted(userId, profile.isAdmin)
                    } else AdminAccess.Denied
                    _uiState.update { it.copy(access = access) }
                    if (access is AdminAccess.Granted) loadQueue(true)
                },
                onFailure = { error -> _uiState.update { it.copy(error = error.displayMessage()) } },
            )
        }
    }

    /** 刷新替换列表，追加去重；并发保护避免页码跳跃。 */
    private fun loadQueue(refresh: Boolean) {
        val access = _uiState.value.access as? AdminAccess.Granted ?: return
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || (!refresh && !state.hasMore)) return
        val page = if (refresh) 1 else nextPage
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = refresh, isLoadingMore = !refresh, error = null) }
            runCatching { repository.queue(access.userId, _uiState.value.selectedType, page) }.fold(
                onSuccess = { result ->
                    nextPage = page + 1
                    _uiState.update {
                        it.copy(
                            items = (if (refresh) result.items else it.items + result.items).distinctBy { item -> item.type to item.contentId },
                            hasMore = result.page.hasMore,
                            isLoading = false,
                            isLoadingMore = false,
                        )
                    }
                },
                onFailure = { error -> _uiState.update { it.copy(isLoading = false, isLoadingMore = false, error = error.displayMessage()) } },
            )
        }
    }

    private fun review(item: ModerationItem, approve: Boolean, reason: String) {
        val access = _uiState.value.access as? AdminAccess.Granted ?: return
        if (item.contentId in _uiState.value.processingIds) return
        viewModelScope.launch {
            _uiState.update { it.copy(processingIds = it.processingIds + item.contentId, error = null) }
            runCatching { repository.review(access.userId, item, approve, reason) }.fold(
                onSuccess = {
                    _uiState.update { state -> state.copy(items = state.items.filterNot { it.type == item.type && it.contentId == item.contentId }, processingIds = state.processingIds - item.contentId) }
                    _effects.send(AdminEffect.Message(if (approve) "已批准" else "已拒绝"))
                },
                onFailure = { error -> _uiState.update { it.copy(processingIds = it.processingIds - item.contentId, error = error.displayMessage()) } },
            )
        }
    }

    private fun updateBan(ban: Boolean) {
        val access = _uiState.value.access as? AdminAccess.Granted ?: return
        if (!access.canBan || _uiState.value.isUpdatingBan) return
        val target = _uiState.value.banUserId.toLongOrNull()?.takeIf { it > 0 }
        val endDate = _uiState.value.banEndDate.toLongOrNull()?.takeIf { it >= 0 }
        if (target == null || (ban && endDate == null)) {
            _uiState.update { it.copy(error = "请输入有效用户 ID 与结束时间戳（永久封禁填 0）") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingBan = true, error = null) }
            runCatching {
                if (ban) repository.ban(access.userId, target, checkNotNull(endDate), _uiState.value.banReason)
                else repository.unban(access.userId, target)
            }.fold(
                onSuccess = {
                    _uiState.update { it.copy(isUpdatingBan = false) }
                    _effects.send(AdminEffect.Message(if (ban) "已封禁用户" else "已解除封禁"))
                },
                onFailure = { error -> _uiState.update { it.copy(isUpdatingBan = false, error = error.displayMessage()) } },
            )
        }
    }
}

private fun Throwable.displayMessage() = message?.takeIf(String::isNotBlank) ?: "网络请求失败"
