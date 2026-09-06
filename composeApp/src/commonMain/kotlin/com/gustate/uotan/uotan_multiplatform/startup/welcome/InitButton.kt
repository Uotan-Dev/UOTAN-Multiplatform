package com.gustate.uotan.uotan_multiplatform.startup.welcome

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.AppModeViewModel
import com.gustate.uotan.uotan_multiplatform.setting.model.SettingKey
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavDestination
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.gustate.uotan.uotan_multiplatform.ui.theme.buttonBasicTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledTonalButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.textButtonColors
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.first_login
import uotan_multiplatform.composeapp.generated.resources.first_register
import uotan_multiplatform.composeapp.generated.resources.no_login

@Composable
fun InitButton(
    modifier: Modifier,
    navController: NavController,
    viewModel: AppModeViewModel
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = ContinuousRoundedRectangle(16.dp),
            colors = filledButtonColors(),
            onClick = { openUrl(url = "${Utils.baseUrl}/register/") }
        ) {
            Text(
                text = stringResource(resource = Res.string.first_register),
                style = buttonBasicTextStyle()
            )
        }
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
                .height(height = 48.dp),
            shape = ContinuousRoundedRectangle(16.dp),
            colors = filledTonalButtonColors(),
            onClick = {
                navController.navigate(NavDestination.Login.route)
            }
        ) {
            Text(
                text = stringResource(resource = Res.string.first_login),
                style = buttonBasicTextStyle()
            )
        }
        Button(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 60.dp),
            shape = ContinuousRoundedRectangle(16.dp),
            colors = textButtonColors(),
            onClick = {
                viewModel.updateAppMode(appMode = SettingKey.AppMode.LOOK_FIRST)
                navController.navigate(NavDestination.Home.route)
            }
        ) {
            Text(text = stringResource(resource = Res.string.no_login))
        }
    }
}