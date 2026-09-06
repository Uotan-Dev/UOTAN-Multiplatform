package com.gustate.uotan.uotan_multiplatform.ui.widget.text

import com.gustate.uotan.uotan_multiplatform.net.api.BasicError
import org.jetbrains.compose.resources.StringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.error_occurred
import uotan_multiplatform.composeapp.generated.resources.not_found
import uotan_multiplatform.composeapp.generated.resources.server_error
import uotan_multiplatform.composeapp.generated.resources.session_expired
import uotan_multiplatform.composeapp.generated.resources.sync_mismatch
import uotan_multiplatform.composeapp.generated.resources.unknown_error

/**
 * 将通用 API 错误码转换为描述资源
 * 如果不是通用错误则返回 null
 * 交给具体业务模块继续处理
 * @return ErrorMessage? 可为 null
 */
internal fun String.toBasicErrorMessage(): ErrorMessage? {
    val description = when (this) {
        BasicError.INTERNAL_ERROR ->
            Res.string.server_error
        BasicError.INVALID_TOKEN ->
            Res.string.session_expired
        BasicError.MISSING_PARAMS ->
            Res.string.sync_mismatch
        BasicError.NOT_FOUND ->
            Res.string.not_found
        else -> return null
    }
    return ErrorMessage(
        title = Res.string.error_occurred,
        description = description,
        canCopyError = true
    )
}

/**
 * 发生未知错误
 * @return ErrorMessage 实例
 */
internal fun unknownErrorMessage(): ErrorMessage {
    return ErrorMessage(
        title = Res.string.error_occurred,
        description = Res.string.unknown_error,
        canCopyError = false
    )
}

/**
 * 错误信息模型类
 * @param title 错误标题
 * @param description 错误详情
 * @param canCopyError 错误是否允许复制
 */
internal data class ErrorMessage(
    val title: StringResource,
    val description: StringResource,
    val canCopyError: Boolean,
)