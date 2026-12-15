package com.dshlite

/**
 * 设置内的返回栈。
 *
 * 规则（2.1.3 修的那个 bug）：
 * - 子页里按返回 → 回到上一级页面，**不**直接跳回对话；
 * - 设置首页按返回 → 才离开设置回对话。
 *
 * 纯逻辑，不依赖 Compose，可在 JVM 单测里直接断言（见 SettingsNavTest）。
 */
internal class SettingsNav(initial: SettingsPage = SettingsPage.Home) {

    private val stack = ArrayList<SettingsPage>()

    var current: SettingsPage = initial
        private set

    /**
     * 从对话页（抽屉）直接进某个设置页：**不垫首页**。
     * 返回就该回对话，而不是又停在设置里（这是用户反馈过的坑）。
     */
    fun enter(to: SettingsPage) {
        stack.clear()
        current = to
    }

    /** 设置内部翻页：把当前页压栈。 */
    fun open(to: SettingsPage) {
        stack.add(current)
        current = to
    }

    /** @return true = 已退回上一级；false = 栈空，调用方应离开设置回对话。 */
    fun back(): Boolean {
        val prev = stack.removeLastOrNull() ?: return false
        current = prev
        return true
    }

    internal fun depth(): Int = stack.size
}
