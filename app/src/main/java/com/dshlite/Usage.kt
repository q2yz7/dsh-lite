package com.dshlite

import com.dshlite.net.Msg

/**
 * 用量统计：优先使用接口返回的真实 token，缺失时用字符数估算。
 * 费用按 DeepSeek Flash 档位粗算（输入 2 元/百万、输出 8 元/百万），仅作为预算提醒的参考。
 */
object Usage {
    data class Stats(
        val sessions: Int,
        val messages: Int,
        val chars: Int,
        val inputTokens: Int = 0,
        val outputTokens: Int = 0,
        val hasRealUsage: Boolean = false,
        val fallbackChars: Int = chars,
    ) {
        val estTokens: Int
            get() = if (hasRealUsage) inputTokens + outputTokens else fallbackChars / 2
        val estCostYuan: Double
            get() = if (hasRealUsage) {
                inputTokens * 2.0 / 1_000_000 + outputTokens * 8.0 / 1_000_000 +
                    (fallbackChars / 2) * 5.0 / 1_000_000
            } else {
                estTokens * 0.7 * 2.0 / 1_000_000 + estTokens * 0.3 * 8.0 / 1_000_000
            }
    }

    fun stats(list: List<Session>): Stats {
        return statsMessages(list.map { it.messages.toList() })
    }

    /** 工作线程用：传入已经复制好的消息列表，避免跨线程读取 Compose 状态列表。 */
    fun statsMessages(groups: List<List<Msg>>): Stats {
        var msgs = 0
        var chars = 0
        var input = 0
        var output = 0
        var fallbackChars = 0
        var real = false
        groups.forEach { messages ->
            msgs += messages.size
            messages.forEach { m ->
                val c = m.content.length + m.reasoning.length
                chars += c
                val u = m.usage
                if (u != null && !u.estimated && u.total > 0) {
                    real = true
                    input += u.input
                    output += u.output
                } else {
                    fallbackChars += c
                }
            }
        }
        return Stats(groups.size, msgs, chars, input, output, real, fallbackChars)
    }

    fun stats(session: Session): Stats = stats(listOf(session))

    /** 某个时间点之后（按消息 time）的参考费用，用于每日/每月预算。 */
    fun costSince(list: List<Session>, sinceMs: Long): Double {
        return costSinceMessages(list.map { it.messages.toList() }, sinceMs)
    }

    fun costSinceMessages(groups: List<List<Msg>>, sinceMs: Long): Double {
        var cost = 0.0
        groups.forEach { messages ->
            messages.forEach { m ->
                if (m.time >= sinceMs) {
                    val u = m.usage
                    if (u != null && !u.estimated) {
                        cost += u.input * 2.0 / 1_000_000 + u.output * 8.0 / 1_000_000
                    } else if (m.role == "assistant") {
                        val t = (m.content.length + m.reasoning.length) / 2
                        cost += t * 0.7 * 2.0 / 1_000_000 + t * 0.3 * 8.0 / 1_000_000
                    }
                }
            }
        }
        return cost
    }
}
