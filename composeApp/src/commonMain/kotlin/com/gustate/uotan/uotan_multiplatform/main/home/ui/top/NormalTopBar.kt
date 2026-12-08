package com.gustate.uotan.uotan_multiplatform.main.home.ui.top

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeTab
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.gustate.uotan.uotan_multiplatform.ui.widget.tabrow.UotanTabRow
import com.gustate.uotan.uotan_multiplatform.ui.widget.tabrow.UotanTabRowDefaults
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.edit
import uotan_multiplatform.composeapp.generated.resources.home_edit_icon
import uotan_multiplatform.composeapp.generated.resources.home_new_post
import uotan_multiplatform.composeapp.generated.resources.latest
import uotan_multiplatform.composeapp.generated.resources.mine_icon_settings
import uotan_multiplatform.composeapp.generated.resources.post
import uotan_multiplatform.composeapp.generated.resources.recommend
import uotan_multiplatform.composeapp.generated.resources.search
import uotan_multiplatform.composeapp.generated.resources.search_all
import uotan_multiplatform.composeapp.generated.resources.search_bar_icon

/**
 * 首页标准顶栏；标签严格对应当前可渲染的最新与推荐两页。
 */
@Composable
fun NormalTopBar(
    modifier: Modifier = Modifier,
    shadingContext: ShadingContext,
    paddingValues: PaddingValues,
    tabs: List<HomeTab>,
    searchContent: String = "",
    selectedTabIndex: Int = 0,
    onSearchClick: () -> Unit = {},
    onNewPostClick: () -> Unit = {},
    onTabChange: (Int) -> Unit = {},
    onEditPinnedClick: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .background(color = uotanColors.background)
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
                        text = searchContent.ifEmpty {
                            stringResource(resource = Res.string.search_all)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (searchContent.isNotEmpty()) {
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
