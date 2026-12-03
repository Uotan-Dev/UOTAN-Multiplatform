package com.gustate.uotan.uotan_multiplatform.startup.login

import com.gustate.uotan.uotan_multiplatform.net.api.BasicError
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthError
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.ErrorMessage
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.toBasicErrorMessage
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.unknownErrorMessage
import org.jetbrains.compose.resources.StringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.authy_uuid_missing
import uotan_multiplatform.composeapp.generated.resources.code_incorrect
import uotan_multiplatform.composeapp.generated.resources.device_info_missing
import uotan_multiplatform.composeapp.generated.resources.enter_credentials
import uotan_multiplatform.composeapp.generated.resources.login_failed
import uotan_multiplatform.composeapp.generated.resources.not_found
import uotan_multiplatform.composeapp.generated.resources.server_error
import uotan_multiplatform.composeapp.generated.resources.session_expired
import uotan_multiplatform.composeapp.generated.resources.sync_mismatch
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_invalid
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_not_supported
import uotan_multiplatform.composeapp.generated.resources.tfa_rate_limited
import uotan_multiplatform.composeapp.generated.resources.tfa_token_invalid
import uotan_multiplatform.composeapp.generated.resources.tfa_user_not_found
import uotan_multiplatform.composeapp.generated.resources.token_refresh_failed
import uotan_multiplatform.composeapp.generated.resources.too_many_attempts
import uotan_multiplatform.composeapp.generated.resources.unknown_error
import uotan_multiplatform.composeapp.generated.resources.wrong_credentials

internal fun String.toErrorMessage(): ErrorMessage {
    println(this)
    val description = when (this) {
        // 鉴权错误
        AuthError.INVALID_CREDENTIALS ->
            Res.string.wrong_credentials
        AuthError.INVALID_REFRESH_TOKEN ->
            Res.string.token_refresh_failed
        AuthError.LOGIN_LIMITED ->
            Res.string.too_many_attempts
        AuthError.MISSING_CREDENTIALS ->
            Res.string.enter_credentials
        AuthError.MISSING_DEVICE_INFO ->
            Res.string.device_info_missing
        AuthError.MISSING_REFRESH_TOKEN ->
            Res.string.session_expired

        // 两步验证错误 (TFA 属于 Auth 流程)
        // 注：MISSING_TFA_CREDENTIALS / MISSING_DEVICE_INFO 与登录阶段共用
        // missing_credentials / missing_device_info 错误码，已由上方分支处理
        AuthError.INVALID_TFA_TOKEN ->
            Res.string.tfa_token_invalid
        AuthError.TFA_USER_NOT_FOUND ->
            Res.string.tfa_user_not_found
        AuthError.INVALID_TFA_PROVIDER ->
            Res.string.tfa_provider_invalid
        AuthError.TFA_RATE_LIMITED ->
            Res.string.tfa_rate_limited
        AuthError.INVALID_TFA_CODE ->
            Res.string.code_incorrect
        AuthError.TFA_PROVIDER_NOT_SUPPORTED ->
            Res.string.tfa_provider_not_supported
        AuthError.MISSING_AUTHY_UUID ->
            Res.string.authy_uuid_missing

        else ->
            return this
                .toBasicErrorMessage()
                ?: unknownErrorMessage()
    }
    return ErrorMessage(
        title = Res.string.login_failed,
        description = description,
        canCopyError = false
    )
}