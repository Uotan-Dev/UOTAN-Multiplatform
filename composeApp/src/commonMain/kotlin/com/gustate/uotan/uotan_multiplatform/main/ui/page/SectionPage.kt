package com.gustate.uotan.uotan_multiplatform.main.ui.page

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.main.section.SectionViewModel
import com.gustate.uotan.uotan_multiplatform.thread.content.UotanContent
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.TopAppBarFold
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.rememberFoldingTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.weight.appbar.scrollableHeight
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.section

@Composable
fun SectionPage(
    modifier: Modifier,
    viewModel: SectionViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val topBarState = rememberFoldingTopBarState()
    val hazeState = rememberHazeState()
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Row {
            viewModel.selectTab(1)
            LazyColumn {
                items(uiState.categories.size) { index ->
                    val content = uiState.categories[index]
                    Text(
                        text = content.title,
                    )
                }
            }
            LazyColumn {
                items(uiState.currentList.size) { index ->
                    val content = uiState.currentList[index]
                    Text(
                        text = content.title,
                    )
                }
            }
        }
        TopAppBarFold(
            hazeState = hazeState,
            title = stringResource(resource = Res.string.section),
            expandHeight = scrollableHeight,
            toolbarOffsetPx = topBarState.toolbarOffsetPx,
            leftIcon = {}
        )
    }
}