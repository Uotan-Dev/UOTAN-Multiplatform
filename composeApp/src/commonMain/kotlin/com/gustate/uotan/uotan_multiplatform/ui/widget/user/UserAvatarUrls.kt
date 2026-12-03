package com.gustate.uotan.uotan_multiplatform.ui.widget.user

import kotlinx.serialization.Serializable

/**
 * 用户头像的多尺寸 Url
 * @property s Small - 48px×48px 正方形
 * @property m Medium - 96px×96px 正方形
 * @property l Large - 192px×192px 正方形
 * @property h Huge - 384px×384px 正方形
 * @property o Original - 高 384px, 保持原始宽高比的矩形
 */
@Serializable
data class UserAvatarUrls(
    val s: String? = null,
    val m: String? = null,
    val l: String? = null,
    val h: String? = null,
    val o: String? = null,
)