package com.gustate.uotan.uotan_multiplatform.thread.detail

import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** 锁定 UotanExtra 1.0.13 主题详情、分页、回复、点赞和附件请求。 */
class ThreadRepositoryTest {
    @Test
    fun detailAndPostsUseSnakeCasePaging() = runTest {
        val calls = mutableListOf<Call>()
        val repository = repository(calls, threadFixture)
        val detail = repository.detail(threadId = 9, page = 1)
        val posts = repository.posts(threadId = 9, page = 2)

        assertEquals("9", calls[0].path)
        assertEquals(mapOf("page" to "1", "per_page" to "20"), calls[0].parameters)
        assertEquals("9/posts", calls[1].path)
        assertEquals("2", calls[1].parameters["page"])
        assertEquals(9L, detail.thread.threadId)
        assertEquals(10L, posts.posts.single().postId)
    }

    @Test
    fun replyReactionAndAttachmentPreserveBackendContract() = runTest {
        val calls = mutableListOf<Call>()
        val responses = ArrayDeque(
            listOf(
                replyFixture,
                reactionFixture,
                attachmentKeyFixture,
                attachmentFixture,
            ),
        )
        val repository = ThreadRepository { method, path, parameters, upload ->
            calls += Call(method, path, parameters, upload)
            responses.removeFirst()
        }
        repository.reply(threadId = 9, message = "真实回复", attachmentKey = "key-1")
        repository.react(postId = 10, unlike = true)
        repository.createReplyAttachmentKey(9, upload)
        repository.uploadAttachment("key-1", upload)

        assertEquals("attachment_key", calls[0].parameters.keys.last())
        assertEquals(Call("DELETE", "posts/10/like", emptyMap(), null), calls[1])
        assertEquals(mapOf("purpose" to "reply", "context_id" to "9"), calls[2].parameters)
        assertEquals(mapOf("attachment_key" to "key-1"), calls[3].parameters)
    }

    /** 验证帖子收藏、作者关注和举报使用 XenForo 对应 API 路径及请求方法。 */
    @Test
    fun bookmarkFollowAndReportPreserveBackendContract() = runTest {
        val calls = mutableListOf<Call>()
        val responses = ArrayDeque(
            listOf(
                """{"status":"success","userId":3059,"data":{"postId":10,"bookmarked":true}}""",
                """{"status":"success","userId":3059,"data":{"postId":10,"bookmarked":false}}""",
                """{"status":"success","userId":3059,"data":{"userId":3,"following":true}}""",
                """{"status":"success","userId":3059,"data":{"userId":3,"following":false}}""",
                """{"status":"success","userId":3059,"data":{"postId":10,"reported":true}}""",
            ),
        )
        val repository = ThreadRepository { method, path, parameters, upload ->
            calls += Call(method, path, parameters, upload)
            responses.removeFirst()
        }

        repository.bookmark(postId = 10, remove = false)
        repository.bookmark(postId = 10, remove = true)
        repository.follow(userId = 3, follow = true)
        repository.follow(userId = 3, follow = false)
        repository.report(postId = 10, message = "测试举报")

        assertEquals(
            listOf(
                Call("POST", "posts/10/bookmark", emptyMap(), null),
                Call("DELETE", "posts/10/bookmark", emptyMap(), null),
                Call("POST", "app-users/3/follow", emptyMap(), null),
                Call("DELETE", "app-users/3/follow", emptyMap(), null),
                Call("POST", "posts/10/report", mapOf("message" to "测试举报"), null),
            ),
            calls,
        )
    }

    @Test
    fun errorEnvelopeKeepsBusinessCode() {
        val error = assertFailsWith<ThreadApiException> {
            decodeThreadData<ThreadReactionData>(errorFixture)
        }
        assertEquals("thread_error", error.errorCode)
        assertEquals("已经点赞此帖子", error.message)
    }

    private fun repository(calls: MutableList<Call>, response: String) = ThreadRepository { method, path, parameters, upload ->
        calls += Call(method, path, parameters, upload)
        response
    }

    private data class Call(
        val method: String,
        val path: String,
        val parameters: Map<String, String>,
        val upload: ResourceUpload?,
    )

    private companion object {
        val upload = ResourceUpload("proof.txt", byteArrayOf(1), "text/plain")
        val threadFixture = """{"status":"success","userId":3059,"data":{"thread":{"threadId":9,"nodeId":2,"title":"主题","replyCount":1,"viewCount":2,"userId":3,"username":"作者","postDate":4,"discussionOpen":true,"canReply":true,"viewUrl":"https://www.uotan.cn/threads/9/"},"posts":[{"postId":10,"threadId":9,"userId":3,"username":"作者","postDate":4,"message":"正文","messageParsed":"<p>正文</p>","position":0,"reactionScore":0,"canReact":true,"viewUrl":"https://www.uotan.cn/posts/10/"}],"page":{"currentPage":1,"lastPage":1,"perPage":20,"shown":1,"total":1,"hasMore":false}}}"""
        val replyFixture = """{"status":"success","userId":3059,"data":{"post":{"postId":11,"threadId":9,"userId":3059,"username":"我","postDate":5,"message":"真实回复","messageParsed":"<p>真实回复</p>","position":1,"reactionScore":0,"viewUrl":"https://www.uotan.cn/posts/11/"},"state":"visible"}}"""
        val reactionFixture = """{"status":"success","userId":3059,"data":{"postId":10,"liked":false,"reactionId":null}}"""
        val attachmentKeyFixture = """{"status":"success","userId":3059,"data":{"attachmentKey":"key-1","contentType":"post","context":{"thread_id":9},"attachment":{"attachmentId":1,"filename":"proof.txt","fileSize":1,"directUrl":"https://www.uotan.cn/attachments/1/"}}}"""
        val attachmentFixture = """{"status":"success","userId":3059,"data":{"attachmentKey":"key-1","attachment":{"attachmentId":2,"filename":"proof.txt","fileSize":1,"directUrl":"https://www.uotan.cn/attachments/2/"}}}"""
        val errorFixture = """{"status":"error","userId":3059,"data":{"httpCode":409,"errorCode":"thread_error","message":"已经点赞此帖子"}}"""
    }
}
