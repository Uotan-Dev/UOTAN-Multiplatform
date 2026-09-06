package com.gustate.uotan.uotan_multiplatform.user

import com.gustate.uotan.uotan_multiplatform.user.net.MineApiException
import com.gustate.uotan.uotan_multiplatform.user.net.MineRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** 以真实后端字段夹具验证个人资料、帖子、签到和错误响应契约。 */
class MineRepositoryTest {
    /** 资料接口严格消费 profile camelCase 字段。 */
    @Test
    fun profileDecodesCurrentUser() = runTest {
        val repository = fixtureRepository(profileFixture)
        val profile = repository.profile(userId = 3059).profile
        assertEquals(expected = 3059, actual = profile.userId)
        assertEquals(expected = "汩柏松", actual = profile.username)
        assertEquals(expected = 42, actual = profile.messageCount)
    }

    /** 帖子页保留分页 hasMore，供 ViewModel 决定是否继续请求。 */
    @Test
    fun threadsDecodePagination() = runTest {
        val repository = fixtureRepository(threadsFixture)
        val page = repository.threads(userId = 3059, page = 1)
        assertTrue(actual = page.page.hasMore)
        assertEquals(expected = 1L, actual = page.threads.single().threadId)
    }

    /** 资源数来自分页 total，不将当前页条目数当成总数。 */
    @Test
    fun resourceCountUsesPaginationTotal() = runTest {
        val repository = fixtureRepository(resourceFixture)
        assertEquals(expected = 12, actual = repository.resourceCount(userId = 3059))
    }

    /** 签到统计读取周 today，不在客户端重新计算四点分界。 */
    @Test
    fun clockInStatsUseServerState() = runTest {
        val repository = fixtureRepository(clockInFixture)
        val stats = repository.clockInStats(userId = 3059)
        assertTrue(actual = stats.week.today.checkedIn)
        assertEquals(expected = 3, actual = stats.week.streak)
    }

    /** 统一错误响应必须保留业务错误码与安全文案。 */
    @Test
    fun errorEnvelopeThrowsBusinessError() = runTest {
        val repository = fixtureRepository(errorFixture)
        val error = assertFailsWith<MineApiException> {
            repository.profile(userId = 3059)
        }
        assertEquals(expected = "token_invalid", actual = error.errorCode)
        assertEquals(expected = "Token 已过期或无效", actual = error.message)
    }

    /** 创建只返回固定响应的仓库，隔离网络与平台 Token 存储。 */
    private fun fixtureRepository(body: String): MineRepository {
        return MineRepository { _, _, _, _ -> body }
    }

    private companion object {
        val profileFixture = """
            {"status":"success","userId":3059,"data":{"profile":{
              "userId":3059,"username":"汩柏松","avatarUrl":"https://www.uotan.cn/data/avatar.png",
              "userTitle":"开发者","registerDate":1,"messageCount":42,"reactionScore":8,
              "trophyPoints":9,"isAdmin":false,"isModerator":false,"location":"","website":"",
              "about":"","signature":"签名","email":"a@example.invalid"
            }}}
        """.trimIndent()

        val threadsFixture = """
            {"status":"success","userId":3059,"data":{"page":{
              "currentPage":1,"lastPage":2,"perPage":20,"shown":1,"total":21,"hasMore":true
            },"threads":[{"threadId":1,"nodeId":2,"userId":3059,"username":"汩柏松",
              "title":"主题","type":"discussion","postDate":1,"lastPostDate":2,
              "viewCount":3,"replyCount":4,"reactionScore":5,"url":"https://www.uotan.cn/threads/1/"
            }]}}
        """.trimIndent()

        val resourceFixture = """
            {"status":"success","userId":3059,"data":{"page":{
              "currentPage":1,"lastPage":12,"perPage":1,"shown":1,"total":12,"hasMore":true
            },"resources":[{}]}}
        """.trimIndent()

        val clockInFixture = """
            {"status":"success","userId":3059,"data":{
              "week":{"period":"week","count":3,"streak":3,
                "today":{"date":"2026-09-07","checked_in":true,"checked_in_at":1}},
              "month":{"period":"month","count":6,"streak":3,
                "today":{"date":"2026-09-07","checked_in":true,"checked_in_at":1}}
            }}
        """.trimIndent()

        val errorFixture = """
            {"status":"error","userId":0,"data":{
              "httpCode":401,"errorCode":"token_invalid","message":"Token 已过期或无效"
            }}
        """.trimIndent()
    }
}
