package com.gustate.uotan.uotan_multiplatform.startup.login

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginOverlay
import com.gustate.uotan.uotan_multiplatform.ui.theme.buttonBasicTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.describeTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.optionDescriptionTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.optionTitleTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.textButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.UotanLogo
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.rememberOverscrollFlingBehavior
import com.gustate.uotan.uotan_multiplatform.ui.widget.sheet.UotanModalBottomSheet
import com.gustate.uotan.uotan_multiplatform.ui.widget.sheet.rememberUotanSheetState
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.Input
import com.kyant.capsule.ContinuousRoundedRectangle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.backup_code
import uotan_multiplatform.composeapp.generated.resources.check
import uotan_multiplatform.composeapp.generated.resources.error
import uotan_multiplatform.composeapp.generated.resources.mine_icon_authentication
import uotan_multiplatform.composeapp.generated.resources.nav_ic_message
import uotan_multiplatform.composeapp.generated.resources.next
import uotan_multiplatform.composeapp.generated.resources.one_time_code
import uotan_multiplatform.composeapp.generated.resources.setting_icon_privacy
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_backup_desc
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_backup_title
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_current
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_email_desc
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_email_title
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_totp_desc
import uotan_multiplatform.composeapp.generated.resources.tfa_provider_totp_title
import uotan_multiplatform.composeapp.generated.resources.tfa_select_method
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

/**
 * 两步验证方式选择弹窗
 * 基于 [UotanModalBottomSheet] 展示当前账号可用的两步验证方式列表, 含本地化标题、说明、图标及选中态
 * @param modifier 作用于底部弹窗的修饰符
 * @param viewModel 登录状态管理 [LoginViewModel]
 * @param shadingContext 两步验证页面的光影采样上下文
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TfaProviderDialog(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    shadingContext: ShadingContext
) {
    val loginState by viewModel.uiState.collectAsState()
    if (loginState.overlay != LoginOverlay.SelectProviderSheet) return

    val sheetUiState = rememberUotanSheetState()
    val coroutineScope = rememberCoroutineScope()
    val providers = loginState.tfaInfo?.tfaProviders.orEmpty()
    val navBottomPadding = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()

    UotanModalBottomSheet(
        modifier = modifier,
        onDismissRequest = { viewModel.showTfaProviderDialog(show = false) },
        shadingContext = shadingContext,
        title = stringResource(resource = Res.string.tfa_select_method),
        sheetState = sheetUiState,
        heightFraction = 0.56f
    ) { contentShadingContext, topPadding ->
        val scrollState = rememberLazyListState()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .overScrollVertical()
                .shadingSource(
                    context = contentShadingContext,
                    zIndex = 1f
                ),
            state = scrollState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topPadding + 8.dp,
                bottom = navBottomPadding + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(space = 10.dp),
            flingBehavior = rememberOverscrollFlingBehavior { scrollState }
        ) {
            items(
                items = providers,
                key = { it }
            ) { provider ->
                val isSelected = provider == loginState.tfaProvider
                TfaProviderOptionCard(
                    provider = provider,
                    isSelected = isSelected,
                    onClick = {
                        viewModel.changeTotpProvider(provider = provider)
                        coroutineScope.launch {
                            sheetUiState.hide()
                            viewModel.showTfaProviderDialog(show = false)
                        }
                    }
                )
            }
        }
    }
}

/**
 * 单个两步验证方式选项卡片
 * @param provider 验证方式标识 (如 totp、email、backup)
 * @param isSelected 是否为当前正在使用的验证方式
 * @param onClick 点击选择回调
 */
@Composable
private fun TfaProviderOptionCard(
    provider: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val itemShape = ContinuousRoundedRectangle(size = 20.dp)
    val (title, description, iconRes) = resolveTfaProviderDisplay(provider = provider)
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            uotanColors.filledButton.copy(alpha = 0.14f)
        } else {
            uotanColors.card.copy(alpha = 0.72f)
        }
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            uotanColors.filledButton.copy(alpha = 0.55f)
        } else {
            uotanColors.onCardSecondary.copy(alpha = 0.08f)
        }
    )
    val iconContainerColor by animateColorAsState(
        targetValue = if (isSelected) {
            uotanColors.filledButton
        } else {
            uotanColors.elevatedButton
        }
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) {
            uotanColors.onFilledButton
        } else {
            uotanColors.onBackgroundPrimary
        }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = itemShape)
            .background(color = containerColor, shape = itemShape)
            .border(width = 1.dp, color = borderColor, shape = itemShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(space = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(size = 42.dp)
                .clip(shape = ContinuousRoundedRectangle(size = 14.dp))
                .background(color = iconContainerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(size = 22.dp),
                painter = painterResource(resource = iconRes),
                contentDescription = null,
                tint = iconTint
            )
        }
        Column(
            modifier = Modifier.weight(weight = 1f),
            verticalArrangement = Arrangement.spacedBy(space = 3.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = optionTitleTextStyle().copy(fontSize = 16.sp)
                )
                if (isSelected) {
                    Text(
                        modifier = Modifier
                            .background(
                                color = uotanColors.filledButton.copy(alpha = 0.16f),
                                shape = ContinuousRoundedRectangle(size = 99.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        text = stringResource(resource = Res.string.tfa_provider_current),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = uotanColors.filledButton
                    )
                }
            }
            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    style = optionDescriptionTextStyle().copy(fontSize = 13.sp)
                )
            }
        }
        if (isSelected) {
            Icon(
                modifier = Modifier.size(size = 20.dp),
                painter = painterResource(resource = Res.drawable.check),
                contentDescription = null,
                tint = uotanColors.filledButton
            )
        }
    }
}

/**
 * 解析两步验证方式标识对应的本地化标题、简介与图标资源
 * @param provider 验证方式标识字符串
 * @return 三元组 (标题、简介、图标资源)
 */
@Composable
private fun resolveTfaProviderDisplay(
    provider: String
): Triple<String, String, DrawableResource> = when (provider) {
    "totp" -> Triple(
        first = stringResource(resource = Res.string.tfa_provider_totp_title),
        second = stringResource(resource = Res.string.tfa_provider_totp_desc),
        third = Res.drawable.mine_icon_authentication
    )
    "email" -> Triple(
        first = stringResource(resource = Res.string.tfa_provider_email_title),
        second = stringResource(resource = Res.string.tfa_provider_email_desc),
        third = Res.drawable.nav_ic_message
    )
    "backup" -> Triple(
        first = stringResource(resource = Res.string.tfa_provider_backup_title),
        second = stringResource(resource = Res.string.tfa_provider_backup_desc),
        third = Res.drawable.setting_icon_privacy
    )
    else -> Triple(
        first = provider,
        second = "",
        third = Res.drawable.mine_icon_authentication
    )
}
