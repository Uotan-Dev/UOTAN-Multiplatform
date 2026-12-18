package com.gustate.uotan.uotan_multiplatform.ui.widget.card

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.user.UserAvatar
import com.gustate.uotan.uotan_multiplatform.ui.widget.user.UserAvatarUrls
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.comment_count
import uotan_multiplatform.composeapp.generated.resources.post_icon_reply_count
import uotan_multiplatform.composeapp.generated.resources.post_icon_view_count
import uotan_multiplatform.composeapp.generated.resources.view_count

/**
 * 信息流主题卡片组件, 支持顶部大封面模式与简介下方的自适应多图九宫格回退模式
 *
 * - 当 [coverUrl] 非空时按大封面模式在卡片最顶部 (用户信息之上) 展示单张封面图
 * - 当 [coverUrl] 为空且 [images] 非空时, 在简介下方、浏览信息上方按 1/2/3/4/6/9 档展示网格
 * - 网格最多渲染 9 张图, 通过 [onImageClick] 回传完整 [images] 列表与索引供大图画廊预览全部图片
 *
 * @param modifier 外部修饰符
 * @param title 主题标题
 * @param description 主题摘要, 为空时不展示
 * @param coverUrl 显式指定的大封面链接, 非空时优先走大封面模式
 * @param images 未设大封面时的首楼全部可预览图片列表
 * @param imageTotal 首楼真实图片总数, 大于网格展示数量时在末格显示 +N 角标
 * @param author 作者用户名
 * @param avatarUrls 作者多尺寸头像地址组, 交由 [UserAvatar] 按屏幕密度自动选档
 * @param timestamp 发布秒级时间戳
 * @param topic 主题话题或前缀标签, 为空时不展示
 * @param viewCount 浏览量展示文本
 * @param replyCount 回复数展示文本
 * @param onThreadClick 点击卡片主体回调
 * @param onImageClick 点击九宫格某张图片时的可选回调, 参数为完整图片列表与当前索引
 */
@Composable
fun Thread(
    modifier: Modifier = Modifier,
    title: String,
    description: String? = null,
    coverUrl: String? = null,
    images: List<String> = emptyList(),
    imageTotal: Int = images.size,
    author: String,
    avatarUrls: UserAvatarUrls? = null,
    timestamp: Long,
    topic: String? = null,
    viewCount: String,
    replyCount: String,
    onThreadClick: () -> Unit,
    onImageClick: ((images: List<String>, index: Int) -> Unit)? = null,
) {
    Card(
        modifier = modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 14.dp),
        shape = ContinuousRoundedRectangle(size = 14.dp),
        colors = CardDefaults.cardColors().copy(containerColor = uotanColors.card),
        onClick = onThreadClick,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 10.dp),
        ) {
            coverUrl?.takeIf(String::isNotBlank)?.let { url ->
                AsyncImage(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth()
                        .height(height = 150.dp)
                        .clip(shape = ContinuousRoundedRectangle(size = 8.dp))
                        .background(color = uotanColors.errorCard),
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
            }
            Row(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatar(
                    modifier = Modifier,
                    avatarUrls = avatarUrls,
                    username = author,
                    size = 30.dp,
                )
                Column(
                    modifier = Modifier
                        .padding(start = 10.dp),
                ) {
                    Text(
                        text = author,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = uotanColors.onCardPrimary,
                    )
                    Text(
                        modifier = Modifier
                            .padding(top = 2.dp),
                        text = Utils.formatTimestamp(timestamp = timestamp),
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = uotanColors.onCardSecondary,
                    )
                }
            }
            Text(
                modifier = Modifier
                    .padding(top = 12.dp),
                text = title,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = uotanColors.onCardPrimary,
            )
            description?.takeIf(String::isNotBlank)?.let { text ->
                Text(
                    modifier = Modifier
                        .padding(top = 6.dp),
                    text = text,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = uotanColors.onCardSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (coverUrl.isNullOrBlank() && images.isNotEmpty()) {
                ThreadImageGrid(
                    modifier = Modifier
                        .padding(top = 10.dp),
                    images = images,
                    imageTotal = imageTotal,
                    onImageClick = onImageClick,
                )
            }
            topic?.takeIf(String::isNotBlank)?.let { label ->
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .height(height = 20.dp)
                        .clip(shape = ContinuousRoundedRectangle(size = 4.dp))
                        .background(color = uotanColors.background),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        modifier = Modifier
                            .padding(horizontal = 6.dp),
                        text = label,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        color = uotanColors.onCardSecondary,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(size = 14.dp),
                    painter = painterResource(resource = Res.drawable.post_icon_view_count),
                    contentDescription = stringResource(resource = Res.string.view_count),
                    tint = uotanColors.onCardSecondary,
                )
                Text(
                    modifier = Modifier
                        .padding(start = 5.dp),
                    text = viewCount,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    color = uotanColors.onCardSecondary,
                )
                Icon(
                    modifier = Modifier
                        .padding(start = 30.dp)
                        .size(size = 14.dp),
                    painter = painterResource(resource = Res.drawable.post_icon_reply_count),
                    contentDescription = stringResource(resource = Res.string.comment_count),
                    tint = uotanColors.onCardSecondary,
                )
                Text(
                    modifier = Modifier
                        .padding(start = 5.dp),
                    text = replyCount,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    color = uotanColors.onCardSecondary,
                )
            }
        }
    }
}

/**
 * 主题卡片内的自适应多图网格, 对齐网页端 1/2/3/4/6/9 满行规则并限制宽屏最大尺寸
 * @param modifier 外部修饰符
 * @param images 首楼全部可预览图片列表
 * @param imageTotal 首楼真实图片总数
 * @param onImageClick 点击图片时的可选回调, 透传完整列表与点击位置
 */
@Composable
private fun ThreadImageGrid(
    modifier: Modifier = Modifier,
    images: List<String>,
    imageTotal: Int,
    onImageClick: ((images: List<String>, index: Int) -> Unit)?,
) {
    // 按 1/2/3/4/6/9 满行档位决定列数与展示张数, 避免网格尾部出现空洞
    val (columns, displayCount) = when {
        images.size >= 9 -> 3 to 9
        images.size >= 6 -> 3 to 6
        images.size >= 4 -> 2 to 4
        images.size == 3 -> 3 to 3
        images.size == 2 -> 2 to 2
        else -> 1 to 1
    }
    val visibleImages = images.take(n = displayCount)
    val effectiveTotal = imageTotal.coerceAtLeast(minimumValue = images.size)
    val overflowCount = (effectiveTotal - displayCount).coerceAtLeast(minimumValue = 0)
    // 外层给大圆角兜底, 多图内格再套一层 4.dp 精致小圆角, 告别生硬直角割手感
    val outerGridShape = ContinuousRoundedRectangle(size = 12.dp)
    val innerTileShape = ContinuousRoundedRectangle(size = 4.dp)

    if (columns == 1) {
        // 单张正文附图不撑满整行, 手机端占 62% 宽、宽屏封顶约 260.dp, 守住与通栏大封面的次元壁
        ThreadGridTile(
            modifier = modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(fraction = 0.62f)
                .aspectRatio(ratio = 4f / 3f),
            shape = ContinuousRoundedRectangle(size = 10.dp),
            imageUrl = visibleImages.first(),
            overflowCount = overflowCount,
            onClick = onImageClick?.let { callback -> { callback(images, 0) } },
        )
        return
    }

    val tileSpacing = if (displayCount == 2) 6.dp else 4.dp
    // 宽屏下限制网格最大宽度, 防止 2x2 或 3x3 正方形宫格把单张卡片撑得过高
    Column(
        modifier = modifier
            .widthIn(max = 540.dp)
            .fillMaxWidth()
            .clip(shape = outerGridShape),
        verticalArrangement = Arrangement.spacedBy(space = tileSpacing),
    ) {
        visibleImages.chunked(size = columns).forEachIndexed { rowIndex, rowImages ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(space = tileSpacing),
            ) {
                rowImages.forEachIndexed { colIndex, imageUrl ->
                    val globalIndex = rowIndex * columns + colIndex
                    val isLastTile = globalIndex == visibleImages.lastIndex
                    ThreadGridTile(
                        modifier = Modifier
                            .weight(weight = 1f)
                            .aspectRatio(ratio = 1f),
                        shape = innerTileShape,
                        imageUrl = imageUrl,
                        overflowCount = if (isLastTile) overflowCount else 0,
                        onClick = onImageClick?.let { callback -> { callback(images, globalIndex) } },
                    )
                }
            }
        }
    }
}

/**
 * 多图网格中的单个图片单元, 自带小圆角裁切, 末格存在未展示图片时叠加 +N 半透明角标
 * @param modifier 单元修饰符
 * @param shape 单元裁切圆角形状
 * @param imageUrl 图片链接
 * @param overflowCount 剩余未展示图片数量, 大于 0 时展示 +N 遮罩
 * @param onClick 可选点击回调, 为空时不拦截外层卡片点击
 */
@Composable
private fun ThreadGridTile(
    modifier: Modifier,
    shape: Shape,
    imageUrl: String,
    overflowCount: Int,
    onClick: (() -> Unit)?,
) {
    val clippedModifier = modifier.clip(shape = shape)
    val clickableModifier = if (onClick != null) {
        clippedModifier.clickable(onClick = onClick)
    } else {
        clippedModifier
    }
    Box(
        modifier = clickableModifier
            .background(color = uotanColors.background),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            modifier = Modifier.fillMaxSize(),
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
        )
        if (overflowCount > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+$overflowCount",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
