package com.gustate.uotan.uotan_multiplatform.ui.widget

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.app_name
import uotan_multiplatform.composeapp.generated.resources.uotan_tan_logo
import uotan_multiplatform.composeapp.generated.resources.uotan_uo_logo

@Composable
fun UotanLogo(
    modifier: Modifier = Modifier,
    height: Dp = 24.dp,
) {
    val progress = height / 20.83.dp
    val gap = progress * 3.dp
    Row(
        modifier = modifier
            .height(height = height)
    ) {
        Image(
            painter = painterResource(resource = Res.drawable.uotan_uo_logo),
            contentDescription = stringResource(resource = Res.string.app_name),
            modifier = Modifier
                .fillMaxHeight(),
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.tint(color = uotanColors.filledButton)
        )
        Spacer(
            modifier = Modifier
                .width(width = gap)
        )
        Image(
            painter = painterResource(resource = Res.drawable.uotan_tan_logo),
            contentDescription = stringResource(resource = Res.string.app_name),
            modifier = Modifier
                .fillMaxHeight(),
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.tint(color = uotanColors.onBackgroundPrimary)
        )
    }
}