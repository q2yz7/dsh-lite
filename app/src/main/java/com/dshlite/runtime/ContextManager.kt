package com.dshlite.runtime

import com.dshlite.Prefs
import com.dshlite.net.Msg

/** 发送前的上下文预算管理：按估算 token 裁剪较早消息，保留最近对话与必要的系统提示。 */
object ContextManager {
    data class Built(
        val messages: List<Msg>,
        val trimmedCount: Int,
        val estimatedInputTokens: Int,
    )

    fun estimateTokens(text: String): Int = (text.length + 1) / 2

    fun estimateMessage(m: Msg): Int {
        var t = 4 + estimateTokens(m.content) + estimateTokens(m.reasoning)
        m.attachments.forEach { a ->
            t += 8
            if (!a.isImage) t += 200 // 文本附件内联时的粗略占用
        }
        if (m.toolCallsJson.isNotBlank()) t += estimateTokens(m.toolCallsJson)
        return t
    }

    fun estimateTokens(messages: List<Msg>): Int = messages.sumOf { estimateMessage(it) }

    fun build(prefs: Prefs, messages: List<Msg>, systemPrompt: String, toolsTokens: Int = 0): Built {
        val limit = prefs.contextLimit.coerceAtLeast(4000)
        val reserveForOutput = 1200
        val budget = (limit - reserveForOutput - toolsTokens - estimateTokens(systemPrompt)).coerceAtLeast(1500)
        val kept = ArrayList<Msg>()
        var used = 0
        var trimmed = 0
        // 总是至少保留最近 2 条，避免把当前问题全部删掉。
        for (i in messages.indices.reversed()) {
            val m = messages[i]
            val cost = estimateMessage(m)
            val forced = kept.size < 2
            if (forced || used + cost <= budget) {
                kept.add(m)
                used += cost
            } else {
                trimmed++
            }
        }
        kept.reverse()
        return Built(kept, trimmed, used + estimateTokens(systemPrompt) + toolsTokens)
    }
}
