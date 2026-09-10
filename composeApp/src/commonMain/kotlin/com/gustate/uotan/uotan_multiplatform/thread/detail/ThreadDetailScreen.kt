package com.gustate.uotan.uotan_multiplatform.thread.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gustate.uotan.uotan_multiplatform.resource.publish.rememberResourceFilePicker
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import dev.chrisbanes.haze.HazeState

/** 旧主题卡片打开 canonical 网页；本页改由 app-thread 原生详情承接分页与写操作。 */
@Composable
fun ThreadDetailScreen(
    navController: NavController,
    hazeState: HazeState,
    viewModel: ThreadDetailViewModel,
) {
    val state by viewModel.uiState.collectAsState()
    val pickAttachment = rememberResourceFilePicker { upload ->
        upload?.let { viewModel.onIntent(ThreadDetailIntent.Upload(it)) }
    }
    Box(Modifier.fillMaxSize().background(uotanColors.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, top = scrollableHeight, end = 12.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            state.thread?.let { thread ->
                item("thread") {
                    Column(Modifier.widthIn(max = 960.dp).fillMaxWidth().padding(vertical = 8.dp)) {
                        thread.prefix?.let { Text(it, color = uotanColors.filledButton) }
                        Text(thread.title, color = uotanColors.onBackgroundPrimary, fontWeight = FontWeight.Bold)
                        Text("${thread.username} · ${thread.viewCount} 浏览 · ${thread.replyCount} 回复", color = uotanColors.onBackgroundSecondary)
                    }
                }
            }
            if (state.isLoading && state.posts.isEmpty()) item("loading") { CircularProgressIndicator() }
            items(state.posts, key = ThreadPost::postId) { post ->
                PostCard(
                    post = post,
                    onReact = { viewModel.onIntent(ThreadDetailIntent.Like(post.postId, post.isReactedTo && post.visitorReactionId == 1L)) },
                )
            }
            state.error?.let { error ->
                item("error") {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(error, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { viewModel.onIntent(ThreadDetailIntent.Retry) }) { Text("重试") }
                    }
                }
            }
            if (state.hasMore) item("more") {
                Button(onClick = { viewModel.onIntent(ThreadDetailIntent.LoadMore) }, enabled = !state.isLoadingMore) {
                    if (state.isLoadingMore) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("加载更多帖子")
                }
            }
            if (state.thread?.canReply == true) item("reply") {
                Column(Modifier.widthIn(max = 960.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.reply,
                        onValueChange = { viewModel.onIntent(ThreadDetailIntent.UpdateReply(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("回复") },
                        minLines = 4,
                        enabled = !state.isReplying,
                    )
                    state.uploadedFiles.forEach { Text("附件：$it", color = uotanColors.onBackgroundSecondary) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = pickAttachment, enabled = !state.isUploading && !state.isReplying) {
                            Text(if (state.isUploading) "上传中…" else "添加附件")
                        }
                        Button(onClick = { viewModel.onIntent(ThreadDetailIntent.Reply) }, enabled = !state.isReplying) {
                            Text(if (state.isReplying) "发送中…" else "回复")
                        }
                    }
                }
            }
        }
        TopAppBar(
            hazeState = hazeState,
            topBarState = rememberTopBarState(),
            title = state.thread?.title ?: "主题详情",
            expandHeight = scrollableHeight,
            onLeftIconClick = { navController.popBackStack() },
        )
    }
}

/** 帖子直接展示 XF 原始 BBCode，避免把 messageParsed HTML 当纯文本二次执行。 */
@Composable
private fun PostCard(post: ThreadPost, onReact: () -> Unit) {
    Card(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("#${post.position + 1}  ${post.username} · ${Utils.formatTimestamp(post.postDate)}", color = uotanColors.onCardSecondary)
            Text(post.message, color = uotanColors.onCardPrimary)
            post.attachments.forEach { attachment ->
                TextButton(onClick = { openUrl(attachment.directUrl) }) {
                    Text("附件：${attachment.filename}（${attachment.fileSize} B）")
                }
            }
            if (post.canReact || post.isReactedTo) {
                TextButton(onClick = onReact) {
                    Text(if (post.isReactedTo && post.visitorReactionId == 1L) "取消点赞 ${post.reactionScore}" else "点赞 ${post.reactionScore}")
                }
            }
        }
    }
}
