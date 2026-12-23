package com.gustate.uotan.uotan_multiplatform.main.home.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.home_new_post
import uotan_multiplatform.composeapp.generated.resources.post
import uotan_multiplatform.composeapp.generated.resources.search
import uotan_multiplatform.composeapp.generated.resources.search_all
import uotan_multiplatform.composeapp.generated.resources.search_bar_icon

/**
 * 首页底部悬浮液态玻璃任务栏, 支持在沉浸滚动时平滑合并为水平居中的紧凑双图标胶囊
 *
 * 动画分层设计 (彻底消除两块 `drawBackdrop` 紧贴碰撞时产生的中缝硬折痕):
 * - 背景层按 `mergeProgress` 做跨层交叉融合: 展开态绘制左右两块独立液态玻璃,
 *     合并过程中间距收拢至 0.dp 并切换为单块完整外包络 `drawBackdrop` 液态玻璃
 * - 前景交互层常驻最上层: 搜索图标与发帖图标全程不断层, 随弹簧进度同步缩放与居中滑移,
 *     搜索提示文案在收缩前半程提前淡出, 避免胶囊变窄后发生文字裁切抖动
 *
 * @param modifier 外部修饰符 (通常用于传入左右与底部安全边距)
 * @param backdrop 供液态玻璃折射采样的底层 [Backdrop]
 * @param isCompact 是否处于沉浸合并态 (true 合并为 36.dp 高水平居中纯图标单胶囊)
 * @param onSearchBoxClick 点击搜索区域回调
 * @param onPostButtonClick 点击发帖区域回调
 */
@Composable
fun HomeTaskBar(
    modifier: Modifier = Modifier,
    backdrop: Backdrop,
    isCompact: Boolean = false,
    onSearchBoxClick: () -> Unit,
    onPostButtonClick: () -> Unit
) {
    val mergeProgress by animateFloatAsState(
        targetValue = if (isCompact) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = 380f,
            visibilityThreshold = 0.001f
        ),
        label = "HomeTaskBarMerge"
    )
    val p = mergeProgress.coerceIn(minimumValue = 0f, maximumValue = 1f)

    // 独立监听左右两块的按压交互, 展开态各自弹跳, 合并态整体联动弹跳
    val searchInteraction = remember { MutableInteractionSource() }
    val postInteraction = remember { MutableInteractionSource() }
    val isSearchPressed by searchInteraction.collectIsPressedAsState()
    val isPostPressed by postInteraction.collectIsPressedAsState()

    val searchPressProgress by animateFloatAsState(
        targetValue = if (isSearchPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 300f, visibilityThreshold = 0.001f),
        label = "SearchGlassPress"
    )
    val postPressProgress by animateFloatAsState(
        targetValue = if (isPostPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 300f, visibilityThreshold = 0.001f),
        label = "PostGlassPress"
    )
    val mergedPressProgress = maxOf(a = searchPressProgress, b = postPressProgress)

    val surfaceColor = uotanColors.card.copy(alpha = 0.5f)

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val compactWidth = 104.dp.coerceAtMost(maximumValue = maxWidth)
        val barWidth = lerp(start = maxWidth, stop = compactWidth, fraction = p)
        val barHeight = lerp(start = 48.dp, stop = 36.dp, fraction = p)
        // 缝隙在前半段提前闭合, 让两块玻璃自然相撞并交棒给底层单块大玻璃
        val gapFraction = (p * 1.4f).coerceIn(minimumValue = 0f, maximumValue = 1f)
        val gapWidth = lerp(start = 6.dp, stop = 0.dp, fraction = gapFraction)
        val compactHalfWidth = (compactWidth - 1.dp) / 2f
        val postWidth = lerp(start = 48.dp, stop = compactHalfWidth, fraction = p)
        val searchZoneWidth = (barWidth - gapWidth - postWidth).coerceAtLeast(minimumValue = 1.dp)

        val iconSize = lerp(start = 22.dp, stop = 18.dp, fraction = p)
        val textAlpha = (1f - p * 2.5f).coerceIn(minimumValue = 0f, maximumValue = 1f)
        val dividerAlpha = ((p - 0.55f) / 0.45f).coerceIn(minimumValue = 0f, maximumValue = 1f)

        // 交叉融合透明度区间: [0.25, 0.85] 内平滑交棒, 静止态只绘制对应那一套 Backdrop 节省 GPU
        val splitGlassAlpha = (1f - (p - 0.25f) / 0.55f).coerceIn(minimumValue = 0f, maximumValue = 1f)
        val mergedGlassAlpha = ((p - 0.30f) / 0.55f).coerceIn(minimumValue = 0f, maximumValue = 1f)

        // 展开态图标距左 18.dp, 合并态自动插值到左半区正中
        val compactSearchIconStart = ((searchZoneWidth - iconSize) / 2f)
            .coerceAtLeast(minimumValue = 0.dp)
        val searchIconStartPadding = lerp(
            start = 18.dp,
            stop = compactSearchIconStart,
            fraction = p
        )

        Box(
            modifier = Modifier
                .width(width = barWidth)
                .height(height = barHeight),
            contentAlignment = Alignment.Center
        ) {
            // 背景层 1: 合并后的单一完整液态玻璃外壳 (零中缝折射瑕疵)
            if (mergedGlassAlpha > 0.01f) {
                LiquidGlassShell(
                    modifier = Modifier.fillMaxSize(),
                    backdrop = backdrop,
                    surfaceColor = surfaceColor,
                    pressProgress = mergedPressProgress,
                    shellAlpha = mergedGlassAlpha
                )
            }

            // 背景层 2: 展开态的左右两颗独立液态玻璃外壳
            if (splitGlassAlpha > 0.01f) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassShell(
                        modifier = Modifier
                            .weight(weight = 1f)
                            .fillMaxHeight(),
                        backdrop = backdrop,
                        surfaceColor = surfaceColor,
                        pressProgress = searchPressProgress,
                        shellAlpha = splitGlassAlpha
                    )
                    if (gapWidth > 0.dp) {
                        Spacer(modifier = Modifier.width(width = gapWidth))
                    }
                    LiquidGlassShell(
                        modifier = Modifier
                            .width(width = postWidth)
                            .fillMaxHeight(),
                        backdrop = backdrop,
                        surfaceColor = surfaceColor,
                        pressProgress = postPressProgress,
                        shellAlpha = splitGlassAlpha
                    )
                }
            }

            // 前景交互层: 图标与文案全程不断层, 分别绑定独立点击区域与按压反馈
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val activePress = if (p > 0.5f) mergedPressProgress else searchPressProgress
                            val extraScale = if (size.width > 0f) 12.dp.toPx() / size.width else 0f
                            val scale = lerp(start = 1f, stop = 1f + extraScale, fraction = activePress)
                            scaleX = scale
                            scaleY = scale
                        }
                        .clickable(
                            interactionSource = searchInteraction,
                            indication = null,
                            onClick = onSearchBoxClick
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier
                            .padding(start = searchIconStartPadding)
                            .size(size = iconSize),
                        painter = painterResource(resource = Res.drawable.search_bar_icon),
                        contentDescription = stringResource(resource = Res.string.search),
                        tint = uotanColors.onCardPrimary
                    )
                    if (textAlpha > 0.01f) {
                        Text(
                            modifier = Modifier
                                .padding(start = 12.dp, end = 12.dp)
                                .weight(weight = 1f)
                                .graphicsLayer { alpha = textAlpha },
                            text = stringResource(resource = Res.string.search_all),
                            color = uotanColors.onCardSecondary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }

                // 展开态呈现独立间距, 合并后在两枚图标之间浮现柔和细分割线
                if (gapWidth > 0.dp) {
                    Spacer(modifier = Modifier.width(width = gapWidth))
                } else if (dividerAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .width(width = 1.dp)
                            .height(height = 14.dp)
                            .graphicsLayer { alpha = dividerAlpha }
                            .background(color = uotanColors.onCardSecondary.copy(alpha = 0.28f))
                    )
                }

                Box(
                    modifier = Modifier
                        .width(width = postWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val activePress = if (p > 0.5f) mergedPressProgress else postPressProgress
                            val extraScale = if (size.width > 0f) 12.dp.toPx() / size.width else 0f
                            val scale = lerp(start = 1f, stop = 1f + extraScale, fraction = activePress)
                            scaleX = scale
                            scaleY = scale
                        }
                        .clickable(
                            interactionSource = postInteraction,
                            indication = null,
                            onClick = onPostButtonClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(size = iconSize - 2.dp),
                        painter = painterResource(resource = Res.drawable.home_new_post),
                        contentDescription = stringResource(resource = Res.string.post),
                        tint = uotanColors.filledButton
                    )
                }
            }
        }
    }
}

/**
 * 纯视觉液态玻璃外壳, 用于承接分体与合并态的 `drawBackdrop` 交叉淡入淡出
 * @param modifier 尺寸与布局修饰符
 * @param backdrop 底层折射采样源
 * @param surfaceColor 玻璃表面半透明底色
 * @param pressProgress 按压弹性缩放进度 (0f..1f)
 * @param shellAlpha 当前外壳可见透明度 (0f..1f)
 */
@Composable
private fun LiquidGlassShell(
    modifier: Modifier,
    backdrop: Backdrop,
    surfaceColor: androidx.compose.ui.graphics.Color,
    pressProgress: Float,
    shellAlpha: Float
) {
    Box(
        modifier = modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { ContinuousRoundedRectangle(size = 99.dp) },
                effects = {
                    vibrancy()
                    blur(radius = 8.dp.toPx())
                    lens(
                        refractionHeight = 24.dp.toPx(),
                        refractionAmount = 24.dp.toPx()
                    )
                },
                layerBlock = {
                    val extraScale = if (size.width > 0f) 16.dp.toPx() / size.width else 0f
                    val scale = lerp(start = 1f, stop = 1f + extraScale, fraction = pressProgress)
                    scaleX = scale
                    scaleY = scale
                    alpha = shellAlpha
                },
                onDrawSurface = { drawRect(color = surfaceColor) }
            )
    )
}
