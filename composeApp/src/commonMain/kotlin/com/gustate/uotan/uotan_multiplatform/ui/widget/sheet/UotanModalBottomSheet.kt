/**
 * Copyright 2026 Gurtal(Zhuangzhi Meng) And Uotan-Dev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.gustate.uotan.uotan_multiplatform.ui.widget.sheet

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.gustate.uotan.uotan_multiplatform.ui.theme.isIosTheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

/**
 * 底部弹窗状态控制器, 以 0f..1f 归一化进度驱动无过冲滑入/滑出与跟手下拉收起
 * 替代 Material 3 1.9.0 强制绑定且无法关闭的越界弹簧回弹 (verticalScaleUp / verticalScaleDown)
 */
@Stable
class UotanSheetState {
    private var currentProgress by mutableFloatStateOf(value = 1f)
    private val animationMutex = MutatorMutex()

    /** 当前隐藏进度: 0f 为完全展开贴底, 1f 为完全滑出屏幕底部 */
    val progress: Float
        get() = currentProgress

    /** 弹窗当前是否处于可见状态 */
    val isVisible: Boolean
        get() = currentProgress < 1f

    /** 以无过冲缓动平滑滑入至展开态 */
    suspend fun show() {
        animateTo(target = 0f, durationMillis = 300)
    }

    /** 以无过冲缓动平滑滑出至隐藏态 */
    suspend fun hide() {
        animateTo(target = 1f, durationMillis = 220)
    }

    /** 中断正在进行的展开或收起动画, 避免跟手拖拽时与补间抢控制权 */
    internal suspend fun cancelAnimation() {
        animationMutex.mutate { }
    }

    /**
     * 按像素增量同步更新弹窗隐藏进度, 严格钳制在 0f..1f 杜绝向上越界漏底缝
     * @param deltaPx 纵向拖拽像素增量 (正值向下、负值向上)
     * @param sheetHeightPx 弹窗本体像素高度
     * @return 实际消费掉的纵向像素位移
     */
    internal fun dragBy(deltaPx: Float, sheetHeightPx: Float): Float {
        if (sheetHeightPx <= 0f) return 0f
        val previous = currentProgress
        val next = (previous + deltaPx / sheetHeightPx).coerceIn(
            minimumValue = 0f,
            maximumValue = 1f
        )
        currentProgress = next
        return (next - previous) * sheetHeightPx
    }

    /**
     * 拖拽松手或快速下甩后决定收起还是回正, 均走无过冲动画
     * @param velocityPxPerSec 松手瞬间纵向速度 (px/s, 正值向下)
     * @return 是否已滑出关闭 (true 时调用方应触发 onDismissRequest)
     */
    internal suspend fun settle(velocityPxPerSec: Float): Boolean {
        val shouldDismiss = velocityPxPerSec > 900f || currentProgress > 0.35f
        if (shouldDismiss) {
            hide()
        } else {
            show()
        }
        return shouldDismiss
    }

    /**
     * 互斥执行单段无过冲缓动补间
     * @param target 目标隐藏进度 (0f 或 1f)
     * @param durationMillis 动画时长 (毫秒)
     */
    private suspend fun animateTo(target: Float, durationMillis: Int) {
        animationMutex.mutate {
            animate(
                initialValue = currentProgress,
                targetValue = target,
                animationSpec = tween(
                    durationMillis = durationMillis,
                    easing = FastOutSlowInEasing
                )
            ) { value, _ ->
                currentProgress = value
            }
        }
    }
}

/**
 * 创建并记住一个 [UotanSheetState] 实例
 * @return 可在组合内稳定复用的 [UotanSheetState]
 */
@Composable
fun rememberUotanSheetState(): UotanSheetState = remember { UotanSheetState() }

/**
 * 弹窗标题栏左右操作区作用域, 向内部 [UotanSheetIconButton] 透传弹窗光影采样上下文
 * @property shadingContext 弹窗内部光影采样上下文, 仅 iOS 主题下供液态玻璃胶囊按钮采样使用
 */
@Stable
class UotanSheetHeaderScope internal constructor(
    internal val shadingContext: ShadingContext
)

/**
 * 弹窗标题栏专用 1:1 圆形图标按钮
 * - iOS 主题下使用 1:1 液态玻璃胶囊背板 ([uotanShadingStyles.tabActionShading])
 * - Uotan 与 Material 主题下不挂 Shading, 保持全透明纯图标按钮形态
 * @param painter 按钮图标资源
 * @param contentDescription 无障碍语义描述
 * @param onClick 点击回调
 * @param modifier 外部修饰符
 * @param emphasized 是否以主题强调色渲染 (如右上角确认打勾按钮)
 * @param enabled 是否可点击
 * @param iconTint 可选自定义图标着色, 为 null 时按主题与强调态自动计算
 */
@Composable
fun UotanSheetHeaderScope.UotanSheetIconButton(
    painter: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    enabled: Boolean = true,
    iconTint: Color? = null
) {
    val capsuleShape = remember { ContinuousRoundedRectangle(size = 99.dp) }
    val iosTheme = isIosTheme
    val resolvedIconTint = iconTint ?: when {
        iosTheme && emphasized -> uotanColors.onFilledButton
        emphasized -> uotanColors.filledButton
        else -> uotanColors.onBackgroundPrimary
    }
    // 仅 iOS 主题套 1:1 液态玻璃胶囊, 其余主题保持透明零额外离屏开销
    val backgroundModifier = if (iosTheme) {
        val glassTint = if (emphasized) {
            uotanColors.filledButton
        } else {
            uotanColors.elevatedButton
        }
        Modifier.shading(
            style = uotanShadingStyles.tabActionShading(
                context = shadingContext,
                tint = glassTint
            ),
            shape = capsuleShape
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size = 40.dp)
            .then(other = backgroundModifier)
            .clip(shape = capsuleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(size = 20.dp),
            painter = painter,
            contentDescription = contentDescription,
            tint = resolvedIconTint.copy(alpha = if (enabled) 1f else 0.38f)
        )
    }
}

/**
 * Uotan 统一光影底部弹窗容器
 * 基于全屏 [Popup] 自研无越界回弹底座, 规避 Material 3 强制弹簧过冲与底部缩放失真
 * 支持通过 [headerLeading] 与 [headerTrailing] 在标题栏左右对称放置图标按钮
 * 支持通过 [stickyHeaderContent] 在标题栏下方固定常驻区
 * 并通过 [overlay] 渲染跨层级浮层 (如拖拽镜像与粒子特效)
 * @param onDismissRequest 弹窗关闭回调
 * @param shadingContext 宿主页面的光影采样上下文, 用于渲染弹窗本体
 * @param title 弹窗顶部居中标题
 * @param modifier 作用于弹窗内容壳体的修饰符
 * @param sheetState 弹窗展开与收起状态控制器
 * @param sheetGesturesEnabled 是否允许手势拖拽关闭弹窗 (内部元素拖拽时可临时关闭)
 * @param heightFraction 弹窗内容区域占视口高度的比例
 * @param headerLeading 标题栏左侧可选操作区 (容器内部自动左对齐, 推荐放置 [UotanSheetIconButton])
 * @param headerTrailing 标题栏右侧可选操作区 (容器内部自动右对齐, 推荐放置 [UotanSheetIconButton])
 * @param stickyHeaderContent 标题栏下方的吸顶常驻区, 与标题栏共享顶部模糊背板
 * @param overlay 覆盖在整个弹窗最顶层的浮层插槽, 接收弹窗根容器的 [LayoutCoordinates]
 * @param content 主体内容插槽, 接收内部 [ShadingContext] (供滚动内容挂 zIndex = 1f 的 shadingSource) 与动态测量的顶栏总高度 [Dp]
 */
@Composable
fun UotanModalBottomSheet(
    onDismissRequest: () -> Unit,
    shadingContext: ShadingContext,
    title: String,
    modifier: Modifier = Modifier,
    sheetState: UotanSheetState = rememberUotanSheetState(),
    sheetGesturesEnabled: Boolean = true,
    heightFraction: Float = 0.86f,
    headerLeading: (@Composable UotanSheetHeaderScope.() -> Unit)? = null,
    headerTrailing: (@Composable UotanSheetHeaderScope.() -> Unit)? = null,
    stickyHeaderContent: (@Composable ColumnScope.() -> Unit)? = null,
    overlay: @Composable BoxScope.(rootCoordinates: LayoutCoordinates?) -> Unit = {},
    content: @Composable BoxScope.(contentShadingContext: ShadingContext, topPadding: Dp) -> Unit
) {
    val sheetShape = remember {
        ContinuousRoundedRectangle(topStart = 36.dp, topEnd = 36.dp)
    }
    val isDark = uotanThemes.isDark
    val sheetOutline = remember(key1 = isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.22f else 0.42f),
                Color.White.copy(alpha = if (isDark) 0.08f else 0.14f),
                Color.Transparent
            )
        )
    }
    val scope = rememberCoroutineScope()
    var isDismissing by remember { mutableStateOf(value = false) }
    val animateToDismiss: () -> Unit = {
        if (!isDismissing) {
            isDismissing = true
            scope.launch {
                sheetState.hide()
                onDismissRequest()
            }
        }
    }

    LaunchedEffect(key1 = sheetState) {
        sheetState.show()
    }

    Popup(
        popupPositionProvider = SheetFullScreenPositionProvider,
        onDismissRequest = animateToDismiss,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            clippingEnabled = false
        )
    ) {
        val density = LocalDensity.current
        val contentShadingContext = rememberShadingContext()
        var sheetHeightPx by remember { mutableIntStateOf(value = 0) }
        var headerHeightPx by remember { mutableIntStateOf(value = 0) }
        var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(value = null) }
        val headerHeightDp = with(receiver = density) {
            if (headerHeightPx > 0) headerHeightPx.toDp() else 82.dp
        }
        val scrimMaxAlpha = if (isDark) 0.34f else 0.24f
        val scrimAlpha = scrimMaxAlpha * (1f - sheetState.progress).coerceIn(
            minimumValue = 0f,
            maximumValue = 1f
        )

        // 列表滚到顶部后无缝衔接下拉关闭, 向上拖拽时严格停在 0f 绝不越界回弹
        val nestedScrollConnection = remember(key1 = sheetState, key2 = sheetGesturesEnabled) {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (!sheetGesturesEnabled || available.y >= 0f || sheetState.progress <= 0f) {
                        return Offset.Zero
                    }
                    val consumedY = sheetState.dragBy(
                        deltaPx = available.y,
                        sheetHeightPx = sheetHeightPx.toFloat()
                    )
                    return Offset(x = 0f, y = consumedY)
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (
                        !sheetGesturesEnabled ||
                        source != NestedScrollSource.UserInput ||
                        available.y <= 0f
                    ) {
                        return Offset.Zero
                    }
                    val consumedY = sheetState.dragBy(
                        deltaPx = available.y,
                        sheetHeightPx = sheetHeightPx.toFloat()
                    )
                    return Offset(x = 0f, y = consumedY)
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (!sheetGesturesEnabled || sheetState.progress <= 0f) {
                        return Velocity.Zero
                    }
                    val dismissed = sheetState.settle(velocityPxPerSec = available.y)
                    if (dismissed && !isDismissing) {
                        isDismissing = true
                        onDismissRequest()
                    }
                    return available
                }

                override suspend fun onPostFling(
                    consumed: Velocity,
                    available: Velocity
                ): Velocity {
                    if (!sheetGesturesEnabled || sheetState.progress <= 0f) {
                        return Velocity.Zero
                    }
                    val dismissed = sheetState.settle(velocityPxPerSec = available.y)
                    if (dismissed && !isDismissing) {
                        isDismissing = true
                        onDismissRequest()
                    }
                    return available
                }
            }
        }

        val draggableState = rememberDraggableState { delta ->
            sheetState.dragBy(
                deltaPx = delta,
                sheetHeightPx = sheetHeightPx.toFloat()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            // 全屏暗色遮罩, 透明度随弹窗进度线性联动, 点击外部平滑收起
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.Black.copy(alpha = scrimAlpha))
                    .pointerInput(key1 = Unit) {
                        detectTapGestures { animateToDismiss() }
                    }
            )

            Box(
                modifier = modifier
                    .align(alignment = Alignment.BottomCenter)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(fraction = heightFraction)
                    .onSizeChanged { size -> sheetHeightPx = size.height }
                    .graphicsLayer {
                        translationY = size.height * sheetState.progress
                    }
                    .nestedScroll(connection = nestedScrollConnection)
                    .draggable(
                        state = draggableState,
                        orientation = Orientation.Vertical,
                        enabled = sheetGesturesEnabled,
                        onDragStarted = {
                            scope.launch { sheetState.cancelAnimation() }
                        },
                        onDragStopped = { velocity ->
                            scope.launch {
                                val dismissed = sheetState.settle(velocityPxPerSec = velocity)
                                if (dismissed && !isDismissing) {
                                    isDismissing = true
                                    onDismissRequest()
                                }
                            }
                        }
                    )
                    .onGloballyPositioned { rootCoordinates = it }
                    .clip(shape = sheetShape)
                    .border(
                        width = if (isDark) 1.dp else 2.dp,
                        brush = sheetOutline,
                        shape = sheetShape
                    )
            ) {
                // 底层 0f: 消费外部 shadingContext 绘制弹窗玻璃背景, 同时注册为内部顶栏的底层采样源
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .hazeSource(
                            state = contentShadingContext.hazeState,
                            zIndex = 0f
                        )
                        .shading(
                            style = uotanShadingStyles.sheetShading(
                                context = shadingContext
                            ),
                            shape = sheetShape
                        )
                )

                // 主体内容层 (置于吸顶头下方, 滚动时从顶栏背后滑过以呈现毛玻璃模糊)
                content(contentShadingContext, headerHeightDp)

                // 顶部拖拽指示条 + 标题栏 + 可选吸顶常驻区
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { size -> headerHeightPx = size.height }
                        .shading(
                            style = uotanShadingStyles.topBarShading(
                                context = contentShadingContext,
                                containerColor = Color.Transparent
                            ),
                            shape = sheetShape
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 9.dp)
                            .align(alignment = Alignment.CenterHorizontally)
                            .size(width = 68.dp, height = 3.6.dp)
                            .background(
                                color = uotanColors.onCardSecondary.copy(alpha = 0.16f),
                                shape = ContinuousRoundedRectangle(size = 99.dp)
                            )
                    )
                    val headerScope = remember(key1 = contentShadingContext) {
                        UotanSheetHeaderScope(shadingContext = contentShadingContext)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(height = 56.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        headerLeading?.let { leading ->
                            Box(modifier = Modifier.align(alignment = Alignment.CenterStart)) {
                                headerScope.leading()
                            }
                        }
                        Text(
                            modifier = Modifier
                                .align(alignment = Alignment.Center)
                                .padding(horizontal = 48.dp),
                            text = title,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = uotanColors.onBackgroundPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        headerTrailing?.let { trailing ->
                            Box(modifier = Modifier.align(alignment = Alignment.CenterEnd)) {
                                headerScope.trailing()
                            }
                        }
                    }
                    stickyHeaderContent?.invoke(this)
                }

                // 最顶层浮层 (不遮挡正常点击, 用于承载跨区域拖拽镜像与粒子碎裂动画)
                overlay(rootCoordinates)
            }
        }
    }
}

/** 全屏 Popup 定位提供器, 始终锚定窗口左上角以铺满 Edge-to-Edge 视口 */
private object SheetFullScreenPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset = IntOffset.Zero
}
