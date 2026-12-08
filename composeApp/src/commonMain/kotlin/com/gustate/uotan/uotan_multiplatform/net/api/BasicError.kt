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
package com.gustate.uotan.uotan_multiplatform.net.api

/**
 * 基础错误代码常量
 * 与后端 BasicError.php 保持一致
 * 便于统一解析业务错误码
 */
object BasicError {
    // 缺少参数错误代码
    const val MISSING_PARAMS = "missing_params"
    // 无效参数错误代码
    const val INVALID_PARAMS = "invalid_params"
    // 无效 Token 错误代码
    const val INVALID_TOKEN = "invalid_token"
    // 需要登录错误代码
    const val LOGIN_REQUIRED = "login_required"
    // 无权限错误代码
    const val FORBIDDEN = "forbidden"
    // 资源未找到错误代码
    const val NOT_FOUND = "not_found"
    // 用户不存在错误代码
    const val USER_NOT_FOUND = "user_not_found"
    // 内部服务器错误代码
    const val INTERNAL_ERROR = "internal_error"
}