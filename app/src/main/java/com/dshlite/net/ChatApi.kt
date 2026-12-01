package com.dshlite.net

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

data class Msg(val role: String, val content: String, val reasoning: String = "")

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
    ) {
        val msgs = JSONArray()
        for (m in history) {
            msgs.put(JSONObject().apply {
                put("role", m.role)
                put("content", m.content)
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
            BufferedReader(conn.inputStream.bufferedReader(Charsets.UTF_8)).use { r ->
                var line = r.readLine()
                while (line != null) {
                    if (line.startsWith("data:")) {
                        val data = line.removePrefix("data:").trim()
                        if (data == "[DONE]") break
                        runCatching {
                            val choice = JSONObject(data).optJSONArray("choices")?.optJSONObject(0)
                            val delta = choice?.optJSONObject("delta") ?: return@runCatching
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
        } finally {
            if (current === conn) current = null
            conn.disconnect()
        }
    }
}
