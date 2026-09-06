package com.gustate.uotan.uotan_multiplatform.startup.welcome

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.AppModeState
import com.gustate.uotan.uotan_multiplatform.AppModeViewModel
import com.gustate.uotan.uotan_multiplatform.setting.model.SettingKey
import com.gustate.uotan.uotan_multiplatform.setting.policy.PrivacyType
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.BaseDialog
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.DialogButtonConfig
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.agree
import uotan_multiplatform.composeapp.generated.resources.basic_browsing_mode
import uotan_multiplatform.composeapp.generated.resources.welcome

@Composable
fun SelectModeDialog(
    viewModel: AppModeViewModel,
    hazeState: HazeState,
    agreement: AnnotatedString
) {
    val currentMode by viewModel.uiState.collectAsState()
    val showPrivacy = currentMode == AppModeState.FirstInit
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(value = null) }
    if (showPrivacy) {
        BaseDialog(
            hazeState = hazeState,
            title = stringResource(resource = Res.string.welcome),
            content = {
                Text(
                    text = agreement,
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(key1 = Unit) {
                            detectTapGestures { offset ->
                                layoutResult?.let { layout ->
                                    val p = layout.getOffsetForPosition(position = offset)
                                    agreement.getStringAnnotations(p, p).firstOrNull()?.let { annotation ->
                                        welcomePolicyUrl(tag = annotation.tag)?.let(::openUrl)
                                    }
                                }
                            }
                        },
                    color = uotanColors.onBackgroundSecondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W400,
                    onTextLayout = { layoutResult = it }
                )
            },
            buttons = listOf(
                DialogButtonConfig(
                    text = stringResource(resource = Res.string.basic_browsing_mode),
                    onClick = {
                        viewModel.updateAppMode(
                            appMode = SettingKey.AppMode.BASIC_MODE
                        )
                    }
                ),
                DialogButtonConfig(
                    text = stringResource(resource = Res.string.agree),
                    onClick = {
                        viewModel.updateAppMode(
                            appMode = SettingKey.AppMode.FULL_MODE
                        )
                    }
                )
            )
        )
    }
}
/** 首次启动协议注解仅映射到已有政策类型，未知标签保持无操作。 */
internal fun welcomePolicyUrl(tag: String): String? = when (tag) {
    "user" -> PrivacyType.USER_AGREEMENT.url
    "privacy" -> PrivacyType.PRIVACY_POLICY.url
    "disclaimer" -> PrivacyType.DISCLAIMERS.url
    else -> null
}
