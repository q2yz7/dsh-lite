package com.dshlite

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("dshlite", Context.MODE_PRIVATE)

    /** 写入计数：任何 setter 都会 +1，读取值时会订阅，从而触发重组。 */
    private var rev by mutableIntStateOf(0)
    private fun read(): Int = rev
    private fun bump() { rev = rev + 1 }

    var baseUrl: String
        get() { read(); return sp.getString("baseUrl", "https://api.deepseek.com/v1") ?: "https://api.deepseek.com/v1" }
        set(v) { sp.edit().putString("baseUrl", v.trim()).apply(); bump() }

    var apiKey: String
        get() = secretGet("apiKey")
        set(v) { secretSet("apiKey", v) }

    var model: String
        get() { read(); return sp.getString("model", "deepseek-flash") ?: "deepseek-flash" }
        set(v) { sp.edit().putString("model", v.trim()).apply(); bump() }

    var memoryPlugin: Boolean
        get() { read(); return sp.getBoolean("memoryPlugin", true) }
        set(v) { sp.edit().putBoolean("memoryPlugin", v).apply(); bump() }

    var onboarded: Boolean
        get() { read(); return sp.getBoolean("onboarded", false) }
        set(v) { sp.edit().putBoolean("onboarded", v).apply(); bump() }

    var systemPrompt: String
        get() { read(); return sp.getString("systemPrompt", "") ?: "" }
        set(v) { sp.edit().putString("systemPrompt", v).apply(); bump() }

    var thinkLevel: Int
        get() { read(); return sp.getInt("thinkLevel", 0) }
        set(v) {
            val next = v.coerceIn(0, 3)
            val edit = sp.edit().putInt("thinkLevel", next)
            if (next > 0) edit.putInt("thinkLevelResume", next)
            edit.apply()
            bump()
        }

    /** 关闭“思考”后再次打开时恢复的强度；默认“高”。 */
    val thinkLevelResume: Int
        get() { read(); return sp.getInt("thinkLevelResume", 2).coerceIn(1, 3) }

    var webSearch: Boolean
        get() { read(); return sp.getBoolean("web", false) }
        set(v) { sp.edit().putBoolean("web", v).apply(); bump() }

    var readAloud: Boolean
        get() { read(); return sp.getBoolean("readAloud", false) }
        set(v) { sp.edit().putBoolean("readAloud", v).apply(); bump() }

    var dsToken: String
        get() = secretGet("dsToken")
        set(v) { secretSet("dsToken", v) }

    private fun secretGet(name: String): String {
        read()
        val v = sp.getString(name, "") ?: ""
        if (v.isBlank()) return ""
        if (v.startsWith("enc:v1:")) return SecretBox.decrypt(v) ?: ""
        // 旧版明文：运行时顺便迁移，失败则保留可读
        SecretBox.encrypt(v)?.let { sp.edit().putString(name, it).apply() }
        return v
    }

    private fun secretSet(name: String, value: String) {
        val plain = value.trim()
        val stored = if (plain.isBlank()) "" else (SecretBox.encrypt(plain) ?: plain)
        sp.edit().putString(name, stored).apply(); bump()
    }

    var temperature: Float
        get() { read(); return sp.getFloat("temperature", 0.7f) }
        set(v) { sp.edit().putFloat("temperature", v).apply(); bump() }

    var provider: String
        get() { read(); return sp.getString("provider", "deepseek") ?: "deepseek" }
        set(v) { sp.edit().putString("provider", v).apply(); bump() }

    var lang: String
        get() { read(); return sp.getString("lang", "auto") ?: "auto" }
        set(v) { sp.edit().putString("lang", v).apply(); bump() }

    var showThinking: Boolean
        get() { read(); return sp.getBoolean("showThinking", true) }
        set(v) { sp.edit().putBoolean("showThinking", v).apply(); bump() }

    /** 助手消息底部是否显示时间；用户消息始终不显示时间。 */
    var showAssistantTime: Boolean
        get() { read(); return sp.getBoolean("showAssistantTime", true) }
        set(v) { sp.edit().putBoolean("showAssistantTime", v).apply(); bump() }

    /** 主题：auto（跟随系统）/ light / dark。 */
    var theme: String
        get() { read(); return sp.getString("theme", "auto") ?: "auto" }
        set(v) { sp.edit().putString("theme", if (v == "light" || v == "dark") v else "auto").apply(); bump() }

    /** 消息密度：compact / standard / comfortable。 */
    var density: String
        get() { read(); return sp.getString("density", "standard") ?: "standard" }
        set(v) {
            val next = if (v == "compact" || v == "comfortable") v else "standard"
            sp.edit().putString("density", next).apply(); bump()
        }

    fun compactMessages(): Boolean = density == "compact"

    /** 思考过程默认展开（false = 默认收起） */
    var thinkExpanded: Boolean
        get() { read(); return sp.getBoolean("thinkExpanded", false) }
        set(v) { sp.edit().putBoolean("thinkExpanded", v).apply(); bump() }

    /** DeepSeek 官方现行模型名：API Key 和账号登录用的是同一套 */
    fun defaultModelForAccount(): String = "deepseek-flash"

    fun defaultModelForKey(): String = if (provider == "deepseek") "deepseek-flash" else ""

    /** 已下线的旧模型名（官方 2026-07-24 停用 deepseek-chat / deepseek-reasoner） */
    private val retiredModels = setOf("deepseek-chat", "deepseek-reasoner", "deepseek-v3", "deepseek-v4-flash")

    /**
     * 全 App 统一取「当前生效模型」。
     * Key 和账号不再区别对待；旧模型名自动换成 deepseek-flash，避免把已下线的名字发出去。
     */
    fun effectiveModel(): String {
        val m = model.trim()
        if (provider == "deepseek" && (m.isEmpty() || m in retiredModels)) return defaultModelForAccount()
        return m
    }

    /** 实际发请求使用的模型：保持用户选择，联网搜索不再覆盖。 */
    /** 保留用户选择的模型；联网搜索不再悄悄覆盖模型。 */
    fun activeModel(): String = effectiveModel()

    var ttsRate: Float
        get() { read(); return sp.getFloat("ttsRate", 1.0f) }
        set(v) { sp.edit().putFloat("ttsRate", v).apply(); bump() }

    var ttsPitch: Float
        get() { read(); return sp.getFloat("ttsPitch", 1.0f) }
        set(v) { sp.edit().putFloat("ttsPitch", v).apply(); bump() }

    var topP: Float
        get() { read(); return sp.getFloat("topP", 1.0f) }
        set(v) { sp.edit().putFloat("topP", v).apply(); bump() }

    var maxTokens: Int
        get() { read(); return sp.getInt("maxTokens", 4096) }
        set(v) { sp.edit().putInt("maxTokens", v).apply(); bump() }

    /** 流式刷新间隔（毫秒），越小越顺但越费电 */
    var streamIntervalMs: Int
        get() { read(); return sp.getInt("streamIntervalMs", 66) }
        set(v) { sp.edit().putInt("streamIntervalMs", v).apply(); bump() }

    /** 发给模型的上下文预算（估算 token），超出后裁剪较早消息。 */
    /** 上下文直接交给 API；本地固定 1M，不再限制成 16k/32k/64k。 */
    var contextLimit: Int
        get() { read(); return 1_000_000 }
        set(v) { sp.edit().putInt("contextLimit", 1_000_000).apply(); bump() }

    /** 每日/每月预算（0 = 不限制）。 */
    var dailyBudgetYuan: Float
        get() { read(); return sp.getFloat("dailyBudgetYuan", 0f) }
        set(v) { sp.edit().putFloat("dailyBudgetYuan", v.coerceAtLeast(0f)).apply(); bump() }

    var monthlyBudgetYuan: Float
        get() { read(); return sp.getFloat("monthlyBudgetYuan", 0f) }
        set(v) { sp.edit().putFloat("monthlyBudgetYuan", v.coerceAtLeast(0f)).apply(); bump() }

    var autoFollow: Boolean
        get() { read(); return sp.getBoolean("autoFollow", true) }
        set(v) { sp.edit().putBoolean("autoFollow", v).apply(); bump() }

    var keepScreenOn: Boolean
        get() { read(); return sp.getBoolean("keepScreenOn", false) }
        set(v) { sp.edit().putBoolean("keepScreenOn", v).apply(); bump() }

    var animations: Boolean
        get() { read(); return sp.getBoolean("animations", true) }
        set(v) { sp.edit().putBoolean("animations", v).apply(); bump() }

    /** 工具分组开关，逗号分隔：info,net,read,write,device,exec */
    var toolGroups: String
        get() { read(); return sp.getString("toolGroups", "info,net,read") ?: "info,net,read" }
        set(v) { sp.edit().putString("toolGroups", v).apply(); bump() }

    fun groupOn(g: String): Boolean = toolGroups.split(',').any { it.trim() == g }

    fun setGroup(g: String, on: Boolean) {
        val set = toolGroups.split(',').map { it.trim() }.filter { it.isNotBlank() }.toMutableSet()
        if (on) set.add(g) else set.remove(g)
        toolGroups = set.joinToString(",")
    }

    /** 全局策略：ask（逐次确认）/ auto（全自动）/ deny（全禁） */
    var toolPolicyGlobal: String
        get() { read(); return sp.getString("toolPolicyGlobal", "ask") ?: "ask" }
        set(v) { sp.edit().putString("toolPolicyGlobal", v).apply(); bump() }

    /** 单轮最多几轮工具调用 */
    var toolMaxSteps: Int
        get() { read(); return sp.getInt("toolMaxSteps", 5) }
        set(v) { sp.edit().putInt("toolMaxSteps", v.coerceIn(1, 10)).apply(); bump() }

    /** 工具权限：allow / ask / deny，存成 "名字=策略;名字=策略"。 */
    var toolPolicies: String
        get() { read(); return sp.getString("toolPolicies", "") ?: "" }
        set(v) { sp.edit().putString("toolPolicies", v).apply(); bump() }

    fun policyOf(tool: String): String {
        toolPolicies.split(';').forEach { part ->
            val i = part.indexOf('=')
            if (i > 0 && part.substring(0, i) == tool) return part.substring(i + 1)
        }
        return com.dshlite.net.LocalTools.defaultPolicy(tool)
    }

    fun setToolPolicy(tool: String, policy: String) {
        val map = LinkedHashMap<String, String>()
        toolPolicies.split(';').forEach { part ->
            val i = part.indexOf('=')
            if (i > 0) map[part.substring(0, i)] = part.substring(i + 1)
        }
        map[tool] = policy
        toolPolicies = map.entries.joinToString(";") { it.key + "=" + it.value }
    }

    /** 允许模型通过无障碍读屏/点击 + Android shell 操作手机（默认关）。 */
    var androidOps: Boolean
        get() { read(); return sp.getBoolean("androidOps", false) }
        set(v) { sp.edit().putBoolean("androidOps", v).apply(); bump() }

    var localTools: Boolean
        get() { read(); return sp.getBoolean("localTools", false) }
        set(v) { sp.edit().putBoolean("localTools", v).apply(); bump() }

    /** 字号：0 标准 / 1 小 / 2 大 / 3 特大（仍会乘小屏自动倍率） */
    var fontScale: Int
        get() { read(); return sp.getInt("fontScale", 0) }
        set(v) { sp.edit().putInt("fontScale", v.coerceIn(0, 3)).apply(); bump() }

    /** 用户选的字号倍率，乘在小屏自动倍率上 */
    fun fontFactor(): Float = when (fontScale) { 1 -> 0.85f; 2 -> 1.2f; 3 -> 1.4f; else -> 1f }

    /** 显示大小：缩放整个界面（dp + 字体），默认 1.0。 */
    var uiScale: Float
        get() { read(); return sp.getFloat("uiScale", 1f).coerceIn(0.8f, 1.3f) }
        set(v) { sp.edit().putFloat("uiScale", v.coerceIn(0.8f, 1.3f)).apply(); bump() }

    /** 字号大小：只缩放文字，默认沿用旧 fontScale 的换算值。 */
    var textScale: Float
        get() {
            read()
            if (!sp.contains("textScale")) return fontFactor()
            return sp.getFloat("textScale", 1f).coerceIn(0.8f, 1.4f)
        }
        set(v) { sp.edit().putFloat("textScale", v.coerceIn(0.8f, 1.4f)).apply(); bump() }

    fun textFactor(): Float = textScale

    val ready: Boolean
        get() { read(); return apiKey.isNotBlank() && baseUrl.isNotBlank() && model.isNotBlank() }
}

fun thinkLevelLabel(level: Int): String = listOf("不思考", "低", "高", "最高")[level.coerceIn(0, 3)]
