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
        think: Boolean = false,
        webSearch: Boolean = false,
        history: List<Msg>,
        onDelta: (String) -> Unit,
        onReason: ((String) -> Unit)? = null,
        tools: JSONArray? = null,
        onToolCalls: ((List<ToolCall>) -> Unit)? = null,
    ) {
        val msgs = JSONArray()
        for (m in history) {
            msgs.put(JSONObject().apply {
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
                    }
                    else -> {
                        put("role", m.role)
                        put("content", m.content)
                    }
                }
            })
        }
        val isDeepSeek = provider == "deepseek" || baseUrl.contains("deepseek.com", ignoreCase = true)
        val effectiveModel = if (isDeepSeek && think && (model == "deepseek-chat" || model == "deepseek-v3")) "deepseek-reasoner" else model
        // thinkLevel: 0=不思考，1/2/3=思考（DeepSeek 官方只有开/关，等级用作未来兼容）
        val body = JSONObject().apply {
            put("model", effectiveModel)
            put("stream", true)
            put("temperature", temperature)
            put("top_p", topP)
            put("max_tokens", maxTokens)
            put("messages", msgs)
            // DeepSeek 官方接口不接受 tools / reasoning_effort，直接不发，避免 422
            if (tools != null && tools.length() > 0 && !effectiveModel.contains("reasoner")) {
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
