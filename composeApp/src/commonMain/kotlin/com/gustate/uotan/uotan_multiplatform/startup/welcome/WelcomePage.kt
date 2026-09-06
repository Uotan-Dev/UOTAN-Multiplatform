package com.gustate.uotan.uotan_multiplatform.startup.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.AppModeViewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.agreement_notice
import uotan_multiplatform.composeapp.generated.resources.disclaimers
import uotan_multiplatform.composeapp.generated.resources.privacy_policy
import uotan_multiplatform.composeapp.generated.resources.user_agreement

/** 欢迎页延续旧版上下分区，并在窄窗口可滚动、宽屏限制内容宽度。 */
@Composable
fun WelcomePage(
    modifier: Modifier = Modifier,
    viewModel: AppModeViewModel,
    navController: NavController,
    hazeState: HazeState,
) {
    val agreement = buildAgreementText()
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val contentWidth = if (maxWidth >= 600.dp) 560.dp else maxWidth
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = contentWidth)
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(state = rememberScrollState())
                .padding(top = 96.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(space = 96.dp),
        ) {
            UotanSlogan(modifier = Modifier)
            InitButton(
                modifier = Modifier,
                navController = navController,
                viewModel = viewModel,
            )
        }
    }
    SelectModeDialog(
        viewModel = viewModel,
        hazeState = hazeState,
        agreement = agreement,
    )
}

/** 构建首次启动协议文字，链接注解由 SelectModeDialog 映射到官方原文。 */
@Composable
private fun buildAgreementText(): AnnotatedString = buildAnnotatedString {
    val userAgreement = stringResource(resource = Res.string.user_agreement)
    val privacyPolicy = stringResource(resource = Res.string.privacy_policy)
    val disclaimer = stringResource(resource = Res.string.disclaimers)
    val agreementNotice = stringResource(
        resource = Res.string.agreement_notice,
        userAgreement,
        privacyPolicy,
        disclaimer,
    )
    append(agreementNotice)

    fun addTag(tag: String, keyword: String) {
        val start = agreementNotice.indexOf(keyword)
        if (start < 0) return
        val end = start + keyword.length
        addStyle(
            style = SpanStyle(
                color = uotanColors.onFilledTonalButton,
                textDecoration = TextDecoration.Underline,
            ),
            start = start,
            end = end,
        )
        addStringAnnotation(tag = tag, annotation = keyword, start = start, end = end)
    }
    addTag(tag = "user", keyword = userAgreement)
    addTag(tag = "privacy", keyword = privacyPolicy)
    addTag(tag = "disclaimer", keyword = disclaimer)
}
