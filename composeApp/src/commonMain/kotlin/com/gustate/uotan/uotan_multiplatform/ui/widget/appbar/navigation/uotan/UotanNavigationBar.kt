package com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.uotan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanBlurStyles
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.blurEffect
import dev.chrisbanes.haze.hazeEffect

@Composable
fun UotanNavigationBar(
    modifier: Modifier = Modifier,
    hazeState: HazeState,
    paddingValues: PaddingValues,
    content: @Composable () -> Unit
) {
    val bottomBarBlurStyle = uotanBlurStyles.bottomBarBlurStyle()
    val bottomBarBlurProgressive = uotanBlurStyles.bottomBarBlurProgressive()
    Box(
        modifier = modifier
            .hazeEffect(state = hazeState) {
                blurEffect {
                    style = bottomBarBlurStyle
                    progressive = bottomBarBlurProgressive
                }
            }
    ) {
        Row(
            modifier = Modifier
                .padding(bottom = paddingValues.calculateBottomPadding())
                .fillMaxWidth()
                .height(height = 65.dp)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}