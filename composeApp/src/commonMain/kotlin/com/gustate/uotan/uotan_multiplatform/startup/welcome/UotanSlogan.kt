package com.gustate.uotan.uotan_multiplatform.startup.welcome

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.TypewriterText
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.welcome
import uotan_multiplatform.composeapp.generated.resources.welcome_describe

@Composable
fun UotanSlogan(
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        TypewriterText(
            text = stringResource(resource = Res.string.welcome),
            style = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.W500),
            color = uotanColors.onBackgroundPrimary,
            duration = 4000,
            cursorColor = uotanColors.onFilledTonalButton
        )
        TypewriterText(
            modifier = Modifier.padding(top = 5.dp),
            text = stringResource(resource = Res.string.welcome_describe),
            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.W400),
            color = uotanColors.onBackgroundSecondary,
            duration = 4000,
            cursorColor = uotanColors.onFilledTonalButton
        )
    }
}