package com.dshlite.net

import com.dshlite.Attachment
import com.dshlite.AttachmentStore
import com.dshlite.runtime.ToolCallRecord
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * DeepSeek 的 Anthropic 兼容端点（`https://api.deepseek.com/anthropic/v1/messages`）。
 * 支持思考强度（thinking.type + output_config.effort）以及本地工具调用 + 联网搜索并存。
 */
object AnthropicApi {
    const val DEFAULT_BASE = "https://api.deepseek.com/anthropic"

    @Volatile private var current: HttpURLConnection? = null
    fun cancel() { runCatching { current?.disconnect() } }

    /**
     * @return 本轮助手响应的原始内容块 JSON（含 thinking 签名和 tool_use），供工具循环下一轮回传。
     */
    fun stream(
        baseUrl: String,
        apiKey: String,
        accountToken: String,
        model: String,
        effort: String,          // off / low / high / max
        temperature: Double,
        topP: Double = 1.0,
        maxTokens: Int = 4096,
        webSearch: Boolean = false,
        history: List<Msg>,
        tools: JSONArray? = null,
        onDelta: (String) -> Unit,
        onReason: ((String) -> Unit)? = null,
        onToolCalls: ((List<ToolCall>) -> Unit)? = null,
        onUsage: ((com.dshlite.runtime.TokenUsage) -> Unit)? = null,
        onServerToolCalls: ((List<ToolCallRecord>) -> Unit)? = null,
    ): String {
        val body = buildBody(
            model, effort, temperature, topP, maxTokens, webSearch, history, tools,
        ).toString()
        com.dshlite.Logx.log("api", "anthropic model=" + model + " effort=" + effort + " webSearch=" + webSearch +
            " tools=" + (tools?.length() ?: 0) + " msgs=" + history.size)

        val url = URL(baseUrl.trimEnd('/') + "/v1/messages")
        val conn = url.openConnection() as HttpURLConnection
        current = conn
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20000
            conn.readTimeout = 180000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("anthropic-version", "2023-06-01")
            if (accountToken.isNotBlank()) {
                conn.setRequestProperty("Authorization", "Bearer " + accountToken)
                conn.setRequestProperty(DeepSeekAuth.TOKEN_HEADER, accountToken)
            } else {
                conn.setRequestProperty("x-api-key", apiKey)
                conn.setRequestProperty("Authorization", "Bearer " + apiKey)
            }
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            com.dshlite.Logx.log("api", "anthropic http=" + code + " model=" + model)
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
                throw IllegalStateException("HTTP " + code + " " + err.take(300))
            }

            var completed = false
            val blocks = sortedMapOf<Int, JSONObject>()
            val partialJson = HashMap<Int, StringBuilder>()
            val calls = ArrayList<ToolCall>()
            val serverTools = LinkedHashMap<String, ToolCallRecord>()
            fun notifyServerTools() { onServerToolCalls?.invoke(serverTools.values.toList()) }
            var usageInput = 0
            var usageOutput = 0
            var usageCacheRead = 0
            var usageCacheWrite = 0

            BufferedReader(conn.inputStream.bufferedReader(Charsets.UTF_8)).use { r ->
                var line = r.readLine()
                while (line != null) {
                    if (line.startsWith("data:")) {
                        val data = line.removePrefix("data:").trim()
                        if (data != "[DONE]" && data.isNotBlank()) {
                            runCatching {
                                val ev = JSONObject(data)
                                when (ev.optString("type")) {
                                    "message_start" -> {
                                        val u = ev.optJSONObject("message")?.optJSONObject("usage")
                                        if (u != null) {
                                            usageInput = u.optInt("input_tokens", usageInput)
                                            usageOutput = u.optInt("output_tokens", usageOutput)
                                            usageCacheRead = u.optInt("cache_read_input_tokens", 0)
                                            usageCacheWrite = u.optInt("cache_creation_input_tokens", 0)
                                        }
                                    }
                                    "message_delta" -> {
                                        val u = ev.optJSONObject("usage")
                                        if (u != null) {
                                            usageOutput = u.optInt("output_tokens", usageOutput)
                                            if (u.has("input_tokens")) usageInput = u.optInt("input_tokens", usageInput)
                                        }
                                    }
                                    "content_block_start" -> {
                                        val idx = ev.optInt("index", blocks.size)
                                        val b = ev.optJSONObject("content_block") ?: JSONObject()
                                        // 深拷贝，避免后续 delta 改到响应对象
                                        val copy = JSONObject(b.toString())
                                        blocks[idx] = copy
                                        when (copy.optString("type")) {
                                            "server_tool_use" -> {
                                                val id = copy.optString("id")
                                                if (id.isNotBlank()) {
                                                    serverTools[id] = ToolCallRecord(
                                                        id = id,
                                                        name = copy.optString("name").ifBlank { "deepseek_web_search" },
                                                        arguments = copy.optJSONObject("input")?.toString() ?: "{}",
                                                        status = "running", risk = "read", policy = "auto",
                                                        startedAt = System.currentTimeMillis(),
                                                    )
                                                    notifyServerTools()
                                                }
                                            }
                                            "web_search_tool_result", "web_fetch_tool_result" -> {
                                                val id = copy.optString("tool_use_id")
                                                val existing = serverTools[id] ?: ToolCallRecord(
                                                    id = id, name = if (copy.optString("type") == "web_search_tool_result") "deepseek_web_search" else "deepseek_read_url",
                                                    arguments = "{}", risk = "read", policy = "auto",
                                                )
                                                val contentArr = copy.optJSONArray("content")
                                                val lines = ArrayList<String>()
                                                if (contentArr != null) {
                                                    for (i in 0 until minOf(contentArr.length(), 6)) {
                                                        val r = contentArr.optJSONObject(i) ?: continue
                                                        val title = r.optString("title")
                                                        val url = r.optString("url")
                                                        if (title.isNotBlank() || url.isNotBlank()) lines.add((title.ifBlank { url }) + if (title.isNotBlank() && url.isNotBlank()) " · " + url else "")
                                                    }
                                                }
                                                val fallback = copy.optJSONObject("content")?.optString("title")
                                                    ?: copy.optJSONObject("content")?.optString("url")
                                                val err = copy.optJSONObject("error")?.optString("message").orEmpty()
                                                val result = when {
                                                    err.isNotBlank() -> "搜索失败：" + err
                                                    lines.isNotEmpty() -> "结果：\n" + lines.joinToString("\n")
                                                    !fallback.isNullOrBlank() -> fallback
                                                    else -> (if (contentArr != null) "返回 " + contentArr.length() + " 条结果" else "已返回")
                                                }
                                                serverTools[id] = existing.copy(
                                                    result = result,
                                                    status = if (err.isNotBlank()) "failed" else "success",
                                                    durationMs = if (existing.startedAt > 0) System.currentTimeMillis() - existing.startedAt else 0L,
                                                )
                                                notifyServerTools()
                                            }
                                        }
                                        if (copy.optString("type") == "tool_use") {
                                            partialJson[idx] = StringBuilder()
                                        }
                                    }
                                    "content_block_delta" -> {
                                        val idx = ev.optInt("index", 0)
                                        val d = ev.optJSONObject("delta") ?: return@runCatching
                                        val b = blocks[idx]
                                        when (d.optString("type")) {
                                            "thinking_delta" -> {
                                                val t = d.optString("thinking")
                                                if (t.isNotEmpty()) {
                                                    if (b != null) b.put("thinking", b.optString("thinking") + t)
                                                    onReason?.invoke(t)
                                                }
                                            }
                                            "signature_delta" -> {
                                                val s = d.optString("signature")
                                                if (s.isNotEmpty() && b != null) b.put("signature", b.optString("signature") + s)
                                            }
                                            "text_delta" -> {
                                                val t = d.optString("text")
                                                if (t.isNotEmpty()) {
                                                    if (b != null) b.put("text", b.optString("text") + t)
                                                    onDelta(t)
                                                }
                                            }
                                            "input_json_delta" -> {
                                                partialJson.getOrPut(idx) { StringBuilder() }
                                                    .append(d.optString("partial_json"))
                                            }
                                        }
                                    }
                                    "content_block_stop" -> {
                                        val idx = ev.optInt("index", 0)
                                        val b = blocks[idx] ?: return@runCatching
                                        if (b.optString("type") == "tool_use") {
                                            val raw = partialJson[idx]?.toString().orEmpty()
                                            val input = if (raw.isBlank()) {
                                                b.optJSONObject("input") ?: JSONObject()
                                            } else {
                                                runCatching { JSONObject(raw) }.getOrElse {
                                                    b.optJSONObject("input") ?: JSONObject()
                                                }
                                            }
                                            b.put("input", input)
                                            calls.add(ToolCall(b.optString("id"), b.optString("name"), input.toString()))
                                        }
                                    }
                                    "message_stop" -> completed = true
                                    "error" -> {
                                        val e = ev.optJSONObject("error")
                                        throw IllegalStateException(e?.optString("message") ?: "接口返回错误")
                                    }
                                }
                            }.onFailure { if (it is IllegalStateException) throw it }
                        }
                    }
                    line = r.readLine()
                }
            }

            if (!completed) throw IOException("连接提前结束：回复未完成")
            if (usageInput > 0 || usageOutput > 0) {
                onUsage?.invoke(com.dshlite.runtime.TokenUsage(
                    input = usageInput,
                    output = usageOutput,
                    cacheRead = usageCacheRead,
                    cacheWrite = usageCacheWrite,
                ))
            }
            if (calls.isNotEmpty()) onToolCalls?.invoke(calls)
            if (serverTools.isNotEmpty()) notifyServerTools()
            return JSONArray().apply { blocks.values.forEach { put(JSONObject(it.toString())) } }.toString()
        } finally {
            if (current === conn) current = null
            conn.disconnect()
        }
    }

    /** 请求体独立出来，便于单测检查本地工具、联网搜索与历史工具结果是否都正确发送。 */
    internal fun buildBody(
        model: String,
        effort: String,
        temperature: Double,
        topP: Double,
        maxTokens: Int,
        webSearch: Boolean,
        history: List<Msg>,
        tools: JSONArray?,
    ): JSONObject {
        val msgs = toMessages(history)
        val system = history.filter { it.role == "system" }.joinToString("\n\n") { it.content }
        val hasLocalTools = tools != null && tools.length() > 0
        return JSONObject().apply {
            put("model", model)
            put("stream", true)
            put("max_tokens", if (effort != "off") maxOf(maxTokens, 8192) else maxTokens)
            put("messages", msgs)
            put("thinking", JSONObject().apply {
                put("type", if (effort == "off") "disabled" else "enabled")
            })
            if (effort != "off") put("output_config", JSONObject().apply { put("effort", effort) })
            if (system.isNotBlank()) put("system", system)
            put("temperature", temperature)
            if (effort == "off") put("top_p", topP)
            if (webSearch || hasLocalTools) {
                put("tools", JSONArray().apply {
                    if (webSearch) {
                        put(JSONObject().apply {
                            put("type", "deepseek_web_search")
                            put("name", "deepseek_web_search")
                        })
                    }
                    if (hasLocalTools) {
                        for (i in 0 until tools!!.length()) {
                            put(tools.get(i))
                        }
                    }
                })
            }
            if (hasLocalTools) put("tool_choice", JSONObject().apply { put("type", "auto") })
        }
    }

    private fun toMessages(history: List<Msg>): JSONArray {
        val out = JSONArray()
        var pendingTools: JSONArray? = null

        fun append(role: String, blocks: JSONArray) {
            val last = out.optJSONObject(out.length() - 1)
            if (last != null && last.optString("role") == role) {
                val merged = JSONArray()
                val old = last.optJSONArray("content")
                if (old != null) for (i in 0 until old.length()) merged.put(old.get(i))
                for (i in 0 until blocks.length()) merged.put(blocks.get(i))
                last.put("content", merged)
            } else {
                out.put(JSONObject().put("role", role).put("content", blocks))
            }
        }

        fun flushTools() {
            val t = pendingTools ?: return
            pendingTools = null
            append("user", t)
        }

        for (m in history) {
            when (m.role) {
                "system" -> {}
                "tool" -> {
                    val p = pendingTools ?: JSONArray().also { pendingTools = it }
                    p.put(JSONObject().apply {
                        put("type", "tool_result")
                        put("tool_use_id", m.toolCallId)
                        put("content", m.content)
                    })
                }
                "assistant" -> {
                    flushTools()
                    append("assistant", assistantBlocks(m))
                }
                else -> {
                    flushTools()
                    append("user", userBlocks(m))
                }
            }
        }
        flushTools()
        return out
    }

    private fun assistantBlocks(m: Msg): JSONArray {
        if (m.providerData.isNotBlank()) {
            val raw = runCatching { JSONArray(m.providerData) }.getOrNull()
            if (raw != null && raw.length() > 0) return raw
        }
        val blocks = JSONArray()
        if (m.reasoning.isNotBlank()) {
            // 没有 providerData（跨请求历史）时不能凭空补 thinking 签名，只发送正文。
        }
        if (m.content.isNotBlank()) blocks.put(JSONObject().put("type", "text").put("text", m.content))
        if (m.toolCallsJson.isNotBlank()) {
            runCatching {
                val arr = JSONArray(m.toolCallsJson)
                for (i in 0 until arr.length()) {
                    val tc = arr.optJSONObject(i) ?: continue
                    val fn = tc.optJSONObject("function") ?: continue
                    val input = runCatching {
                        JSONObject(fn.optString("arguments").ifBlank { "{}" })
                    }.getOrElse { JSONObject() }
                    blocks.put(JSONObject().apply {
                        put("type", "tool_use")
                        put("id", tc.optString("id"))
                        put("name", fn.optString("name"))
                        put("input", input)
                    })
                }
            }
        }
        if (blocks.length() == 0) blocks.put(JSONObject().put("type", "text").put("text", ""))
        return blocks
    }

    private fun userBlocks(m: Msg): JSONArray {
        val blocks = JSONArray()
        if (m.content.isNotBlank()) blocks.put(JSONObject().put("type", "text").put("text", m.content))
        m.attachments.forEach { a ->
            if (a.isImage) {
                val b64 = AttachmentStore.base64(a)
                if (b64 != null) {
                    blocks.put(JSONObject().apply {
                        put("type", "image")
                        put("source", JSONObject().apply {
                            put("type", "base64")
                            put("media_type", a.mime)
                            put("data", b64)
                        })
                    })
                } else {
                    blocks.put(JSONObject().put("type", "text").put("text", "（附件已失效：" + a.name + "）"))
                }
            } else {
                blocks.put(JSONObject().put("type", "text")
                    .put("text", "文件 " + a.name + "：\n" + AttachmentStore.readText(a)))
            }
        }
        if (blocks.length() == 0) blocks.put(JSONObject().put("type", "text").put("text", ""))
        return blocks
    }
}
