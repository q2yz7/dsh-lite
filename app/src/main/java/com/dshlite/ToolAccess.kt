package com.dshlite

import com.dshlite.net.LocalTools
import org.json.JSONArray

/**
 * 工具“真的会不会发给模型”的唯一判断点。
 * 工具页、请求组装、执行策略、日志都用这里的结果，避免各处各算一套。
 */
object ToolAccess {
    private val phoneGroups = setOf("device", "exec")

    fun effectiveGroups(prefs: Prefs): Set<String> {
        if (!prefs.localTools) return emptySet()
        // 项目会话自动挂上 project 工具组，普通聊天不会看到这些 schema。
        var selected = prefs.toolGroups.split(',').map { it.trim() }
            .filter { it.isNotBlank() && LocalTools.GROUP_LABELS.containsKey(it) && it != "project" }
            .toSet()
        if (!prefs.androidOps) return selected - phoneGroups
        return selected
    }

    fun useTools(prefs: Prefs): Boolean = prefs.localTools && effectiveGroups(prefs).isNotEmpty()

    fun mountedTools(prefs: Prefs): List<String> {
        val groups = effectiveGroups(prefs)
        return LocalTools.GROUP_OF.filterValues { it in groups }.keys.toList()
    }

    fun specsOpenAi(prefs: Prefs): JSONArray = LocalTools.specsOpenAi(effectiveGroups(prefs))

    fun specsAnthropic(prefs: Prefs): JSONArray = LocalTools.specsAnthropic(effectiveGroups(prefs))

    /** 打开手机操控时同时打开总开关并勾选 device/exec，避免“开关开了但工具没挂载”。 */
    fun enablePhone(prefs: Prefs) {
        prefs.localTools = true
        prefs.androidOps = true
        prefs.setGroup("device", true)
        prefs.setGroup("exec", true)
    }

    fun disablePhone(prefs: Prefs) {
        prefs.androidOps = false
    }

    /** 与之前完全一致的策略语义；小组不在有效集合里直接 off。 */
    fun policy(prefs: Prefs, tool: String): String {
        val group = LocalTools.GROUP_OF[tool].orEmpty()
        if (group !in effectiveGroups(prefs)) return "off"
        val global = prefs.toolPolicyGlobal
        return when {
            global == "deny" -> "deny"
            global == "auto" && group !in setOf("write", "device", "exec", "watch") -> "allow"
            else -> prefs.policyOf(tool)
        }
    }

    fun summary(prefs: Prefs): String {
        if (!prefs.localTools) return "工具已关闭：模型不会看到任何工具"
        val groups = effectiveGroups(prefs)
        val n = mountedTools(prefs).size
        if (groups.isEmpty()) return "没有可用分组：至少打开一个工具分组"
        val labels = groups.mapNotNull { LocalTools.GROUP_LABELS[it] }
        return "本次将发送 $n 个工具（" + labels.joinToString(" / ") + "）"
    }

    /** approval 卡片上显示的风险等级。 */
    fun riskOf(tool: String): String = when (LocalTools.GROUP_OF[tool]) {
        "exec" -> "shell"
        "device" -> "phone"
        "watch" -> "phone"
        "write" -> "write"
        else -> "read"
    }
}
