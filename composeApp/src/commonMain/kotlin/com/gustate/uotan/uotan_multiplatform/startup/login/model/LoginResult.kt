package com.gustate.uotan.uotan_multiplatform.startup.login.model

sealed class LoginResult {
    data object Success : LoginResult()
    data class TwoFactor(val info: TwoFactorInfo) : LoginResult()
    data class Failure(val code: String? = null, val message: String) : LoginResult()
    data class Error(val exception: Exception) : LoginResult()
}

sealed class TwoFactorResult {
    data object Success : TwoFactorResult()
    data class Failure(val code: String? = null, val message: String) : TwoFactorResult()
    data class Error(val exception: Exception) : TwoFactorResult()
}