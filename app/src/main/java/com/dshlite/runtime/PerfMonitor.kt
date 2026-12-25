package com.dshlite.runtime

/** 最近一次 Agent 请求的真实性能快照，供性能页显示（不重复用量/工具页已有统计）。 */
object PerfMonitor {
    data class Snapshot(
        val totalMs: Long = 0L,
        val firstTokenMs: Long = 0L,
        val rounds: Int = 0,
        val toolCount: Int = 0,
        val toolMs: Long = 0L,
        val retries: Int = 0,
        val inputTokens: Int = 0,
        val outputTokens: Int = 0,
        val contextEstimate: Int = 0,
        val trimmed: Int = 0,
        val model: String = "",
        val provider: String = "",
        val error: String = "",
    )

    @Volatile var last: Snapshot = Snapshot()
}
