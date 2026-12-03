package com.gustate.uotan.uotan_multiplatform.ui.widget.user

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key.Companion.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eygraber.compose.placeholder.PlaceholderHighlight
import com.eygraber.compose.placeholder.fade
import com.eygraber.compose.placeholder.placeholder
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.Utils.formatTimestamp
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.error_occurred
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.publish_time_fetch_failed
import uotan_multiplatform.composeapp.generated.resources.username_fetch_failed

@Composable
fun ContentAuthorInfo(
    modifier: Modifier = Modifier,
    avatarUrls: UserAvatarUrls?,
    username: String?,
    publishTime: Long?,
    isLoading: Boolean,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .clickable {
                onClick()
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserAvatar(
            modifier = Modifier
                .padding(vertical = 2.dp),
            avatarUrls = avatarUrls,
            username = username,
            size = 36.dp,
            isLoading = isLoading,
        )
        Column(
            modifier = Modifier
                .padding(horizontal = 10.dp),
        ) {
            Text(
                modifier = Modifier
                    .placeholder(
                        visible = isLoading,
                        color = uotanColors.onBackgroundSecondary,
                        shape = ContinuousRoundedRectangle(size = 10.dp),
                        highlight = PlaceholderHighlight.fade(
                            highlightColor = uotanColors.background,
                        ),
                    ),
                text = when{
                    isLoading ->
                        stringResource(resource = Res.string.loading)
                    username == null ->
                        stringResource(resource = Res.string.username_fetch_failed)
                    else -> username
                },
                color = uotanColors.onBackgroundPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.W800
            )
            Text(
                modifier = Modifier
                    .placeholder(
                        visible = isLoading,
                        color = uotanColors.onBackgroundSecondary,
                        shape = ContinuousRoundedRectangle(size = 6.dp),
                        highlight = PlaceholderHighlight.fade(
                            highlightColor = uotanColors.background,
                        ),
                    ),
                text = when {
                    isLoading ->
                        stringResource(resource = Res.string.loading)
                    publishTime == null ->
                        stringResource(resource = Res.string.publish_time_fetch_failed)
                    else -> formatTimestamp(timestamp = publishTime)
                },
                color = uotanColors.onBackgroundSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.W400
            )
        }
    }
}