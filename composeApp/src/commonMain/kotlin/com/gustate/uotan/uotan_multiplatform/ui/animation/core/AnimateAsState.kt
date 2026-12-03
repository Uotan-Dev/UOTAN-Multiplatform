package com.gustate.uotan.uotan_multiplatform.ui.animation.core

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateValueAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit

/**
 * 用于 [TextUnit].Sp 的即发即忘动画函数 此可组合函数针对不同参数类型进行了重载
 * 如 [Float], [Color], [Offset] 等 当提供的 [targetValue] 改变时
 * 动画将自动运行 如果 [targetValue] 改变时已有动画正在进行
 * 则正在进行的动画将调整方向以动画过渡到新的目标值
 * [animateSpAsState] 返回一个 [State] 对象 该状态对象的值将由动画持续更新, 直到动画结束
 * 注意, [animateSpAsState] 无法在不从树中移除此可组合函数的情况下被取消或停止
 * 参见 [Animatable] 了解可取消动画
 * @param targetValue 动画的目标值
 * @param animationSpec 用于随时间改变值的动画 默认将使用物理动画
 * @param label 可选标签, 用于在 Android Studio 中区分其他动画
 * @param finishedListener 可选结束监听器, 用于在动画结束时收到通知
 * @return 一个 [State] 对象, 其值由动画更新
 */
@Composable
fun animateSpAsState(
    targetValue: TextUnit,
    animationSpec: AnimationSpec<TextUnit> = spDefaultSpring,
    label: String = "SpAnimation",
    finishedListener: ((TextUnit) -> Unit)? = null,
): State<TextUnit> {
    return animateValueAsState(
        targetValue = targetValue,
        typeConverter = TextUnit.VectorConverter,
        animationSpec = animationSpec,
        label = label,
        finishedListener = finishedListener,
    )
}

private val spDefaultSpring = spring(
    visibilityThreshold = TextUnit.VisibilityThreshold
)