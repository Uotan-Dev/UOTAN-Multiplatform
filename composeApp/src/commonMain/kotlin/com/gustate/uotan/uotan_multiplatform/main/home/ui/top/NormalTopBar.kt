package com.gustate.uotan.uotan_multiplatform.main.home.ui.top

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanBlurStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.home_new_post
import uotan_multiplatform.composeapp.generated.resources.latest
import uotan_multiplatform.composeapp.generated.resources.post
import uotan_multiplatform.composeapp.generated.resources.recommend
import uotan_multiplatform.composeapp.generated.resources.search
import uotan_multiplatform.composeapp.generated.resources.search_all
import uotan_multiplatform.composeapp.generated.resources.search_bar_icon

/** 首页标准顶栏；标签严格对应当前可渲染的最新与推荐两页。 */
@Composable
fun NormalTopBar(
    modifier: Modifier = Modifier,
    hazeState: HazeState,
    paddingValues: PaddingValues,
    searchContent: String = "",
    selectedTabIndex: Int = 0,
    onSearchClick: () -> Unit = {},
    onNewPostClick: () -> Unit = {},
    onTabChange: (Int) -> Unit = {},
) {
    val labels = listOf(Res.string.latest, Res.string.recommend)
    Box(
        modifier = modifier
            .background(color = uotanColors.background)
            .fillMaxWidth()
            .hazeSource(state = hazeState, zIndex = 1f)
            .hazeBlur(
                input = HazeInput.Sources(state = hazeState),
                style = uotanBlurStyles.topBarBlurStyle(),
            ),
    ) {
        Column(
            modifier = Modifier.padding(
                top = paddingValues.calculateTopPadding(),
                bottom = 6.dp,
                start = 12.dp,
                end = 12.dp,
            ),
        ) {
            Row {
                Row(
                    modifier = Modifier
                        .height(height = 48.dp)
                        .weight(weight = 1f)
                        .clip(shape = ContinuousRoundedRectangle(size = 16.dp))
                        .hazeBlur(
                            input = HazeInput.Sources(state = hazeState),
                            style = uotanBlurStyles.cardBlurStyle(),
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
                        .hazeBlur(
                            input = HazeInput.Sources(state = hazeState),
                            style = uotanBlurStyles.filledButtonBlurStyle(),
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
            SecondaryTabRow(
                modifier = Modifier.height(height = 38.dp),
                selectedTabIndex = selectedTabIndex.coerceIn(labels.indices),
                containerColor = Color.Transparent,
                divider = {},
            ) {
                labels.forEachIndexed { index, label ->
                    Tab(
                        selected = index == selectedTabIndex,
                        onClick = { onTabChange(index) },
                        text = {
                            Text(
                                text = stringResource(resource = label),
                                fontSize = 16.sp,
                                fontWeight = if (index == selectedTabIndex) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                            )
                        },
                    )
                }
            }
        }
    }
}
