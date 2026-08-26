package com.gustate.uotan.uotan_multiplatform.section

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.follow

@Composable
fun SectionPage() {

}

@Composable
fun SectionInfo(
    appBarPadding: Dp
) {
    Column(
        modifier = Modifier
            .padding(
                top = 16.dp + appBarPadding,
                bottom = 16.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                modifier = Modifier
                    .size(size = 60.dp),
                model = "https://www.uotan.cn/img/forums/Xiaomi17Pro.png",
                contentDescription = "Xiaomi 17 Pro"
            )
            Text(
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .weight(weight = 1f),
                text = "Xiaomi 17 Pro",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            Button(
                onClick = {
                },
                colors = filledButtonColors(),
                shape = ContinuousRoundedRectangle(size = 16.dp)
            ) {
                Text(
                    text = stringResource(resource = Res.string.follow)
                )
            }
        }
        Text(
            modifier = Modifier
                .padding(top = 12.dp)
                .padding(horizontal = 24.dp),
            text = "徕卡光影大师 移动影像系统 ｜徕卡 5X 浮动潜望长焦｜妙享背屏｜第五代 骁龙 8 至尊版移动平台｜6300mAh 小米金沙江电池｜低功耗超级阳光屏"
        )
    }
}