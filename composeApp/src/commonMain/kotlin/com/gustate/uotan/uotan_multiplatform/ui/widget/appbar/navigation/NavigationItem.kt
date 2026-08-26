package com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.ios.IosNavigationItem
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.material.MaterialNavigationItem
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.uotan.UotanNavigationBarItem

@Composable
fun NavigationItem(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    icon: Painter,
    contentDestination: String,
    label: String,
    onClick: () -> Unit
) {
    when (uotanThemes.themeType) {
        ThemeType.Uotan -> {
            UotanNavigationBarItem(
                modifier = modifier,
                selected = selected,
                icon = icon,
                contentDestination = contentDestination,
                label = label,
                onClick = onClick
            )
        }
        ThemeType.Ios -> {
            IosNavigationItem(
                modifier = modifier,
                icon = icon,
                label = label,
                onClick = onClick
            )
        }
        ThemeType.Material -> {
            MaterialNavigationItem(
                modifier = modifier,
                selected = selected,
                icon = icon,
                contentDestination = contentDestination,
                label = label,
                onClick = onClick
            )
        }
    }
}