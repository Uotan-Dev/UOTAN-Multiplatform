package com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailItemDefaults
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.gustate.uotan.uotan_multiplatform.ui.widget.scaffold.NavigationSuiteType
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.rail.NavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.ios.IosNavigationItem
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.material.MaterialNavigationItem
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.uotan.UotanNavigationBarItem

/**
 * 按当前布局与主题分派导航项
 * 保证底栏与侧栏共享同一选中状态
 *
 */
@Composable
fun NavigationItem(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    navigationSuiteType: NavigationSuiteType = NavigationSuiteType.ShortNavigationBarCompact,
    icon: Painter,
    contentDestination: String,
    label: String,
    onClick: () -> Unit
) {
    val isRail = navigationSuiteType == NavigationSuiteType.WideNavigationRailCollapsed ||
        navigationSuiteType == NavigationSuiteType.WideNavigationRailExpanded
    if (isRail) {
        if (uotanThemes.themeType == ThemeType.Material) {
            WideNavigationRailItem(
                modifier = modifier,
                railExpanded = navigationSuiteType == NavigationSuiteType.WideNavigationRailExpanded,
                selected = selected,
                onClick = onClick,
                icon = {
                    Icon(
                        modifier = Modifier.size(size = 24.dp),
                        painter = icon,
                        contentDescription = null
                    )
                },
                label = { Text(text = label) },
                colors = WideNavigationRailItemDefaults.colors(
                    selectedIconColor = uotanColors.onFilledTonalButton,
                    selectedTextColorTopIconPosition = uotanColors.onBackgroundPrimary,
                    selectedTextColorStartIconPosition = uotanColors.onBackgroundPrimary,
                    selectedIndicatorColor = uotanColors.filledTonalButton,
                    unselectedIconColor = uotanColors.onBackgroundSecondary,
                    unselectedTextColor = uotanColors.onBackgroundSecondary
                )
            )
        } else {
            NavigationRailItem(
                modifier = modifier,
                painter = icon,
                label = label,
                selected = selected,
                onClick = onClick
            )
        }
        return
    }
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