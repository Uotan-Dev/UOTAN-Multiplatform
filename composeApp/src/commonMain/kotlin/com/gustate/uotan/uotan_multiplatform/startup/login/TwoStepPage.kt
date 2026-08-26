package com.gustate.uotan.uotan_multiplatform.startup.login

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.ui.theme.buttonBasicTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.textButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.UotanLogo
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.Input
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.auth_app_unavailable
import uotan_multiplatform.composeapp.generated.resources.backup_code
import uotan_multiplatform.composeapp.generated.resources.continue_auth_app
import uotan_multiplatform.composeapp.generated.resources.error
import uotan_multiplatform.composeapp.generated.resources.next
import uotan_multiplatform.composeapp.generated.resources.one_time_code
import uotan_multiplatform.composeapp.generated.resources.two_step_hint_backup
import uotan_multiplatform.composeapp.generated.resources.two_step_hint_email
import uotan_multiplatform.composeapp.generated.resources.two_step_hint_totp

@Composable
fun TwoStepPage(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    navController: NavController,
    hazeState: HazeState
) {
    val loginState by viewModel.uiState.collectAsState()
    val provider = loginState.twoFactor?.tfaProvider
        /*BaseDialog(
            title = "Two-Factor",
            description = stringResource(resource = Res.string.intent_error_dialog),
            hazeState = hazeState
        )*/

    Column(
        modifier = modifier,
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
            )
        )
        TwoStepForm(
            viewModel = viewModel,
            onNextClick = { code ->
                viewModel.submitTwoFactorCode(code = code)
            }
        )
    }
    HandleLoginUiState(
        uiState = loginState,
        hazeState = hazeState
    )
    HandleLoginEffect(
        viewModel = viewModel,
        navController = navController
    )
}

@Composable
fun TwoStepForm(
    viewModel: LoginViewModel,
    onNextClick: (code: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val loginState by viewModel.uiState.collectAsState()
    val provider = loginState.twoFactor?.tfaProvider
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
                    if (provider == "backup")Res.string.backup_code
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
        if (provider == "totp" || provider == "backup") {
            Button(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 18.dp),
                shape = ContinuousRoundedRectangle(size = 16.dp),
                colors = textButtonColors(),
                onClick = {
                    viewModel.changeTotpProvider()
                }
            ) {
                Text(
                    text = stringResource(
                        resource =
                            when (provider) {
                                "totp" -> Res.string.auth_app_unavailable
                                "backup" -> Res.string.continue_auth_app
                                else -> Res.string.error
                            }
                    )
                )
            }
        }
    }
}