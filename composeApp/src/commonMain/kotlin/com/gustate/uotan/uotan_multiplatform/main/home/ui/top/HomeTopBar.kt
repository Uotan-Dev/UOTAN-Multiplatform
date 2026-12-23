package com.gustate.uotan.uotan_multiplatform.main.home.ui.top

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeTab
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.tabrow.UotanTabRow
import com.gustate.uotan.uotan_multiplatform.ui.widget.tabrow.UotanTabRowDefaults
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.edit
import uotan_multiplatform.composeapp.generated.resources.home
import uotan_multiplatform.composeapp.generated.resources.home_edit_icon
import uotan_multiplatform.composeapp.generated.resources.home_new_post
import uotan_multiplatform.composeapp.generated.resources.latest
import uotan_multiplatform.composeapp.generated.resources.post
import uotan_multiplatform.composeapp.generated.resources.recommend
import uotan_multiplatform.composeapp.generated.resources.search
import uotan_multiplatform.composeapp.generated.resources.search_all
import uotan_multiplatform.composeapp.generated.resources.search_bar_icon

/**
 * 首页顶栏可组函数实现
 * 在此处的搜索框实际上承担 Button 而非 Input 的功能
 * 分主题实现, 下述注释中搜索框与发帖按钮统称为主要工具
 * - [ThemeType.Uotan] - 顶部包含主要工具与标签页
 * - [ThemeType.Material] - 顶部包含主要工具与标签页
 * - [ThemeType.Ios] - 顶部包含标准标题栏包裹标签页
 * @param modifier 针对首页顶栏根可组函数的修饰符
 * @param shadingContext 光影效果的上下文
 * @param paddingValues 针对首页顶栏根可组函数的 [PaddingValues]
 * @param topBarState 供 [ThemeType.Ios] 内嵌可折叠 [TopAppBar] 使用的滚动状态
 * @param isHeaderHidden 沉浸滚动时是否收起顶栏主体 (仅保留下方 `UotanTabRow`)
 * @param searchHint 搜索框提示词
 * @param tabs 标签页中所包含的项目, [HomeTab] 实例 [List]
 * @param selectedTabIndex 被选中的标签项
 * @param onSearchClick 当搜索框被点击时触发的回调函数
 * @param onNewPostClick 当发布按钮被点击时触发的回调函数
 * @param onTabChange 当标签页所选中标签发生变化时触发的回调函数
 * @param onEditPinnedClick 当标签页的编辑按钮被点击时触发的回调函数
 */
@Composable
fun HomeTopBar(
    modifier: Modifier = Modifier,
    shadingContext: ShadingContext,
    paddingValues: PaddingValues,
    topBarState: TopBarState = rememberTopBarState(),
    isHeaderHidden: Boolean = false,
    searchHint: String = "",
    tabs: List<HomeTab>,
    selectedTabIndex: Int = 0,
    onSearchClick: () -> Unit = {},
    onNewPostClick: () -> Unit = {},
    onTabChange: (Int) -> Unit = {},
    onEditPinnedClick: () -> Unit = {},
) {
    val isIosTheme = uotanThemes.themeType is ThemeType.Ios

    // 去掉先前糊死毛玻璃的实色 background, 把底色透明度与模糊全权交给 topBarShading
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shading(
                style = uotanShadingStyles.topBarShading(
                    context = shadingContext
                ),
                shape = ContinuousRoundedRectangle(size = 16.dp)
            ),
    ) {
        Column(
            modifier = Modifier.padding(
                top = paddingValues.calculateTopPadding(),
                bottom = 6.dp,
                start = 12.dp,
                end = 12.dp,
            )
        ) {
            // 沉浸下滑时只收起顶栏主体 (TopAppBar 或搜索发帖行), 保留下方 UotanTabRow 方便随时切版块
            AnimatedVisibility(
                visible = !isHeaderHidden,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                    expandFrom = Alignment.Top
                ) + fadeIn(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                ),
                exit = shrinkVertically(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                    shrinkTowards = Alignment.Top
                ) + fadeOut(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                )
            ) {
                Column {
                    if (isIosTheme) {
                        // iOS 主题下顶栏换成标准可折叠 TopAppBar, 搜索与发帖交给底部悬浮 HomeTaskBar
                        TopAppBar(
                            shadingContext = shadingContext,
                            topBarState = topBarState,
                            title = stringResource(resource = Res.string.home),
                            expandTitleMarginStart = 12.dp,
                            showLeftIcon = false,
                            enableShading = false,
                            windowInsets = WindowInsets(
                                left = 0.dp,
                                top = 0.dp,
                                right = 0.dp,
                                bottom = 0.dp
                            )
                        )
                    } else {
                        Row {
                            Row(
                                modifier = Modifier
                                    .height(height = 48.dp)
                                    .weight(weight = 1f)
                                    .clip(shape = ContinuousRoundedRectangle(size = 16.dp))
                                    .shading(
                                        style = uotanShadingStyles.cardShading(
                                            context = shadingContext
                                        ),
                                        shape = ContinuousRoundedRectangle(size = 16.dp)
                                    )
                                    .clickable(onClick = onSearchClick)
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(resource = Res.drawable.search_bar_icon),
                                    modifier = Modifier.padding(end = 12.dp),
                                    contentDescription = stringResource(resource = Res.string.search),
                                    tint = uotanColors.onBackgroundSecondary,
                                )
                                Text(
                                    text = searchHint.ifEmpty {
                                        stringResource(resource = Res.string.search_all)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = if (searchHint.isNotEmpty()) {
                                        uotanColors.onBackgroundPrimary
                                    } else {
                                        uotanColors.onBackgroundSecondary
                                    },
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(start = 10.dp)
                                    .size(size = 48.dp)
                                    .clip(shape = ContinuousRoundedRectangle(size = 16.dp))
                                    .shading(
                                        style = uotanShadingStyles
                                            .filledButtonShading(
                                                context = shadingContext
                                            ),
                                        shape = ContinuousRoundedRectangle(size = 16.dp)
                                    )
                                    .clickable(onClick = onNewPostClick),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(resource = Res.drawable.home_new_post),
                                    contentDescription = stringResource(resource = Res.string.post),
                                    tint = uotanColors.onFilledButton,
                                )
                            }
                        }
                        Spacer(
                            modifier = Modifier
                                .height(height = 8.dp)
                        )
                    }
                }
            }
            UotanTabRow(
                modifier = Modifier,
                selectedTabIndex = selectedTabIndex
                    .coerceIn(range = tabs.indices),
                containerColor = Color.Transparent,
                edgePadding = 0.dp,
                minTabWidth = 0.dp,
                shadingContext = shadingContext,
                actionIcon = painterResource(
                    resource = Res.drawable.home_edit_icon
                ),
                actionIconDes = stringResource(
                    resource = Res.string.edit
                ),
                actionIconSize = UotanTabRowDefaults.ActionIconSize,
                onActionClick = onEditPinnedClick
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == selectedTabIndex
                    val title = when (tab) {
                        HomeTab.Latest ->
                            stringResource(resource = Res.string.latest)
                        HomeTab.Recommended ->
                            stringResource(resource = Res.string.recommend)
                        is HomeTab.PinnedForum -> tab.forum.title
                    }
                    Text(
                        modifier = Modifier
                            .clip(
                                shape = ContinuousRoundedRectangle(
                                    size = 99.dp
                                )
                            )
                            .clickable(
                                onClick = {
                                    if (!isSelected)
                                        onTabChange(index)
                                },
                                interactionSource = remember {
                                    MutableInteractionSource()
                                }
                            )
                            .padding(
                                horizontal = UotanTabRowDefaults
                                    .HorizontalTextPadding,
                                vertical = when (uotanThemes.themeType) {
                                    is ThemeType.Uotan -> 4.dp
                                    is ThemeType.Ios -> 8.dp
                                    is ThemeType.Material -> 4.dp
                                }
                            ),
                        text = title,
                        fontSize = 18.sp,
                        color = if (isSelected) {
                            uotanColors.onBackgroundPrimary
                        } else uotanColors.onBackgroundSecondary,
                        fontWeight = if (isSelected) {
                            FontWeight.Bold
                        } else FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
