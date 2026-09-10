package com.gustate.uotan.uotan_multiplatform.ui.widget.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.capsule.ContinuousRoundedRectangle

/** 带按压反馈的液态玻璃 Row；点击和按压状态共用同一 InteractionSource。 */
@Composable
fun LiquidGlassRow(
    modifier: Modifier = Modifier,
    backdrop: Backdrop,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    onClick: () -> Unit = {},
    content: @Composable RowScope.() -> Unit,
) {
    val surfaceColor = uotanColors.card.copy(alpha = 0.5f)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 300f,
            visibilityThreshold = 0.001f,
        ),
        label = "LiquidGlassPress",
    )

    Row(
        modifier = modifier
            .fillMaxHeight()
            .graphicsLayer {
                val extraScale = if (size.width > 0f) 16.dp.toPx() / size.width else 0f
                val scale = lerp(start = 1f, stop = 1f + extraScale, fraction = pressProgress)
                scaleX = scale
                scaleY = scale
            }
            .drawBackdrop(
                backdrop = backdrop,
                shape = { ContinuousRoundedRectangle(size = 99.dp) },
                effects = {
                    vibrancy()
                    blur(radius = 8.dp.toPx())
                    lens(
                        refractionHeight = 24.dp.toPx(),
                        refractionAmount = 24.dp.toPx(),
                    )
                },
                layerBlock = {
                    val extraScale = if (size.width > 0f) 16.dp.toPx() / size.width else 0f
                    val scale = lerp(start = 1f, stop = 1f + extraScale, fraction = pressProgress)
                    scaleX = scale
                    scaleY = scale
                },
                onDrawSurface = { drawRect(color = surfaceColor) },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment,
        content = content,
    )
}
