package com.gustate.uotan.uotan_multiplatform.utils.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.scene.SceneStrategy
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.painterResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.uotan_uo_logo

/**
 * UOTAN 列表-详情分栏场景策略门面
 * 鉴于牢谷歌把 [ListDetailSceneStrategy] 焊成了 final 不给继承, 这里用类委托把排版苦力外包给它,
 *     不再重复造自定义 Role Key, 也不破坏 Scene 身份导致硬切丢动画
 * @param delegate 底层负责实际分栏计算的 [ListDetailSceneStrategy] 实例
 * @see rememberThreadResDetailSceneStrategy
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
 * 创建并记住适配当前窗口尺寸的 [ThreadResDetailSceneStrategy]
 * 全程保持在同一个 `ListDetailPaneScaffold` 内, 通过 [PaneExpansionState] 锚点弹簧动画实现:
 * - 未打开详情时左栏铺满 100% 全屏展示多列瀑布流
 * - 点开帖子/资源后左栏丝滑缩回 380.dp、右栏同步滑出, 并提供 Google Play 同款中间拖拽滑杆自由全屏
 * - 使用 [BackNavigationBehavior.PopLatest] 确保按返回键立刻将右栏详情请出去并弹回全屏瀑布流
 * @param hasDetailOnTop 当前返回栈顶是否正在展示帖子或资源详情
 * @return 可直接传入 `NavDisplay(sceneStrategies = ...)` 的策略实例
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberThreadResDetailSceneStrategy(
    hasDetailOnTop: Boolean
): ThreadResDetailSceneStrategy<UotanNavDestination> {
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val baseDirective = calculatePaneScaffoldDirective(windowAdaptiveInfo)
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

    // 留在同一个 Scene 内用锚点弹簧驱动宽窄切换, 告别切换 Scene 带来的硬切重绘
    LaunchedEffect(key1 = hasDetailOnTop) {
        val targetAnchor = if (hasDetailOnTop) {
            ThreadResDetailSceneStrategy.SplitAnchor
        } else {
            ThreadResDetailSceneStrategy.ListFullAnchor
        }
        if (paneExpansionState.currentAnchor != targetAnchor) {
            paneExpansionState.animateTo(anchor = targetAnchor)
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
                UotanPaneDragHandle(state = state)
            }
        }
    }

    val delegate = rememberListDetailSceneStrategy<UotanNavDestination>(
        backNavigationBehavior = BackNavigationBehavior.PopLatest,
        directive = directive,
        paneExpansionDragHandle = dragHandle,
        paneExpansionState = paneExpansionState
    )
    return remember(key1 = delegate) {
        ThreadResDetailSceneStrategy(delegate = delegate)
    }
}

/**
 * 宽屏双栏中间的 Google Play 同款竖向拖拽滑杆
 * 左右拖到底可分别吸附至「右栏详情全屏」或「左栏列表全屏」, 停在中间回弹至 380.dp 双栏
 * @param state 控制左右窗格比例与吸附锚点的 [PaneExpansionState]
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun ThreePaneScaffoldScope.UotanPaneDragHandle(
    state: PaneExpansionState
) {
    val interactionSource = remember { MutableInteractionSource() }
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
