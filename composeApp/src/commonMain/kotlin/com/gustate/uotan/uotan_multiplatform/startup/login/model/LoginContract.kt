package com.gustate.uotan.uotan_multiplatform.startup.login.model

import com.gustate.uotan.uotan_multiplatform.utils.model.UserId

data class LoginUiState(
    val loading: Boolean = false,
    val tfaInfo: TwoFactorInfo? = null,
    val tfaProvider: String? = null,
    val overlay: LoginOverlay? = null
)

data class TwoFactorInfo(
    val userId: UserId,
    val tfaToken: String,
    val tfaProviders: List<String>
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

sealed class LoginOverlay {

    data object SelectProviderSheet: LoginOverlay()

    data class LoginFailureDialog(
        val errorCode: String,
        val canCopyError: Boolean
    ) : LoginOverlay()

}