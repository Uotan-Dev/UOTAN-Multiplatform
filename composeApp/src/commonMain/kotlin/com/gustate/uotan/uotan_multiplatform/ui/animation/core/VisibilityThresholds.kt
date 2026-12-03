package com.gustate.uotan.uotan_multiplatform.ui.animation.core

import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * [TextUnit].Sp 的默认可见性阈值
 * 经过我们 (抄的 Google Material 3 的 Dp 的阈值) 对各种阈值进行的实验
 * 该值是停止动画而不引起任何视觉不连续的最优值 (有问题别找小孟 qwq)
 */
private const val SpVisibilityThreshold = 0.4f

/**
 * 用于 [TextUnit].Sp 的可见性阈值 它定义被视为不再可见的值变化量
 * 动画系统使用该阈值向一些默认 [spring] 动画发出信号, 以便在值足够接近目标时停止
 */
val TextUnit.Companion.VisibilityThreshold: TextUnit
    get() = SpVisibilityThreshold.sp