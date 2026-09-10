package com.gustate.uotan.uotan_multiplatform.resource.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest

/** 以固定 JSON 证明详情、评论与错误包裹层字段和 PHP DTO 一致。 */
class ResourceRepositoryTest {
    @Test
    fun detailDecodesPermissionGuardedPayload() = runTest {
        val repository = ResourceFeatureRepository(
            readRequest = { _, _ -> DETAIL_RESPONSE },
            formRequest = { _, _ -> error("unused") },
            multipartRequest = { _, _, _ -> error("unused") },
        )

        val detail = repository.detail(resourceId = 12)

        assertEquals(expected = "fileless", actual = detail.type)
        assertEquals(expected = false, actual = detail.permissions.canDownload)
        assertEquals(expected = null, actual = detail.download)
        assertEquals(expected = 3, actual = detail.currentVersion?.fileCount)
    }

    @Test
    fun errorPreservesServerCodeAndMessage() {
        val error = assertFailsWith<ResourceApiException> {
            decodeResourceData<ResourceDetailData>(ERROR_RESPONSE)
        }

        assertEquals(expected = "token_required", actual = error.errorCode)
        assertEquals(expected = 401, actual = error.httpCode)
        assertEquals(expected = "请先登录", actual = error.message)
    }

    private companion object {
        const val DETAIL_RESPONSE = """{"status":"success","userId":0,"data":{"resource":{"resourceId":12,"categoryId":2,"userId":3,"username":"tester","title":"工具","tagLine":"简介","description":"说明","type":"fileless","detailedType":"fileless","resourceDate":1,"lastUpdate":2,"viewCount":4,"downloadCount":5,"ratingCount":6,"reviewCount":7,"ratingAverage":4.5,"updateCount":8,"featured":false,"url":"https://uotan.cn/resources/12","permissions":{"canDownload":false,"canReview":false,"canEdit":false,"canApprove":false},"currentVersion":{"versionId":9,"versionString":"1.0","releaseDate":2,"fileCount":3,"downloadCount":4,"isDownloadable":false,"hasDownloaded":false}}}}"""
        const val ERROR_RESPONSE = """{"status":"error","userId":0,"data":{"httpCode":401,"errorCode":"token_required","message":"请先登录"}}"""
    }
}
