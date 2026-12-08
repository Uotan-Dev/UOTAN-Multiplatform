package com.gustate.uotan.uotan_multiplatform.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.forum.data.PinnedForumStore
import com.gustate.uotan.uotan_multiplatform.user.data.UserDataStorage
import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.user.net.MineRepository
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.BearerTokensStorage
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 设置根页账户状态；缓存身份可在网络刷新期间继续展示。 */
data class SettingUiState(
    val userId: UserId? = null,
    val profile: Mine? = null,
    val isCheckingAccount: Boolean = true,
    val isLoggingOut: Boolean = false,
)

/** 设置根页一次性导航反馈。 */
sealed interface SettingEffect {
    data object LoggedOut : SettingEffect
}

/** 设置根页账户状态与退出登录闭环。 */
class SettingViewModel(
    private val repository: MineRepository = MineRepository(),
    private val storage: UserDataStorage = UserDataStorage(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = SettingUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<SettingEffect>()
    val effect = _effect.asSharedFlow()

    init {
        refreshAccount()
    }

    /** 恢复当前账户并以缓存优先方式校验身份。 */
    fun refreshAccount() {
        viewModelScope.launch {
            val userId = BearerTokensStorage.getCurrentUserId()?.takeIf { it > 0 }
            if (userId == null) {
                _uiState.value = SettingUiState(isCheckingAccount = false)
                return@launch
            }
            val cached = storage.getMineData(userId = userId)
            _uiState.update {
                it.copy(userId = userId, profile = cached, isCheckingAccount = true)
            }
            val remote = runCatching { repository.profile(userId = userId).profile }.getOrNull()
            remote?.let { storage.saveMineData(userId = userId, mine = it) }
            _uiState.update {
                it.copy(profile = remote ?: cached, isCheckingAccount = false)
            }
        }
    }

    /** 本地退出当前设备账户；后端没有注销路由，因此不伪造远端撤销请求。 */
    fun logout() {
        val userId = _uiState.value.userId ?: return
        if (_uiState.value.isLoggingOut) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            KtorClient.close(accountId = userId)
            BearerTokensStorage.removeUserTokens(userId = userId)
            storage.clearMineData(userId = userId)
            PinnedForumStore.clear()
            Utils.userId = -1
            _uiState.value = SettingUiState(isCheckingAccount = false)
            _effect.emit(value = SettingEffect.LoggedOut)
        }
    }
}
