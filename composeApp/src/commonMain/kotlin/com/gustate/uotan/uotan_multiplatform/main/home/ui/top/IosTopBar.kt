package com.gustate.uotan.uotan_multiplatform.main.home.ui.top

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopBarState
import dev.chrisbanes.haze.HazeState

@Composable
fun IosTopBar(
    modifier: Modifier = Modifier,
    hazeState: HazeState,
    topBarState: TopBarState,
) {
    TopAppBar(
        modifier = modifier,
        hazeState = hazeState,
        topBarState = topBarState,
    )
}