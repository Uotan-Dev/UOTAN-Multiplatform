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
package com.gustate.uotan.uotan_multiplatform.main.home.model

import com.gustate.uotan.uotan_multiplatform.forum.model.Forum

/**
 * 首页顶部 Tab 定义
 */
sealed interface HomeTab {

    /** 固定入口: 最新 */
    data object Latest : HomeTab

    /** 固定入口: 推荐 */
    data object Recommended : HomeTab

    /**
     * 用户固定的版块 Tab
     * @property forum 版块模型
     */
    data class PinnedForum(val forum: Forum) : HomeTab

}