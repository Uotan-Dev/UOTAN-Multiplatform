package com.gustate.uotan.uotan_multiplatform.message

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** 验证提醒、标记和私信会话只覆盖 1.0.13 已公开能力。 */
class MessageRepositoryTest {
    @Test
    fun alertAndConversationPagesDecodeVerboseEntities() = runTest {
        val calls = mutableListOf<Pair<String, Map<String, String>>>()
        val repository = MessageRepository { _, operation, parameters ->
            calls += operation to parameters
            if (operation == "alerts") alertsFixture else conversationsFixture
        }
        val alerts = repository.alerts(3059, 1)
        val conversations = repository.conversations(3059, 2)

        assertEquals("20", calls[0].second["per_page"])
        assertEquals("2", calls[1].second["page"])
        assertEquals("回复了你的主题", alerts.alerts.single().alertText)
        assertEquals(true, conversations.conversations.single().isUnread)
    }

    @Test
    fun markRequestsSendReadAndViewed() = runTest {
        val calls = mutableListOf<Pair<String, Map<String, String>>>()
        val repository = MessageRepository { _, operation, parameters ->
            calls += operation to parameters
            if (operation.startsWith("mark/")) markFixture else emptyFixture
        }
        repository.markAlert(3059, 6)
        repository.markAllAlerts(3059)

        assertEquals("mark/6", calls[0].first)
        assertEquals(mapOf("read" to "1", "viewed" to "1"), calls[0].second)
        assertEquals("mark-all", calls[1].first)
    }

    private companion object {
        val alertsFixture = """{"status":"success","userId":3059,"data":{"alerts":[{"alertId":6,"alertedUserId":3059,"userId":3,"username":"作者","contentType":"post","contentId":10,"action":"reply","eventDate":5,"viewDate":0,"readDate":0,"alertText":"回复了你的主题","alertUrl":"https://www.uotan.cn/posts/10/"}],"page":{"currentPage":1,"lastPage":1,"perPage":20,"shown":1,"total":1,"hasMore":false},"unreadCount":1,"unviewedCount":1}}"""
        val conversationsFixture = """{"status":"success","userId":3059,"data":{"conversations":[{"conversationId":7,"title":"私信","userId":3,"username":"作者","startDate":1,"replyCount":2,"lastMessageDate":3,"lastMessageId":4,"isStarred":false,"isUnread":true,"viewUrl":"https://www.uotan.cn/direct-messages/7/"}],"page":{"currentPage":2,"lastPage":2,"perPage":20,"shown":1,"total":21,"hasMore":false},"unreadCount":1}}"""
        val markFixture = """{"status":"success","userId":3059,"data":{"alertId":6,"read":true,"viewed":true}}"""
        val emptyFixture = """{"status":"success","userId":3059,"data":{"read":true,"viewed":true}}"""
    }
}
