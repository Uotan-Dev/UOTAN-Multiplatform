package com.gustate.uotan.uotan_multiplatform.main.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.glass.LiquidGlassRow
import com.kyant.backdrop.Backdrop
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.home_new_post
import uotan_multiplatform.composeapp.generated.resources.search
import uotan_multiplatform.composeapp.generated.resources.search_all
import uotan_multiplatform.composeapp.generated.resources.search_bar_icon

@Composable
fun HomeTaskBar(
    modifier: Modifier = Modifier,
    backdrop: Backdrop,
    onSearchBoxClick: () -> Unit,
    onPostButtonClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(48.dp),
    ) {
        SearchBox(
            modifier = Modifier
                .padding(end = 6.dp)
                .weight(1f)
                .fillMaxHeight(),
            backdrop = backdrop,
            onClick = onSearchBoxClick
        )
        PostButton(
            modifier = Modifier
                .width(48.dp)
                .fillMaxHeight(),
            backdrop = backdrop,
            onClick = onPostButtonClick
        )
    }
}

@Composable
fun PostButton(
    modifier: Modifier = Modifier,
    backdrop: Backdrop,
    onClick: () -> Unit
) {
    LiquidGlassRow(
        modifier = modifier,
        backdrop = backdrop,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        onClick = onClick,
    ) {
        Icon(
            modifier = Modifier,
            painter = painterResource(resource = Res.drawable.home_new_post),
            contentDescription = stringResource(resource = Res.string.search),
            tint = uotanColors.filledButton
        )
    }
}

@Composable
fun SearchBox(
    modifier: Modifier = Modifier,
    backdrop: Backdrop,
    onClick: () -> Unit,
) {
    LiquidGlassRow(
        modifier = modifier,
        backdrop = backdrop,
        verticalAlignment = Alignment.CenterVertically,
        onClick = onClick
    ) {
        Icon(
            modifier = Modifier
                .padding(start = 18.dp),
            painter = painterResource(resource = Res.drawable.search_bar_icon),
            contentDescription = stringResource(resource = Res.string.search),
            tint = uotanColors.onCardPrimary
        )
        Text(
            modifier = Modifier
                .padding(start = 12.dp)
                .weight(weight = 1f),
            text = stringResource(resource = Res.string.search_all),
            color = uotanColors.onCardSecondary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}