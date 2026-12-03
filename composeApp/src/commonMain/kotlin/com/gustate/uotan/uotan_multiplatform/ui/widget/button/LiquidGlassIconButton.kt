package com.gustate.uotan.uotan_multiplatform.ui.widget.button

import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.glass.LiquidGlassRow
import com.kyant.backdrop.Backdrop

/** 带按压反馈的液态玻璃 Row；点击和按压状态共用同一 InteractionSource。 */
@Composable
fun LiquidGlassIconButton(
    modifier: Modifier = Modifier,
    backdrop: Backdrop,
    painter: Painter? = null,
    contentDescription: String? = null,
    iconTint: Color = uotanColors.onBackgroundPrimary,
    iconSize: Dp = 16.dp,
    backgroundSize: Dp = 44.dp,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    onClick: () -> Unit = {}
) {
    LiquidGlassRow(
        modifier = modifier
            .size(size = backgroundSize),
        backdrop = backdrop,
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment,
        onClick = onClick
    ) {
        painter?.let {
            Icon(
                modifier = Modifier
                    .size(iconSize),
                painter = painter,
                tint = iconTint,
                contentDescription = contentDescription,
            )
        } ?: Spacer(
            modifier = Modifier
                .size(size = iconSize)
        )
    }
}
