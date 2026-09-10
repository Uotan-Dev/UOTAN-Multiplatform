package com.gustate.uotan.uotan_multiplatform.message

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.openUrl

/** 消息主页展示真实未读状态；列表由官方网页承接，直至后端提供 App DTO。 */
@Composable
fun MessageScreen(modifier: Modifier, viewModel: MessageViewModel) {
    val state by viewModel.uiState.collectAsState()
    Column(
        modifier = modifier.fillMaxSize().statusBarsPadding().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("消息", modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(), color = uotanColors.onBackgroundPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        AnimatedContent(targetState = state.loginState) { login ->
            when (login) {
                MessageLoginState.Checking -> CircularProgressIndicator()
                MessageLoginState.Guest -> Text("请先登录后查看消息", color = uotanColors.onBackgroundSecondary)
                is MessageLoginState.Authenticated -> MessageCards(state)
            }
        }
        if (state.isLoading) CircularProgressIndicator()
        state.error?.let { error -> Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(error, color = uotanColors.onBackgroundSecondary); TextButton(onClick = { viewModel.onIntent(MessageIntent.Retry) }) { Text("重试") } } }
    }
}

@Composable
private fun MessageCards(state: MessageUiState) {
    Row(modifier = Modifier.widthIn(max = 960.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MessageCard("提醒", state.alertsUnread, "${Utils.baseUrl}/account/alerts", Modifier.weight(1f))
        MessageCard("私信", state.conversationsUnread, "${Utils.baseUrl}/conversations/", Modifier.weight(1f))
    }
}

@Composable
private fun MessageCard(title: String, unread: Long, url: String, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = uotanColors.card), onClick = { openUrl(url) }) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = uotanColors.onCardPrimary, fontWeight = FontWeight.SemiBold)
            Text(if (unread > 0) "$unread 条未读" else "暂无未读", color = uotanColors.onCardSecondary)
            Button(onClick = { openUrl(url) }) { Text("查看") }
        }
    }
}
