package com.dshlite.net

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ModelsApi {
    /** 返回模型 id 列表；失败抛异常，消息可直接展示。 */
    fun list(baseUrl: String, apiKey: String): List<String> {
        val url = URL(baseUrl.trimEnd('/') + "/models")
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "GET"
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.setRequestProperty("Authorization", "Bearer " + apiKey)
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
                throw IllegalStateException("HTTP " + code + " " + err.take(200))
            }
            val text = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
            val arr = JSONObject(text).optJSONArray("data") ?: return emptyList()
            val out = ArrayList<String>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id")
                if (id.isNotBlank()) out.add(id)
            }
            return out.distinct().sorted()
        } finally {
            conn.disconnect()
        }
    }
}
