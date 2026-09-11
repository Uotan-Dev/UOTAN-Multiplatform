package com.gustate.uotan.uotan_multiplatform.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.user.data.UserDataStorage
import com.gustate.uotan.uotan_multiplatform.user.model.MineEffect
import com.gustate.uotan.uotan_multiplatform.user.model.MineIntent
import com.gustate.uotan.uotan_multiplatform.user.model.MineLoginState
import com.gustate.uotan.uotan_multiplatform.user.model.MineUiState
import com.gustate.uotan.uotan_multiplatform.user.net.MineApiException
import com.gustate.uotan.uotan_multiplatform.user.net.MineRepository
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 个人页状态持有者；负责登录恢复、缓存优先、并行刷新与帖子分页。 */
class MineViewModel(
    private val repository: MineRepository = MineRepository(),
    private val storage: UserDataStorage = UserDataStorage(),
    private val currentUserId: suspend () -> UserId? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = MineUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<MineEffect>()
    val effect = _effect.asSharedFlow()

    private var nextThreadPage = 1

    init {
        resolveLoginAndLoad()
    }

    /** 将页面意图分派到唯一的状态更新入口。 */
    fun onIntent(intent: MineIntent) {
        when (intent) {
            MineIntent.Refresh -> refresh()
            MineIntent.Retry -> refresh()
            MineIntent.LoadMore -> loadMoreThreads()
            MineIntent.ClockIn -> clockIn()
        }
    }

    /** 从持久 Token 恢复当前用户；游客不会发起任何需鉴权请求。 */
    private fun resolveLoginAndLoad() {
        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 }
            if (userId == null) {
                Utils.userId = -1
                _uiState.update { it.copy(loginState = MineLoginState.Guest) }
                return@launch
            }
            Utils.userId = userId
            _uiState.update {
                it.copy(
                    loginState = MineLoginState.Authenticated(userId = userId),
                    profile = storage.getMineData(userId = userId),
                )
            }
            refresh()
        }
    }

    /** 缓存资料继续可见时并行刷新资料、帖子与签到，单项失败不抹除其他成功内容。 */
    private fun refresh() {
        val userId = authenticatedUserId() ?: return
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    profileError = null,
                    threadsError = null,
                    clockInError = null,
                )
            }
            nextThreadPage = 1
            coroutineScope {
                val profile = async { runCatching { repository.profile(userId = userId).profile } }
                val threads = async {
                    runCatching { repository.threads(userId = userId, page = 1) }
                }
                val resources = async { runCatching { repository.resourceCount(userId = userId) } }
                val clockIn = async { runCatching { repository.clockInStats(userId = userId) } }

                profile.await().fold(
                    onSuccess = { mine ->
                        storage.saveMineData(userId = userId, mine = mine)
                        _uiState.update { it.copy(profile = mine) }
                    },
                    onFailure = { error ->
                        if (error.isUnavailableAccount()) {
                            clearUnavailableAccount(userId = userId)
                        } else {
                            _uiState.update { it.copy(profileError = error.displayMessage()) }
                        }
                    },
                )
                threads.await().fold(
                    onSuccess = { result ->
                        nextThreadPage = 2
                        _uiState.update {
                            it.copy(
                                threads = result.threads,
                                hasMoreThreads = result.page.hasMore,
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update { it.copy(threadsError = error.displayMessage()) }
                    },
                )
                resources.await().onSuccess { count ->
                    _uiState.update { it.copy(resourceCount = count) }
                }
                clockIn.await().fold(
                    onSuccess = { stats ->
                        _uiState.update { it.copy(clockInStats = stats) }
                    },
                    onFailure = { error ->
                        _uiState.update { it.copy(clockInError = error.displayMessage()) }
                    },
                )
            }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    /** 仅在列表有下一页且没有并发操作时追加帖子。 */
    private fun loadMoreThreads() {
        val userId = authenticatedUserId() ?: return
        val state = _uiState.value
        if (!state.hasMoreThreads || state.isLoadingMore || state.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, threadsError = null) }
            runCatching {
                repository.threads(userId = userId, page = nextThreadPage)
            }.fold(
                onSuccess = { result ->
                    nextThreadPage++
                    _uiState.update {
                        it.copy(
                            threads = (it.threads + result.threads).distinctBy { thread ->
                                thread.threadId
                            },
                            hasMoreThreads = result.page.hasMore,
                            isLoadingMore = false,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            threadsError = error.displayMessage(),
                            isLoadingMore = false,
                        )
                    }
                },
            )
        }
    }

    /** 提交今日签到并重新读取权威统计，按钮状态不靠客户端猜测。 */
    private fun clockIn() {
        val userId = authenticatedUserId() ?: return
        val state = _uiState.value
        if (state.isClockingIn || state.clockInStats?.week?.today?.checkedIn == true) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isClockingIn = true,
                    clockInError = null
                )
            }
            runCatching {
                repository.clockIn(userId = userId)
                repository.clockInStats(userId = userId)
            }.fold(
                onSuccess = { stats ->
                    _uiState.update {
                        it.copy(
                            clockInStats = stats,
                            isClockingIn = false,
                        )
                    }
                    _effect.emit(value = MineEffect.ClockInSucceeded)
                },
                onFailure = { error ->
                    val message = error.displayMessage()
                    _uiState.update {
                        it.copy(
                            clockInError = message,
                            isClockingIn = false,
                        )
                    }
                    _effect.emit(value = MineEffect.ShowMessage(message = message))
                },
            )
        }
    }

    /** 清除服务端已判定失效的账户，避免缓存资料继续伪装成登录态。 */
    private suspend fun clearUnavailableAccount(userId: UserId) {
        BearerTokensStorage.removeUserTokens(userId = userId)
        storage.clearMineData(userId = userId)
        Utils.userId = -1
        nextThreadPage = 1
        _uiState.value = MineUiState(loginState = MineLoginState.Guest)
    }

    /** 返回已认证用户 ID；其他状态统一视为不可请求。 */
    private fun authenticatedUserId(): UserId? {
        return (uiState.value.loginState as? MineLoginState.Authenticated)?.userId
    }
}

/** 仅将服务端明确的身份错误视为账户失效，普通网络错误继续保留缓存。 */
private fun Throwable.isUnavailableAccount(): Boolean =
    this is MineApiException && errorCode in setOf(
        "token_required",
        "token_invalid",
        "account_unavailable",
    )

/** 将异常收敛为可展示文案，避免泄漏原始响应正文。 */
private fun Throwable.displayMessage(): String {
    return message?.takeIf { it.isNotBlank() } ?: "网络请求失败"
}
