package com.gustate.uotan.uotan_multiplatform.main.ui.page

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.gustate.uotan.uotan_multiplatform.user.MineViewModel
import com.gustate.uotan.uotan_multiplatform.user.model.Mine
import com.gustate.uotan.uotan_multiplatform.user.model.MineEffect
import com.gustate.uotan.uotan_multiplatform.user.model.MineIntent
import com.gustate.uotan.uotan_multiplatform.user.model.MineLoginState
import com.gustate.uotan.uotan_multiplatform.user.model.MineThread
import com.gustate.uotan.uotan_multiplatform.user.model.MineUiState
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledTonalButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.snackbar.SnackbarManager
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.gustate.uotan.uotan_multiplatform.utils.nav.NavDestination
import com.kyant.capsule.ContinuousRoundedRectangle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.authentication
import uotan_multiplatform.composeapp.generated.resources.collect
import uotan_multiplatform.composeapp.generated.resources.daily_attendance
import uotan_multiplatform.composeapp.generated.resources.edit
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
import uotan_multiplatform.composeapp.generated.resources.refresh
import uotan_multiplatform.composeapp.generated.resources.resource
import uotan_multiplatform.composeapp.generated.resources.retry
import uotan_multiplatform.composeapp.generated.resources.settings
import uotan_multiplatform.composeapp.generated.resources.sign_in_successful
import uotan_multiplatform.composeapp.generated.resources.signed_in_today
import uotan_multiplatform.composeapp.generated.resources.thread_stats
import uotan_multiplatform.composeapp.generated.resources.total_posts
import uotan_multiplatform.composeapp.generated.resources.trophy_points
import uotan_multiplatform.composeapp.generated.resources.clock_in_summary

/** 连接 MineViewModel 与纯页面内容，并消费一次性反馈。 */
@Composable
fun MinePage(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: MineViewModel = viewModel { MineViewModel() },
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
        onIntent = viewModel::onIntent,
        onLogin = { navController.navigate(route = NavDestination.Login.route) },
        onSettings = { navController.navigate(route = NavDestination.Settings.route) },
        onEditProfile = {
            navController.navigate(route = NavDestination.Setting(type = "user"))
        },
        onBookmarks = { openUrl(url = "${Utils.baseUrl}/account/bookmarks/") },
        onResources = { openUrl(url = "${Utils.baseUrl}/resources/") },
        // 旧“我的”页服务入口直接打开网页；现在进入 app-messages 原生列表页面。
        onAlerts = { navController.navigate(route = NavDestination.Messages.route) },
        onConversations = { navController.navigate(route = NavDestination.Messages.route) },
        onAdmin = { navController.navigate(route = NavDestination.Admin.route) },
        onThread = { thread ->
            navController.navigate(route = NavDestination.ThreadDetail(threadId = thread.threadId))
        },
    )
}

/** 根据登录状态选择加载、游客或已登录内容，所有状态共享窗口安全边距。 */
@Composable
private fun MineContent(
    modifier: Modifier,
    state: MineUiState,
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
        is MineLoginState.Authenticated -> MineAuthenticatedContent(
            modifier = modifier,
            state = state,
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
private fun MineAuthenticatedContent(
    modifier: Modifier,
    state: MineUiState,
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
    val listState = rememberLazyListState()
    LaunchedEffect(key1 = listState, key2 = state.hasMoreThreads) {
        snapshotFlow {
            val info = listState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) to info.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (last, total) -> state.hasMoreThreads && total > 0 && last >= total - 3 }
            .collect { onIntent(MineIntent.LoadMore) }
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "profile") {
            MineProfileHeader(
                profile = state.profile,
                stats = state.clockInStats,
                isRefreshing = state.isRefreshing,
                resourceCount = state.resourceCount,
                isClockingIn = state.isClockingIn,
                onRefresh = { onIntent(MineIntent.Refresh) },
                onClockIn = { onIntent(MineIntent.ClockIn) },
                onSettings = onSettings,
                onEditProfile = onEditProfile,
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
        item(key = "services") {
            // 原快捷区只承载收藏、资源和资产；追加独立服务入口，避免把“我的”退化为资料列表。
            MineServiceRow(
                profile = state.profile,
                onAlerts = onAlerts,
                onConversations = onConversations,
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
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                color = uotanColors.onBackgroundPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (!state.isRefreshing && state.threads.isEmpty() && state.threadsError == null) {
            item(key = "threads-empty") {
                Text(
                    text = stringResource(resource = Res.string.none_post),
                    modifier = Modifier.padding(all = 28.dp),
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
                avatarUrl = state.profile?.avatarUrl.orEmpty(),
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

/** 绘制资料头；没有封面字段时使用项目背景色，不伪造图片来源。 */
@Composable
private fun MineProfileHeader(
    profile: Mine?,
    stats: com.gustate.uotan.uotan_multiplatform.user.model.ClockInStats?,
    isRefreshing: Boolean,
    resourceCount: Int?,
    isClockingIn: Boolean,
    onRefresh: () -> Unit,
    onClockIn: () -> Unit,
    onSettings: () -> Unit,
    onEditProfile: () -> Unit,
) {
    val checkedIn = stats?.week?.today?.checkedIn == true
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = uotanColors.card)
            .statusBarsPadding()
            .padding(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 24.dp),
    ) {
        // 大窗口使用 l 图，小窗口使用 m 图；空值和加载失败都由卡片色安全兜底。
        val bannerUrl = if (maxWidth >= 600.dp) {
            profile?.profileBannerUrls?.l ?: profile?.profileBannerUrls?.m
        } else {
            profile?.profileBannerUrls?.m ?: profile?.profileBannerUrls?.l
        }
        if (!bannerUrl.isNullOrBlank()) {
            AsyncImage(
                model = bannerUrl,
                contentDescription = null,
                modifier = Modifier.matchParentSize().alpha(0.34f),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier.matchParentSize().background(color = uotanColors.card.copy(alpha = 0.64f)),
            )
        }
        Column(
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxWidth()
                .align(alignment = Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(resource = Res.string.me),
                    color = uotanColors.onCardPrimary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row {
                    TextButton(
                        enabled = !isRefreshing,
                        onClick = onRefresh,
                    ) {
                        Text(
                            text = if (isRefreshing) {
                                "…"
                            } else {
                                stringResource(resource = Res.string.refresh)
                            },
                        )
                    }
                    IconButton(onClick = onSettings) {
                        Icon(
                            painter = painterResource(resource = Res.drawable.mine_icon_settings),
                            contentDescription = stringResource(resource = Res.string.settings),
                            tint = uotanColors.onCardPrimary,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.padding(top = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = profile?.avatarUrl,
                    contentDescription = profile?.username,
                    placeholder = painterResource(resource = Res.drawable.mine_avatar_placeholder),
                    error = painterResource(resource = Res.drawable.mine_avatar_placeholder),
                    modifier = Modifier
                        .size(size = 72.dp)
                        .clip(shape = CircleShape)
                        .background(color = uotanColors.background),
                    contentScale = ContentScale.Crop,
                )
                Column(
                    modifier = Modifier
                        .weight(weight = 1f)
                        .padding(start = 16.dp),
                ) {
                    Text(
                        text = profile?.username ?: stringResource(resource = Res.string.loading),
                        color = uotanColors.onCardPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    AnimatedVisibility(visible = !profile?.signature.isNullOrBlank()) {
                        Text(
                            text = profile?.signature.orEmpty(),
                            modifier = Modifier.padding(top = 4.dp),
                            color = uotanColors.onCardSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    TextButton(onClick = onEditProfile) {
                        Text(text = stringResource(resource = Res.string.edit))
                    }
                    AnimatedVisibility(visible = !profile?.userTitle.isNullOrBlank()) {
                        Row(
                            modifier = Modifier.padding(top = 8.dp),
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
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(space = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MineCount(
                    value = profile?.messageCount?.toString() ?: "0",
                    label = stringResource(resource = Res.string.total_posts),
                )
                MineCount(
                    value = resourceCount?.toString() ?: "—",
                    label = stringResource(resource = Res.string.number_of_resources),
                )
                Spacer(modifier = Modifier.weight(weight = 1f))
                Button(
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
            stats?.week?.let { week ->
                Text(
                    text = stringResource(
                        resource = Res.string.clock_in_summary,
                        week.streak,
                        week.count,
                    ),
                    modifier = Modifier.padding(top = 10.dp),
                    color = uotanColors.onCardSecondary,
                    fontSize = 12.sp,
                )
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
            modifier = Modifier.padding(top = 2.dp),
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

/** 展示提醒与私信服务，计数沿用本人 profile 的真实未读字段。 */
@Composable
private fun MineServiceRow(
    profile: Mine?,
    onAlerts: () -> Unit,
    onConversations: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp),
    ) {
        val wide = maxWidth >= 600.dp
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(space = 10.dp)) {
                MineServiceCard(
                    modifier = Modifier.weight(weight = 1f),
                    title = "提醒",
                    count = profile?.alertsUnread ?: 0,
                    onClick = onAlerts,
                )
                MineServiceCard(
                    modifier = Modifier.weight(weight = 1f),
                    title = "私信",
                    count = profile?.conversationsUnread ?: 0,
                    onClick = onConversations,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(space = 10.dp)) {
                MineServiceCard(
                    modifier = Modifier.fillMaxWidth(),
                    title = "提醒",
                    count = profile?.alertsUnread ?: 0,
                    onClick = onAlerts,
                )
                MineServiceCard(
                    modifier = Modifier.fillMaxWidth(),
                    title = "私信",
                    count = profile?.conversationsUnread ?: 0,
                    onClick = onConversations,
                )
            }
        }
    }
}

/** 个人服务入口卡片。 */
@Composable
private fun MineServiceCard(
    modifier: Modifier,
    title: String,
    count: Long,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        shape = ContinuousRoundedRectangle(size = 14.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(all = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = title, color = uotanColors.onCardPrimary)
            Text(text = count.toString(), color = uotanColors.filledButton)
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
    avatarUrl: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .widthIn(max = 960.dp)
            .fillMaxWidth()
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
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(all = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = 16.dp,
            alignment = Alignment.CenterVertically,
        ),
        content = content,
    )
}
