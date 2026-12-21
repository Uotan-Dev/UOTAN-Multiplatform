package com.gustate.uotan.uotan_multiplatform.startup.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import com.gustate.uotan.uotan_multiplatform.AppModeViewModel
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.agreement_notice
import uotan_multiplatform.composeapp.generated.resources.disclaimers
import uotan_multiplatform.composeapp.generated.resources.privacy_policy
import uotan_multiplatform.composeapp.generated.resources.user_agreement

@Composable
fun WelcomePage(
    modifier: Modifier = Modifier,
    viewModel: AppModeViewModel,
    navBackStack: NavBackStack<UotanNavDestination>
) {
    val shadingContext = rememberShadingContext()
    val agreement = buildAgreementText()
    Column(
        modifier = modifier
            .shadingSource(
                context = shadingContext
            ),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        UotanSlogan(
            modifier = Modifier.padding(top = 156.dp)
        )
        InitButton(
            modifier = Modifier.padding(bottom = 36.dp),
            navBackStack = navBackStack,
            viewModel = viewModel
        )
    }
    SelectModeDialog(
        viewModel = viewModel,
        shadingContext = shadingContext,
        agreement = agreement
    )
}

@Composable
private fun buildAgreementText(): AnnotatedString = buildAnnotatedString {
    val userAgreement = stringResource(resource = Res.string.user_agreement)
    val privacyPolicy = stringResource(resource = Res.string.privacy_policy)
    val disclaimer = stringResource(resource = Res.string.disclaimers)
    val agreementNotice = stringResource(
        resource = Res.string.agreement_notice,
        userAgreement, privacyPolicy, disclaimer
    )
    append(agreementNotice)
    @Composable
    fun addTag(tag: String, keyword: String) {
        val start = agreementNotice.indexOf(keyword)
        val end = start + keyword.length
        addStyle(
            style = SpanStyle(
                color = uotanColors.onFilledTonalButton,
                textDecoration = TextDecoration.Underline
            ),
            start = start,
            end = end
        )
        addStringAnnotation(tag, keyword, start, end)
    }
    addTag("user", userAgreement)
    addTag("privacy", privacyPolicy)
    addTag("disclaimer", disclaimer)
}