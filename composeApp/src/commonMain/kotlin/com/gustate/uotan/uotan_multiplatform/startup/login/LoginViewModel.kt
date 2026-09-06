package com.gustate.uotan.uotan_multiplatform.startup.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginEffect
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginOverlay
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginResult
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginUiState
import com.gustate.uotan.uotan_multiplatform.startup.login.model.TwoFactorResult
import com.gustate.uotan.uotan_multiplatform.user.data.UserDataStorage
import com.gustate.uotan.uotan_multiplatform.startup.login.net.AuthRepo
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel: ViewModel() {

    private val userDataStorage = UserDataStorage()

    private val _uiState = MutableStateFlow(value = LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<LoginEffect>()
    val effect = _effect.asSharedFlow()

    // 登录方法
    fun login(
        account: String,
        password: String
    ) {
        _uiState.update { it.copy(loading = true) }
        viewModelScope.launch {
            val result = AuthRepo.login(
                account = account,
                password = password
            )
            when (result) {
                is LoginResult.Success -> {
                    loadUserInfo(
                        onSuccess = {
                            resetState()
                            viewModelScope.launch {
                                _effect.emit(value = LoginEffect.NavigateToHome)
                            }
                        },
                        onException = { e ->
                            resetState()
                            _uiState.update {
                                it.copy(
                                    overlay = LoginOverlay.LoginFailureDialog(
                                        errorCode = e.message.toString(),
                                        canCopyError = true
                                    )
                                )
                            }
                        }
                    )
                }
                is LoginResult.TwoFactor -> {
                    val tfaInfo = result.info
                    _uiState.update {
                        it.copy(
                            loading = false,
                            tfaInfo = tfaInfo,
                            tfaProvider = tfaInfo
                                .tfaProviders
                                .firstOrNull()
                        )
                    }
                    _effect.emit(value = LoginEffect.NavigateToTwoStep)
                }
                is LoginResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            overlay = LoginOverlay.LoginFailureDialog(
                                errorCode = result.code,
                                canCopyError = false
                            )
                        )
                    }
                }
                is LoginResult.Error -> {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            overlay = LoginOverlay.LoginFailureDialog(
                                errorCode = result.exception.message.toString(),
                                canCopyError = true
                            )
                        )
                    }
                }
            }
        }
    }

    // 提交两步验证码
    fun submitTwoFactorCode(
        provider: String,
        code: String
    ) {
        _uiState.update { it.copy(loading = true) }
        viewModelScope.launch {
            val result = uiState.value.tfaInfo?.let {
                AuthRepo.checkTwoFactor(
                    provider = provider,
                    info = it,
                    code = code
                )
            } ?: run {
                _uiState.update { it.copy(loading = false) }
                return@launch
            }
            when (result) {
                is TwoFactorResult.Success -> {
                    resetState()
                    _effect.emit(value = LoginEffect.NavigateToHome)
                }
                is TwoFactorResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            overlay = LoginOverlay.LoginFailureDialog(
                                errorCode = result.code,
                                canCopyError = false
                            )
                        )
                    }
                }
                is TwoFactorResult.Error -> {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            overlay = LoginOverlay.LoginFailureDialog(
                                errorCode = result.exception.message.toString(),
                                canCopyError = true
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun loadUserInfo(
        onSuccess: () -> Unit,
        onException: (e: Exception) -> Unit
    ) {
        onSuccess()
        /*UserParse.parseMineData(
            userId = -1,
            onSuccess = { mine ->
                viewModelScope.launch {
                    userDataStorage.saveMineData(
                        userId = mine.userId.toInt(),
                        mine = mine
                    )
                    onSuccess()
                }
            },
            onException = { e ->
                onException(e)
            }
        )*/
    }

    fun showTfaProviderDialog(show: Boolean) {
        _uiState.update {
            it.copy(
                overlay = if (show) LoginOverlay.SelectProviderSheet else null
            )
        }
    }

    fun clearFailure() {
        if (_uiState.value.overlay is LoginOverlay.LoginFailureDialog) {
            _uiState.update {
                it.copy(overlay = null)
            }
        }
    }

    fun changeTotpProvider(provider: String) {
        _uiState.update {
            it.copy(tfaProvider = provider)
        }
    }

    // 重置状态
    fun resetState() {
        _uiState.update {
            it.copy(
                loading = false
            )
        }
    }
}