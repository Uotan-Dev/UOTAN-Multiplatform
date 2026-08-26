package com.gustate.uotan.uotan_multiplatform.startup.login.model

import com.gustate.uotan.uotan_multiplatform.utils.model.UserId

data class LoginUiState(
    val loading: Boolean = false,
    val twoFactor: TwoFactorInfo? = null,
    val errorDialog: ErrorDialogState? = null
)

data class TwoFactorInfo(
    val userId: UserId,
    val tfaToken: String,
    val tfaProvider: String
)

data class ErrorDialogState(
    val title: String = "Error",
    val message: String
)

sealed interface LoginIntent {
    data class SubmitLogin(
        val account: String,
        val password: String
    ) : LoginIntent
    data class SubmitTwoFactor(
        val code: String
    ) : LoginIntent
    data object CopyError : LoginIntent
    data object DismissError : LoginIntent
}

sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data object NavigateToTwoStep : LoginEffect
}