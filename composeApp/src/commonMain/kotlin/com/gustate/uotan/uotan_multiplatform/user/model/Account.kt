package com.gustate.uotan.uotan_multiplatform.user.model

import kotlinx.serialization.Serializable

/** 本人生日；字段来自 ContentService::profile 的 birthday 白名单。 */
@Serializable
data class AccountBirthday(
    val year: Int? = null,
    val month: Int = 0,
    val day: Int = 0,
)

/** 本人资料接口实际返回的隐私项；未返回的设置不在客户端猜默认值。 */
@Serializable
data class AccountPrivacy(
    val allowViewProfile: String = "",
    val allowViewIdentities: String = "",
)

/** 编辑资料时只提交 AccountController::actionPostProfile 接受的字段。 */
data class ProfileUpdate(
    val location: String? = null,
    val website: String? = null,
    val about: String? = null,
    val signature: String? = null,
    val customTitle: String? = null,
    val birthday: AccountBirthday? = null,
)

/** 账户偏好只承载当前资料接口可读取并能由 settings 接口写回的字段。 */
data class AccountSettingsUpdate(
    val timezone: String? = null,
    val languageId: Int? = null,
    val allowViewProfile: String? = null,
    val allowViewIdentities: String? = null,
)

/** profile/settings 写入接口的实际成功数据。 */
@Serializable
data class AccountUpdatedData(val updated: Boolean)
