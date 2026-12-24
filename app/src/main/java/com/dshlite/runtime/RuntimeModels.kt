package com.dshlite.runtime

import com.dshlite.net.ToolCall
import org.json.JSONObject

/** 一次模型调用/一轮工具循环产生的 token 用量；estimated=true 表示本地估算而非接口返回。 */
data class TokenUsage(
    val input: Int = 0,
    val output: Int = 0,
    val cacheRead: Int = 0,
    val cacheWrite: Int = 0,
    val estimated: Boolean = false,
) {
    val total: Int get() = input + output

    fun plus(other: TokenUsage): TokenUsage = TokenUsage(
        input = input + other.input,
        output = output + other.output,
        cacheRead = cacheRead + other.cacheRead,
        cacheWrite = cacheWrite + other.cacheWrite,
        estimated = estimated && other.estimated,
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("input", input)
        put("output", output)
        put("cacheRead", cacheRead)
        put("cacheWrite", cacheWrite)
        put("estimated", estimated)
    }

    companion object {
        fun fromJson(o: JSONObject): TokenUsage = TokenUsage(
            input = o.optInt("input"),
            output = o.optInt("output"),
            cacheRead = o.optInt("cacheRead"),
            cacheWrite = o.optInt("cacheWrite"),
            estimated = o.optBoolean("estimated", false),
        )

        fun estimated(chars: Int): TokenUsage {
            val t = (chars + 1) / 2
            return TokenUsage(input = 0, output = t, estimated = true)
        }
    }
}

/** 一次工具调用的完整记录：会随 AI 消息持久化，并在界面里显示为工具卡片。 */
data class ToolCallRecord(
    val id: String,
    val name: String,
    val arguments: String,
    val result: String = "",
    val status: String = "running", // awaiting / running / success / failed / denied / off
    val risk: String = "read",      // read / write / phone / shell
    val policy: String = "",
    val startedAt: Long = 0L,
    val durationMs: Long = 0L,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("arguments", arguments)
        put("result", result)
        put("status", status)
        put("risk", risk)
        put("policy", policy)
        put("startedAt", startedAt)
        put("durationMs", durationMs)
    }

    companion object {
        fun fromJson(o: JSONObject): ToolCallRecord = ToolCallRecord(
            id = o.optString("id"),
            name = o.optString("name"),
            arguments = o.optString("arguments"),
            result = o.optString("result"),
            status = o.optString("status", "success"),
            risk = o.optString("risk", "read"),
            policy = o.optString("policy"),
            startedAt = o.optLong("startedAt"),
            durationMs = o.optLong("durationMs"),
        )
    }
}

/** 一次助手回合内的有序过程事件：thinking / tool / search。 */
data class ProcessEvent(
    val id: String,
    val kind: String,
    val round: Int,
    val text: String = "",
    val call: ToolCallRecord? = null,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("kind", kind)
        put("round", round)
        put("text", text)
        call?.let { put("call", it.toJson()) }
    }

    companion object {
        fun fromJson(o: JSONObject): ProcessEvent = ProcessEvent(
            id = o.optString("id"),
            kind = o.optString("kind"),
            round = o.optInt("round"),
            text = o.optString("text"),
            call = o.optJSONObject("call")?.let { ToolCallRecord.fromJson(it) },
        )
    }
}

data class PendingApproval(
    val call: ToolCall,
    val record: ToolCallRecord,
    val policy: String,
    val risk: String,
)

enum class ApprovalDecision { DENY, ONCE, SESSION, ALWAYS }
