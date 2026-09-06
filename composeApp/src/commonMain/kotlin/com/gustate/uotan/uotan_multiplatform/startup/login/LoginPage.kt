package com.gustate.uotan.uotan_multiplatform.startup.login

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginEffect
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginOverlay
import com.gustate.uotan.uotan_multiplatform.startup.login.model.LoginUiState
import com.gustate.uotan.uotan_multiplatform.ui.theme.buttonBasicTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.describeTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.Input
import com.gustate.uotan.uotan_multiplatform.ui.widget.RoundedCheckBox
import com.gustate.uotan.uotan_multiplatform.ui.widget.UotanLogo
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.BaseDialog
import com.gustate.uotan.uotan_multiplatform.ui.widget.dialog.DialogButtonConfig
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.pwKeyboardOptions
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavDestination
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.agreement_text
import uotan_multiplatform.composeapp.generated.resources.allow_arguments
import uotan_multiplatform.composeapp.generated.resources.disclaimers
import uotan_multiplatform.composeapp.generated.resources.input_icon_visibility
import uotan_multiplatform.composeapp.generated.resources.input_icon_visibility_off
import uotan_multiplatform.composeapp.generated.resources.login
import uotan_multiplatform.composeapp.generated.resources.password
import uotan_multiplatform.composeapp.generated.resources.please_press_password
import uotan_multiplatform.composeapp.generated.resources.please_press_username
import uotan_multiplatform.composeapp.generated.resources.please_press_username_password
import uotan_multiplatform.composeapp.generated.resources.privacy_policy
import uotan_multiplatform.composeapp.generated.resources.retry
import uotan_multiplatform.composeapp.generated.resources.service_agreement
import uotan_multiplatform.composeapp.generated.resources.user_agreement
import uotan_multiplatform.composeapp.generated.resources.username_or_email

@Composable
fun LoginPage(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    navController: NavController,
    hazeState: HazeState
) {
    val loginState by viewModel.uiState.collectAsState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val contentWidth = if (maxWidth >= 600.dp) 560.dp else maxWidth
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = contentWidth)
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(state = rememberScrollState())
                .padding(top = 72.dp, bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            UotanLogo(
                modifier = Modifier.padding(bottom = 52.dp),
                height = 22.dp,
            )
            LoginForm(
                navController = navController,
                onLoginClick = { account, password -> viewModel.login(account, password) },
            )
        }
    }
    HandleLoginUiState(uiState = loginState)
    HandleLoginEffect(
        viewModel = viewModel,
        navController = navController
    )

    LoginOverlayHost(
        uiState = loginState,
        hazeState = hazeState,
        onDismiss = {
            viewModel.clearFailure()
        },
    )
}

@Composable
fun LoginForm(
    navController: NavController,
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
                                            navController = navController,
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
 * @param navController 导航控制器
 * @param annotation 超链接文本
 */
private fun openPolicyPage(
    navController: NavController,
    annotation: AnnotatedString.Range<String>
) {
    when (annotation.tag) {
        // 服务协议
        "service" ->
            navController.navigate(
                route = NavDestination.Privacy(type = "service_agreement")
            )
        // 隐私政策
        "privacy" ->
            navController.navigate(
                route = NavDestination.Privacy(type = "privacy_policy")
            )
        // 用户协议
        "user" ->
            navController.navigate(
                route = NavDestination.Privacy(type = "user_agreement")
            )
        // 免责声明
        "disclaimer" ->
            navController.navigate(
                route = NavDestination.Privacy(type = "disclaimers")
            )
    }
}

/**
 * 处理登录状态
 * @param uiState 登录界面状态
 * @param hazeState 模糊云雾状态
 */
@Composable
fun HandleLoginUiState(uiState: LoginUiState) {
    if (uiState.loading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun LoginOverlayHost(
    uiState: LoginUiState,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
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
                        text = stringResource(resource = Res.string.retry),
                        onClick = onDismiss,
                    ),
                ),
                hazeState = hazeState,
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
 * @param navController 导航控制器
 */
@Composable
fun HandleLoginEffect(
    viewModel: LoginViewModel,
    navController: NavController
) {
    LaunchedEffect(key1 = Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LoginEffect.NavigateToHome -> {
                    navController.navigate(route = NavDestination.Home.route) {
                        popUpTo(route = NavDestination.Welcome.route) { inclusive = true }
                    }
                }
                is LoginEffect.NavigateToTwoStep -> {
                    navController.navigate(route = NavDestination.LoginTwoStep.route)
                }
            }
        }
    }
}