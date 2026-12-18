package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.paging.PagingSource
import com.gustate.uotan.uotan_multiplatform.main.home.model.HomeThread
import com.gustate.uotan.uotan_multiplatform.main.home.data.HomeRepository
import com.gustate.uotan.uotan_multiplatform.ui.widget.user.UserAvatarUrls
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** 以真实后端字段夹具验证首页两条 Paging 3 数据契约 */
class HomeRepositoryTest {
    /** 最新主题消费 app-threads 的 camelCase 字段并保留分页游标 */
    @Test
    fun latestMapsThreadPage() = runTest {
        val requests = mutableListOf<Pair<String, Map<String, String>>>()
        val repository = HomeRepository { path, parameters ->
            requests += path to parameters
            latestFixture
        }
        val source = repository.latestPagingSource()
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

    /** 推荐主题区分大封面与多图九宫格模式, 严格消费服务端 image_mode、cover 与 images */
    @Test
    fun recommendedMapsFeedCard() = runTest {
        val repository = HomeRepository { path, _ ->
            assertEquals(expected = "app-recommend/feed", actual = path)
            recommendedFixture
        }
        val source = repository.recommendedPagingSource()
        val page = assertIs<PagingSource.LoadResult.Page<Int, HomeThread>>(
            source.load(refreshParams()),
        )
        assertEquals(expected = 2, actual = page.data.size)

        val coverItem = page.data[0]
        assertEquals(expected = "摘要", actual = coverItem.description)
        assertEquals(expected = "https://www.uotan.cn/cover.webp", actual = coverItem.coverUrl)
        assertEquals(expected = emptyList(), actual = coverItem.images)
        assertEquals(expected = 0, actual = coverItem.imageTotal)
        assertEquals(
            expected = UserAvatarUrls(
                s = "https://www.uotan.cn/api/app-users/3/avatar?size=s&v=1",
                m = "https://www.uotan.cn/api/app-users/3/avatar?size=m&v=1",
                l = "https://www.uotan.cn/api/app-users/3/avatar?size=l&v=1",
                h = "https://www.uotan.cn/api/app-users/3/avatar?size=h&v=1",
                o = "https://www.uotan.cn/api/app-users/3/avatar?size=o&v=1",
            ),
            actual = coverItem.avatarUrls,
        )
        assertEquals(expected = 8L, actual = coverItem.threadId)
        assertEquals(expected = 23L, actual = coverItem.replyCount)

        val gridItem = page.data[1]
        assertEquals(expected = null, actual = gridItem.coverUrl)
        assertEquals(expected = null, actual = gridItem.avatarUrls)
        assertEquals(
            expected = listOf(
                "https://www.uotan.cn/api/app-attachments/101/data?exp=1&sig=a",
                "https://www.uotan.cn/api/app-attachments/102/data?exp=1&sig=b",
            ),
            actual = gridItem.images,
        )
        assertEquals(expected = 11, actual = gridItem.imageTotal)
    }

    /** 首页每次只请求固定二十条, 避免页码式后端偏移 */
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
            """{"page":{"currentPage":1,"lastPage":1,"perPage":20,"shown":2,"total":2,"hasMore":false},"seed":99,"feed":[{"thread_id":8,"title":"推荐主题","excerpt":"摘要","date":20,"score":1.0,"is_featured":true,"is_article":true,"is_sticky":false,"image_mode":"cover_inline","cover":"https://www.uotan.cn/cover.webp","images":[],"image_total":0,"node_id":2,"author":{"user_id":3,"username":"作者","avatar_urls":{"s":"https://www.uotan.cn/api/app-users/3/avatar?size=s&v=1","m":"https://www.uotan.cn/api/app-users/3/avatar?size=m&v=1","l":"https://www.uotan.cn/api/app-users/3/avatar?size=l&v=1","h":"https://www.uotan.cn/api/app-users/3/avatar?size=h&v=1","o":"https://www.uotan.cn/api/app-users/3/avatar?size=o&v=1"},"user_group_id":2,"user_group_title":"会员"},"stats":{"views":22,"replies":23,"likes":24},"url":"https://www.uotan.cn/threads/8/"},{"thread_id":9,"title":"多图主题","excerpt":"多图摘要","date":21,"score":0.9,"is_featured":false,"is_article":false,"is_sticky":false,"image_mode":"grid","cover":null,"images":["https://www.uotan.cn/api/app-attachments/101/data?exp=1&sig=a","https://www.uotan.cn/api/app-attachments/102/data?exp=1&sig=b"],"image_total":11,"node_id":2,"author":{"user_id":3,"username":"作者","avatar_urls":null,"user_group_id":2,"user_group_title":"会员"},"stats":{"views":10,"replies":5,"likes":3},"url":"https://www.uotan.cn/threads/9/"}]}""",
        )
    }
}
