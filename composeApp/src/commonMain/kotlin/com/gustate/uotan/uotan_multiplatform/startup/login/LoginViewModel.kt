package com.gustate.uotan.uotan_multiplatform.startup.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gustate.uotan.uotan_multiplatform.startup.login.model.ErrorDialogState
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginEffect
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginResult
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginUiState
import com.gustate.uotan.uotan_multiplatform.startup.login.model.TwoFactorResult
import com.gustate.uotan.uotan_multiplatform.user.data.UserDataStorage
//import com.gustate.uotan.uotan_multiplatform.user.net.UserParse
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
                            viewModelScope.launch {
                                _effect.emit(value = LoginEffect.NavigateToHome)
                            }
                        },
                        onException = { e ->
                            _uiState.update {
                                it.copy(
                                    errorDialog = ErrorDialogState(
                                        title = "发生错误",
                                        message = e.message ?: "未知错误"
                                    )
                                )
                            }
                        }
                    )
                    _effect.emit(value = LoginEffect.NavigateToHome)
                }
                is LoginResult.TwoFactor -> {
                    _uiState.update { it.copy(twoFactor = result.info) }
                    _effect.emit(value = LoginEffect.NavigateToTwoStep)
                }
                is LoginResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            errorDialog = ErrorDialogState(
                                title = "业务错误",
                                message = result.message
                            )
                        )
                    }
                }
                is LoginResult.Error -> {
                    _uiState.update {
                        it.copy(
                            errorDialog = ErrorDialogState(
                                title = "发生错误",
                                message = result.exception.message ?: "未知错误"
                            )
                        )
                    }
                }
            }
        }
    }

    // 提交两步验证码
    fun submitTwoFactorCode(code: String) {
        _uiState.update { it.copy(loading = true) }
        viewModelScope.launch {
            val result = uiState.value.twoFactor?.let {
                AuthRepo.checkTwoFactor(
                    info = it,
                    code = code
                )
            } ?: return@launch
            when (result) {
                is TwoFactorResult.Success ->
                    _effect.emit(value = LoginEffect.NavigateToHome)
                is TwoFactorResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            errorDialog = ErrorDialogState(
                                title = result.code ?: "ERR",
                                message = result.message
                            )
                        )
                    }
                }
                is TwoFactorResult.Error -> {
                    _uiState.update {
                        it.copy(
                            errorDialog = ErrorDialogState(
                                title = "发生错误",
                                message = result.exception.message ?: "未知错误"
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

    fun changeTotpProvider() {
        _uiState.update {
            it.copy(
                twoFactor = it.twoFactor?.copy(
                    tfaProvider = when (it.twoFactor.tfaProvider) {
                        "totp" -> "backup"
                        "backup" -> "totp"
                        else -> "totp"
                    }
                )
            )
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