package com.gustate.uotan.uotan_multiplatform.startup.login

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.setting.policy.PrivacyType
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginEffect
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginOverlay
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginUiState
import com.gustate.uotan.uotan_multiplatform.ui.theme.buttonBasicTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.describeTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.dialogButtonPrimaryColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.dialogButtonSecondaryColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.Input
import com.gustate.uotan.uotan_multiplatform.ui.widget.RoundedCheckBox
import com.gustate.uotan.uotan_multiplatform.ui.widget.UotanLogo
import com.gustate.uotan.uotan_multiplatform.ui.widget.button.RoundedIconButton
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.BaseDialog
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.DialogButtonConfig
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.pwKeyboardOptions
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.gustate.uotan.uotan_multiplatform.utils.nav.replaceRoot
import com.gustate.uotan.uotan_multiplatform.utils.toClipEntry
import com.kyant.capsule.ContinuousRoundedRectangle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.agreement_text
import uotan_multiplatform.composeapp.generated.resources.allow_arguments
import uotan_multiplatform.composeapp.generated.resources.copy
import uotan_multiplatform.composeapp.generated.resources.disclaimers
import uotan_multiplatform.composeapp.generated.resources.input_icon_visibility
import uotan_multiplatform.composeapp.generated.resources.input_icon_visibility_off
import uotan_multiplatform.composeapp.generated.resources.login
import uotan_multiplatform.composeapp.generated.resources.login_icon_qq
import uotan_multiplatform.composeapp.generated.resources.login_icon_weibo
import uotan_multiplatform.composeapp.generated.resources.login_icon_xiaomi
import uotan_multiplatform.composeapp.generated.resources.login_successful
import uotan_multiplatform.composeapp.generated.resources.ok
import uotan_multiplatform.composeapp.generated.resources.password
import uotan_multiplatform.composeapp.generated.resources.please_press_password
import uotan_multiplatform.composeapp.generated.resources.please_press_username
import uotan_multiplatform.composeapp.generated.resources.please_press_username_password
import uotan_multiplatform.composeapp.generated.resources.privacy_policy
import uotan_multiplatform.composeapp.generated.resources.service_agreement
import uotan_multiplatform.composeapp.generated.resources.third_party_login
import uotan_multiplatform.composeapp.generated.resources.two_step_hint_totp
import uotan_multiplatform.composeapp.generated.resources.two_step_snackbar
import uotan_multiplatform.composeapp.generated.resources.user_agreement
import uotan_multiplatform.composeapp.generated.resources.username_or_email

@Composable
fun LoginPage(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    navBackStack: UotanNavBackStack
) {
    val loginState by viewModel.uiState.collectAsState()
    val shadingContext = rememberShadingContext()

    Column(
        modifier = modifier
            .shadingSource(
                context = shadingContext,
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.height(60.dp)) {

        }
        UotanLogo(
            modifier = Modifier
                .padding(
                    top = 48.dp,
                    bottom = 60.dp
                ),
            height = 22.dp
        )
        LoginForm(
            navBackStack = navBackStack,
            onLoginClick = { account, password ->
                viewModel.login(account, password)
            }
        )
    }
    HandleLoginUiState(
        uiState = loginState
    )
    HandleLoginEffect(
        viewModel = viewModel,
        navBackStack = navBackStack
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
fun LoginForm(
    navBackStack: UotanNavBackStack,
    onLoginClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var account by remember { mutableStateOf(value = "") }
    var password by remember { mutableStateOf(value = "") }
    var isShowPassword by remember { mutableStateOf(value = false) }
    var isAgree by remember { mutableStateOf(value = false) }

    val prsUsrPwdMessage = stringResource(resource = Res.string.please_press_username_password)
    val prsUsrMessage = stringResource(resource = Res.string.please_press_username)
    val prsPwdMessage = stringResource(resource = Res.string.please_press_password)
    val plzAgreeMessage = stringResource(resource = Res.string.allow_arguments)

    Column(
        modifier = modifier
            .verticalScroll(state = rememberScrollState())
            .fillMaxWidth()
            .padding(horizontal = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Input(
            value = account,
            modifier = Modifier,
            hint = stringResource(resource = Res.string.username_or_email),
            contentMargin = 18.dp,
            onValueChange = {
                account = it
            }
        )
        Spacer(
            modifier = Modifier
                .height(height = 20.dp)
        )
        Input(
            value = password,
            modifier = Modifier,
            hint = stringResource(resource = Res.string.password),
            endIcon = painterResource(
                resource =
                    if (isShowPassword) Res.drawable.input_icon_visibility
                    else Res.drawable.input_icon_visibility_off
            ),
            onEndIconClick = { isShowPassword = !isShowPassword },
            contentMargin = 18.dp,
            keyboardOptions = pwKeyboardOptions(),
            visualTransformation =
                if (isShowPassword) VisualTransformation.None
                else PasswordVisualTransformation(),
            onValueChange = {
                password = it
            }
        )
        Spacer(modifier = Modifier.height(40.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundedCheckBox(
                checked = isAgree,
                onCheckedChange = {
                    isAgree = it
                }
            )
            val annotatedText = buildAnnotatedString {
                val serviceAgreement = stringResource(resource = Res.string.service_agreement)
                val privacyPolicy = stringResource(resource = Res.string.privacy_policy)
                val userAgreement = stringResource(resource = Res.string.user_agreement)
                val disclaimer = stringResource(resource = Res.string.disclaimers)

                val fullText = stringResource(
                    Res.string.agreement_text,
                    serviceAgreement,
                    privacyPolicy,
                    userAgreement,
                    disclaimer
                )
                append(fullText)

                @Composable
                fun addTag(tag: String, keyword: String) {
                    val start = fullText.indexOf(keyword)
                    val end = start + keyword.length
                    addStyle(
                        style = SpanStyle(
                            color = uotanColors.onFilledTonalButton, // 使用主题色
                            textDecoration = TextDecoration.Underline  // 添加下划线
                        ),
                        start = start,
                        end = end
                    )
                    addStringAnnotation(
                        tag = tag,
                        annotation = keyword,
                        start = start,
                        end = end
                    )
                }

                addTag(tag = "service", keyword = serviceAgreement)
                addTag(tag = "privacy", keyword = privacyPolicy)
                addTag(tag = "user", keyword = userAgreement)
                addTag(tag = "disclaimer", keyword = disclaimer)
            }
            var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
            Text(
                text = annotatedText,
                color = uotanColors.onBackgroundPrimary,
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                onTextLayout = { layoutResult = it },
                modifier = Modifier
                    .pointerInput(key1 = Unit) {
                        detectTapGestures { offset ->
                            layoutResult?.let { layout ->
                                val position = layout.getOffsetForPosition(offset)
                                annotatedText.getStringAnnotations(position, position)
                                    .firstOrNull()?.let { annotation ->
                                        openPolicyPage(
                                            navBackStack = navBackStack,
                                            annotation = annotation
                                        )
                                    }
                            }
                        }
                    }
                    .padding(start = 6.dp)

            )
        }
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 36.dp)
                .height(48.dp),
            shape = ContinuousRoundedRectangle(16.dp),
            colors = filledButtonColors(),
            onClick = {
                handleLogin(
                    account = account,
                    password = password,
                    isAgree = isAgree,
                    prsUsrPwdMessage = prsUsrPwdMessage,
                    prsUsrMessage = prsUsrMessage,
                    prsPwdMessage = prsPwdMessage,
                    plzAgreeMessage = plzAgreeMessage,
                    onLoginClick = onLoginClick
                )
            }
        ) {
            Text(
                text = stringResource(resource = Res.string.login),
                style = buttonBasicTextStyle()
            )
        }
        Row(modifier = Modifier.padding(top = 84.dp)) {
            RoundedIconButton(
                modifier = Modifier.padding(horizontal = 8.dp),
                painter = painterResource(resource = Res.drawable.login_icon_qq),
                onClick = {
                    if (!isAgree) {
                        //showToast(context, R.string.allow_arguments)
                        return@RoundedIconButton
                    }
                    //navController.navigate(NavSealed.QQLogin.route)
                }
            )
            RoundedIconButton(
                modifier = Modifier.padding(horizontal = 8.dp),
                painter = painterResource(resource = Res.drawable.login_icon_xiaomi),
                onClick = {
                    if (!isAgree) {
                        //showToast(context, R.string.allow_arguments)
                        return@RoundedIconButton
                    }
                    //navController.navigate(NavSealed.XiaomiLogin.route)
                }
            )
            RoundedIconButton(
                modifier = Modifier.padding(horizontal = 8.dp),
                painter = painterResource(resource = Res.drawable.login_icon_weibo),
                onClick = {
                    if (!isAgree) {
                        //showToast(context, R.string.allow_arguments)
                        return@RoundedIconButton
                    }
                    //navController.navigate(NavSealed.WeiboLogin.route)
                }
            )
        }
        Text(
            text = stringResource(resource = Res.string.third_party_login),
            modifier = Modifier
                .padding(top = 12.dp),
            style = describeTextStyle()
        )
    }
}

/**
 * 处理登录操作
 * @param account 账户名/邮箱
 * @param password 密码
 * @param isAgree 是否同意一系列文档
 * @param prsUsrPwdMessage 请输入用户名和密码提示
 * @param prsUsrMessage 请输入用户名提示
 * @param prsPwdMessage  请输入密码提示
 * @param plzAgreeMessage 请同意一系列文档提示
 * @param onLoginClick 登录回调
 */
private fun handleLogin(
    account: String,
    password: String,
    isAgree: Boolean,
    prsUsrPwdMessage: String,
    prsUsrMessage: String,
    prsPwdMessage: String,
    plzAgreeMessage: String,
    onLoginClick: (String, String) -> Unit
) {
    when {
        // 账户名和密码都没输入
        account.isEmpty() && password.isEmpty() ->
            SnackbarManager.show(message = prsUsrPwdMessage)
        // 仅仅没输入账户名
        account.isEmpty() ->
            SnackbarManager.show(message = prsUsrMessage)
        // 仅仅没输入密码
        password.isEmpty() ->
            SnackbarManager.show(message = prsPwdMessage)
        // 没同意一系列协议
        !isAgree ->
            SnackbarManager.show(message = plzAgreeMessage)
        // 都办了执行登录操作
        else -> onLoginClick(account, password)
    }
}

/**
 * 打开一些文档页面
 * @param navBackStack 应用返回栈
 * @param annotation 超链接文本
 */
private fun openPolicyPage(
    navBackStack: UotanNavBackStack,
    annotation: AnnotatedString.Range<String>
) {
    navBackStack.addSingleTop(
        destination = UotanNavDestination.Privacy(
            type = when (annotation.tag) {
                // 服务协议
                "service" -> PrivacyType.SERVICE_AGREEMENT
                // 隐私政策
                "privacy" -> PrivacyType.PRIVACY_POLICY
                // 用户协议
                "user" -> PrivacyType.USER_AGREEMENT
                // 免责声明
                "disclaimer" -> PrivacyType.DISCLAIMERS
                // TODO(写报错)
                else -> PrivacyType.PRIVACY_POLICY
            }
        )
    )

}

/**
 * 处理登录状态
 * @param uiState 登录界面状态
 */
@Composable
fun HandleLoginUiState(
    uiState: LoginUiState
) {
    if (uiState.loading)
        SnackbarManager.show(message = "加载中")
}

@Composable
fun LoginOverlayHost(
    uiState: LoginUiState,
    shadingContext: ShadingContext,
    onDismiss: () -> Unit
) {

    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    when (val overlay = uiState.overlay) {
        // 没有弹窗
        null -> Unit

        // 业务阻断型错误 → 本层 Dialog
        is LoginOverlay.LoginFailureDialog -> {
            val message = overlay.errorCode.toErrorMessage()
            BaseDialog(
                title = stringResource(message.title),
                description = stringResource(message.description),
                buttons = listOf(
                    DialogButtonConfig(
                        text = stringResource(resource = Res.string.copy),
                        colors = dialogButtonSecondaryColors(),
                        onClick = {
                            scope.launch {
                                clipboard.setClipEntry(overlay.errorCode.toClipEntry())
                            }
                            onDismiss()
                        }
                    ),
                    DialogButtonConfig(
                        text = stringResource(resource = Res.string.ok),
                        colors = dialogButtonPrimaryColors(),
                        onClick = onDismiss
                    )
                ),
                shadingContext = shadingContext,
                onDismissRequest = onDismiss,
            )
        }

        // Sheet 只有两步验证页会渲染，放 TwoStepPage 自己的 when 里
        LoginOverlay.SelectProviderSheet -> Unit
    }
}

/**
 * 处理登录情况
 * @param viewModel 登录 ViewModel
 * @param navBackStack 应用返回栈
 */
@Composable
fun HandleLoginEffect(
    viewModel: LoginViewModel,
    navBackStack: UotanNavBackStack
) {
    LaunchedEffect(key1 = Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LoginEffect.NavigateToHome -> {
                    SnackbarManager.show(
                        message = getString(
                            resource = Res.string.login_successful
                        )
                    )
                    navBackStack.replaceRoot(
                        destination = UotanNavDestination.Home
                    )
                }
                is LoginEffect.NavigateToTwoStep -> {
                    SnackbarManager.show(
                        message = getString(
                            resource = Res.string.two_step_snackbar
                        )
                    )
                    navBackStack.addSingleTop(
                        destination = UotanNavDestination.LoginTwoStep
                    )
                }
            }
        }
    }
}