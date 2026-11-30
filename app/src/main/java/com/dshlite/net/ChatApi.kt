package com.dshlite.net

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

data class Msg(val role: String, val content: String)

object ChatApi {
    fun stream(
        baseUrl: String,
        apiKey: String,
        model: String,
        history: List<Msg>,
        onDelta: (String) -> Unit,
    ) {
        val msgs = JSONArray()
        for (m in history) {
            msgs.put(JSONObject().apply {
                put("role", m.role)
                put("content", m.content)
            })
        }
        val body = JSONObject().apply {
            put("model", model)
            put("stream", true)
            put("messages", msgs)
        }.toString()

        val url = URL(baseUrl.trimEnd('/') + "/chat/completions")
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20000
            conn.readTimeout = 120000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer " + apiKey)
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
                            val delta = choice?.optJSONObject("delta")
                            if (delta != null && delta.has("content") && !delta.isNull("content")) {
                                val s = delta.getString("content")
                                if (s.isNotEmpty()) onDelta(s)
                            }
                        }
                    }
                    line = r.readLine()
                }
            }
        } finally {
            conn.disconnect()
        }
    }
}
