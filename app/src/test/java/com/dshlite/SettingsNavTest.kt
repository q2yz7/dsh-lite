package com.dshlite

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 设置返回栈的纯逻辑验证：不碰界面、不碰设备，毫秒级。 */
class SettingsNavTest {

    @Test
    fun back_from_child_returns_to_settings_home() {
        val nav = SettingsNav()
        nav.enter(SettingsPage.Home) // 从对话进设置首页
        nav.open(SettingsPage.Display) // 再进「显示」
        assertTrue("子页返回应回到上一级", nav.back())
        assertEquals(SettingsPage.Home, nav.current)
    }

    @Test
    fun back_from_home_leaves_settings() {
        val nav = SettingsNav()
        nav.enter(SettingsPage.Home)
        assertFalse("设置首页返回应离开设置", nav.back())
    }

    @Test
    fun drawer_entry_returns_to_chat_not_home() {
        val nav = SettingsNav()
        nav.enter(SettingsPage.Model) // 抽屉里的「模型」入口
        assertEquals(SettingsPage.Model, nav.current)
        assertFalse("抽屉直接进的页面，返回应离开设置（回对话）", nav.back())
    }

    @Test
    fun nested_pages_pop_one_by_one() {
        val nav = SettingsNav()
        nav.enter(SettingsPage.Home)
        nav.open(SettingsPage.Perf)
        nav.open(SettingsPage.Tools)
        assertEquals(2, nav.depth())
        nav.back()
        assertEquals(SettingsPage.Perf, nav.current)
        nav.back()
        assertEquals(SettingsPage.Home, nav.current)
        nav.back()
        assertEquals(SettingsPage.Home, nav.current) // 栈空后不再变化
    }
}
