package com.gustate.uotan.uotan_multiplatform.startup.login

import com.gustate.uotan.uotan_multiplatform.net.api.BasicError
import com.gustate.uotan.uotan_multiplatform.startup.login.net.api.AuthError
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.ErrorMessage
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.toBasicErrorMessage
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.unknownErrorMessage
import org.jetbrains.compose.resources.StringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.device_info_missing
import uotan_multiplatform.composeapp.generated.resources.enter_credentials
import uotan_multiplatform.composeapp.generated.resources.login_failed
import uotan_multiplatform.composeapp.generated.resources.not_found
import uotan_multiplatform.composeapp.generated.resources.server_error
import uotan_multiplatform.composeapp.generated.resources.session_expired
import uotan_multiplatform.composeapp.generated.resources.sync_mismatch
import uotan_multiplatform.composeapp.generated.resources.token_refresh_failed
import uotan_multiplatform.composeapp.generated.resources.too_many_attempts
import uotan_multiplatform.composeapp.generated.resources.unknown_error
import uotan_multiplatform.composeapp.generated.resources.wrong_credentials

internal fun String.toErrorMessage(): ErrorMessage {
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