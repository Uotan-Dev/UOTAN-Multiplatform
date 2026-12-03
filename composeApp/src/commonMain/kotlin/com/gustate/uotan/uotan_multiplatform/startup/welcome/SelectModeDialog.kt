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
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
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
    shadingContext: ShadingContext,
    agreement: AnnotatedString
) {
    val currentMode by viewModel.uiState.collectAsState()
    val showPrivacy = currentMode == AppModeState.FirstInit
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(value = null) }
    if (showPrivacy) {
        BaseDialog(
            shadingContext = shadingContext,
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
                                    agreement.getStringAnnotations(p, p).firstOrNull()?.let { a ->
                                        //openPolicy(context, annotation = a)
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