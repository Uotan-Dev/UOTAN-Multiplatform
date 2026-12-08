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
package com.gustate.uotan.uotan_multiplatform.main.home.ui.sheet

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.forum.data.PinnedForumStore
import com.gustate.uotan.uotan_multiplatform.forum.model.Forum
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumCategorySection
import com.gustate.uotan.uotan_multiplatform.main.home.PinnedForumEditorUiState
import com.gustate.uotan.uotan_multiplatform.main.home.PinnedForumNotice
import com.gustate.uotan.uotan_multiplatform.ui.theme.UotanMotion
import com.gustate.uotan.uotan_multiplatform.ui.theme.optionGroupTitleTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.rememberOverscrollFlingBehavior
import com.gustate.uotan.uotan_multiplatform.ui.widget.sheet.UotanModalBottomSheet
import com.kyant.capsule.ContinuousRoundedRectangle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.check
import uotan_multiplatform.composeapp.generated.resources.close
import uotan_multiplatform.composeapp.generated.resources.done
import uotan_multiplatform.composeapp.generated.resources.edit_pinned_forums
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_drag_hint
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_drop_here
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_empty_directory
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_empty_hint
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_limit_reached
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_load_failed
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_login_required
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_other_category
import uotan_multiplatform.composeapp.generated.resources.pinned_forums_section_title
import uotan_multiplatform.composeapp.generated.resources.retry
import kotlin.math.roundToInt

/**
 * 正在拖拽中的版块状态快照
 * @property forum 被拖拽的版块对象
 * @property fromPinnedRow 是否来源于上方已固定行 (true 表示行内重排, false 表示从下方目录拖入固定)
 * @property pointerInRoot 手指在弹窗根容器坐标系下的实时位置
 * @property grabOffset 手指相对芯片左上角的抓取偏移
 * @property chipSize 被拖拽芯片的原始像素尺寸
 */
private data class ActiveForumDrag(
    val forum: Forum,
    val fromPinnedRow: Boolean,
    val pointerInRoot: Offset,
    val grabOffset: Offset,
    val chipSize: IntSize
)

/**
 * 首页编辑固定版块底部弹窗
 * 复用 [UotanModalBottomSheet] 的光影壳体与吸顶模糊标题栏:
 * - 标题栏下方为固定不随目录滚动的已固定版块 Row, 每个版块右上角带删除按钮并触发 MIUI 风格碎裂小球扩散动画
 * - 下方按「分区 subtitle + FlowRow 弹性排布」展示全部可见版块, 支持长按拖入上方固定行与行内拖拽重排
 * @param shadingContext 首页光影采样上下文
 * @param pinnedForums 当前已固定版块列表 (按展示顺序排列)
 * @param editorUiState 全部分区目录加载状态与提示信息
 * @param onDismissRequest 弹窗关闭回调
 * @param onRetryLoadCatalog 目录加载失败时的重试回调
 * @param onPinForumAt 将下方版块固定到指定位置的回调
 * @param onMovePinnedForum 调整已固定版块排序位置的回调
 * @param onUnpinForum 取消固定指定版块的回调
 * @param onClearNotice 清空一次性提示消息的回调
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PinnedForumsEditSheet(
    shadingContext: ShadingContext,
    pinnedForums: List<Forum>,
    editorUiState: PinnedForumEditorUiState,
    onDismissRequest: () -> Unit,
    onRetryLoadCatalog: () -> Unit,
    onPinForumAt: (Forum, Int) -> Unit,
    onMovePinnedForum: (Forum, Int) -> Unit,
    onUnpinForum: (Forum) -> Unit,
    onClearNotice: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val shatterController = rememberShatterParticleController()
    val pinnedRowScrollState = rememberScrollState()
    val navBottomPadding = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()

    // 根容器坐标及所有拖拽/粒子所需的几何锚点
    var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(value = null) }
    var pinnedDropZoneBounds by remember { mutableStateOf<Rect?>(value = null) }
    val pinnedItemBounds = remember { mutableStateMapOf<Long, Rect>() }
    var activeDrag by remember { mutableStateOf<ActiveForumDrag?>(value = null) }

    val latestPinnedForums by rememberUpdatedState(newValue = pinnedForums)
    val pinnedIds = remember(key1 = pinnedForums) {
        pinnedForums.mapTo(destination = hashSetOf()) { it.nodeId }
    }

    // 提示消息展示 2.6 秒后自动收起
    LaunchedEffect(key1 = editorUiState.notice) {
        if (editorUiState.notice != null) {
            delay(timeMillis = 2600L)
            onClearNotice()
        }
    }

    // 判断当前拖拽手指是否进入上方已固定行的磁吸落点区
    val dropZoneMarginPx = with(receiver = density) { 28.dp.toPx() }
    val isHoveringPinnedZone = remember(
        key1 = activeDrag,
        key2 = pinnedDropZoneBounds
    ) {
        isPointerInsideDropZone(
            drag = activeDrag,
            dropZone = pinnedDropZoneBounds,
            verticalMarginPx = dropZoneMarginPx
        )
    }

    // 实时计算拖拽悬停在已固定行中的目标插入下标 (随手指移动及横向自动滚动实时刷新)
    @Suppress("UNUSED_VARIABLE")
    val scrollTick = pinnedRowScrollState.value
    val targetInsertIndex = computeTargetInsertIndex(
        drag = activeDrag,
        isHovering = isHoveringPinnedZone,
        pinnedForums = pinnedForums,
        pinnedItemBounds = pinnedItemBounds
    )

    // 拖拽悬停在已固定行左右边缘时自动水平滚动, 方便插入长列表任意位置
    LaunchedEffect(key1 = activeDrag != null, key2 = isHoveringPinnedZone) {
        if (activeDrag == null || !isHoveringPinnedZone) return@LaunchedEffect
        val edgeThresholdPx = with(receiver = density) { 44.dp.toPx() }
        val scrollStepPx = with(receiver = density) { 9.dp.toPx() }
        while (activeDrag != null) {
            val drag = activeDrag ?: break
            val zone = pinnedDropZoneBounds
            if (zone != null && isPointerInsideDropZone(drag, zone, dropZoneMarginPx)) {
                val x = drag.pointerInRoot.x
                when {
                    x < zone.left + edgeThresholdPx && pinnedRowScrollState.value > 0 -> {
                        pinnedRowScrollState.scrollBy(value = -scrollStepPx)
                    }
                    x > zone.right - edgeThresholdPx &&
                        pinnedRowScrollState.value < pinnedRowScrollState.maxValue -> {
                        pinnedRowScrollState.scrollBy(value = scrollStepPx)
                    }
                }
            }
            delay(timeMillis = 16L)
        }
    }

    // 碎裂小球调色板 (跟随当前主题主色与高光色)
    val shatterPalette = listOf(
        uotanColors.filledButton,
        uotanColors.filledButton.copy(alpha = 0.82f),
        uotanColors.onBackgroundPrimary.copy(alpha = 0.85f),
        uotanColors.onCardSecondary.copy(alpha = 0.78f),
        uotanColors.card
    )

    UotanModalBottomSheet(
        onDismissRequest = onDismissRequest,
        shadingContext = shadingContext,
        title = stringResource(resource = Res.string.edit_pinned_forums),
        sheetState = sheetState,
        // 拖拽版块过程中禁用弹窗下拉关闭手势, 避免手势抢占
        sheetGesturesEnabled = activeDrag == null,
        heightFraction = 0.88f,
        headerTrailing = {
            Text(
                modifier = Modifier
                    .align(alignment = Alignment.CenterEnd)
                    .clip(shape = ContinuousRoundedRectangle(size = 99.dp))
                    .background(color = uotanColors.filledButton.copy(alpha = 0.14f))
                    .clickable {
                        coroutineScope.launch {
                            sheetState.hide()
                            onDismissRequest()
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                text = stringResource(resource = Res.string.done),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = uotanColors.filledButton
            )
        },
        stickyHeaderContent = {
            // 固定在标题栏下方的「已固定版块」常驻区 (不随下方全部版块列表滚动)
            PinnedForumsFixedRowSection(
                pinnedForums = pinnedForums,
                scrollState = pinnedRowScrollState,
                activeDrag = activeDrag,
                isHoveringDropZone = isHoveringPinnedZone,
                targetInsertIndex = targetInsertIndex,
                notice = editorUiState.notice,
                onDropZonePositioned = { coords ->
                    val root = rootCoordinates
                    if (root != null && root.isAttached && coords.isAttached) {
                        val topLeft = root.localPositionOf(
                            sourceCoordinates = coords,
                            relativeToSource = Offset.Zero
                        )
                        pinnedDropZoneBounds = Rect(
                            left = topLeft.x,
                            top = topLeft.y,
                            right = topLeft.x + coords.size.width,
                            bottom = topLeft.y + coords.size.height
                        )
                    }
                },
                onItemPositioned = { nodeId, coords ->
                    val root = rootCoordinates
                    if (root != null && root.isAttached && coords.isAttached) {
                        val topLeft = root.localPositionOf(
                            sourceCoordinates = coords,
                            relativeToSource = Offset.Zero
                        )
                        pinnedItemBounds[nodeId] = Rect(
                            left = topLeft.x,
                            top = topLeft.y,
                            right = topLeft.x + coords.size.width,
                            bottom = topLeft.y + coords.size.height
                        )
                    }
                },
                onItemDisposed = { nodeId ->
                    pinnedItemBounds.remove(key = nodeId)
                },
                onDeleteClick = { forum ->
                    // 在该芯片精确位置引爆 MIUI 风格碎裂小球动画
                    pinnedItemBounds[forum.nodeId]?.let { bounds ->
                        shatterController.trigger(
                            bounds = bounds,
                            palette = shatterPalette,
                            density = density
                        )
                    }
                    haptic.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.LongPress)
                    onUnpinForum(forum)
                },
                onStartReorderDrag = { forum, chipCoords, localTouch ->
                    val root = rootCoordinates ?: return@PinnedForumsFixedRowSection
                    if (!root.isAttached || !chipCoords.isAttached) return@PinnedForumsFixedRowSection
                    haptic.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.LongPress)
                    val pointerInRoot = root.localPositionOf(
                        sourceCoordinates = chipCoords,
                        relativeToSource = localTouch
                    )
                    activeDrag = ActiveForumDrag(
                        forum = forum,
                        fromPinnedRow = true,
                        pointerInRoot = pointerInRoot,
                        grabOffset = localTouch,
                        chipSize = chipCoords.size
                    )
                },
                onDragDelta = { dragAmount ->
                    activeDrag = activeDrag?.let { current ->
                        current.copy(pointerInRoot = current.pointerInRoot + dragAmount)
                    }
                },
                onDragEnd = {
                    val finished = activeDrag
                    activeDrag = null
                    if (finished != null) {
                        val hovering = isPointerInsideDropZone(
                            drag = finished,
                            dropZone = pinnedDropZoneBounds,
                            verticalMarginPx = dropZoneMarginPx
                        )
                        val insertAt = computeTargetInsertIndex(
                            drag = finished,
                            isHovering = hovering,
                            pinnedForums = latestPinnedForums,
                            pinnedItemBounds = pinnedItemBounds
                        )
                        if (hovering && insertAt != null) {
                            onMovePinnedForum(finished.forum, insertAt)
                        }
                    }
                },
                onDragCancel = { activeDrag = null }
            )
        },
        overlay = { latestRootCoords ->
            rootCoordinates = latestRootCoords

            // MIUI 删除碎裂小球粒子画布 (跨整个弹窗自由扩散, 不受任何子容器裁剪)
            ShatterParticleOverlay(controller = shatterController)

            // 跟随手指移动的悬浮版块镜像
            val currentDrag = activeDrag
            if (currentDrag != null) {
                DraggingForumGhost(
                    drag = currentDrag,
                    isHoveringDropZone = isHoveringPinnedZone
                )
            }
        }
    ) { contentShadingContext, topPadding ->
        val directoryListState = rememberLazyListState()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .overScrollVertical()
                .shadingSource(context = contentShadingContext),
            state = directoryListState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topPadding + 14.dp,
                bottom = navBottomPadding + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(space = 18.dp),
            flingBehavior = rememberOverscrollFlingBehavior { directoryListState }
        ) {
            when {
                editorUiState.isLoading && editorUiState.sections.isEmpty() -> {
                    item(key = "directory-loading") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            horizontalArrangement = Arrangement.spacedBy(
                                space = 12.dp,
                                alignment = Alignment.CenterHorizontally
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(size = 20.dp))
                            Text(
                                text = stringResource(resource = Res.string.loading),
                                fontSize = 14.sp,
                                color = uotanColors.onBackgroundSecondary
                            )
                        }
                    }
                }

                editorUiState.loadError != null && editorUiState.sections.isEmpty() -> {
                    item(key = "directory-error") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(space = 12.dp)
                        ) {
                            Text(
                                text = stringResource(resource = Res.string.pinned_forums_load_failed),
                                fontSize = 14.sp,
                                color = uotanColors.onBackgroundSecondary
                            )
                            Button(onClick = onRetryLoadCatalog) {
                                Text(text = stringResource(resource = Res.string.retry))
                            }
                        }
                    }
                }

                editorUiState.sections.isEmpty() -> {
                    item(key = "directory-empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(resource = Res.string.pinned_forums_empty_directory),
                                fontSize = 14.sp,
                                color = uotanColors.onBackgroundSecondary
                            )
                        }
                    }
                }

                else -> {
                    items(
                        items = editorUiState.sections,
                        key = { section -> "category_${section.category.nodeId}" }
                    ) { section ->
                        ForumCategoryFlexBlock(
                            section = section,
                            pinnedIds = pinnedIds,
                            draggingNodeId = activeDrag
                                ?.takeUnless { it.fromPinnedRow }
                                ?.forum
                                ?.nodeId,
                            onQuickTapPin = { forum ->
                                haptic.performHapticFeedback(
                                    hapticFeedbackType = HapticFeedbackType.TextHandleMove
                                )
                                onPinForumAt(forum, latestPinnedForums.size)
                            },
                            onStartDragFromCatalog = { forum, chipCoords, localTouch ->
                                val root = rootCoordinates ?: return@ForumCategoryFlexBlock
                                if (!root.isAttached || !chipCoords.isAttached) {
                                    return@ForumCategoryFlexBlock
                                }
                                haptic.performHapticFeedback(
                                    hapticFeedbackType = HapticFeedbackType.LongPress
                                )
                                val pointerInRoot = root.localPositionOf(
                                    sourceCoordinates = chipCoords,
                                    relativeToSource = localTouch
                                )
                                activeDrag = ActiveForumDrag(
                                    forum = forum,
                                    fromPinnedRow = false,
                                    pointerInRoot = pointerInRoot,
                                    grabOffset = localTouch,
                                    chipSize = chipCoords.size
                                )
                            },
                            onDragDelta = { dragAmount ->
                                activeDrag = activeDrag?.let { current ->
                                    current.copy(pointerInRoot = current.pointerInRoot + dragAmount)
                                }
                            },
                            onDragEnd = {
                                val finished = activeDrag
                                activeDrag = null
                                if (finished != null) {
                                    val hovering = isPointerInsideDropZone(
                                        drag = finished,
                                        dropZone = pinnedDropZoneBounds,
                                        verticalMarginPx = dropZoneMarginPx
                                    )
                                    val insertAt = computeTargetInsertIndex(
                                        drag = finished,
                                        isHovering = hovering,
                                        pinnedForums = latestPinnedForums,
                                        pinnedItemBounds = pinnedItemBounds
                                    )
                                    if (hovering && insertAt != null) {
                                        onPinForumAt(finished.forum, insertAt)
                                    }
                                }
                            },
                            onDragCancel = { activeDrag = null }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 标题栏下方固定的「已固定版块」常驻行区域
 * 展示已固定版块列表、实时拖拽插入占位槽与提示条
 * @param pinnedForums 当前已固定版块有序列表
 * @param scrollState 固定行的水平滚动状态
 * @param activeDrag 当前正在进行的拖拽状态
 * @param isHoveringDropZone 拖拽手指是否悬停在本区域上方
 * @param targetInsertIndex 拖拽悬停时的目标插入位置下标
 * @param notice 一次性轻提示消息
 * @param onDropZonePositioned 落点区位置更新回调
 * @param onItemPositioned 单个已固定芯片位置更新回调
 * @param onItemDisposed 单个已固定芯片移除时的清理回调
 * @param onDeleteClick 点击右上角删除按钮的回调
 * @param onStartReorderDrag 长按开始行内重排拖拽的回调
 * @param onDragDelta 拖拽增量回调
 * @param onDragEnd 拖拽松手回调
 * @param onDragCancel 拖拽取消回调
 */
@Composable
private fun PinnedForumsFixedRowSection(
    pinnedForums: List<Forum>,
    scrollState: androidx.compose.foundation.ScrollState,
    activeDrag: ActiveForumDrag?,
    isHoveringDropZone: Boolean,
    targetInsertIndex: Int?,
    notice: PinnedForumNotice?,
    onDropZonePositioned: (LayoutCoordinates) -> Unit,
    onItemPositioned: (Long, LayoutCoordinates) -> Unit,
    onItemDisposed: (Long) -> Unit,
    onDeleteClick: (Forum) -> Unit,
    onStartReorderDrag: (Forum, LayoutCoordinates, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val dropZoneShape = ContinuousRoundedRectangle(size = 20.dp)
    val dropZoneBorderColor by animateColorAsState(
        targetValue = if (isHoveringDropZone) {
            uotanColors.filledButton.copy(alpha = 0.72f)
        } else {
            uotanColors.onCardSecondary.copy(alpha = 0.10f)
        }
    )
    val dropZoneBgColor by animateColorAsState(
        targetValue = if (isHoveringDropZone) {
            uotanColors.filledButton.copy(alpha = 0.10f)
        } else {
            uotanColors.card.copy(alpha = 0.45f)
        }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        // 小标题 + 数量统计 + 操作引导/提示消息
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(resource = Res.string.pinned_forums_section_title),
                    style = optionGroupTitleTextStyle().copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = uotanColors.onBackgroundPrimary
                    )
                )
                Text(
                    modifier = Modifier
                        .background(
                            color = uotanColors.filledButton.copy(alpha = 0.14f),
                            shape = ContinuousRoundedRectangle(size = 99.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    text = "${pinnedForums.size}/${PinnedForumStore.MAX_PINNED_FORUMS}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = uotanColors.filledButton
                )
            }

            val noticeText = when (notice) {
                PinnedForumNotice.LoginRequired ->
                    stringResource(resource = Res.string.pinned_forums_login_required)
                is PinnedForumNotice.LimitReached ->
                    stringResource(resource = Res.string.pinned_forums_limit_reached, notice.maxCount)
                is PinnedForumNotice.OperationFailed ->
                    notice.message.ifEmpty { stringResource(resource = Res.string.pinned_forums_load_failed) }
                null -> null
            }

            Text(
                text = noticeText ?: stringResource(resource = Res.string.pinned_forums_drag_hint),
                fontSize = 11.sp,
                color = if (noticeText != null) {
                    uotanColors.filledButton
                } else {
                    uotanColors.onBackgroundSecondary
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 固定 Row 容器 (接收下方拖拽落点, 超出宽度时可横向滑动)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .onGloballyPositioned(onGloballyPositioned = onDropZonePositioned)
                .clip(shape = dropZoneShape)
                .background(color = dropZoneBgColor, shape = dropZoneShape)
                .border(
                    width = if (isHoveringDropZone) 1.5.dp else 1.dp,
                    color = dropZoneBorderColor,
                    shape = dropZoneShape
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            val draggingPinnedId = activeDrag?.takeIf { it.fromPinnedRow }?.forum?.nodeId
            val displayItems = remember(key1 = pinnedForums, key2 = draggingPinnedId) {
                if (draggingPinnedId == null) pinnedForums
                else pinnedForums.filterNot { it.nodeId == draggingPinnedId }
            }

            if (displayItems.isEmpty() && !isHoveringDropZone) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    text = stringResource(resource = Res.string.pinned_forums_empty_hint),
                    fontSize = 13.sp,
                    color = uotanColors.onBackgroundSecondary
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(state = scrollState)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(space = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    displayItems.forEachIndexed { index, forum ->
                        if (isHoveringDropZone && targetInsertIndex == index && activeDrag != null) {
                            PinnedDropSlotPlaceholder(title = activeDrag.forum.title)
                        }
                        PinnedForumChip(
                            forum = forum,
                            onPositioned = { coords -> onItemPositioned(forum.nodeId, coords) },
                            onDisposed = { onItemDisposed(forum.nodeId) },
                            onDeleteClick = { onDeleteClick(forum) },
                            onStartReorderDrag = { coords, offset ->
                                onStartReorderDrag(forum, coords, offset)
                            },
                            onDragDelta = onDragDelta,
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel
                        )
                    }
                    if (isHoveringDropZone &&
                        (targetInsertIndex == null || targetInsertIndex >= displayItems.size) &&
                        activeDrag != null
                    ) {
                        PinnedDropSlotPlaceholder(title = activeDrag.forum.title)
                    }
                }
            }
        }
    }
}

/**
 * 固定行中的单个已固定版块芯片, 右上角带圆形删除按钮, 支持长按拖拽重排
 * @param forum 已固定的版块数据
 * @param onPositioned 芯片位置上报回调 (用于排序计算与碎裂粒子出生区域)
 * @param onDisposed 芯片移出组合时的清理回调
 * @param onDeleteClick 点击右上角删除按钮的回调
 * @param onStartReorderDrag 长按开始行内重排拖拽的回调
 * @param onDragDelta 拖拽位移增量回调
 * @param onDragEnd 拖拽结束回调
 * @param onDragCancel 拖拽取消回调
 */
@Composable
private fun PinnedForumChip(
    forum: Forum,
    onPositioned: (LayoutCoordinates) -> Unit,
    onDisposed: () -> Unit,
    onDeleteClick: () -> Unit,
    onStartReorderDrag: (LayoutCoordinates, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var chipCoordinates by remember { mutableStateOf<LayoutCoordinates?>(value = null) }
    val latestOnStartDrag by rememberUpdatedState(newValue = onStartReorderDrag)
    val latestOnDragDelta by rememberUpdatedState(newValue = onDragDelta)
    val latestOnDragEnd by rememberUpdatedState(newValue = onDragEnd)
    val latestOnDragCancel by rememberUpdatedState(newValue = onDragCancel)

    DisposableEffect(key1 = forum.nodeId) {
        onDispose { onDisposed() }
    }

    Box(
        modifier = Modifier
            .onGloballyPositioned { coords ->
                chipCoordinates = coords
                onPositioned(coords)
            }
            .pointerInput(key1 = forum.nodeId) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        chipCoordinates?.let { coords ->
                            latestOnStartDrag(coords, offset)
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        latestOnDragDelta(dragAmount)
                    },
                    onDragEnd = { latestOnDragEnd() },
                    onDragCancel = { latestOnDragCancel() }
                )
            }
    ) {
        // 芯片主体 (右上预留 6dp 给悬浮删除角标)
        Box(
            modifier = Modifier
                .padding(top = 6.dp, end = 6.dp)
                .clip(shape = ContinuousRoundedRectangle(size = 14.dp))
                .background(color = uotanColors.card.copy(alpha = 0.92f))
                .border(
                    width = 1.dp,
                    color = uotanColors.filledButton.copy(alpha = 0.24f),
                    shape = ContinuousRoundedRectangle(size = 14.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = forum.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = uotanColors.onCardPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 右上角删除角标按钮
        Box(
            modifier = Modifier
                .align(alignment = Alignment.TopEnd)
                .size(size = 18.dp)
                .clip(shape = ContinuousRoundedRectangle(size = 99.dp))
                .background(color = uotanColors.onBackgroundSecondary.copy(alpha = 0.85f))
                .clickable(onClick = onDeleteClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(size = 10.dp),
                painter = painterResource(resource = Res.drawable.close),
                contentDescription = null,
                tint = uotanColors.background
            )
        }
    }
}

/**
 * 拖拽悬停在已固定行上时展示的插入占位槽
 * @param title 正在拖拽的版块标题 (用于自动撑开接近真实芯片的预览宽度)
 */
@Composable
private fun PinnedDropSlotPlaceholder(title: String) {
    val shape = ContinuousRoundedRectangle(size = 14.dp)
    Box(
        modifier = Modifier
            .padding(top = 6.dp, end = 4.dp)
            .clip(shape = shape)
            .background(color = uotanColors.filledButton.copy(alpha = 0.16f))
            .border(
                width = 1.5.dp,
                color = uotanColors.filledButton.copy(alpha = 0.65f),
                shape = shape
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title.ifEmpty { stringResource(resource = Res.string.pinned_forums_drop_here) },
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = uotanColors.filledButton,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 单个分区的展示块: 顶部为分区 subtitle, 下方使用 [FlowRow] (Flex) 弹性排布版块列表
 * @param section 分区及其下属版块列表
 * @param pinnedIds 当前已固定版块的节点 ID 集合
 * @param draggingNodeId 当前正从目录拖起的版块 ID
 * @param onQuickTapPin 点击未固定版块快速追加固定回调
 * @param onStartDragFromCatalog 长按目录版块开始拖拽的回调
 * @param onDragDelta 拖拽位移增量回调
 * @param onDragEnd 拖拽松手回调
 * @param onDragCancel 拖拽取消回调
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ForumCategoryFlexBlock(
    section: ForumCategorySection,
    pinnedIds: Set<Long>,
    draggingNodeId: Long?,
    onQuickTapPin: (Forum) -> Unit,
    onStartDragFromCatalog: (Forum, LayoutCoordinates, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val categoryTitle = if (section.category.nodeId == 0L || section.category.title.isBlank()) {
        stringResource(resource = Res.string.pinned_forums_other_category)
    } else {
        section.category.title
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 10.dp)
    ) {
        // 分区 subtitle
        Text(
            modifier = Modifier.padding(horizontal = 4.dp),
            text = categoryTitle,
            style = optionGroupTitleTextStyle().copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        )

        // Flex 弹性换行排布版块芯片
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
            verticalArrangement = Arrangement.spacedBy(space = 8.dp)
        ) {
            section.forums.forEach { forum ->
                val isPinned = forum.nodeId in pinnedIds
                val isBeingDragged = forum.nodeId == draggingNodeId
                CatalogForumChip(
                    forum = forum,
                    isPinned = isPinned,
                    isBeingDragged = isBeingDragged,
                    onQuickTapPin = { onQuickTapPin(forum) },
                    onStartDrag = { coords, offset ->
                        onStartDragFromCatalog(forum, coords, offset)
                    },
                    onDragDelta = onDragDelta,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }
        }
    }
}

/**
 * 全部版块目录中的单个版块芯片, 支持长按拖入上方固定行或轻点快速固定
 * @param forum 版块数据
 * @param isPinned 该版块是否已在上方固定行中
 * @param isBeingDragged 该版块是否正被拖起
 * @param onQuickTapPin 轻点未固定版块的快捷固定回调
 * @param onStartDrag 长按开始拖拽回调
 * @param onDragDelta 拖拽位移增量回调
 * @param onDragEnd 拖拽结束回调
 * @param onDragCancel 拖拽取消回调
 */
@Composable
private fun CatalogForumChip(
    forum: Forum,
    isPinned: Boolean,
    isBeingDragged: Boolean,
    onQuickTapPin: () -> Unit,
    onStartDrag: (LayoutCoordinates, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var chipCoordinates by remember { mutableStateOf<LayoutCoordinates?>(value = null) }
    val latestOnQuickTap by rememberUpdatedState(newValue = onQuickTapPin)
    val latestOnStartDrag by rememberUpdatedState(newValue = onStartDrag)
    val latestOnDragDelta by rememberUpdatedState(newValue = onDragDelta)
    val latestOnDragEnd by rememberUpdatedState(newValue = onDragEnd)
    val latestOnDragCancel by rememberUpdatedState(newValue = onDragCancel)

    val chipShape = ContinuousRoundedRectangle(size = 14.dp)
    val bgColor by animateColorAsState(
        targetValue = when {
            isPinned -> uotanColors.filledButton.copy(alpha = 0.12f)
            else -> uotanColors.card.copy(alpha = 0.82f)
        }
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isPinned -> uotanColors.filledButton.copy(alpha = 0.35f)
            else -> uotanColors.onCardSecondary.copy(alpha = 0.10f)
        }
    )
    val chipAlpha by animateFloatAsState(
        targetValue = if (isBeingDragged) 0.28f else 1f
    )

    Row(
        modifier = Modifier
            .graphicsLayer { alpha = chipAlpha }
            .onGloballyPositioned { chipCoordinates = it }
            .clip(shape = chipShape)
            .background(color = bgColor, shape = chipShape)
            .border(width = 1.dp, color = borderColor, shape = chipShape)
            .then(
                if (!isPinned) {
                    Modifier
                        .pointerInput(key1 = forum.nodeId) {
                            detectTapGestures(onTap = { latestOnQuickTap() })
                        }
                        .pointerInput(key1 = forum.nodeId) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { offset ->
                                    chipCoordinates?.let { coords ->
                                        latestOnStartDrag(coords, offset)
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    latestOnDragDelta(dragAmount)
                                },
                                onDragEnd = { latestOnDragEnd() },
                                onDragCancel = { latestOnDragCancel() }
                            )
                        }
                } else Modifier
            )
            .padding(horizontal = 13.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(space = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = forum.title,
            fontSize = 14.sp,
            fontWeight = if (isPinned) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isPinned) uotanColors.filledButton else uotanColors.onCardPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isPinned) {
            Icon(
                modifier = Modifier.size(size = 13.dp),
                painter = painterResource(resource = Res.drawable.check),
                contentDescription = null,
                tint = uotanColors.filledButton
            )
        }
    }
}

/**
 * 跨区域拖拽时悬浮在手指下方的版块镜像芯片
 * @param drag 当前拖拽状态快照
 * @param isHoveringDropZone 是否已进入上方固定行落点区
 */
@Composable
private fun DraggingForumGhost(
    drag: ActiveForumDrag,
    isHoveringDropZone: Boolean
) {
    val scale by animateFloatAsState(
        targetValue = if (isHoveringDropZone) 1.08f else 1.04f,
        animationSpec = UotanMotion.fastSpatial()
    )
    val ghostShape = ContinuousRoundedRectangle(size = 14.dp)
    val offsetX = (drag.pointerInRoot.x - drag.grabOffset.x).roundToInt()
    val offsetY = (drag.pointerInRoot.y - drag.grabOffset.y).roundToInt()

    Box(
        modifier = Modifier
            .offset { IntOffset(x = offsetX, y = offsetY) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 14.dp,
                shape = ghostShape,
                ambientColor = uotanColors.filledButton.copy(alpha = 0.25f),
                spotColor = uotanColors.filledButton.copy(alpha = 0.32f)
            )
            .clip(shape = ghostShape)
            .background(
                color = if (isHoveringDropZone) {
                    uotanColors.filledButton
                } else {
                    uotanColors.card
                },
                shape = ghostShape
            )
            .border(
                width = 1.5.dp,
                color = uotanColors.filledButton,
                shape = ghostShape
            )
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text = drag.forum.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isHoveringDropZone) {
                uotanColors.onFilledButton
            } else {
                uotanColors.onCardPrimary
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 判断当前拖拽手指是否处于上方固定行落点区 (垂直方向带磁吸扩展边距)
 * @param drag 当前拖拽状态
 * @param dropZone 固定行在弹窗根坐标系下的矩形范围
 * @param verticalMarginPx 上下扩展的磁吸像素容差
 * @return 是否命中落点区
 */
private fun isPointerInsideDropZone(
    drag: ActiveForumDrag?,
    dropZone: Rect?,
    verticalMarginPx: Float
): Boolean {
    if (drag == null || dropZone == null) return false
    val p = drag.pointerInRoot
    return p.x >= dropZone.left - verticalMarginPx &&
        p.x <= dropZone.right + verticalMarginPx &&
        p.y >= dropZone.top - verticalMarginPx &&
        p.y <= dropZone.bottom + verticalMarginPx
}

/**
 * 根据拖拽手指水平坐标与各已固定芯片中心点, 自动计算目标排序插入下标
 * @param drag 当前拖拽状态
 * @param isHovering 手指是否处于落点区内
 * @param pinnedForums 当前已固定版块有序列表
 * @param pinnedItemBounds 各已固定芯片在弹窗根坐标系下的位置映射
 * @return 目标插入下标 (从 0 开始), 未命中落点区时返回 null
 */
private fun computeTargetInsertIndex(
    drag: ActiveForumDrag?,
    isHovering: Boolean,
    pinnedForums: List<Forum>,
    pinnedItemBounds: Map<Long, Rect>
): Int? {
    if (drag == null || !isHovering) return null
    val remaining = if (drag.fromPinnedRow) {
        pinnedForums.filterNot { it.nodeId == drag.forum.nodeId }
    } else {
        pinnedForums
    }
    if (remaining.isEmpty()) return 0

    val pointerX = drag.pointerInRoot.x
    for (index in remaining.indices) {
        val bounds = pinnedItemBounds[remaining[index].nodeId] ?: continue
        if (pointerX < bounds.center.x) {
            return index
        }
    }
    return remaining.size
}
