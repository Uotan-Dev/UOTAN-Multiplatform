package com.gustate.uotan.uotan_multiplatform.utils.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.PaneExpansionState
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldScope
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.scene.SceneStrategy
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.capsule.ContinuousRoundedRectangle
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.uotan_uo_logo

/**
 * 分栏场景控制器, 打包策略实例与过渡态状态给外层 [UotanNavDisplay] 消费
 * @property strategy 传给 `NavDisplay(sceneStrategies = ...)` 的列表-详情策略
 * @property isTransitioningState 多栏窗口是否正处于手动拖拽或锚点弹簧过渡中的实时 [State]
 */
@Stable
class UotanPaneSceneController(
    val strategy: ThreadResDetailSceneStrategy<UotanNavDestination>,
    val isTransitioningState: State<Boolean>
)

/** 折叠渐变帷幕贴靠的边缘方向 */
enum class PaneFoldEdge {
    /** 贴靠右侧中缝 (用于左侧列表窗格, 向左收拢时柔和吞并多余列) */
    End,

    /** 贴靠左侧中缝 (用于右侧详情窗格, 向右收拢时柔和过渡) */
    Start
}

/**
 * UOTAN 列表-详情分栏场景策略门面
 * 鉴于牢谷歌把 [ListDetailSceneStrategy] 焊成了 final 不给继承, 这里用类委托把排版苦力外包给它,
 *     不再重复造自定义 Role Key, 也不破坏 Scene 身份导致硬切丢动画
 * @param delegate 底层负责实际分栏计算的 [ListDetailSceneStrategy] 实例
 * @see rememberUotanPaneSceneController
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class ThreadResDetailSceneStrategy<T : Any>(
    private val delegate: ListDetailSceneStrategy<T>
) : SceneStrategy<T> by delegate {

    companion object {

        /** 锚点 0: 拖拽到最左端时右栏详情 100% 全屏 */
        internal val DetailFullAnchor = PaneExpansionAnchor.Proportion(proportion = 0f)

        /** 锚点 1: 标准双栏态 (左侧列表锁定 380.dp, 其余全留给右侧正文) */
        internal val SplitAnchor = PaneExpansionAnchor.Offset.fromStart(offset = 380.dp)

        /** 锚点 2: 未选中任何详情时左栏首页 100% 全屏展开多列瀑布流 */
        internal val ListFullAnchor = PaneExpansionAnchor.Proportion(proportion = 1f)

        /**
         * 标记当前页面为列表窗格 (如首页推荐流与资源流)
         * 内部吸收实验性接收者作用域, 避免 `@OptIn` 污染外层路由注册文件
         * @param detailPlaceholder 宽屏手动拖出右栏但尚未选中详情时的兜底占位界面
         * @return 供 `entry(metadata = ...)` 使用的元数据映射
         */
        fun listPane(
            detailPlaceholder: @Composable () -> Unit = { UotanDetailPlaceholder() }
        ): Map<String, Any> = ListDetailSceneStrategy.listPane(
            detailPlaceholder = { detailPlaceholder() }
        )

        /**
         * 标记当前页面为详情窗格 (如帖子详情、资源详情)
         * @return 供 `entry(metadata = ...)` 使用的元数据映射
         */
        fun detailPane(): Map<String, Any> = ListDetailSceneStrategy.detailPane()

        /**
         * 标记当前页面为第三附加窗格 (预留给超宽屏或顶掉左栏的评论/资料侧栏)
         * @return 供 `entry(metadata = ...)` 使用的元数据映射
         */
        fun extraPane(): Map<String, Any> = ListDetailSceneStrategy.extraPane()
    }
}

/**
 * 创建并记住适配当前窗口尺寸的 [UotanPaneSceneController]
 * 全程保持在同一个 `ListDetailPaneScaffold` 内, 通过 [PaneExpansionState] 锚点弹簧动画实现:
 * - 未打开详情时左栏铺满 100% 全屏展示多列瀑布流
 * - 点开帖子/资源后左栏丝滑缩回 380.dp、右栏同步滑出, 并提供 Google Play 同款中间拖拽滑杆自由全屏
 * - 使用 [BackNavigationBehavior.PopLatest] 确保按返回键立刻将右栏详情请出去并弹回全屏瀑布流
 * - 同时对外暴露 [UotanPaneSceneController.isTransitioningState], 供左右窗格在拖拽/伸缩期间冻结布局避免 CPU 文本重排爆表
 * @param hasDetailOnTop 当前返回栈顶是否正在展示帖子或资源详情
 * @return 包含策略与实时过渡态的 [UotanPaneSceneController]
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberUotanPaneSceneController(
    hasDetailOnTop: Boolean
): UotanPaneSceneController {
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val baseDirective = calculatePaneScaffoldDirective(windowAdaptiveInfo)
    val isMultiPane = baseDirective.maxHorizontalPartitions > 1
    val directive = remember(key1 = baseDirective) {
        baseDirective.copy(
            defaultPanePreferredWidth = 380.dp,
            horizontalPartitionSpacerSize = 0.dp
        )
    }

    val anchors = remember {
        listOf(
            ThreadResDetailSceneStrategy.DetailFullAnchor,
            ThreadResDetailSceneStrategy.SplitAnchor,
            ThreadResDetailSceneStrategy.ListFullAnchor
        )
    }
    val paneExpansionState = rememberPaneExpansionState(
        anchors = anchors,
        initialAnchoredIndex = if (hasDetailOnTop) 1 else 2
    )

    // 用公开 InteractionSource 追踪手动拖拽态, 绕开库内部 internal 的 isDragging 属性
    val dragInteractionSource = remember { MutableInteractionSource() }
    val isHandleDragged by dragInteractionSource.collectIsDraggedAsState()
    var isPostDragSettling by remember { mutableStateOf(value = false) }
    var isProgrammaticAnimating by remember { mutableStateOf(value = false) }

    // 手指松开滑杆后延迟释放冻结态, 覆盖底层 settleToAnchorIfNeeded 弹簧回弹窗口期
    LaunchedEffect(key1 = isHandleDragged, key2 = isMultiPane) {
        if (!isMultiPane) {
            isPostDragSettling = false
        } else if (isHandleDragged) {
            isPostDragSettling = true
        } else if (isPostDragSettling) {
            delay(timeMillis = 280L)
            isPostDragSettling = false
        }
    }

    // 留在同一个 Scene 内用锚点弹簧驱动宽窄切换, 告别切换 Scene 带来的硬切重绘
    LaunchedEffect(key1 = hasDetailOnTop, key2 = isMultiPane) {
        val targetAnchor = if (hasDetailOnTop) {
            ThreadResDetailSceneStrategy.SplitAnchor
        } else {
            ThreadResDetailSceneStrategy.ListFullAnchor
        }
        if (paneExpansionState.currentAnchor != targetAnchor) {
            if (isMultiPane) {
                isProgrammaticAnimating = true
                try {
                    paneExpansionState.animateTo(anchor = targetAnchor)
                } finally {
                    isProgrammaticAnimating = false
                }
            } else {
                paneExpansionState.animateTo(anchor = targetAnchor)
            }
        }
    }

    // 用 rememberUpdatedState 兜住 isMultiPane, 防止旋转或窗口缩放后 derivedStateOf 还攥着旧布尔值
    val isMultiPaneState = rememberUpdatedState(newValue = isMultiPane)
    val isTransitioningState = remember {
        derivedStateOf {
            isMultiPaneState.value &&
                (isHandleDragged || isPostDragSettling || isProgrammaticAnimating)
        }
    }

    // 用 rememberUpdatedState 保持 dragHandle lambda 引用稳定, 避免状态变化重建整个 Strategy
    val showDragHandle by rememberUpdatedState(newValue = hasDetailOnTop)
    val dragHandle: @Composable ThreePaneScaffoldScope.(PaneExpansionState) -> Unit = remember {
        { state ->
            AnimatedVisibility(
                visible = showDragHandle,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                UotanPaneDragHandle(
                    state = state,
                    interactionSource = dragInteractionSource
                )
            }
        }
    }

    val delegate = rememberListDetailSceneStrategy<UotanNavDestination>(
        backNavigationBehavior = BackNavigationBehavior.PopLatest,
        directive = directive,
        paneExpansionDragHandle = dragHandle,
        paneExpansionState = paneExpansionState
    )
    val strategy = remember(key1 = delegate) {
        ThreadResDetailSceneStrategy(delegate = delegate)
    }
    return remember(key1 = strategy, key2 = isTransitioningState) {
        UotanPaneSceneController(
            strategy = strategy,
            isTransitioningState = isTransitioningState
        )
    }
}

/** 仅在 Layout 阶段读写的非响应式宽度快照槽, 避免布局阶段写 MutableState 触发无谓重组 */
private class PaneFreezeWidthHolder(
    var lastSettledWidthPx: Int = 0
)

/**
 * 自适应分栏拖拽与伸缩期的布局冻结容器 (iPhone / Surface Duo 折叠动效风格)
 *
 * 拖拽或弹簧变形期间直接在纯 Layout 阶段锁死子树的测量宽度 (零 SubcomposeLayout 重组),
 *     彻底阻止主线程每帧重跑 `AndroidOwner:measureAndLayout` 文本断行地狱;
 *     同时在 GPU 层叠加柔和动态模糊与沿中缝推进的渐变折叠帷幕, 待吸附到位后一次性解除冻结
 *     并由列表 `.animateItem` 弹簧合并列
 * @param isTransitioning 当前分栏是否正处于手动拖拽或锚点弹簧过渡中
 * @param foldEdge 渐变模糊折叠帷幕贴靠的中缝方向
 * @param modifier 外部修饰符
 * @param fallbackFreezeWidth 从 0 宽折叠态刚被拉出时的兜底冻结宽, 防止把新页面冻成 0 宽空气
 * @param content 需要防抖避重排的窗格页面内容
 */
@Composable
fun AdaptivePaneFreezeContainer(
    isTransitioning: Boolean,
    foldEdge: PaneFoldEdge,
    modifier: Modifier = Modifier,
    fallbackFreezeWidth: Dp = 380.dp,
    content: @Composable () -> Unit
) {
    val veilBaseColor = uotanColors.background
    val density = LocalDensity.current
    val fallbackWidthPx = remember(key1 = density, key2 = fallbackFreezeWidth) {
        with(density) { fallbackFreezeWidth.roundToPx() }
    }
    val blurRadius by animateDpAsState(
        targetValue = if (isTransitioning) 5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "PaneFoldBlur"
    )
    // 用 State 对象推迟到 drawWithContent 读取, 渐隐渐显期间不触发容器重组
    val veilAlphaState = animateFloatAsState(
        targetValue = if (isTransitioning) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "PaneFoldVeilAlpha"
    )
    val widthFreezeHolder = remember { PaneFreezeWidthHolder() }

    Box(
        modifier = modifier
            .clipToBounds()
            .drawWithContent {
                drawContent()
                val veilAlpha = veilAlphaState.value
                // 仅在过渡态或渐隐尾帧在 GPU 层绘制中缝羽化折叠帷幕, 静止态零绘制开销
                if (veilAlpha > 0.01f) {
                    val edgeColorStrong = veilBaseColor.copy(alpha = 0.92f * veilAlpha)
                    val edgeColorSoft = veilBaseColor.copy(alpha = 0.42f * veilAlpha)
                    val brush = when (foldEdge) {
                        PaneFoldEdge.End -> Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.48f to Color.Transparent,
                            0.78f to edgeColorSoft,
                            1.0f to edgeColorStrong
                        )
                        PaneFoldEdge.Start -> Brush.horizontalGradient(
                            0.0f to edgeColorStrong,
                            0.22f to edgeColorSoft,
                            0.52f to Color.Transparent,
                            1.0f to Color.Transparent
                        )
                    }
                    drawRect(brush = brush)
                }
            }
    ) {
        // 全程保持同一 Modifier 链不换节点类型, 防止切换过渡态时重建整个子页面树
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = blurRadius)
                .layout { measurable, constraints ->
                    // 静止态且非 Lookahead 预演阶段持续同步真实宽度
                    if (!isTransitioning && !isLookingAhead && constraints.hasBoundedWidth) {
                        widthFreezeHolder.lastSettledWidthPx = constraints.maxWidth
                    }
                    val targetConstraints = if (isTransitioning) {
                        val snapped = widthFreezeHolder.lastSettledWidthPx
                        val lockedWidth = if (snapped >= fallbackWidthPx / 2) {
                            snapped
                        } else {
                            fallbackWidthPx
                        }
                        constraints.copy(
                            minWidth = lockedWidth,
                            maxWidth = lockedWidth
                        )
                    } else {
                        constraints
                    }
                    val placeable = measurable.measure(targetConstraints)
                    val layoutWidth = if (constraints.hasBoundedWidth) {
                        constraints.maxWidth
                    } else {
                        constraints.constrainWidth(width = placeable.width)
                    }
                    layout(width = layoutWidth, height = placeable.height) {
                        placeable.placeRelative(x = 0, y = 0)
                    }
                }
        ) {
            content()
        }
    }
}

/**
 * 宽屏双栏中间的 Google Play 同款竖向拖拽滑杆
 * 左右拖到底可分别吸附至「右栏详情全屏」或「左栏列表全屏」, 停在中间回弹至 380.dp 双栏
 * @param state 控制左右窗格比例与吸附锚点的 [PaneExpansionState]
 * @param interactionSource 共享给外层控制器监听拖拽起止状态的交互源
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun ThreePaneScaffoldScope.UotanPaneDragHandle(
    state: PaneExpansionState,
    interactionSource: MutableInteractionSource
) {
    Box(
        modifier = Modifier
            .paneExpansionDraggable(
                state = state,
                minTouchTargetSize = 48.dp,
                interactionSource = interactionSource,
                semanticsProperties = null
            )
            .width(width = 16.dp)
            .height(height = 72.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(width = 4.dp)
                .height(height = 44.dp)
                .clip(shape = ContinuousRoundedRectangle(size = 99.dp))
                .background(color = uotanColors.onBackgroundSecondary.copy(alpha = 0.32f))
        )
    }
}

/**
 * 宽屏双栏尚未点开任何帖子或资源时的右侧默认占位页
 * 避免右半块屏幕变成一片死寂空洞, 顺手刷一下 UOTAN 存在感
 */
@Composable
fun UotanDetailPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = uotanColors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = 14.dp)
        ) {
            Image(
                painter = painterResource(resource = Res.drawable.uotan_uo_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(size = 56.dp)
                    .alpha(alpha = 0.35f)
            )
            Text(
                text = "在左侧挑选一篇帖子或资源开始浏览",
                color = uotanColors.onBackgroundSecondary,
                fontSize = 14.sp
            )
        }
    }
}
