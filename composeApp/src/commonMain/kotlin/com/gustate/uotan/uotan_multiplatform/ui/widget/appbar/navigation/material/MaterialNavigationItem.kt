package com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.material

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationItemColors
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors

@Composable
fun MaterialNavigationItem(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    icon: Painter,
    contentDestination: String,
    label: String,
    onClick: () -> Unit
) {
    ShortNavigationBarItem(
        modifier = modifier,
        selected = selected,
        onClick = onClick,
        colors = NavigationItemColors(
            selectedIconColor = uotanColors.onFilledTonalButton,
            selectedTextColor = uotanColors.onBackgroundPrimary,
            selectedIndicatorColor = uotanColors.filledTonalButton,
            unselectedIconColor = uotanColors.onBackgroundSecondary,
            unselectedTextColor = uotanColors.onBackgroundSecondary,
            disabledIconColor = uotanColors.onBackgroundSecondary,
            disabledTextColor = uotanColors.onBackgroundSecondary
        ),
        icon = {
            Icon(
                painter = icon,
                contentDescription = contentDestination
            )
        },
        label = {
            Text(
                text = label
            )
        }
    )
}