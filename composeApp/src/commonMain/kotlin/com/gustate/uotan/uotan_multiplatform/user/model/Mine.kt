package com.gustate.uotan.uotan_multiplatform.user.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** 用户域返回的可缓存资料；本人和公开用户接口共用此模型。 */
@Serializable
data class Mine(
    val userId: Int,
    val username: String,
    val avatarUrls: AvatarUrls = AvatarUrls(),
    val userTitle: String,
    val registerDate: Long,
    val messageCount: Long,
    val reactionScore: Long,
    val trophyPoints: Long,
    val isAdmin: Boolean,
    val isModerator: Boolean,
    val location: String,
    val website: String,
    val about: String,
    val signature: String,
    val age: Int? = null,
    val lastActivity: Long? = null,
    val email: String = "",
    val alertsUnread: Long = 0,
    val conversationsUnread: Long = 0,
    val timezone: String = "",
    val languageId: Long = 0,
    val profileBannerUrls: ProfileBannerUrls? = null,
    val birthday: AccountBirthday? = null,
    val privacy: AccountPrivacy? = null,
)

/** 个人页展示的用户帖子；字段来自 app-threads/threads。 */
@Serializable
data class MineThread(
    val threadId: Long,
    val nodeId: Long,
    val userId: Long,
    val username: String,
    val title: String,
    val type: String,
    val postDate: Long,
    val lastPostDate: Long,
    val viewCount: Long,
    val replyCount: Long,
    val reactionScore: Long,
    val url: String,
)

/** 签到周期中的今日状态；服务端按每日 04:00 划分签到日。 */
@Serializable
data class ClockInToday(
    val date: String,
    @SerialName("checked_in")
    val checkedIn: Boolean,
    @SerialName("checked_in_at")
    val checkedInAt: Long,
)

/** 签到统计中个人页需要的字段。 */
@Serializable
data class ClockInPeriod(
    val period: String,
    val count: Int,
    val streak: Int,
    val today: ClockInToday,
)

/** 签到状态响应；周、月数据由同一服务端规则生成。 */
@Serializable
data class ClockInStats(
    val week: ClockInPeriod,
    val month: ClockInPeriod,
)

/** 签到操作成功后的记录。 */
@Serializable
data class ClockInRecord(
    @SerialName("clockin_date")
    val clockinDate: String,
    @SerialName("clockin_at")
    val clockinAt: Long,
    @SerialName("is_makeup")
    val isMakeup: Int,
)

/** XF 用户 API 返回的多尺寸头像地址；页面按窗口和组件用途选择尺寸。 */
@Serializable
data class AvatarUrls(
    val s: String? = null,
    val m: String? = null,
    val l: String? = null,
    val o: String? = null,
    val h: String? = null,
)

/** 个人空间背景图的响应地址；窗口较宽时优先使用大图。 */
@Serializable
data class ProfileBannerUrls(
    val l: String? = null,
    val m: String? = null,
)
