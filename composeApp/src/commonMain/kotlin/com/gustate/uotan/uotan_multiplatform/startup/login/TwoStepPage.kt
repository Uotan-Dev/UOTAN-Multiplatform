package com.gustate.uotan.uotan_multiplatform.startup.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginOverlay
import com.gustate.uotan.uotan_multiplatform.ui.theme.buttonBasicTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.describeTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.textButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.gustate.uotan.uotan_multiplatform.ui.widget.UotanLogo
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.rememberOverscrollFlingBehavior
import com.gustate.uotan.uotan_multiplatform.ui.widget.option.RichOption
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.Input
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.backup_code
import uotan_multiplatform.composeapp.generated.resources.error
import uotan_multiplatform.composeapp.generated.resources.next
import uotan_multiplatform.composeapp.generated.resources.one_time_code
import uotan_multiplatform.composeapp.generated.resources.two_step_hint_backup
import uotan_multiplatform.composeapp.generated.resources.two_step_hint_email
import uotan_multiplatform.composeapp.generated.resources.two_step_hint_totp
import uotan_multiplatform.composeapp.generated.resources.verify_other

@Composable
fun TwoStepPage(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    navController: NavController
) {
    val loginState by viewModel.uiState.collectAsState()
    val shadingContext = rememberShadingContext()
    val providers = loginState.tfaInfo?.tfaProviders
    val provider = loginState.tfaProvider
        /*BaseDialog(
            title = "Two-Factor",
            description = stringResource(resource = Res.string.intent_error_dialog),
            hazeState = hazeState
        )*/

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = uotanColors.background)
            .shadingSource(
                context = shadingContext,
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.height(60.dp)) {

        }
        UotanLogo(
            modifier = Modifier
                .padding(top = 48.dp),
            height = 22.dp
        )
        Text(
            modifier = Modifier
                .padding(
                    horizontal = 30.dp,
                    vertical = 36.dp
                ),
            text = stringResource(
                resource =
                    when(provider) {
                        "email" -> Res.string.two_step_hint_email
                        "totp" -> Res.string.two_step_hint_totp
                        "backup" -> Res.string.two_step_hint_backup
                        else -> Res.string.error
                    }
            ),
            style = describeTextStyle()
        )
        TwoStepForm(
            viewModel = viewModel,
            onNextClick = { code ->
                provider?.let {
                    viewModel.submitTwoFactorCode(
                        provider = it,
                        code = code
                    )
                }
            }
        )
    }
    TfaProviderDialog(
        viewModel = viewModel,
        shadingContext = shadingContext
    )
    HandleLoginUiState(
        uiState = loginState
    )
    HandleLoginEffect(
        viewModel = viewModel,
        navController = navController
    )
    LoginOverlayHost(
        uiState = loginState,
        shadingContext = shadingContext,
        onDismiss = {
            viewModel.clearFailure()
        },
    )
}

@Composable
fun TwoStepForm(
    viewModel: LoginViewModel,
    onNextClick: (code: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val loginState by viewModel.uiState.collectAsState()
    val provider = loginState.tfaProvider
    var code by rememberSaveable { mutableStateOf(value = "") }
    Column(
        modifier = modifier
            .verticalScroll(state = rememberScrollState())
            .fillMaxWidth()
            .padding(horizontal = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Input(
            value = code,
            modifier = Modifier,
            hint = stringResource(
                resource =
                    if (provider == "backup") Res.string.backup_code
                    else Res.string.one_time_code
            ),
            contentMargin = 18.dp,
            onValueChange = { code = it }
        )
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 36.dp)
                .height(48.dp),
            shape = ContinuousRoundedRectangle(16.dp),
            colors = filledButtonColors(),
            onClick = {
                onNextClick(code)
            }
        ) {
            Text(
                text = stringResource(resource = Res.string.next),
                style = buttonBasicTextStyle()
            )
        }
        if ((loginState.tfaInfo?.tfaProviders?.size ?: 0) > 1) {
            Button(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 18.dp),
                shape = ContinuousRoundedRectangle(size = 16.dp),
                colors = textButtonColors(),
                onClick = {
                    viewModel.showTfaProviderDialog(show = true)
                }
            ) {
                Text(
                    text = stringResource(resource = Res.string.verify_other)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TfaProviderDialog(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    shadingContext: ShadingContext
) {
    val loginState by viewModel.uiState.collectAsState()
    val sheetUiState = rememberModalBottomSheetState()
    val sheetShape = ContinuousRoundedRectangle(topStart = 36.dp, topEnd = 36.dp)
    val isDark = uotanThemes.isDark
    val sheetOutline = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.22f else 0.42f),
            Color.White.copy(alpha = if (isDark) 0.08f else 0.14f),
            Color.Transparent
        )
    )

    if (loginState.overlay == LoginOverlay.SelectProviderSheet) {
        ModalBottomSheet(
            modifier = Modifier,
            onDismissRequest = { viewModel.showTfaProviderDialog(false) },
            sheetState = sheetUiState,
            containerColor = Color.Transparent,
            scrimColor = Color.Black.copy(alpha = if (isDark) 0.34f else 0.24f),
            dragHandle = null,
            contentWindowInsets = {
                WindowInsets(top = 360.dp, bottom = 0.dp)
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape = sheetShape)
                    .border(
                        width = if (isDark) 1.dp else 2.dp,
                        brush = sheetOutline,
                        shape = sheetShape
                    )
            ) {
                val contentShadingContext = rememberShadingContext()
                val scrollState = rememberLazyListState()
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .shading(
                            style = uotanShadingStyles.sheetShading(
                                context = shadingContext
                            ),
                            shape = sheetShape
                        )
                        .overScrollVertical()
                        .shadingSource(
                            context = contentShadingContext
                        ),
                    state = scrollState,
                    contentPadding = PaddingValues(top = 81.6.dp),
                    flingBehavior = rememberOverscrollFlingBehavior { scrollState },
                ) {
                    items(items = loginState.tfaInfo?.tfaProviders ?: listOf()) { provider ->
                        RichOption(
                            modifier = modifier,
                            title = provider,
                            onClick = {
                                viewModel.changeTotpProvider(
                                    provider = provider
                                )
                            },
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shading(
                            style = uotanShadingStyles.topBarShading(
                                context = contentShadingContext
                            ),
                            shape = sheetShape
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 9.dp)
                            .align(Alignment.CenterHorizontally)
                            .size(width = 68.dp, height = 3.6.dp)
                            .background(
                                color = uotanColors.onCardSecondary.copy(alpha = 0.16f),
                                shape = ContinuousRoundedRectangle(size = 99.dp)
                            )
                    )
                    Text(
                        modifier = Modifier
                            .height(height = 60.dp)
                            .align(Alignment.CenterHorizontally)
                            .wrapContentHeight(Alignment.CenterVertically),
                        text = "验证方式",
                        fontSize = 20.sp,
                        color = uotanColors.onBackgroundPrimary
                    )
                }
            }
        }
    }
}
