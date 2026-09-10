package com.gustate.uotan.uotan_multiplatform.resource.data

import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import kotlinx.serialization.Serializable

/** 资源详情严格对应 ResourceDto::detail 白名单，不承载服务端未输出的附件地址。 */
@Serializable
data class ResourceDetail(
    val resourceId: Long,
    val categoryId: Long,
    val userId: Long,
    val username: String,
    val title: String,
    val tagLine: String,
    val description: String,
    val type: String,
    val detailedType: String,
    val resourceDate: Long,
    val lastUpdate: Long,
    val viewCount: Long,
    val downloadCount: Long,
    val ratingCount: Long,
    val reviewCount: Long,
    val ratingAverage: Double,
    val updateCount: Long,
    val featured: Boolean,
    val price: Double? = null,
    val currency: String? = null,
    val externalUrl: String? = null,
    val supportUrl: String? = null,
    val url: String,
    val discussionThreadId: Long? = null,
    val permissions: ResourcePermissions,
    val currentVersion: ResourceVersion? = null,
    val download: ResourceDownload? = null,
    val purchase: ResourcePurchase? = null,
)

/** 详情动作权限全部取自后端实体判断，客户端不按身份自行推断。 */
@Serializable
data class ResourcePermissions(
    val canDownload: Boolean,
    val canReview: Boolean,
    val canEdit: Boolean,
    val canApprove: Boolean,
)

/** 当前版本只包含 ResourceDto 明确输出的统计与下载状态。 */
@Serializable
data class ResourceVersion(
    val versionId: Long,
    val versionString: String,
    val releaseDate: Long,
    val fileCount: Int,
    val downloadCount: Long,
    val isDownloadable: Boolean,
    val externalDownloadDomain: String? = null,
    val hasDownloaded: Boolean,
)

/** 下载元数据按本地文件或外链二选一，由后端 canDownload 决定是否存在。 */
@Serializable
data class ResourceDownload(
    val externalUrl: String? = null,
    val versionId: Long? = null,
    val files: List<ResourceFile> = emptyList(),
)

/** 本地资源附件只有标识、文件名和大小，下载仍走 XFRM 原生入口。 */
@Serializable
data class ResourceFile(
    val attachmentId: Long,
    val fileName: String? = null,
    val fileSize: Long? = null,
)

/** 外购链接仅在 ResourceDto 判定可下载时返回。 */
@Serializable
data class ResourcePurchase(val externalUrl: String)

/** 资源评论严格对应 ResourceDto::review 的匿名白名单。 */
@Serializable
data class ResourceReview(
    val reviewId: Long,
    val resourceId: Long,
    val userId: Long? = null,
    val username: String? = null,
    val rating: Int,
    val message: String,
    val ratingDate: Long,
    val versionString: String,
    val isAnonymous: Boolean,
)

/** GET 资源详情的实际 data 包裹层。 */
@Serializable
data class ResourceDetailData(val resource: ResourceDetail)

/** GET 评论分页的实际 data 包裹层。 */
@Serializable
data class ResourceReviewPageData(
    val page: ContentPageInfo,
    val reviews: List<ResourceReview>,
)

/** POST 评论的实际 data 包裹层。 */
@Serializable
data class ResourceReviewData(val review: ResourceReview)

/** 发布后返回新资源及 XFRM 审核状态。 */
@Serializable
data class PublishedResourceData(
    val resource: ResourceDetail,
    val state: String,
)

/** 分类附件上下文来自服务端，客户端仅展示与决定是否允许创建 Key。 */
@Serializable
data class ResourceAttachmentConfig(
    val categoryId: Long,
    val allowedTypes: List<String>,
    val attachments: ResourceAttachmentKinds,
)

/** 说明图片与版本文件使用不同的 XFRM content type。 */
@Serializable
data class ResourceAttachmentKinds(
    val description: ResourceAttachmentRule,
    val version: ResourceAttachmentRule,
)

/** context 键保持后端 snake_case，不将其重命名后回传。 */
@Serializable
data class ResourceAttachmentRule(
    val contentType: String,
    val context: Map<String, Long>,
    val allowed: Boolean,
)

/** 创建附件 Key 后端响应；首文件可随创建请求一并上传。 */
@Serializable
data class ResourceAttachmentKey(
    val attachmentKey: String,
    val contentType: String,
    val context: Map<String, Long>,
    val attachmentId: Long? = null,
)

/** 追加上传后端响应。 */
@Serializable
data class UploadedResourceAttachment(
    val attachmentKey: String,
    val attachmentId: Long,
    val fileName: String? = null,
    val fileSize: Long? = null,
)

/** 跨平台选择器交给仓库的内存文件，不向服务端发送设备路径。 */
data class ResourceUpload(
    val fileName: String,
    val bytes: ByteArray,
    val contentType: String = "application/octet-stream",
)

/** 发布表单仅声明 ResourcesController::actionPost 实际接收的字段。 */
data class PublishResourceRequest(
    val categoryId: Long,
    val title: String,
    val tagLine: String,
    val description: String,
    val resourceType: String,
    val versionString: String = "",
    val prefixId: Long = 0,
    val customFields: Map<String, String> = emptyMap(),
    val tags: List<String> = emptyList(),
    val externalUrl: String = "",
    val supportUrl: String = "",
    val externalDownloadUrl: String = "",
    val externalPurchaseUrl: String = "",
    val price: Double = 0.0,
    val currency: String = "",
    val descriptionAttachmentKey: String = "",
    val versionAttachmentKey: String = "",
)

/** 客户端可选资源类型与 ResourceService::assertPublishTypeAllowed 保持一致。 */
enum class PublishResourceType(val apiValue: String) {
    LOCAL_DOWNLOAD(apiValue = "download_local"),
    EXTERNAL_DOWNLOAD(apiValue = "download_external"),
    EXTERNAL_PURCHASE(apiValue = "external_purchase"),
    FILELESS(apiValue = "fileless");

    companion object {
        fun fromApiValue(value: String): PublishResourceType? = entries.firstOrNull { it.apiValue == value }
    }
}
