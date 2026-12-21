package com.gustate.uotan.uotan_multiplatform.main.ui.page

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import coil3.compose.AsyncImage
import com.gustate.uotan.uotan_multiplatform.user.MineViewModel
import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.user.model.MineEffect
import com.gustate.uotan.uotan_multiplatform.user.model.MineIntent
import com.gustate.uotan.uotan_multiplatform.user.model.MineLoginState
import com.gustate.uotan.uotan_multiplatform.user.model.MineThread
import com.gustate.uotan.uotan_multiplatform.user.model.MineUiState
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.setting.SettingType
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledTonalButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.rememberShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.shadingSource
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopAppBar
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.TopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.rememberTopBarState
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.rememberOverscrollFlingBehavior
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.rememberOverscrollState
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.user.model.ClockInStats
import com.gustate.uotan.uotan_multiplatform.utils.UserUtils.nameToAvatarDesc
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.forwardingPainter
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavBackStack
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.gustate.uotan.uotan_multiplatform.utils.nav.UotanNavDestination
import com.gustate.uotan.uotan_multiplatform.utils.nav.addSingleTop
import com.kyant.capsule.ContinuousRoundedRectangle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.authentication
import uotan_multiplatform.composeapp.generated.resources.collect
import uotan_multiplatform.composeapp.generated.resources.daily_attendance
import uotan_multiplatform.composeapp.generated.resources.first_login
import uotan_multiplatform.composeapp.generated.resources.loading
import uotan_multiplatform.composeapp.generated.resources.me
import uotan_multiplatform.composeapp.generated.resources.mine_avatar_placeholder
import uotan_multiplatform.composeapp.generated.resources.mine_icon_authentication
import uotan_multiplatform.composeapp.generated.resources.mine_icon_coin
import uotan_multiplatform.composeapp.generated.resources.mine_icon_collect
import uotan_multiplatform.composeapp.generated.resources.mine_icon_points
import uotan_multiplatform.composeapp.generated.resources.mine_icon_resource
import uotan_multiplatform.composeapp.generated.resources.mine_icon_settings
import uotan_multiplatform.composeapp.generated.resources.network_request_failed
import uotan_multiplatform.composeapp.generated.resources.no_login
import uotan_multiplatform.composeapp.generated.resources.none_post
import uotan_multiplatform.composeapp.generated.resources.number_of_resources
import uotan_multiplatform.composeapp.generated.resources.reaction_score
import uotan_multiplatform.composeapp.generated.resources.resource
import uotan_multiplatform.composeapp.generated.resources.retry
import uotan_multiplatform.composeapp.generated.resources.settings
import uotan_multiplatform.composeapp.generated.resources.sign_in_successful
import uotan_multiplatform.composeapp.generated.resources.signed_in_today
import uotan_multiplatform.composeapp.generated.resources.thread_stats
import uotan_multiplatform.composeapp.generated.resources.total_posts
import uotan_multiplatform.composeapp.generated.resources.trophy_points
import kotlin.Int
import kotlin.String

/** 连接 MineViewModel 与纯页面内容，并消费一次性反馈。 */
@Composable
fun MinePage(
    modifier: Modifier = Modifier,
    viewModel: MineViewModel,
    contentPadding: PaddingValues,
    navBackStack: UotanNavBackStack,
) {
    val state by viewModel.uiState.collectAsState()
    val signInSuccessful = stringResource(resource = Res.string.sign_in_successful)
    LaunchedEffect(key1 = viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                MineEffect.ClockInSucceeded -> SnackbarManager.show(message = signInSuccessful)
                is MineEffect.ShowMessage -> SnackbarManager.show(message = effect.message)
            }
        }
    }
    MineContent(
        modifier = modifier,
        state = state,
        contentPadding = contentPadding,
        onIntent = viewModel::onIntent,
        onLogin = {
            navBackStack.addSingleTop(
                destination = UotanNavDestination.Login
            )
        },
        onSettings = {
            navBackStack.addSingleTop(
                destination = UotanNavDestination.Settings
            )
        },
        onEditProfile = {
            navBackStack.addSingleTop(
                destination = UotanNavDestination
                    .Setting(type = SettingType.USER)
            )
        },
        onBookmarks = {
            openUrl(
                url = "${Utils.baseUrl}/account/bookmarks/"
            )
        },
        onResources = {
            openUrl(
                url = "${Utils.baseUrl}/resources/"
            )
        },
        onAlerts = {
            navBackStack.addSingleTop(
                destination = UotanNavDestination.Messages
            )
        },
        onConversations = {
            navBackStack.addSingleTop(
                destination = UotanNavDestination.Messages
            )
        },
        onAdmin = {
            navBackStack.addSingleTop(
                destination = UotanNavDestination.Admin
            )
        },
        onThread = { thread ->
            navBackStack.addSingleTop(
                destination = UotanNavDestination
                    .ThreadDetail(
                        threadId = thread.threadId
                    )
            )
        },
    )
}

/** 根据登录状态选择加载、游客或已登录内容，所有状态共享窗口安全边距。 */
@Composable
private fun MineContent(
    modifier: Modifier,
    state: MineUiState,
    contentPadding: PaddingValues,
    onIntent: (MineIntent) -> Unit,
    onLogin: () -> Unit,
    onSettings: () -> Unit,
    onEditProfile: () -> Unit,
    onBookmarks: () -> Unit,
    onResources: () -> Unit,
    onAlerts: () -> Unit,
    onConversations: () -> Unit,
    onAdmin: () -> Unit,
    onThread: (MineThread) -> Unit,
) {
    when (state.loginState) {
        MineLoginState.Checking -> MineCenteredState(
            modifier = modifier,
            content = { CircularProgressIndicator() },
        )
        MineLoginState.Guest -> MineGuestContent(
            modifier = modifier,
            onLogin = onLogin,
            onSettings = onSettings,
        )
        is MineLoginState.Authenticated -> MineAuthedContent(
            modifier = modifier,
            state = state,
            contentPadding = contentPadding,
            onIntent = onIntent,
            onSettings = onSettings,
            onEditProfile = onEditProfile,
            onBookmarks = onBookmarks,
            onResources = onResources,
            onAlerts = onAlerts,
            onConversations = onConversations,
            onAdmin = onAdmin,
            onThread = onThread,
        )
    }
}

/** 展示游客空状态；登录与设置入口不会依赖鉴权网络。 */
@Composable
private fun MineGuestContent(
    modifier: Modifier,
    onLogin: () -> Unit,
    onSettings: () -> Unit,
) {
    MineCenteredState(modifier = modifier) {
        Text(
            text = stringResource(resource = Res.string.me),
            color = uotanColors.onBackgroundPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(resource = Res.string.no_login),
            color = uotanColors.onBackgroundSecondary,
        )
        Button(
            colors = filledButtonColors(),
            onClick = onLogin,
        ) {
            Text(text = stringResource(resource = Res.string.first_login))
        }
        TextButton(onClick = onSettings) {
            Text(text = stringResource(resource = Res.string.settings))
        }
    }
}

/** 组合资料头、快捷入口、错误状态和帖子列表，并在接近末尾时请求下一页。 */
@Composable
private fun MineAuthedContent(
    modifier: Modifier,
    state: MineUiState,
    contentPadding: PaddingValues,
    onIntent: (MineIntent) -> Unit,
    onSettings: () -> Unit,
    onEditProfile: () -> Unit,
    onBookmarks: () -> Unit,
    onResources: () -> Unit,
    onAlerts: () -> Unit,
    onConversations: () -> Unit,
    onAdmin: () -> Unit,
    onThread: (MineThread) -> Unit,
) {

    //
    val density = LocalDensity.current

    val listState = rememberLazyListState()
    val topBarState = rememberTopBarState()
    val overscrollState = rememberOverscrollState()
    LaunchedEffect(key1 = listState, key2 = state.hasMoreThreads) {
        snapshotFlow {
            val info = listState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) to info.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (last, total) -> state.hasMoreThreads && total > 0 && last >= total - 3 }
            .collect { onIntent(MineIntent.LoadMore) }
    }

    // 动态高度
    var profileHeightDp by remember {
        mutableStateOf(value = 520.dp)
    }
    val overscrollOffsetDp = overscrollState
        .offsetDp
        .coerceAtLeast(
            minimumValue = 0.dp
        )
    val coverHeightDp =
        profileHeightDp + overscrollOffsetDp + ContentCornerRadius
    // 最终计算
    val profileProgress by remember {
        derivedStateOf {
            // 固定高度
            val appBarHeightPx = with(
                receiver = density
            ) {
                topBarState.appBarHeight.toPx()
            }
            val statusBarHeightPx = with(
                receiver = density
            ) {
                contentPadding.calculateTopPadding().toPx()
            }
            when {
                // 当页面已滚动过第一项 (即 Profile 占位) 直接判定进度完成
                listState.firstVisibleItemIndex > 0 -> 1f
                else -> {
                    // 取 Profile 占位的滚动状态
                    val spacer = listState
                        .layoutInfo
                        .visibleItemsInfo
                        .firstOrNull {
                            it.key == "profile-spacer"
                        }
                    if (spacer != null && spacer.size > 0) {
                        // 用户真实滚动大小
                        val scrollOffset = listState
                            .firstVisibleItemScrollOffset
                            .toFloat()
                        // Profile 的真实高度
                        val realHeight =
                            spacer.size - appBarHeightPx - statusBarHeightPx
                        // 返回比值进度
                        (scrollOffset / realHeight)
                            .coerceIn(0f, 1f)
                    }
                    // 当 Profile 占位不存在即判定进度未完成
                    else 0f
                }
            }
        }
    }

    var overlayRootPosition by remember { mutableStateOf(Offset.Zero) }
    var clockInRect by remember { mutableStateOf<Rect?>(null) }
    val checkedIn = state.clockInStats?.week?.today?.checkedIn?:false

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayRootPosition = it.positionInRoot() }
            .pointerInput(
                clockInRect,
                checkedIn,
                state.isClockingIn
            ) {
                awaitEachGesture {
                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                    val rect = clockInRect
                    if (rect != null && rect.contains(down.position) && !checkedIn && !state.isClockingIn) {
                        down.consume()                                   // 抢在 LazyColumn 的滚动手势之前吃掉这次触摸
                        val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        if (up != null && rect.contains(up.position)) {
                            up.consume()
                            onIntent(MineIntent.ClockIn)                 // 手动触发原本的点击回调
                        }
                    }
                    // 落在按钮区域之外什么都不做，事件照常交给 Header/LazyColumn
                }
            }
    ) {
        val contentShadingContext = rememberShadingContext()
        Box(
            modifier = modifier
                .fillMaxSize()
                .shadingSource(
                    context = contentShadingContext
                )
        ) {
            MineProfileHeader(
                profile = state.profile,
                stats = state.clockInStats,
                coverHeight = coverHeightDp,
                profileProgress = profileProgress,
                contentPadding = contentPadding,
                titleBarState = topBarState,
                isRefreshing = state.isRefreshing,
                resourceCount = state.resourceCount,
                isClockingIn = state.isClockingIn,
                onRefresh = { onIntent(MineIntent.Refresh) },
                onClockIn = { onIntent(MineIntent.ClockIn) },
                onEditProfile = onEditProfile,
                onHeightChanged = { height ->
                    profileHeightDp = height
                },
                onClockInBoundsChanged = { coords ->
                    clockInRect = Rect(
                        offset = coords.positionInRoot() - overlayRootPosition,
                        size = coords.size.toSize(),
                    )
                },
            )
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .overScrollVertical(
                        overscrollState = overscrollState
                    )
                    .nestedScroll(
                        connection = topBarState
                            .nestedScrollConnection
                    ),
                state = listState,
                contentPadding = PaddingValues(
                    bottom = 24.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                flingBehavior =
                    rememberOverscrollFlingBehavior { listState }
            ) {
                item(key = "profile-spacer") {
                    Spacer(
                        modifier = Modifier.height(profileHeightDp)
                    )
                }
                item(key = "shortcuts") {
                    MineShortcutRow(
                        profile = state.profile,
                        onBookmarks = onBookmarks,
                        onResources = onResources,
                        onAdmin = onAdmin,
                    )
                }
                if (state.profile == null && state.profileError != null) {
                    item(key = "profile-error") {
                        MineErrorState(
                            message = state.profileError,
                            onRetry = { onIntent(MineIntent.Retry) },
                        )
                    }
                }
                item(key = "threads-heading") {
                    Text(
                        text = stringResource(resource = Res.string.total_posts),
                        modifier = Modifier
                            .widthIn(max = 960.dp)
                            .fillMaxWidth()
                            .background(color = uotanColors.background)
                            .padding(horizontal = 18.dp, vertical = ContentCornerRadius),
                        color = uotanColors.onBackgroundPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (!state.isRefreshing && state.threads.isEmpty() && state.threadsError == null) {
                    item(key = "threads-empty") {
                        Text(
                            text = stringResource(resource = Res.string.none_post),
                            modifier = Modifier
                                .background(color = uotanColors.background)
                                .padding(all = 28.dp),
                            color = uotanColors.onBackgroundSecondary,
                        )
                    }
                }
                items(
                    items = state.threads,
                    key = { thread -> thread.threadId },
                ) { thread ->
                    MineThreadCard(
                        thread = thread,
                        avatarUrl = state.profile?.avatarUrls?.s
                            ?: state.profile?.avatarUrls?.m
                            ?: state.profile?.avatarUrls?.l.orEmpty(),
                        onClick = { onThread(thread) },
                    )
                }
                state.threadsError?.let { error ->
                    item(key = "threads-error") {
                        MineErrorState(
                            message = error,
                            onRetry = {
                                onIntent(
                                    if (state.threads.isEmpty()) MineIntent.Retry else MineIntent.LoadMore,
                                )
                            },
                        )
                    }
                }
                if (state.isRefreshing || state.isLoadingMore) {
                    item(key = "loading") {
                        Row(
                            modifier = Modifier.padding(all = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(size = 22.dp))
                            Text(
                                text = stringResource(resource = Res.string.loading),
                                color = uotanColors.onBackgroundSecondary,
                            )
                        }
                    }
                }
                item(key = "navigation-inset") {
                    Spacer(modifier = Modifier.navigationBarsPadding().height(height = 8.dp))
                }
            }
        }
        TopAppBar(
            modifier = Modifier,
            shadingContext = contentShadingContext,
            blurBkgAlpha = profileProgress,
            topBarState = topBarState,
            title = stringResource(
                resource = Res.string.me
            ),
            rightIcon = {
                Icon(
                    painter =
                        painterResource(
                            resource = Res.drawable.mine_icon_settings
                        ),
                    contentDescription =
                        stringResource(
                            resource = Res.string.settings
                        ),
                    tint = uotanColors.onBackgroundPrimary
                )
            },
            onRightIconClick = onSettings
        )
    }
}

/** 绘制资料头；没有封面字段时使用项目背景色，不伪造图片来源。 */
@Composable
private fun MineProfileHeader(
    profile: Mine?,
    stats: ClockInStats?,
    coverHeight: Dp,
    profileProgress: Float,
    contentPadding: PaddingValues,
    titleBarState: TopBarState,
    isRefreshing: Boolean,
    resourceCount: Int?,
    isClockingIn: Boolean,
    onRefresh: () -> Unit,
    onClockIn: () -> Unit,
    onEditProfile: () -> Unit,
    onHeightChanged: (Dp) -> Unit,
    onClockInBoundsChanged: (LayoutCoordinates) -> Unit,
) {
    val density = LocalDensity.current
    val checkedIn = stats?.week?.today?.checkedIn == true
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = uotanColors.background),
    ) {
        // 择优使用用户封面
        val bannerUrl = profile?.profileBannerUrls?.l
            ?: profile?.profileBannerUrls?.m
        if (!bannerUrl.isNullOrBlank()) {
            AsyncImage(
                model = bannerUrl,
                contentDescription = null,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = 1 - profileProgress
                    }
                    .fillMaxWidth()
                    .height(coverHeight),
                contentScale = ContentScale.Crop,
            )
            // 为用户封面添加覆盖层以清晰显示信息
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        alpha = 1 - profileProgress
                    }
                    .matchParentSize()
                    .background(color = uotanColors.card.copy(alpha = 0.64f)),
            )
        }
        Column(
            modifier = Modifier
                .padding(horizontal = 18.dp)
                .onSizeChanged { size ->
                    onHeightChanged(
                        with(receiver = density) {
                            size.height.toDp() -
                                ContentCornerRadius +
                                HeaderMeasurementSlack
                        }
                    )
                }
                .widthIn(max = 960.dp)
                .fillMaxWidth()
                .align(alignment = Alignment.TopCenter)
                .padding(
                    top = 8.dp,
                    bottom = 24.dp,
                ),
        ) {
            // 顶栏占位 (使用顶栏实时高度)
            Spacer(
                modifier = Modifier
                    .padding(top = contentPadding.calculateTopPadding())
                    .height(
                        height = titleBarState.appBarHeight
                    )
            )
            // 头像
            val avatarUrl = profile?.avatarUrls?.o
                ?: profile?.avatarUrls?.l
                ?: profile?.avatarUrls?.m
                ?: profile?.avatarUrls?.s
                ?: profile?.avatarUrls?.h
            AsyncImage(
                modifier = Modifier
                    .graphicsLayer {
                        val progress = ((profileProgress - 0.35f) / 0.15f)
                                .coerceIn(0f, 1f)
                        alpha = 1 - progress
                        scaleX = 1 - progress * 0.05f
                        scaleY = 1 - progress * 0.05f
                    }
                    .size(size = 72.dp)
                    .clip(shape = CircleShape)
                    .background(color = uotanColors.elevatedButton),
                model = avatarUrl,
                contentDescription = nameToAvatarDesc(isLoading = false, userName = profile?.username),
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
            // 用户名
            Text(
                modifier = Modifier
                    .graphicsLayer {
                        val progress = ((profileProgress - 0.30f) / 0.15f)
                            .coerceIn(0f, 1f)
                        alpha = 1 - progress
                        scaleX = 1 - progress * 0.05f
                        scaleY = 1 - progress * 0.05f
                    }
                    .padding(top = 12.dp),
                text = profile
                    ?.username
                    ?: stringResource(resource = Res.string.loading),
                color = uotanColors.onCardPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )

            // 用户个人签名
            AnimatedVisibility(
                visible = !profile
                    ?.signature
                    .isNullOrBlank()
            ) {
                Text(
                    modifier = Modifier
                        .graphicsLayer {
                            val progress = ((profileProgress - 0.25f) / 0.15f)
                                .coerceIn(0f, 1f)
                            alpha = 1 - progress
                            scaleX = 1 - progress * 0.05f
                            scaleY = 1 - progress * 0.05f
                        }
                        .padding(top = 4.dp),
                    text = profile
                        ?.signature
                        .orEmpty(),
                    color = uotanColors.onCardSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            AnimatedVisibility(
                visible = !profile
                    ?.userTitle
                    .isNullOrBlank()
            ) {
                Row(
                    modifier = Modifier
                        .graphicsLayer {
                            val progress = ((profileProgress - 0.20f) / 0.15f)
                                .coerceIn(0f, 1f)
                            alpha = 1 - progress
                            scaleX = 1 - progress * 0.05f
                            scaleY = 1 - progress * 0.05f
                        }
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(
                            resource = Res.drawable.mine_icon_authentication,
                        ),
                        contentDescription = stringResource(
                            resource = Res.string.authentication,
                        ),
                        modifier = Modifier.size(size = 18.dp),
                        tint = uotanColors.filledButton,
                    )
                    Text(
                        text = profile?.userTitle.orEmpty(),
                        modifier = Modifier.padding(start = 6.dp),
                        color = uotanColors.onCardPrimary,
                        fontSize = 13.sp,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .graphicsLayer {
                        val progress = ((profileProgress - 0.15f) / 0.15f)
                            .coerceIn(0f, 1f)
                        alpha = 1 - progress
                        scaleX = 1 - progress * 0.05f
                        scaleY = 1 - progress * 0.05f
                    }
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(space = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MineCount(
                    value = profile
                        ?.messageCount
                        ?.toString()
                        ?: "0",
                    label = stringResource(resource = Res.string.total_posts),
                )
                MineCount(
                    value = resourceCount
                        ?.toString()
                        ?: "—",
                    label = stringResource(resource = Res.string.number_of_resources),
                )
                Spacer(
                    modifier = Modifier
                        .weight(weight = 1f)
                )
                Button(
                    modifier = Modifier.onGloballyPositioned { coords ->
                        onClockInBoundsChanged(coords)
                    },
                    enabled = !checkedIn && !isClockingIn,
                    colors = filledButtonColors(),
                    onClick = onClockIn,
                ) {
                    if (isClockingIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(size = 18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = stringResource(
                                resource = if (checkedIn) {
                                    Res.string.signed_in_today
                                } else {
                                    Res.string.daily_attendance
                                },
                            ),
                        )
                    }
                }
            }
        }
    }
}

/** 紧凑展示一项个人统计。 */
@Composable
private fun MineCount(
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = uotanColors.onCardPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = label,
            color = uotanColors.onCardSecondary,
            fontSize = 11.sp,
        )
    }
}

/** 复刻旧页收藏、资源和资产分区；无真实柚币接口时只展示已有资料积分。 */
@Composable
private fun MineShortcutRow(
    profile: Mine?,
    onBookmarks: () -> Unit,
    onResources: () -> Unit,
    onAdmin: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(shape = ContinuousRoundedRectangle(topStart = ContentCornerRadius, topEnd = ContentCornerRadius))
            .background(color = uotanColors.background)
            .widthIn(max = 960.dp)
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(space = 10.dp),
    ) {
        MineShortcutCard(
            modifier = Modifier.weight(weight = 1f),
            icon = Res.drawable.mine_icon_collect,
            label = stringResource(resource = Res.string.collect),
            onClick = onBookmarks,
        )
        MineShortcutCard(
            modifier = Modifier.weight(weight = 1f),
            icon = Res.drawable.mine_icon_resource,
            label = stringResource(resource = Res.string.resource),
            onClick = onResources,
        )
        // 原快捷区保留收藏、资源和资产；仅对有真实版务身份的用户追加管理入口。
        if (profile?.isModerator == true || profile?.isAdmin == true) {
            MineShortcutCard(
                modifier = Modifier.weight(weight = 1f),
                icon = Res.drawable.mine_icon_authentication,
                label = "管理",
                onClick = onAdmin,
            )
        }
        Card(
            modifier = Modifier.weight(weight = 1.35f),
            shape = ContinuousRoundedRectangle(size = 14.dp),
            colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(space = 10.dp),
            ) {
                MineAssetRow(
                    icon = Res.drawable.mine_icon_points,
                    label = stringResource(resource = Res.string.trophy_points),
                    value = profile?.trophyPoints?.toString() ?: "—",
                )
                MineAssetRow(
                    icon = Res.drawable.mine_icon_coin,
                    label = stringResource(resource = Res.string.reaction_score),
                    value = profile?.reactionScore?.toString() ?: "—",
                )
            }
        }
    }
}

/** 绘制可点击快捷卡片，颜色完全复用当前主题。 */
@Composable
private fun MineShortcutCard(
    modifier: Modifier,
    icon: org.jetbrains.compose.resources.DrawableResource,
    label: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.aspectRatio(ratio = 1f),
        shape = ContinuousRoundedRectangle(size = 14.dp),
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(resource = icon),
                contentDescription = label,
                tint = uotanColors.filledButton,
            )
            Text(
                text = label,
                modifier = Modifier.padding(top = 10.dp),
                color = uotanColors.onCardPrimary,
                fontSize = 12.sp,
            )
        }
    }
}

/** 绘制资产统计行；服务端 profile 未提供旧版柚币，因此不伪造该字段。 */
@Composable
private fun MineAssetRow(
    icon: org.jetbrains.compose.resources.DrawableResource,
    label: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(resource = icon),
            contentDescription = null,
            modifier = Modifier.size(size = 20.dp),
            tint = uotanColors.filledButton,
        )
        Column(modifier = Modifier.padding(start = 10.dp)) {
            Text(
                text = value,
                color = uotanColors.onCardPrimary,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = label,
                color = uotanColors.onCardSecondary,
                fontSize = 10.sp,
            )
        }
    }
}

/** 展示一条真实主题数据；点击行为由页面路由层处理。 */
@Composable
private fun MineThreadCard(
    thread: MineThread,
    avatarUrl: String?,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .widthIn(max = 960.dp)
            .fillMaxWidth()
            .background(color = uotanColors.background)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = ContinuousRoundedRectangle(size = 14.dp),
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        onClick = onClick,
    ) {
        Row(modifier = Modifier.padding(all = 14.dp)) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = thread.username,
                placeholder = painterResource(resource = Res.drawable.mine_avatar_placeholder),
                error = painterResource(resource = Res.drawable.mine_avatar_placeholder),
                modifier = Modifier
                    .size(size = 36.dp)
                    .clip(shape = CircleShape)
                    .background(color = uotanColors.background),
                contentScale = ContentScale.Crop,
            )
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = thread.title,
                    color = uotanColors.onCardPrimary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${thread.username} · ${Utils.formatTimestamp(timestamp = thread.postDate)}",
                    modifier = Modifier.padding(top = 5.dp),
                    color = uotanColors.onCardSecondary,
                    fontSize = 12.sp,
                )
                Text(
                    text = stringResource(
                        resource = Res.string.thread_stats,
                        thread.viewCount,
                        thread.replyCount,
                    ),
                    modifier = Modifier.padding(top = 5.dp),
                    color = uotanColors.onCardSecondary,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

/** 呈现可重试的局部错误，不遮挡缓存资料与已加载帖子。 */
@Composable
private fun MineErrorState(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message.ifBlank {
                stringResource(resource = Res.string.network_request_failed)
            },
            color = uotanColors.onBackgroundSecondary,
        )
        Button(
            modifier = Modifier.padding(top = 10.dp),
            colors = filledTonalButtonColors(),
            onClick = onRetry,
        ) {
            Text(text = stringResource(resource = Res.string.retry))
        }
    }
}

/** 为加载与游客状态提供统一居中、安全边距和间距。 */
@Composable
private fun MineCenteredState(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(all = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = 16.dp,
            alignment = Alignment.CenterVertically,
        ),
        content = content,
    )
}

private val ContentCornerRadius = 24.dp

/**
 * 资料头高度的测量冗余。
 *
 * WindowInsets、顶栏高度与 Header 自然测量之间存在无法精确对齐的时序差异，
 * 留一点余量兜底，避免列表顶部贴到资料头。数值偏了就改这一处。
 */
private val HeaderMeasurementSlack = 4.dp
