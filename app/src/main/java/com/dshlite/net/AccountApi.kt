package com.dshlite.net

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.TimeZone

/** DeepSeek 账号信息（头像/昵称/余额），走平台账号接口 + x-dsh-auth-token。 */
object AccountApi {
    data class Profile(val name: String, val masked: String, val avatarUrl: String = "")
    data class Wallet(val currency: String, val amount: String)

    private const val UA = "Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    private fun get(path: String, token: String): JSONObject {
        val conn = URL(DeepSeekAuth.ORIGIN + path).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "GET"
            conn.connectTimeout = 15000
            conn.readTimeout = 20000
            conn.setRequestProperty("User-Agent", UA)
            conn.setRequestProperty("x-client-bundle-id", "")
            conn.setRequestProperty("x-client-platform", "web")
            conn.setRequestProperty("x-client-version", "1.2.0")
            conn.setRequestProperty("x-client-locale", "zh_CN")
            conn.setRequestProperty("x-client-timezone-offset",
                (TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 1000L).toString())
            conn.setRequestProperty(DeepSeekAuth.TOKEN_HEADER, token)
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            val text = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
            val root = JSONObject(text)
            val data = root.optJSONObject("data") ?: throw IllegalStateException("回包异常")
            return data.optJSONObject("biz_data") ?: data
        } finally {
            conn.disconnect()
        }
    }

    fun profile(token: String): Profile {
        val d = get("/auth-api/v0/users/current", token)
        val idp = d.optJSONObject("id_profile")
        val name = idp?.optString("name").orEmpty().ifBlank { "DeepSeek 用户" }
        val masked = listOf(
            d.optString("mobile"), d.optString("mobile_number"), d.optString("email"),
        ).firstOrNull { it.isNotBlank() }.orEmpty()
        val avatar = idp?.optString("picture").orEmpty()
        return Profile(name, masked, avatar)
    }

    /** 头像原图字节；失败返回 null，由 UI 回退到首字母。 */
    fun avatarBytes(url: String): ByteArray? {
        if (url.isBlank()) return null
        return runCatching {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 12000
            conn.inputStream.use { it.readBytes().takeIf { b -> b.size < 512 * 1024 } }
        }.getOrNull()
    }

    fun balance(token: String): Wallet? {
        val d = get("/api/v0/users/get_user_summary", token)
        val list = d.optJSONArray("normal_wallets") ?: return null
        var fallback: Wallet? = null
        for (i in 0 until list.length()) {
            val o = list.optJSONObject(i) ?: continue
            val w = Wallet(o.optString("currency"), o.optString("balance"))
            if (w.currency == "CNY") return w
            if (fallback == null) fallback = w
        }
        return fallback
    }
}
