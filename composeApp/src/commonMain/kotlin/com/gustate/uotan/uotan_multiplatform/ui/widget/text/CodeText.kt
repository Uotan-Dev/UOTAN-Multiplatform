package com.gustate.uotan.uotan_multiplatform.ui.widget.text

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.capsule.ContinuousRoundedRectangle

@Composable
fun CodeText(
    modifier: Modifier = Modifier,
    language: String,
    code: String,
    codeSize: TextUnit
) {
    Box(
        modifier = modifier
            .background(color = uotanColors.card)
            .clip(shape = ContinuousRoundedRectangle(size = 12.dp))
            .padding(all = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = 28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = language,
                fontSize = codeSize,
                color = uotanColors.onCardSecondary
            )
        }
        when (code) {
            "kotlin" -> {
                SmilieText(
                    text = language,
                    fontSize = 14.sp,
                    color = uotanColors.onCardPrimary
                )
            }
            else -> {
                SmilieText(
                    text = language,
                    fontSize = 14.sp,
                    color = uotanColors.onCardPrimary
                )
            }
        }
    }
}