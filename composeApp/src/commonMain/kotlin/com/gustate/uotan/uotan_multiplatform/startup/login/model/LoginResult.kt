package com.gustate.uotan.uotan_multiplatform.startup.login.model

import io.ktor.client.plugins.auth.providers.BearerTokens

sealed class LoginResult {

    data object Success : LoginResult()

    data class TwoFactor(
        val info: TwoFactorInfo
    ) : LoginResult()

    data class Failure(
        val code: String,
        val message: String
    ) : LoginResult()

    data class Error(
        val exception: Exception
    ) : LoginResult()

}

sealed class TwoFactorResult {

    data object Success : TwoFactorResult()

    data class Failure(
        val code: String,
        val message: String
    ) : TwoFactorResult()

    data class Error(
        val exception: Exception
    ) : TwoFactorResult()

}

sealed class RefreshTokenResult{

    data class Success(
        val bearerTokens: BearerTokens
    ) : RefreshTokenResult()

    data class Failure(
        val code: String,
        val message: String
    ) : RefreshTokenResult()

    data class Error(
        val exception: Exception
    ) : RefreshTokenResult()

}