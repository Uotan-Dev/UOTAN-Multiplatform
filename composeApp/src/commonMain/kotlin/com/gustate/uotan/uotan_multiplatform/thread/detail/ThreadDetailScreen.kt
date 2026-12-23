package com.gustate.uotan.uotan_multiplatform.thread.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.gustate.uotan.uotan_multiplatform.resource.publish.rememberResourceFilePicker
import com.gustate.uotan.uotan_multiplatform.thread.content.UotanContent
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.collapsedHeaderTextStyle
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.scrollableHeight
import com.gustate.uotan.uotan_multiplatform.ui.widget.button.LiquidGlassIconButton
import com.gustate.uotan.uotan_multiplatform.ui.widget.glass.LiquidGlassRow
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.Input
import com.gustate.uotan.uotan_multiplatform.ui.widget.user.ContentAuthorInfo
import com.gustate.uotan.uotan_multiplatform.ui.widget.user.UserAvatar
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.isImeVisible
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.nav.popBack
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.gustate.uotan.uotan_multiplatform.utils.shareText
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.author
import uotan_multiplatform.composeapp.generated.resources.back
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.post_icon_bookmark_checked
import uotan_multiplatform.composeapp.generated.resources.post_icon_bookmark_unchecked
import uotan_multiplatform.composeapp.generated.resources.reply_hint_1
import uotan_multiplatform.composeapp.generated.resources.send
import uotan_multiplatform.composeapp.generated.resources.topbar_arrow_back_ios
import uotan_multiplatform.composeapp.generated.resources.uotan_uo_logo

/**
 * 帖子详情入口：根据主题和窗口宽度切换 Gustate、iOS Liquid Glass 与 MD3E 布局。
 */
@Composable
fun ThreadDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: ThreadDetailViewModel,
    navBackStack: UotanNavBackStack,
) {
    // Data State
    // Compose State
    val state by viewModel.uiState.collectAsState()
    val theme = uotanThemes.themeType
    val backgroundColor = uotanColors.background
    val backdrop = rememberLayerBackdrop{
        drawRect(color = backgroundColor)
        drawContent()
    }
    val hazeState = rememberHazeState()
    val topBarState = rememberTopBarState()
    val postsState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showMoreMenu by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportPostId by remember { mutableStateOf<Long?>(null) }
    var reportReason by remember { mutableStateOf("") }
    val pickAttachment = rememberResourceFilePicker { upload ->
        upload?.let { viewModel.onIntent(ThreadDetailIntent.Upload(it)) }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(uotanColors.background)
            .clipToBounds(),
    ) {
        val isPad = maxWidth >= 840.dp
        val thread = state.thread
        val openAuthor: () -> Unit = {
            val url = thread?.author?.viewUrl?.takeIf(String::isNotBlank)
            if (url != null) openUrl(absoluteForumUrl(url))
        }
        val shareThread: () -> Unit = {
            val url = thread?.viewUrl?.takeIf(String::isNotBlank)
            if (url != null) shareText("【${thread.title} - UOTAN】 ${absoluteForumUrl(url)}")
        }
        val toggleLike: () -> Unit = {
            val post = state.posts.firstOrNull()
            if (post != null) {
                viewModel.onIntent(
                    ThreadDetailIntent.Like(
                        postId = post.postId,
                        unlike = post.isReactedTo && post.visitorReactionId == 1L,
                    ),
                )
            }
        }

        if (isPad && theme == ThemeType.Uotan) {
            GustatePadLayout(
                modifier = Modifier.fillMaxSize(),
                state = state,
                hazeState = hazeState,
                backdrop = backdrop,
                listState = postsState,
                topBarState = topBarState,
                onIntent = viewModel::onIntent,
                onAuthor = openAuthor,
                onShare = shareThread,
                onLike = toggleLike,
                onMore = { showMoreMenu = true },
                onLoadMore = { viewModel.onIntent(ThreadDetailIntent.LoadMore) },
                isMoreMenuVisible = showMoreMenu,
                onDismissMore = { showMoreMenu = false },
                onReport = {
                    showMoreMenu = false
                    reportPostId = it
                    showReportDialog = true
                },
                onAttach = pickAttachment,
                onShowComments = {
                    scope.launch { postsState.animateScrollToItem(0) }
                },
            )
        } else {
            ThreadPostList(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .hazeSource(state = hazeState)
                    .then(
                        other = if (theme != ThemeType.Ios) {
                            Modifier.nestedScroll(topBarState.nestedScrollConnection)
                        } else Modifier,
                    ),
                state = state,
                listState = postsState,
                isPad = isPad,
                theme = theme,
                topPadding = when (theme) {
                    ThemeType.Ios -> 88.dp
                    ThemeType.Material -> 64.dp
                    else -> scrollableHeight
                },
                onIntent = viewModel::onIntent,
                onAuthor = openAuthor,
                onMore = { showMoreMenu = true },
                onLoadMore = { viewModel.onIntent(ThreadDetailIntent.LoadMore) },
                isMoreMenuVisible = showMoreMenu,
                onDismissMore = { showMoreMenu = false },
                onReport = {
                    showMoreMenu = false
                    reportPostId = it
                    showReportDialog = true
                },
                onAttach = pickAttachment,
                onFollow = { viewModel.onIntent(ThreadDetailIntent.ToggleAuthorFollow) },
            )
        }

        when (theme) {
            ThemeType.Ios -> {
                // iOS 页面按用户要求使用独立胶囊，不绘制整块顶栏背景。
                IosThreadTopBar(
                    hazeState = hazeState,
                    backdrop = backdrop,
                    username = thread?.username.orEmpty(),
                    avatarUrl = thread?.author?.avatarUrls?.o
                        ?: thread?.author?.avatarUrls?.l,
                    isBookmarked = state.isBookmarked,
                    isBookmarkLoading = state.isUpdatingBookmark,
                    onBack = { navBackStack.popBack() },
                    onAuthor = openAuthor,
                    onBookmark = { viewModel.onIntent(ThreadDetailIntent.ToggleBookmark) },
                )
            }
            ThemeType.Material -> {
                // MD3E 使用 Material 3 居中顶栏和标准操作按钮。
                Md3ThreadTopBar(
                    modifier = Modifier.align(Alignment.TopCenter),
                    hazeState = hazeState,
                    title = thread?.title ?: "主题详情",
                    authorCanFollow = thread?.authorCanFollow == true,
                    isAuthorFollowed = state.isAuthorFollowed,
                    isUpdatingFollow = state.isUpdatingFollow,
                    isBookmarked = state.isBookmarked,
                    isUpdatingBookmark = state.isUpdatingBookmark,
                    onBack = { navBackStack.popBack() },
                    onFollow = { viewModel.onIntent(ThreadDetailIntent.ToggleAuthorFollow) },
                    onBookmark = { viewModel.onIntent(ThreadDetailIntent.ToggleBookmark) },
                )
            }
            else -> {
                TopAppBar(
                    modifier = Modifier.align(Alignment.TopCenter),
                    shadingContext = rememberShadingContext(
                        hazeState = hazeState
                    ),
                    topBarState = topBarState,
                    title = thread?.title ?: "主题详情",
                    expandHeight = scrollableHeight,
                    onLeftIconClick = { navBackStack.popBack() },
                    rightIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { viewModel.onIntent(ThreadDetailIntent.ToggleAuthorFollow) },
                                enabled = !state.isUpdatingFollow && thread?.authorCanFollow == true,
                            ) {
                                Text(
                                    when {
                                        state.isUpdatingFollow -> "处理中"
                                        state.isAuthorFollowed -> "已关注"
                                        else -> "关注"
                                    },
                                )
                            }
                            TextButton(
                                onClick = { viewModel.onIntent(ThreadDetailIntent.ToggleBookmark) },
                                enabled = !state.isUpdatingBookmark &&
                                        (thread?.canBookmark == true || state.isBookmarked),
                            ) {
                                Text(if (state.isBookmarked) "已收藏" else "收藏")
                            }
                        }
                    },
                )
            }
        }

        when (theme) {
            ThemeType.Uotan -> {
                GustatePhoneBottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    state = state,
                    hazeState = hazeState,
                    onReplyChange = { viewModel.onIntent(ThreadDetailIntent.UpdateReply(it)) },
                    onReply = { viewModel.onIntent(ThreadDetailIntent.Reply) },
                    onAttach = pickAttachment,
                    onLike = toggleLike,
                    onShare = shareThread,
                    onShowComments = {
                        scope.launch {
                            postsState.animateScrollToItem(2.coerceAtMost(state.posts.size))
                        }
                    },
                )
            }
            ThemeType.Ios -> {
                IosReplyBar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter),
                    backdrop = backdrop,
                    hazeState = hazeState,
                    state = state,
                    onReplyChange = { viewModel.onIntent(ThreadDetailIntent.UpdateReply(it)) },
                    onReply = { viewModel.onIntent(ThreadDetailIntent.Reply) },
                    onLike = toggleLike,
                    onShare = shareThread,
                    onShowComments = {
                        scope.launch {
                            postsState.animateScrollToItem(2.coerceAtMost(state.posts.size))
                        }
                    },
                )
            }
            else -> {
                Md3ThreadActionBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    hazeState = hazeState,
                    state = state,
                    onLike = toggleLike,
                    onShare = shareThread,
                    onShowComments = {
                        scope.launch {
                            postsState.animateScrollToItem(2.coerceAtMost(state.posts.size))
                        }
                    },
                )
            }
        }

        if (showReportDialog) {
            ReportDialog(
                hazeState = hazeState,
                reason = reportReason,
                isReporting = state.isReporting,
                onReasonChange = { reportReason = it },
                onDismiss = { showReportDialog = false },
                onSubmit = {
                    reportPostId?.let { postId ->
                        viewModel.onIntent(ThreadDetailIntent.Report(postId, reportReason))
                    }
                    showReportDialog = false
                    reportReason = ""
                },
            )
        }
    }
}

/** Gustate 手机布局：帖子流占据主体，固定底部栏承接回复、点赞、评论和分享。 */
@Composable
private fun ThreadPostList(
    modifier: Modifier,
    state: ThreadDetailUiState,
    listState: LazyListState,
    isPad: Boolean,
    theme: ThemeType,
    topPadding: Dp,
    onIntent: (ThreadDetailIntent) -> Unit,
    onAuthor: () -> Unit,
    onMore: () -> Unit,
    onLoadMore: () -> Unit,
    isMoreMenuVisible: Boolean,
    onDismissMore: () -> Unit,
    onReport: (Long) -> Unit,
    onAttach: () -> Unit,
    onFollow: () -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(
            start = if (isPad) 28.dp else 12.dp,
            top = topPadding,
            end = if (isPad) 28.dp else 12.dp,
            bottom = if (theme == ThemeType.Uotan) 156.dp else 112.dp,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (theme == ThemeType.Material) 8.dp else 10.dp),
    ) {
        item("thread-heading") {
            ThreadHeading(
                thread = state.thread,
                isLoading = state.isLoading,
                onAuthorClick = {
                    val authorUrl = state.thread?.author?.viewUrl?.takeIf(String::isNotBlank)
                    if (authorUrl != null) openUrl(absoluteForumUrl(authorUrl)) else onAuthor()
                },
                onMore = onMore,
                isMoreMenuVisible = isMoreMenuVisible,
                onDismissMore = onDismissMore,
                canReport = state.posts.firstOrNull()?.canReport == true,
                onReport = { state.posts.firstOrNull()?.postId?.let(onReport) },
                onFollow = onFollow
            )
        }
        if (state.isLoading && state.posts.isEmpty()) {
            item("loading") { CircularProgressIndicator() }
        }
        items(state.posts, key = ThreadPost::postId) { post ->
            PostCard(
                post = post,
                isBookmarking = post.postId in state.bookmarkingPostIds,
                onAuthor = onAuthor,
                onLike = {
                    onIntent(
                        ThreadDetailIntent.Like(
                            post.postId,
                            post.isReactedTo && post.visitorReactionId == 1L,
                        ),
                    )
                },
                onBookmark = { onIntent(ThreadDetailIntent.TogglePostBookmark(post.postId)) },
                onReport = onReport,
            )
        }
        state.error?.let { error ->
            item("error") {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { onIntent(ThreadDetailIntent.Retry) }) { Text("重试") }
                }
            }
        }
        if (state.hasMore) {
            item("more") {
                OutlinedButton(onClick = onLoadMore, enabled = !state.isLoadingMore) {
                    if (state.isLoadingMore) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("加载更多帖子")
                    }
                }
            }
        }
        if (theme != ThemeType.Uotan && state.thread?.canReply == true) {
            item("reply-composer") {
                ReplyComposer(
                    state = state,
                    onIntent = onIntent,
                    onAttach = onAttach,
                )
            }
        }
    }
}

/** Pad 端复刻 Gustate 的窄操作侧栏和主题/回复双栏结构。 */
@Composable
private fun GustatePadLayout(
    modifier: Modifier,
    state: ThreadDetailUiState,
    hazeState: HazeState,
    backdrop: LayerBackdrop,
    listState: LazyListState,
    topBarState: com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopBarState,
    onIntent: (ThreadDetailIntent) -> Unit,
    onAuthor: () -> Unit,
    onShare: () -> Unit,
    onLike: () -> Unit,
    onMore: () -> Unit,
    onLoadMore: () -> Unit,
    isMoreMenuVisible: Boolean,
    onDismissMore: () -> Unit,
    onReport: (Long) -> Unit,
    onAttach: () -> Unit,
    onShowComments: () -> Unit,
) {
    val firstPost = state.posts.minByOrNull(ThreadPost::position)
    val gustatePadShading = rememberShadingContext(
        hazeState = hazeState
    )
    Row(
        modifier = modifier.padding(top = scrollableHeight),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .width(72.dp)
                .padding(vertical = 16.dp)
                .shading(
                    style = uotanShadingStyles.cardShading(
                        context = gustatePadShading
                    ),
                    shape = ContinuousRoundedRectangle(size = 14.dp)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TextButton(onClick = onLike) { Text("♡\n${firstPost?.reactionScore ?: 0}") }
            TextButton(onClick = onShowComments) {
                Text("评论\n${state.thread?.replyCount ?: 0}")
            }
            TextButton(onClick = onShare) { Text("分享") }
            Box {
                TextButton(onClick = onMore) { Text("更多") }
                DropdownMenu(expanded = isMoreMenuVisible, onDismissRequest = onDismissMore) {
                    DropdownMenuItem(
                        text = { Text("举报") },
                        onClick = { firstPost?.postId?.let(onReport) },
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = { onIntent(ThreadDetailIntent.ToggleBookmark) },
                enabled = !state.isUpdatingBookmark,
            ) { Text(if (state.isBookmarked) "已收藏" else "收藏") }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1.05f)
                .fillMaxSize()
                .nestedScroll(topBarState.nestedScrollConnection)
                .layerBackdrop(backdrop),
            state = rememberLazyListState(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item("thread-heading") {
                ThreadHeading(
                    thread = state.thread,
                    isLoading = state.isLoading,
                    onAuthorClick = onAuthor,
                    onMore = onMore,
                    isMoreMenuVisible = isMoreMenuVisible,
                    onDismissMore = onDismissMore,
                    canReport = firstPost?.canReport == true,
                    onReport = { state.posts.firstOrNull()?.postId?.let(onReport) },
                    onFollow = { onIntent(ThreadDetailIntent.ToggleAuthorFollow) },
                )
            }
            firstPost?.let { post ->
                item(key = "post-${post.postId}") {
                    PostCard(
                        post = post,
                        isBookmarking = post.postId in state.bookmarkingPostIds,
                        onAuthor = {
                            val authorUrl = post.author?.viewUrl?.takeIf(String::isNotBlank)
                            if (authorUrl != null) openUrl(absoluteForumUrl(authorUrl)) else onAuthor()
                        },
                        onLike = onLike,
                        onBookmark = { onIntent(ThreadDetailIntent.TogglePostBookmark(post.postId)) },
                        onReport = onReport,
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
        ) {
            Text("讨论区", modifier = Modifier.padding(start = 8.dp, bottom = 8.dp), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .nestedScroll(topBarState.nestedScrollConnection)
                    .layerBackdrop(backdrop),
                state = listState,
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.posts.filterNot { it.position == firstPost?.position }, key = ThreadPost::postId) { post ->
                    PostCard(
                        post = post,
                        isBookmarking = post.postId in state.bookmarkingPostIds,
                        onAuthor = {
                            val authorUrl = post.author?.viewUrl?.takeIf(String::isNotBlank)
                            if (authorUrl != null) openUrl(absoluteForumUrl(authorUrl)) else onAuthor()
                        },
                        onLike = {
                            onIntent(ThreadDetailIntent.Like(post.postId, post.isReactedTo))
                        },
                        onBookmark = { onIntent(ThreadDetailIntent.TogglePostBookmark(post.postId)) },
                        onReport = onReport,
                    )
                }
                if (state.hasMore) {
                    item("more") {
                        TextButton(onClick = onLoadMore, enabled = !state.isLoadingMore) {
                            Text(if (state.isLoadingMore) "加载中…" else "加载更多帖子")
                        }
                    }
                }
            }
            if (state.thread?.canReply == true) {
                ReplyComposer(
                    state = state,
                    onIntent = onIntent,
                    onAttach = onAttach,
                )
            }
        }
    }
}

/**
 * 帖子头部内容可组函数
 * @param thread 当前帖子数据
 * @param isLoading 加载状态
 * @param onAuthorClick 作者被点击时
 */
@Composable
private fun ThreadHeading(
    thread: ThreadDetail?,
    isLoading: Boolean,
    onAuthorClick: () -> Unit,
    onMore: () -> Unit,
    isMoreMenuVisible: Boolean,
    onDismissMore: () -> Unit,
    canReport: Boolean,
    onReport: () -> Unit,
    onFollow: () -> Unit,
) {
    val maxWidth = if (uotanThemes.themeType == ThemeType.Material) 960.dp else 1080.dp
    Column(
        modifier = Modifier
            .widthIn(max = maxWidth)
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 14.dp
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContentAuthorInfo(
                modifier = Modifier.weight(1f),
                avatarUrls = thread?.author?.avatarUrls,
                username = thread?.username
                    ?:stringResource(resource = Res.string.loading),
                publishTime = thread?.postDate,
                isLoading = isLoading,
                onClick = onAuthorClick
            )
        }
        thread?.prefix?.takeIf(String::isNotBlank)?.let {
            Text(it, color = uotanColors.onFilledButton, modifier = Modifier.background(uotanColors.filledButton).padding(horizontal = 8.dp, vertical = 3.dp))
        }
        Text(
            thread?.title?:"",
            color = uotanColors.onBackgroundPrimary,
            fontSize = if (uotanThemes.themeType == ThemeType.Ios) 23.sp else 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "${thread?.replyCount?:0} 回复 · ${thread?.viewCount?:0} 浏览",
            color = uotanColors.onBackgroundSecondary,
            fontSize = 13.sp,
        )
    }
}

/** 单个回复卡片按主题切换边界、背景材质与操作排布。 */
@Composable
private fun PostCard(
    post: ThreadPost,
    isBookmarking: Boolean,
    onAuthor: () -> Unit,
    onLike: () -> Unit,
    onBookmark: () -> Unit,
    onReport: (Long) -> Unit,
) {
    Card(
        modifier = Modifier
            .widthIn(max = 1080.dp)
            .fillMaxWidth(),
        shape = ContinuousRoundedRectangle(size = if (uotanThemes.themeType == ThemeType.Ios) 28.dp else 14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(if (uotanThemes.themeType == ThemeType.Ios) 18.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ContentAuthorInfo(
                    modifier = Modifier.weight(1f),
                    avatarUrls = post.author?.avatarUrls,
                    username = post.username,
                    publishTime = post.postDate,
                    isLoading = false,
                    onClick = onAuthor
                )
            }
            UotanContent(
                modifier = Modifier.fillMaxWidth(),
                fontSize = 14.sp,
                htmlString = post.messageParsed.ifBlank { post.message },
                contentPadding = PaddingValues(0.dp),
                scrollable = false,
            )
            post.attachments.forEach { attachment ->
                TextButton(onClick = { openUrl(attachment.directUrl) }) {
                    Text("附件：${attachment.filename}（${attachment.fileSize} B）")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (post.canReact || post.isReactedTo) {
                    TextButton(onClick = onLike) {
                        Text(
                            "${if (post.isReactedTo) "♥" else "♡"} ${post.reactionScore}",
                            color = if (post.isReactedTo) uotanColors.filledButton else uotanColors.onCardSecondary,
                        )
                    }
                }
                if (post.canBookmark || post.isBookmarked) {
                    TextButton(onClick = onBookmark, enabled = !isBookmarking) {
                        Text(if (isBookmarking) "处理中" else if (post.isBookmarked) "已收藏" else "收藏")
                    }
                }
                if (post.canReport) TextButton(onClick = { onReport(post.postId) }) { Text("举报") }
            }
        }
    }
}

/** Gustate 固定底栏：复刻回复输入区及点赞、评论、分享三个快捷操作。 */
@Composable
private fun GustatePhoneBottomBar(
    modifier: Modifier,
    state: ThreadDetailUiState,
    hazeState: HazeState,
    onReplyChange: (String) -> Unit,
    onReply: () -> Unit,
    onAttach: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onShowComments: () -> Unit,
) {
    val gustatePhoneBottomBarShading = rememberShadingContext(
        hazeState = hazeState
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .shading(
                style = uotanShadingStyles.bottomBarShading(
                    context = gustatePhoneBottomBarShading
                ),
                shape = ContinuousRoundedRectangle(size = 14.dp)
            )
            .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.reply,
                onValueChange = onReplyChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("说点什么…") },
                singleLine = true,
                enabled = !state.isReplying,
            )
            TextButton(onClick = onAttach, enabled = !state.isUploading && !state.isReplying) {
                Text(if (state.isUploading) "上传中" else "附件")
            }
            Button(
                onClick = onReply,
                enabled = state.reply.isNotBlank() && !state.isReplying,
            ) {
                Text(if (state.isReplying) "发送中" else "回复")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onLike, enabled = state.posts.firstOrNull()?.let { it.canReact || it.isReactedTo } == true) {
                val post = state.posts.firstOrNull()
                Text("${if (post?.isReactedTo == true) "♥" else "♡"} ${post?.reactionScore ?: 0}")
            }
            TextButton(onClick = onShowComments) { Text("评论 ${state.thread?.replyCount ?: 0}") }
            TextButton(onClick = onShare) { Text("分享") }
        }
    }
}

/** 回复表单用于 MD3E 与 Pad，附件状态和发送状态均由详情 ViewModel 驱动。 */
@Composable
private fun ReplyComposer(
    state: ThreadDetailUiState,
    onIntent: (ThreadDetailIntent) -> Unit,
    onAttach: () -> Unit,
) {
    Column(
        modifier = Modifier
            .widthIn(max = 960.dp)
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = state.reply,
            onValueChange = { onIntent(ThreadDetailIntent.UpdateReply(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("回复") },
            minLines = 3,
            enabled = !state.isReplying,
        )
        state.uploadedFiles.forEach { Text("附件：$it", color = uotanColors.onBackgroundSecondary) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onAttach, enabled = !state.isUploading && !state.isReplying) {
                Text(if (state.isUploading) "上传中…" else "添加附件")
            }
            Button(
                onClick = { onIntent(ThreadDetailIntent.Reply) },
                enabled = state.reply.isNotBlank() && !state.isReplying,
            ) {
                Text(if (state.isReplying) "发送中…" else "回复")
            }
        }
    }
}

@Composable
private fun GustateThreadTopBar(
    hazeState: HazeState,
    username: String,
    avatarUrl: String?,
    isBookmarked: Boolean,
    isBookmarkLoading: Boolean,
    onBack: () -> Unit,
    onAuthor: () -> Unit,
    onBookmark: () -> Unit,
) {
    val gustateThreadTopBarShading = rememberShadingContext(
        hazeState = hazeState
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shading(
                style = uotanShadingStyles.topBarShading(
                    context = gustateThreadTopBarShading
                ),
                shape = RectangleShape
            )
            .systemBarsPadding()
            .padding(
                start = 14.dp,
                top = 6.dp,
                end = 14.dp
            )
    ) {
        
    }
}

/**
 * iOS 顶部将返回、作者和收藏操作分拆为独立胶囊液态玻璃控件。
 */
@Composable
private fun IosThreadTopBar(
    hazeState: HazeState,
    backdrop: LayerBackdrop,
    username: String,
    avatarUrl: String?,
    isBookmarked: Boolean,
    isBookmarkLoading: Boolean,
    onBack: () -> Unit,
    onAuthor: () -> Unit,
    onBookmark: () -> Unit,
) {
    val iosThreadTopBarShading = rememberShadingContext(
        hazeState = hazeState
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shading(
                style = uotanShadingStyles.topBarShading(
                    context = iosThreadTopBarShading
                ),
                shape = RectangleShape
            )
            .systemBarsPadding()
            .padding(
                start = 14.dp,
                top = 6.dp,
                end = 14.dp
            )
    ) {
        LiquidGlassIconButton(
            modifier = Modifier
                .align(Alignment.CenterStart),
            backdrop = backdrop,
            painter = painterResource(resource = Res.drawable.topbar_arrow_back_ios),
            contentDescription = stringResource(resource = Res.string.back),
            iconTint = uotanColors.onCardPrimary,
            onClick = onBack,
        )
        LiquidGlassRow(
            modifier = Modifier
                .align(Alignment.Center),
            backdrop = backdrop,
            verticalAlignment = Alignment.CenterVertically,
            onClick = onAuthor,
        ) {
            UserAvatar(
                modifier = Modifier
                    .padding(all = 8.dp),
                avatarUrl = avatarUrl,
                username = username,
                size = 36.dp
            )
            Text(
                text = username.ifBlank {
                    stringResource(resource = Res.string.author)
                },
                modifier = Modifier
                    .padding(end = 12.dp),
                style = collapsedHeaderTextStyle(),
                maxLines = 1
            )
        }
        LiquidGlassIconButton(
            modifier = Modifier
                .align(Alignment.CenterEnd),
            backdrop = backdrop,
            painter = painterResource(
                resource = when {
                    isBookmarkLoading -> Res.drawable.uotan_uo_logo
                    isBookmarked -> Res.drawable.post_icon_bookmark_checked
                    else -> Res.drawable.post_icon_bookmark_unchecked
                }
            ),
            contentDescription = stringResource(resource = Res.string.back),
            iconTint = uotanColors.onCardPrimary,
            onClick = onBookmark,
        )
    }
}

/** MD3E 顶栏使用 Material 3 居中标题和系统状态栏插槽。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Md3ThreadTopBar(
    modifier: Modifier,
    hazeState: HazeState,
    title: String,
    authorCanFollow: Boolean,
    isAuthorFollowed: Boolean,
    isUpdatingFollow: Boolean,
    isBookmarked: Boolean,
    isUpdatingBookmark: Boolean,
    onBack: () -> Unit,
    onFollow: () -> Unit,
    onBookmark: () -> Unit,
) {
    val md3ThreadTopBarShading = rememberShadingContext(
        hazeState = hazeState
    )
    CenterAlignedTopAppBar(
        modifier = modifier
            .fillMaxWidth()
            .shading(
                style = uotanShadingStyles.topBarShading(
                    context = md3ThreadTopBarShading
                ),
                shape = RectangleShape
            ),
        navigationIcon = { TextButton(onClick = onBack) { Text("返回") } },
        title = {
            Text(
                text = title,
                maxLines = 1,
                color = uotanColors.onBackgroundPrimary,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        actions = {
            if (authorCanFollow || isAuthorFollowed) {
                TextButton(onClick = onFollow, enabled = !isUpdatingFollow) {
                    Text(if (isAuthorFollowed) "已关注" else "关注")
                }
            }
            TextButton(onClick = onBookmark, enabled = !isUpdatingBookmark) {
                Text(if (isBookmarked) "已收藏" else "收藏")
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
    )
}

/** MD3E 底部操作栏保持文字标签清晰，并由 Haze 提供表面材质。 */
@Composable
private fun Md3ThreadActionBar(
    modifier: Modifier,
    hazeState: HazeState,
    state: ThreadDetailUiState,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onShowComments: () -> Unit,
) {
    val post = state.posts.firstOrNull()
    val md3ThreadActionBarShading = rememberShadingContext(
        hazeState = hazeState
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .shading(
                style = uotanShadingStyles.bottomBarShading(
                    context = md3ThreadActionBarShading
                ),
                shape = ContinuousRoundedRectangle(size = 14.dp)
            )
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onLike, enabled = post?.let { it.canReact || it.isReactedTo } == true) {
            Text("${if (post?.isReactedTo == true) "♥" else "♡"} ${post?.reactionScore ?: 0}")
        }
        TextButton(onClick = onShowComments) {
            Text("评论 ${state.thread?.replyCount ?: 0}")
        }
        TextButton(onClick = onShare) { Text("分享") }
    }
}

/** iOS 回复操作使用底部独立的圆角玻璃胶囊。 */
@Composable
private fun IosReplyBar(
    modifier: Modifier,
    backdrop: LayerBackdrop,
    hazeState: HazeState,
    state: ThreadDetailUiState,
    onReplyChange: (String) -> Unit,
    onReply: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onShowComments: () -> Unit,
) {
    val isInputFocus by remember { mutableStateOf(value = false) }
    val isExpanded = isInputFocus && isImeVisible()
    val userInput by remember { mutableStateOf(value = "") }
    val iosReplyBarShading = rememberShadingContext(
        hazeState = hazeState
    )

    Box (
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .imePadding()
            .navigationBarsPadding()
            .animateContentSize()
    ) {
        Input(
            modifier = Modifier
                .padding(
                    bottom =
                        if (isExpanded) 60.dp
                        else 0.dp,
                ),
            value = userInput,
            onValueChange = {},
            hint = stringResource(Res.string.reply_hint_1)
        )
        Row {
            //TODO(reason = " 工具栏")
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
        ) {
            Button(
                modifier = Modifier
                    .shading(
                        style = uotanShadingStyles.filledButtonShading(
                            context = iosReplyBarShading
                        ),
                        shape = ContinuousRoundedRectangle(size = 99.dp)
                    ),
                onClick = onReply
            ) {
                Text(
                    text = stringResource(resource = Res.string.send)
                )
            }
        }
    }
    /*Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .imePadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IosGlassCapsule(backdrop, onLike) {
                Text(
                    "${if (state.posts.firstOrNull()?.isReactedTo == true) "♥" else "♡"} " +
                        (state.posts.firstOrNull()?.reactionScore ?: 0),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
            IosGlassCapsule(backdrop, onShowComments) {
                Text("评论 ${state.thread?.replyCount ?: 0}", modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
            IosGlassCapsule(backdrop, onShare) {
                Text("分享", modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
        }
        var isReplyFocused by remember { mutableStateOf(value = false) }
        IosGlassCapsule(
            modifier = Modifier.fillMaxWidth(),
            backdrop = backdrop,
            onClick = {},
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 12.dp,
                        end = 4.dp,
                        top = 5.dp,
                        bottom = 5.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .onFocusChanged{ state ->
                            isReplyFocused = state.isFocused
                        },
                    value = state.reply,
                    onValueChange = onReplyChange,
                    placeholder = { Text("回复主题") },
                    singleLine = true,
                    enabled = !state.isReplying && state.thread?.canReply == true,
                )
                TextButton(onClick = onReply, enabled = state.reply.isNotBlank() && !state.isReplying) {
                    Text(if (state.isReplying) "…" else "发送")
                }
            }
        }
    }*/
}

/** Liquid Glass 表面同时叠加 Haze 模糊，避免背景退化为纯色块。 */
@Composable
private fun IosGlassCapsule(
    backdrop: LayerBackdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .drawBackdrop(
                backdrop = backdrop,
                shape = { ContinuousRoundedRectangle(size = 99.dp) },
                effects = {
                    vibrancy()
                    blur(radius = 14.dp.toPx())
                    lens(refractionHeight = 12.dp.toPx(), refractionAmount = 14.dp.toPx())
                }
            )
            .clip(ContinuousRoundedRectangle(size = 99.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier,
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

/** 将 XenForo 返回的站内相对链接转换为可交给平台打开的绝对链接。 */
private fun absoluteForumUrl(url: String): String =
    if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
        url
    } else {
        "${Utils.baseUrl.trimEnd('/')}/${url.trimStart('/')}"
    }

/** 举报对话框通过 Haze 风格承接背景，并提交到 XenForo 原生举报 API。 */
@Composable
private fun ReportDialog(
    hazeState: HazeState,
    reason: String,
    isReporting: Boolean,
    onReasonChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
) {
    val reportDialogShading = rememberShadingContext(
        hazeState = hazeState
    )
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shading(
                    style = uotanShadingStyles.dialogShading(
                        context = reportDialogShading
                    ),
                    shape = ContinuousRoundedRectangle(size = 36.dp)
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("举报帖子", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = reason,
                onValueChange = onReasonChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("举报原因") },
                minLines = 3,
            )
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss, enabled = !isReporting) { Text("取消") }
                Button(onClick = onSubmit, enabled = reason.isNotBlank() && !isReporting) {
                    Text(if (isReporting) "提交中…" else "提交")
                }
            }
        }
    }
}
