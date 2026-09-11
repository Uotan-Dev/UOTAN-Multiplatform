package com.gustate.uotan.uotan_multiplatform.thread.detail.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.user.model.AvatarUrls
import com.gustate.uotan.uotan_multiplatform.utils.UserUtils.nameToAvatarDesc
import com.gustate.uotan.uotan_multiplatform.utils.forwardingPainter
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.avatar_description
import uotan_multiplatform.composeapp.generated.resources.mine_avatar_placeholder
import uotan_multiplatform.composeapp.generated.resources.user_name

fun PostDetailTopBar(
    navController: NavController,

) {

}

@Preview
@Composable
private fun UserInfoGroup(
    username: String = stringResource(resource = Res.string.user_name),
    avatarUrls: AvatarUrls = AvatarUrls()
) {
    // 头像
    val avatarUrl = avatarUrls.o
        ?: avatarUrls.l
        ?: avatarUrls.m
        ?: avatarUrls.s
        ?: avatarUrls.h
    AsyncImage(
        model = avatarUrl,
        contentDescription = nameToAvatarDesc(isLoading = false, userName = username),
        placeholder = forwardingPainter(
            painter = painterResource(resource = Res.drawable.mine_avatar_placeholder),
            colorFilter = ColorFilter.tint(color = uotanColors.card)
        ),
        error = forwardingPainter(
            painter = painterResource(resource = Res.drawable.mine_avatar_placeholder),
            colorFilter = ColorFilter.tint(color = uotanColors.card)
        ),
        contentScale = ContentScale.Crop,
    )
}