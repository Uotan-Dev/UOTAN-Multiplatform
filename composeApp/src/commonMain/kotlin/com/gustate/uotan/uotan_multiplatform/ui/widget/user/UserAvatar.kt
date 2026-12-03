package com.gustate.uotan.uotan_multiplatform.ui.widget.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.eygraber.compose.placeholder.PlaceholderHighlight
import com.eygraber.compose.placeholder.fade
import com.eygraber.compose.placeholder.placeholder
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.UserUtils.nameToAvatarDesc
import com.gustate.uotan.uotan_multiplatform.utils.forwardingPainter
import org.jetbrains.compose.resources.painterResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.mine_avatar_placeholder

/**
 * 用户头像与头像框实现
 * 汩汩の开发提醒: 头像框不可以监听 Click 事件!
 * 参见: 《UOTAN-Multiplatform 共创文档》
 * @param modifier Modifier
 * @param avatarUrls 用户头像地址组
 * @param username 用户名称
 * @param size 头像尺寸
 * @param isLoading 是否正在加载
 */
@Composable
fun UserAvatar(
    modifier: Modifier = Modifier,
    avatarUrls: UserAvatarUrls?,
    username: String?,
    size: Dp,
    isLoading: Boolean = false
) {
    // 获取当前的 Density 并把 Dp 转成像素
    val density = LocalDensity.current
    val sizeInPx = with(receiver = density) { size.toPx() }
    // 选择并加载合适的头像 URL
    val avatarUrl = avatarUrls.selectAvatar(sizeInPx = sizeInPx)
    UserAvatar(
        modifier = modifier,
        avatarUrl = avatarUrl,
        username = username,
        size = size
    )
}

/**
 * 用户头像与头像框实现
 * 本重载仅在仅存在单一用户头像 Url 时调用
 * 汩汩の重要提醒: 请优先使用参数为 UserAvatarUrls 的重载
 * 汩汩の开发提醒: 头像框不可以监听 Click 事件!
 * 参见: 《UOTAN-Multiplatform 共创文档》
 * TODO: 头像框的实现
 * @param modifier Modifier
 * @param avatarUrl 用户头像地址
 * @param username 用户名称
 * @param size 头像尺寸
 * @param isLoading 是否正在加载
 */
@Composable
fun UserAvatar(
    modifier: Modifier = Modifier,
    avatarUrl: String?,
    username: String?,
    size: Dp,
    isLoading: Boolean = false
) {
    AsyncImage(
        modifier = modifier
            .size(size = size)
            .clip(shape = CircleShape)
            .background(color = uotanColors.elevatedButton)
            .placeholder(
                visible = isLoading,
                color = uotanColors.onBackgroundSecondary,
                shape = CircleShape,
                highlight = PlaceholderHighlight.fade(
                    highlightColor = uotanColors.background,
                ),
            ),
        model = avatarUrl,
        contentDescription = nameToAvatarDesc(
            isLoading = false,
            userName = username
        ),
        placeholder = forwardingPainter(
            painter = painterResource(resource = Res.drawable.mine_avatar_placeholder),
            colorFilter = ColorFilter.tint(color = uotanColors.onElevatedButton)
        ),
        error = forwardingPainter(
            painter = painterResource(resource = Res.drawable.mine_avatar_placeholder),
            colorFilter = ColorFilter.tint(color = uotanColors.onElevatedButton)
        ),
        contentScale = ContentScale.Crop,
    )
}

/**
 * 根据显示尺寸选择最合适的头像 URL
 * @param sizeInPx 头像显示尺寸 (px)
 * @return 最接近且不小于目标尺寸的 Url
 */
fun UserAvatarUrls?.selectAvatar(sizeInPx: Float): String? {
    if (this == null) return null
    return when {
        sizeInPx <= 48 -> s ?: m ?: l ?: h ?: o
        sizeInPx <= 96 -> m ?: l ?: h ?: o ?: s
        sizeInPx <= 192 -> l ?: h ?: o ?: m ?: s
        sizeInPx <= 384 -> h ?: o ?: l ?: m ?: s
        else -> o ?: h ?: l ?: m ?: s
    }
}