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
        get() { read(); return sp.getString("apiKey", "") ?: "" }
        set(v) { sp.edit().putString("apiKey", v.trim()).apply(); bump() }

    var model: String
        get() { read(); return sp.getString("model", "deepseek-chat") ?: "deepseek-chat" }
        set(v) { sp.edit().putString("model", v.trim()).apply(); bump() }

    var onboarded: Boolean
        get() { read(); return sp.getBoolean("onboarded", false) }
        set(v) { sp.edit().putBoolean("onboarded", v).apply(); bump() }

    var systemPrompt: String
        get() { read(); return sp.getString("systemPrompt", "") ?: "" }
        set(v) { sp.edit().putString("systemPrompt", v).apply(); bump() }

    var thinkLevel: Int
        get() { read(); return sp.getInt("thinkLevel", 0) }
        set(v) { sp.edit().putInt("thinkLevel", v).apply(); bump() }

    var think: Boolean
        get() { read(); return sp.getBoolean("think", false) }
        set(v) { sp.edit().putBoolean("think", v).apply(); bump() }

    var webSearch: Boolean
        get() { read(); return sp.getBoolean("web", false) }
        set(v) { sp.edit().putBoolean("web", v).apply(); bump() }

    var readAloud: Boolean
        get() { read(); return sp.getBoolean("readAloud", false) }
        set(v) { sp.edit().putBoolean("readAloud", v).apply(); bump() }

    var dsToken: String
        get() { read(); return sp.getString("dsToken", "") ?: "" }
        set(v) { sp.edit().putString("dsToken", v).apply(); bump() }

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

    /** 思考过程默认展开（false = 默认收起） */
    var thinkExpanded: Boolean
        get() { read(); return sp.getBoolean("thinkExpanded", false) }
        set(v) { sp.edit().putBoolean("thinkExpanded", v).apply(); bump() }

    /** 已登录账号时的默认模型；官方账号通道用 flash/v4-pro 这一套名字 */
    fun defaultModelForAccount(): String = "deepseek-flash"

    fun defaultModelForKey(): String = if (provider == "deepseek") "deepseek-chat" else ""

    /** 全 App 统一取「当前生效模型」：空值自动回落到默认值 */
    private val accountModels = setOf("deepseek-flash", "deepseek-v4-pro")

    fun effectiveModel(): String {
        val loggedIn = dsToken.isNotBlank()
        val m = model.trim()
        if (loggedIn) {
            if (m in accountModels) return m
            if (m.isEmpty() || m == "deepseek-chat" || m == "deepseek-reasoner") return defaultModelForAccount()
            return m
        }
        if (m.isEmpty() || m in accountModels) return defaultModelForKey()
        return m
    }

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

    var animations: Boolean
        get() { read(); return sp.getBoolean("animations", true) }
        set(v) { sp.edit().putBoolean("animations", v).apply(); bump() }

    var localTools: Boolean
        get() { read(); return sp.getBoolean("localTools", false) }
        set(v) { sp.edit().putBoolean("localTools", v).apply(); bump() }

    /** 字号：0 自动（小屏缩小）/ 1 小 / 2 大 */
    var fontScale: Int
        get() { read(); return sp.getInt("fontScale", 0) }
        set(v) { sp.edit().putInt("fontScale", v.coerceIn(0, 2)).apply(); bump() }

    /** 用户选的字号倍率，乘在小屏自动倍率上 */
    fun fontFactor(): Float = when (fontScale) { 1 -> 0.85f; 2 -> 1.2f; else -> 1f }

    val ready: Boolean
        get() { read(); return apiKey.isNotBlank() && baseUrl.isNotBlank() && model.isNotBlank() }
}
