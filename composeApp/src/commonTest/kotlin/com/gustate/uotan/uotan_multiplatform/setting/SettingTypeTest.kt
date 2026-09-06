package com.gustate.uotan.uotan_multiplatform.setting

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** 验证设置根页与详情分发共享同一份可用路由白名单。 */
class SettingTypeTest {
    @Test
    fun onlyCompletedEntriesAreExposed() {
        assertEquals(
            expected = listOf(SettingType.ABOUT, SettingType.UPDATER, SettingType.THEME, SettingType.PRIVACY),
            actual = SettingType.availableGroupedSettings.values.flatten(),
        )
        assertEquals(SettingType.THEME, SettingType.fromAvailableRoute(route = "theme"))
        assertNull(SettingType.fromAvailableRoute(route = "user"))
        assertNull(SettingType.fromAvailableRoute(route = "domain"))
        assertNull(SettingType.fromAvailableRoute(route = "unknown"))
    }
}
