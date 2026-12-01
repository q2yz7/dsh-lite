package com.dshlite.net

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * DeepSeek 的 Anthropic 兼容端点（`https://api.deepseek.com/anthropic/v1/messages`）。
 * 只有这个端点支持「思考强度」：thinking.type + output_config.effort（off/low/high/max）。
 * 这是 DSH 自己用的通道。
 */
object AnthropicApi {
    const val DEFAULT_BASE = "https://api.deepseek.com/anthropic"

    @Volatile private var current: HttpURLConnection? = null
    fun cancel() { runCatching { current?.disconnect() } }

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
        onDelta: (String) -> Unit,
        onReason: ((String) -> Unit)? = null,
    ) {
        val system = history.filter { it.role == "system" }.joinToString("\n\n") { it.content }
        val msgs = JSONArray()
        history.filter { it.role != "system" }.forEach { m ->
            msgs.put(JSONObject().apply {
                put("role", if (m.role == "assistant") "assistant" else "user")
                put("content", m.content)
            })
        }
        val body = JSONObject().apply {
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
            if (webSearch) {
                put("tools", JSONArray().apply {
                    put(JSONObject().apply {
                        put("type", "web_search_20250305")
                        put("name", "web_search")
                        put("max_uses", 5)
                    })
                })
            }
        }.toString()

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
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
                throw IllegalStateException("HTTP " + code + " " + err.take(300))
            }
            BufferedReader(conn.inputStream.bufferedReader(Charsets.UTF_8)).use { r ->
                var line = r.readLine()
                while (line != null) {
                    if (line.startsWith("data:")) {
                        val data = line.removePrefix("data:").trim()
                        if (data != "[DONE]") {
                            runCatching {
                                val ev = JSONObject(data)
                                when (ev.optString("type")) {
                                    "content_block_delta" -> {
                                        val d = ev.optJSONObject("delta") ?: return@runCatching
                                        when (d.optString("type")) {
                                            "thinking_delta" -> d.optString("thinking").takeIf { it.isNotEmpty() }?.let { onReason?.invoke(it) }
                                            "text_delta" -> d.optString("text").takeIf { it.isNotEmpty() }?.let(onDelta)
                                        }
                                    }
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
        } finally {
            if (current === conn) current = null
            conn.disconnect()
        }
    }
}
