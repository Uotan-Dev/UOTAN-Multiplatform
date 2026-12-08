/**
 * Copyright 2026 Gurtal(Zhuangzhi Meng) And Uotan-Dev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.gustate.uotan.uotan_multiplatform.forum.data

/**
 * 版块域错误代码常量
 * 与后端 ForumError.php 保持一致
 * 便于统一解析业务错误码
 */
object ForumError {
    // 版块不存在或不可见
    const val FORUM_NOT_FOUND = "forum_not_found"
    // 分区不存在或不可见
    const val CATEGORY_NOT_FOUND = "category_not_found"
    // 当前不能在此版块发布主题
    const val CANNOT_CREATE_THREAD = "cannot_create_thread"
    // 关注通知类型无效
    const val INVALID_NOTIFY_TYPE = "invalid_notify_type"
    // 固定版块数量已达上限
    const val PINNED_LIMIT_EXCEEDED = "pinned_limit_exceeded"
}