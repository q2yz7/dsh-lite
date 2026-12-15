package com.dshlite

/** 纯本地用量估算：字数、token（2 字符≈1）、费用（按 flash 价格 7:3 输入输出粗算）。 */
object Usage {
    data class Stats(val sessions: Int, val messages: Int, val chars: Int) {
        val estTokens: Int get() = chars / 2
        val estCostYuan: Double get() = estTokens * 0.7 * 2.0 / 1_000_000 + estTokens * 0.3 * 8.0 / 1_000_000
    }

    fun stats(list: List<Session>): Stats {
        var msgs = 0
        var chars = 0
        list.forEach { s ->
            msgs += s.messages.size
            s.messages.forEach { chars += it.content.length + it.reasoning.length }
        }
        return Stats(list.size, msgs, chars)
    }

    /** 只统计一个会话；用量展示必须按会话区分，不能默认把全部会话混在一起。 */
    fun stats(session: Session): Stats {
        var chars = 0
        session.messages.forEach { chars += it.content.length + it.reasoning.length }
        return Stats(1, session.messages.size, chars)
    }
}
