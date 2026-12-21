package com.gustate.uotan.uotan_multiplatform.utils.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.scene.SceneStrategy
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import org.jetbrains.compose.resources.painterResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.uotan_uo_logo

/**
 * UOTAN 列表-详情分栏场景策略门面
 * 鉴于老谷歌把 [ListDetailSceneStrategy] 焊成了 final 不给继承, 这里用类委托把排版苦力外包给它,
 *     对外统一收口列表、详情、附加栏元数据入口与默认占位页配置
 * @param delegate 底层负责实际分栏计算的 [ListDetailSceneStrategy] 实例
 * @see rememberThreadResDetailSceneStrategy
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class ThreadResDetailSceneStrategy<T : Any>(
    private val delegate: ListDetailSceneStrategy<T>
) : SceneStrategy<T> by delegate {

    companion object {

        /**
         * 标记当前页面为列表窗格 (如首页推荐流与资源流)
         * 内部吸收实验性接收者作用域, 避免 `@OptIn` 污染外层路由注册文件
         * @param detailPlaceholder 宽屏尚未选中任何详情页时右侧展示的占位界面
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
 * 窄屏自动退回单栏全屏, 平板及桌面宽屏下左栏锁定 380.dp 舒适列宽、右侧留给正文畅读
 * @return 可直接传入 `NavDisplay(sceneStrategies = ...)` 的策略实例
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun rememberThreadResDetailSceneStrategy(): ThreadResDetailSceneStrategy<UotanNavDestination> {
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val baseDirective = calculatePaneScaffoldDirective(windowAdaptiveInfo)
    // 列表栏给 380.dp 刚好接近手机单栏观感, 剩余大头宽度全留给右侧帖子正文
    val directive = remember(key1 = baseDirective) {
        baseDirective.copy(
            defaultPanePreferredWidth = 380.dp,
            horizontalPartitionSpacerSize = 1.dp
        )
    }
    val delegate = rememberListDetailSceneStrategy<UotanNavDestination>(
        directive = directive
    )
    return remember(key1 = delegate) {
        ThreadResDetailSceneStrategy(delegate = delegate)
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
