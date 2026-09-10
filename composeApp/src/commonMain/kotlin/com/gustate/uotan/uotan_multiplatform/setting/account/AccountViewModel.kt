package com.gustate.uotan.uotan_multiplatform.setting.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.user.data.UserDataStorage
import com.gustate.uotan.uotan_multiplatform.user.model.AccountBirthday
import com.gustate.uotan.uotan_multiplatform.user.model.AccountSettingsUpdate
import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.user.model.ProfileUpdate
import com.gustate.uotan.uotan_multiplatform.user.net.MineApiException
import com.gustate.uotan.uotan_multiplatform.user.net.MineRepository
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 账户资料页状态；缓存资料与网络刷新并存，保存失败不清空表单。 */
data class AccountUiState(
    val userId: UserId? = null,
    val profile: Mine? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
)

/** 账户页一次性反馈。 */
sealed interface AccountEffect {
    data object Saved : AccountEffect
    data object LoginRequired : AccountEffect
    data class Failed(val message: String) : AccountEffect
}

/** 编辑本人资料与偏好的状态持有者，所有字段均来自后端白名单。 */
class AccountViewModel(
    private val repository: MineRepository = MineRepository(),
    private val storage: UserDataStorage = UserDataStorage(),
    private val currentUserId: suspend () -> UserId? = BearerTokensStorage::getCurrentUserId,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = AccountUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<AccountEffect>()
    val effect = _effect.asSharedFlow()

    init {
        refresh()
    }

    /** 优先展示缓存，再读取 app-threads/me 的本人完整资料。 */
    fun refresh() {
        if (_uiState.value.isLoading && _uiState.value.userId != null) return
        viewModelScope.launch {
            val userId = currentUserId()?.takeIf { it > 0 }
            if (userId == null) {
                _uiState.value = AccountUiState(isLoading = false)
                _effect.emit(value = AccountEffect.LoginRequired)
                return@launch
            }
            val cached = storage.getMineData(userId = userId)
            _uiState.update {
                it.copy(userId = userId, profile = cached ?: it.profile, isLoading = true, error = null)
            }
            runCatching { repository.profile(userId = userId).profile }.fold(
                onSuccess = { profile ->
                    storage.saveMineData(userId = userId, mine = profile)
                    _uiState.update { it.copy(profile = profile, isLoading = false) }
                },
                onFailure = { error ->
                    if (error.isUnavailableAccount()) {
                        BearerTokensStorage.removeUserTokens(userId = userId)
                        storage.clearMineData(userId = userId)
                        _uiState.value = AccountUiState(isLoading = false)
                        _effect.emit(value = AccountEffect.LoginRequired)
                    } else {
                        _uiState.update {
                            it.copy(isLoading = false, error = error.displayMessage())
                        }
                    }
                },
            )
        }
    }

    /** 提交资料后重新读取服务端权威值并更新缓存。 */
    fun saveProfile(update: ProfileUpdate) = save {
        repository.updateProfile(userId = it, update = update)
    }

    /** 提交账户偏好后重新读取服务端权威值并更新缓存。 */
    fun saveSettings(update: AccountSettingsUpdate) = save {
        repository.updateSettings(userId = it, update = update)
    }

    /** 串行执行写入；服务端确认 updated 后才刷新资料并发出成功反馈。 */
    private fun save(operation: suspend (UserId) -> Unit) {
        val userId = _uiState.value.userId ?: return
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            runCatching {
                operation(userId)
                val profile = repository.profile(userId = userId).profile
                storage.saveMineData(userId = userId, mine = profile)
                profile
            }.fold(
                onSuccess = { profile ->
                    _uiState.update { it.copy(profile = profile, isSaving = false) }
                    _effect.emit(value = AccountEffect.Saved)
                },
                onFailure = { error ->
                    val message = error.displayMessage()
                    _uiState.update { it.copy(isSaving = false, error = message) }
                    _effect.emit(value = AccountEffect.Failed(message = message))
                },
            )
        }
    }
}

/** 服务端明确拒绝身份时清理本地登录态，普通失败继续保留缓存。 */
private fun Throwable.isUnavailableAccount(): Boolean =
    this is MineApiException && errorCode in setOf(
        "token_required",
        "token_invalid",
        "account_unavailable",
    )

/** 将异常收敛为可展示文案，避免向界面泄漏原始响应。 */
private fun Throwable.displayMessage(): String =
    message?.takeIf { it.isNotBlank() } ?: "网络请求失败"

/** 将分开的日期输入转换为后端 birthday；日月不完整时不提交该字段。 */
internal fun accountBirthday(day: String, month: String, year: String): AccountBirthday? {
    val parsedDay = day.toIntOrNull() ?: return null
    val parsedMonth = month.toIntOrNull() ?: return null
    return AccountBirthday(
        day = parsedDay,
        month = parsedMonth,
        year = year.toIntOrNull(),
    )
}
