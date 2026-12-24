package com.dshlite.net

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class Msg(
    val role: String,
    val content: String,
    val reasoning: String = "",
    val toolCallsJson: String = "",
    val toolCallId: String = "",
    val id: String = java.util.UUID.randomUUID().toString(),
    val time: Long = 0L,
    val attachments: List<com.dshlite.Attachment> = emptyList(),
    /** 仅本轮请求内使用：Anthropic 端点返回的原始内容块（含 thinking 签名）。不持久化。 */
    val providerData: String = "",
    val toolCalls: List<com.dshlite.runtime.ToolCallRecord> = emptyList(),
    /** 按发生顺序保存的过程事件；联网搜索不混入 toolCalls。 */
    val events: List<com.dshlite.runtime.ProcessEvent> = emptyList(),
    val usage: com.dshlite.runtime.TokenUsage? = null,
    val model: String = "",
)

object ChatApi {
    @Volatile private var current: HttpURLConnection? = null

    fun cancel() {
        runCatching { current?.disconnect() }
    }

    fun stream(
        baseUrl: String,
        apiKey: String,
        accountToken: String = "",
        provider: String = "deepseek",
        model: String,
        temperature: Double = 0.7,
        topP: Double = 1.0,
        maxTokens: Int = 4096,
        thinkLevel: Int = 0,     // 0=不思考，1/2/3=思考（low / high / max）
        webSearch: Boolean = false,
        history: List<Msg>,
        onDelta: (String) -> Unit,
        onReason: ((String) -> Unit)? = null,
        tools: JSONArray? = null,
        onToolCalls: ((List<ToolCall>) -> Unit)? = null,
        onUsage: ((com.dshlite.runtime.TokenUsage) -> Unit)? = null,
    ) {
        val body = buildChatBody(baseUrl, provider, model, temperature, topP, maxTokens, thinkLevel, history, tools).toString()
        com.dshlite.Logx.log("api", "chat provider=" + provider + " model=" + model +
            " tools=" + (tools?.length() ?: 0) + " msgs=" + history.size)

        val url = URL(baseUrl.trimEnd('/') + "/chat/completions")
        val conn = url.openConnection() as HttpURLConnection
        current = conn
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20000
            conn.readTimeout = 120000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            if (accountToken.isNotBlank()) {
                conn.setRequestProperty("x-dsh-auth-token", accountToken)
            } else {
                conn.setRequestProperty("Authorization", "Bearer " + apiKey)
            }
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            com.dshlite.Logx.log("api", "chat http=" + code + " model=" + model)
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
                throw IllegalStateException("HTTP " + code + " " + err.take(300))
            }
            val callMap = LinkedHashMap<Int, StringBuilder>()
            val callIds = HashMap<Int, String>()
            val callNames = HashMap<Int, String>()
            var completed = false
            BufferedReader(conn.inputStream.bufferedReader(Charsets.UTF_8)).use { r ->
                var line = r.readLine()
                while (line != null) {
                    if (line.startsWith("data:")) {
                        val data = line.removePrefix("data:").trim()
                        if (data == "[DONE]") { completed = true; break }
                        runCatching {
                            val obj = JSONObject(data)
                            obj.optJSONObject("usage")?.let { u ->
                                val usage = com.dshlite.runtime.TokenUsage(
                                    input = u.optInt("prompt_tokens", u.optInt("input_tokens", 0)),
                                    output = u.optInt("completion_tokens", u.optInt("output_tokens", 0)),
                                    cacheRead = u.optInt("prompt_cache_hit_tokens", u.optInt("cache_read_input_tokens", 0)),
                                    cacheWrite = u.optInt("prompt_cache_miss_tokens", u.optInt("cache_creation_input_tokens", 0)),
                                )
                                if (usage.total > 0) onUsage?.invoke(usage)
                            }
                            val choice = obj.optJSONArray("choices")?.optJSONObject(0)
                            val delta = choice?.optJSONObject("delta") ?: return@runCatching
                            val tcs = delta.optJSONArray("tool_calls")
                            if (tcs != null) {
                                for (k in 0 until tcs.length()) {
                                    val tc = tcs.optJSONObject(k) ?: continue
                                    val idx = tc.optInt("index", k)
                                    tc.optString("id").takeIf { it.isNotBlank() }?.let { callIds[idx] = it }
                                    val f = tc.optJSONObject("function")
                                    f?.optString("name")?.takeIf { it.isNotBlank() }?.let { callNames[idx] = it }
                                    val arg = f?.optString("arguments").orEmpty()
                                    callMap.getOrPut(idx) { StringBuilder() }.append(arg)
                                }
                            }
                            if (delta.has("reasoning_content") && !delta.isNull("reasoning_content")) {
                                val r = delta.getString("reasoning_content")
                                if (r.isNotEmpty()) onReason?.invoke(r)
                            }
                            if (delta.has("content") && !delta.isNull("content")) {
                                val c = delta.getString("content")
                                if (c.isNotEmpty()) onDelta(c)
                            }
                        }
                    }
                    line = r.readLine()
                }
            }
            if (!completed) throw IOException("连接提前结束：回复未完成")
            if (callMap.isNotEmpty()) {
                val list = callMap.keys.sorted().map { idx ->
                    ToolCall(
                        id = callIds[idx] ?: ("call_" + idx),
                        name = callNames[idx].orEmpty(),
                        arguments = callMap[idx]?.toString().orEmpty(),
                    )
                }.filter { it.name.isNotBlank() }
                if (list.isNotEmpty()) onToolCalls?.invoke(list)
            }
        } finally {
            if (current === conn) current = null
            conn.disconnect()
        }
    }

    /** 请求体构造独立出来，方便单测确认工具（tools）不会被联网搜索等内容覆盖。 */
    internal fun buildChatBody(
        baseUrl: String,
        provider: String,
        model: String,
        temperature: Double = 0.7,
        topP: Double = 1.0,
        maxTokens: Int = 4096,
        thinkLevel: Int = 0,
        history: List<Msg>,
        tools: JSONArray? = null,
    ): JSONObject {
        val isDeepSeek = provider == "deepseek" || baseUrl.contains("deepseek.com", ignoreCase = true)
        val hasTools = tools != null && tools.length() > 0
        val msgs = JSONArray()
        for (m in history) {
            msgs.put(JSONObject().apply {
                // 官方要求：DeepSeek 带 tools 的请求必须回传历史 reasoning_content，否则返回 400
                val withReason = isDeepSeek && hasTools && m.reasoning.isNotBlank()
                when {
                    m.role == "tool" -> {
                        put("role", "tool")
                        put("tool_call_id", m.toolCallId)
                        put("content", m.content)
                    }
                    m.role == "assistant" && m.toolCallsJson.isNotBlank() -> {
                        put("role", "assistant")
                        put("content", if (m.content.isBlank()) JSONObject.NULL else m.content)
                        put("tool_calls", JSONArray(m.toolCallsJson))
                        if (withReason) put("reasoning_content", m.reasoning)
                    }
                    else -> {
                        put("role", m.role)
                        put("content", contentValue(m))
                        if (withReason && m.role == "assistant") put("reasoning_content", m.reasoning)
                    }
                }
            })
        }
        return JSONObject().apply {
            put("model", model)
            put("stream", true)
            put("max_tokens", maxTokens)
            put("messages", msgs)
            if (isDeepSeek) {
                // 官方：思考默认开启（effort=high）。显式声明，选「不思考」才真的不想；思考模式下 temperature / top_p 不生效
                val thinking = thinkLevel > 0
                put("thinking", JSONObject().apply { put("type", if (thinking) "enabled" else "disabled") })
                if (thinking) put("reasoning_effort", listOf("low", "high", "max")[(thinkLevel - 1).coerceIn(0, 2)])
            } else {
                put("temperature", temperature)
                put("top_p", topP)
            }
            if (hasTools) {
                put("tools", tools)
                put("tool_choice", "auto")
            }
        }
    }

    /** 带附件时使用 OpenAI 兼容的多模态 content 数组；纯文本保持原来的字符串。 */
    private fun contentValue(m: Msg): Any {
        if (m.attachments.isEmpty()) return m.content
        val parts = JSONArray()
        if (m.content.isNotBlank()) parts.put(JSONObject().put("type", "text").put("text", m.content))
        m.attachments.forEach { a ->
            if (a.isImage) {
                val b64 = com.dshlite.AttachmentStore.base64(a)
                if (b64 != null) {
                    parts.put(JSONObject().apply {
                        put("type", "image_url")
                        put("image_url", JSONObject().put("url", "data:" + a.mime + ";base64," + b64))
                    })
                } else {
                    parts.put(JSONObject().put("type", "text").put("text", "（附件已失效：" + a.name + "）"))
                }
            } else {
                parts.put(JSONObject().put("type", "text")
                    .put("text", "文件 " + a.name + "：\n" + com.dshlite.AttachmentStore.readText(a)))
            }
        }
        return if (parts.length() == 0) m.content else parts
    }
}
