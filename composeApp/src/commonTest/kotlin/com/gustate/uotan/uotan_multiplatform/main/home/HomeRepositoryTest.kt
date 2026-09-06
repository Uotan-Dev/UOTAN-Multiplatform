package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.paging.PagingSource
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeThread
import com.gustate.uotan.uotan_multiplatform.main.home.net.HomeRepository
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** 以真实后端字段夹具验证首页两条 Paging 3 数据契约。 */
class HomeRepositoryTest {
    /** 最新主题消费 app-threads 的 camelCase 字段并保留分页游标。 */
    @Test
    fun latestMapsThreadPage() = runTest {
        val requests = mutableListOf<Pair<String, Map<String, String>>>()
        val repository = HomeRepository { path, parameters ->
            requests += path to parameters
            latestFixture
        }
        val source = repository.latest().pagingSourceFactory()
        val page = assertIs<PagingSource.LoadResult.Page<Int, HomeThread>>(
            source.load(refreshParams()),
        )
        val item = page.data.single()
        assertEquals(expected = "app-threads/threads", actual = requests.single().first)
        assertEquals(expected = "latest", actual = requests.single().second["sort"])
        assertEquals(expected = 7L, actual = item.threadId)
        assertEquals(expected = "新主题", actual = item.title)
        assertEquals(expected = 2, actual = page.nextKey)
    }

    /** 推荐主题使用服务端作者、摘要、封面与统计，不从网页补字段。 */
    @Test
    fun recommendedMapsFeedCard() = runTest {
        val repository = HomeRepository { path, _ ->
            assertEquals(expected = "app-recommend/feed", actual = path)
            recommendedFixture
        }
        val source = repository.recommended().pagingSourceFactory()
        val page = assertIs<PagingSource.LoadResult.Page<Int, HomeThread>>(
            source.load(refreshParams()),
        )
        val item = page.data.single()
        assertEquals(expected = "摘要", actual = item.description)
        assertEquals(expected = "https://www.uotan.cn/cover.webp", actual = item.coverUrl)
        assertEquals(expected = "https://www.uotan.cn/avatar.webp", actual = item.avatarUrl)
        assertEquals(expected = 8L, actual = item.threadId)
        assertEquals(expected = 23L, actual = item.replyCount)
    }

    /** 首页每次只请求固定二十条，避免页码式后端偏移。 */
    private fun refreshParams() = PagingSource.LoadParams.Refresh<Int>(
        key = null,
        loadSize = 60,
        placeholdersEnabled = false,
    )

    private companion object {
        val latestFixture = Json.parseToJsonElement(
            """{"page":{"currentPage":1,"lastPage":2,"perPage":20,"shown":1,"total":21,"hasMore":true},"threads":[{"threadId":7,"nodeId":2,"userId":3,"username":"作者","title":"新主题","type":"discussion","postDate":10,"lastPostDate":11,"viewCount":12,"replyCount":13,"reactionScore":14,"url":"https://www.uotan.cn/threads/7/"}]}""",
        )

        val recommendedFixture = Json.parseToJsonElement(
            """{"page":{"currentPage":1,"lastPage":1,"perPage":20,"shown":1,"total":1,"hasMore":false},"seed":99,"feed":[{"threadId":8,"title":"推荐主题","excerpt":"摘要","date":20,"score":1.0,"is_featured":true,"is_article":true,"is_sticky":false,"icon":null,"cover":"https://www.uotan.cn/cover.webp","node_id":2,"author":{"user_id":3,"username":"作者","avatar":"https://www.uotan.cn/avatar.webp","user_group_id":2,"user_group_title":"会员"},"stats":{"views":22,"replies":23,"likes":24},"url":"https://www.uotan.cn/threads/8/"}]}""",
        )
    }
}
