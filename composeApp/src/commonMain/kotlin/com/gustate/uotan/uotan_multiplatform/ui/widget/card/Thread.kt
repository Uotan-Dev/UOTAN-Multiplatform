package com.gustate.uotan.uotan_multiplatform.ui.widget.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.comment_count
import uotan_multiplatform.composeapp.generated.resources.post_icon_reply_count
import uotan_multiplatform.composeapp.generated.resources.post_icon_view_count
import uotan_multiplatform.composeapp.generated.resources.view_count

@Composable
fun Thread(
    modifier: Modifier = Modifier,
    title: String,
    description: String? = null,
    coverUrl: String? = null,
    author: String,
    avatarUrl: String,
    timestamp: Long,
    topic: String? = null,
    viewCount: String,
    replyCount: String,
    onThreadClick: () -> Unit,
) {
    Card (
        modifier = modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 14.dp),
        shape = ContinuousRoundedRectangle(size = 14.dp),
        colors = CardDefaults.cardColors().copy(containerColor = uotanColors.card),
        onClick = onThreadClick
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 10.dp)
        ) {
            coverUrl?.let {
                AsyncImage(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth()
                        .height(height = 150.dp)
                        .clip(shape = ContinuousRoundedRectangle(size = 8.dp))
                        .background(color = uotanColors.errorCard),
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
            }
            Row(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    modifier = Modifier
                        .size(size = 30.dp)
                        .clip(shape = CircleShape)
                        .background(color = uotanColors.errorCard),
                    model = avatarUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
                Column(
                    modifier = Modifier
                        .padding(start = 10.dp)
                ) {
                    Text(
                        text = author,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = uotanColors.onCardPrimary
                    )
                    Text(
                        modifier = Modifier
                            .padding(top = 2.dp),
                        text = Utils.formatTimestamp(timestamp = timestamp),
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = uotanColors.onCardSecondary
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
                color = uotanColors.onCardPrimary
            )
            description?.let {
                Text(
                    modifier = Modifier
                        .padding(top = 6.dp),
                    text = it,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = uotanColors.onCardSecondary
                )
            }
            topic?.let {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .height(height = 20.dp)
                        .clip(shape = ContinuousRoundedRectangle(size = 4.dp))
                        .background(color = uotanColors.background),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        modifier = Modifier
                            .padding(horizontal = 6.dp),
                        text = it,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        color = uotanColors.onCardSecondary
                    )
                }
            }
            Row(
                modifier = Modifier
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(size = 14.dp),
                    painter = painterResource(resource = Res.drawable.post_icon_view_count),
                    contentDescription = stringResource(resource = Res.string.view_count),
                    tint = uotanColors.onCardSecondary
                )
                Text(
                    modifier = Modifier
                        .padding(start = 5.dp),
                    text = viewCount,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    color = uotanColors.onCardSecondary
                )
                Icon(
                    modifier = Modifier
                        .padding(start = 30.dp)
                        .size(size = 14.dp),
                    painter = painterResource(resource = Res.drawable.post_icon_reply_count),
                    contentDescription = stringResource(resource = Res.string.comment_count),
                    tint = uotanColors.onCardSecondary
                )
                Text(
                    modifier = Modifier
                        .padding(start = 5.dp),
                    text = replyCount,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    color = uotanColors.onCardSecondary
                )
            }
        }
    }
}