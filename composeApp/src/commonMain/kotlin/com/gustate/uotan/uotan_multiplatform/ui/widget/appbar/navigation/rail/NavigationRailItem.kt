package com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.rail

import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.rail.NavigationRailItemColors.Companion.defaultNavigationRailItemColors
import com.kyant.capsule.ContinuousRoundedRectangle

/** 绘制可选择的 sidebar 导航项，独立处理文字与图标颜色并提供键盘和辅助功能语义 */
@Composable
fun NavigationRailItem(
    painter: Painter,
    label: String,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    cornerRadius: Dp = CornerRadius,
    itemColors: NavigationRailItemColors = defaultNavigationRailItemColors()
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) itemColors.selectedBackgroundColor
            else itemColors.unselectedBackgroundColor,
        label = "SidebarItemBackground"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) itemColors.selectedIconColor else itemColors.unselectedIconColor,
        label = "SidebarItemIcon"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) itemColors.selectedTextColor else itemColors.unselectedTextColor,
        label = "SidebarItemText"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape = ContinuousRoundedRectangle(size = cornerRadius))
            .background(color = backgroundColor)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Tab,
                onClick = onClick
            )
            .heightIn(min = 48.dp)
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier
                .size(size = 28.dp),
            painter = painter,
            contentDescription = null,
            tint = if (enabled) iconColor else iconColor.copy(alpha = 0.38f)
        )
        Spacer(
            modifier = Modifier
                .width(12.dp)
        )
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) textColor else textColor.copy(alpha = 0.38f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 表示导航项组件中各个元素所使用的颜色
 * @param selectedBackgroundColor 选中状态下导航项背景颜色
 * @param selectedIconColor 选中状态下导航项图标颜色
 * @param selectedTextColor 选中状态下导航项标签颜色
 * @param unselectedBackgroundColor 非选中状态下导航项背景颜色
 * @param unselectedIconColor 非选中状态下导航项图标颜色
 * @param unselectedTextColor 非选中状态下导航项标签颜色
 */
data class NavigationRailItemColors(
    val selectedBackgroundColor: Color,
    val selectedIconColor: Color,
    val selectedTextColor: Color,
    val unselectedBackgroundColor: Color,
    val unselectedIconColor: Color,
    val unselectedTextColor: Color,
) {
    companion object {
        /**
         * 导航项组件中各个元素所使用的颜色的默认值
         */
        @Composable
        fun defaultNavigationRailItemColors() = NavigationRailItemColors(
            selectedBackgroundColor = uotanColors.background,
            selectedIconColor = uotanColors.onBackgroundPrimary,
            selectedTextColor = uotanColors.onBackgroundPrimary,
            unselectedBackgroundColor = uotanColors.card,
            unselectedIconColor = uotanColors.onBackgroundSecondary,
            unselectedTextColor = uotanColors.onBackgroundSecondary,
        )
    }
}

private val CornerRadius = 18.dp