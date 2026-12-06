package com.dshlite.net

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

data class Msg(
    val role: String,
    val content: String,
    val reasoning: String = "",
    val toolCallsJson: String = "",
    val toolCallId: String = "",
    val id: String = java.util.UUID.randomUUID().toString(),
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
    ) {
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
                        put("content", m.content)
                        if (withReason && m.role == "assistant") put("reasoning_content", m.reasoning)
                    }
                }
            })
        }
        val body = JSONObject().apply {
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
            if (!isDeepSeek && webSearch) {
                put("tools", JSONArray().apply {
                    put(JSONObject().apply {
                        put("type", "function")
                        put("function", JSONObject().apply {
                            put("name", "web_search")
                            put("description", "Search the web")
                            put("parameters", JSONObject().apply {
                                put("type", "object")
                                put("properties", JSONObject().apply {
                                    put("query", JSONObject().apply { put("type", "string") })
                                })
                                put("required", JSONArray().apply { put("query") })
                            })
                        })
                    })
                })
            }
        }.toString()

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
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
                throw IllegalStateException("HTTP " + code + " " + err.take(300))
            }
            val callMap = LinkedHashMap<Int, StringBuilder>()
            val callIds = HashMap<Int, String>()
            val callNames = HashMap<Int, String>()
            BufferedReader(conn.inputStream.bufferedReader(Charsets.UTF_8)).use { r ->
                var line = r.readLine()
                while (line != null) {
                    if (line.startsWith("data:")) {
                        val data = line.removePrefix("data:").trim()
                        if (data == "[DONE]") break
                        runCatching {
                            val choice = JSONObject(data).optJSONArray("choices")?.optJSONObject(0)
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
}
