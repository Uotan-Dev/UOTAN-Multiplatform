package com.gustate.uotan.uotan_multiplatform.message

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.openUrl

/** 旧消息页两张卡片跳网页；现直接展示 app-messages 提醒和私信会话分页。 */
@Composable
fun MessageScreen(modifier: Modifier, viewModel: MessageViewModel) {
    val state by viewModel.uiState.collectAsState()
    Column(
        modifier = modifier.fillMaxSize().statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("消息", modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth().padding(18.dp), color = uotanColors.onBackgroundPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        AnimatedContent(targetState = state.loginState) { login ->
            when (login) {
                MessageLoginState.Checking -> CircularProgressIndicator()
                MessageLoginState.Guest -> Text("请先登录后查看消息", color = uotanColors.onBackgroundSecondary)
                is MessageLoginState.Authenticated -> MessageLists(state, viewModel::onIntent)
            }
        }
    }
}

@Composable
private fun MessageLists(state: MessageUiState, onIntent: (MessageIntent) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item("tabs") {
            Row(Modifier.widthIn(max = 960.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onIntent(MessageIntent.SelectTab(MessageTab.Alerts)) }, modifier = Modifier.weight(1f)) { Text("提醒 ${state.alertsUnread}") }
                Button(onClick = { onIntent(MessageIntent.SelectTab(MessageTab.Conversations)) }, modifier = Modifier.weight(1f)) { Text("私信 ${state.conversationsUnread}") }
            }
        }
        if (state.selectedTab == MessageTab.Alerts && state.alertsUnread > 0) item("mark-all") {
            TextButton(onClick = { onIntent(MessageIntent.MarkAllAlerts) }, enabled = !state.isMarking) { Text("全部标记已读") }
        }
        if (state.isLoading && state.alerts.isEmpty() && state.conversations.isEmpty()) item("loading") { CircularProgressIndicator() }
        if (state.selectedTab == MessageTab.Alerts) {
            items(state.alerts, key = UserAlert::alertId) { alert -> AlertCard(alert) { onIntent(MessageIntent.MarkAlert(alert.alertId)) } }
            if (!state.isLoading && state.alerts.isEmpty()) item("empty-alerts") { Text("暂无提醒", color = uotanColors.onBackgroundSecondary) }
        } else {
            items(state.conversations, key = Conversation::conversationId) { conversation -> ConversationCard(conversation) }
            if (!state.isLoading && state.conversations.isEmpty()) item("empty-conversations") { Text("暂无私信会话", color = uotanColors.onBackgroundSecondary) }
        }
        state.error?.let { error -> item("error") { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(error, color = uotanColors.onBackgroundSecondary); TextButton(onClick = { onIntent(MessageIntent.Retry) }) { Text("重试") } } } }
        val hasMore = if (state.selectedTab == MessageTab.Alerts) state.hasMoreAlerts else state.hasMoreConversations
        if (hasMore) item("more") {
            Button(onClick = { onIntent(MessageIntent.LoadMore) }, enabled = !state.isLoadingMore) {
                if (state.isLoadingMore) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("加载更多")
            }
        }
    }
}

@Composable
private fun AlertCard(alert: UserAlert, onMarkRead: () -> Unit) {
    val unread = alert.readDate == 0L
    Card(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        onClick = { alert.alertUrl?.let(::openUrl) },
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(alert.alertText ?: "${alert.username} · ${alert.action}", color = uotanColors.onCardPrimary, fontWeight = if (unread) FontWeight.Bold else FontWeight.Normal)
            Text(Utils.formatTimestamp(alert.eventDate), color = uotanColors.onCardSecondary)
            if (unread) TextButton(onClick = onMarkRead) { Text("标记已读") }
        }
    }
}

/** 1.0.13 只提供会话列表，因此点击仍打开服务端给出的 viewUrl，绝不伪造正文或回复。 */
@Composable
private fun ConversationCard(conversation: Conversation) {
    Card(
        modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = uotanColors.card),
        onClick = { openUrl(conversation.viewUrl) },
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(conversation.title, color = uotanColors.onCardPrimary, fontWeight = if (conversation.isUnread) FontWeight.Bold else FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("${conversation.username} · ${conversation.replyCount} 回复 · ${Utils.formatTimestamp(conversation.lastMessageDate)}", color = uotanColors.onCardSecondary)
        }
    }
}
