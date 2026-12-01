package com.dshlite.net

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.TimeZone

/**
 * DeepSeek 账号登录（平台 OAuth 协议）。
 * 协议来自开源 deepseek-harness 桌面端：auth_init → 授权页 → 回调 code → auth_exchange 换 token。
 * token 不是 API Key，请求时用 x-dsh-auth-token 头。
 */
object DeepSeekAuth {
    const val ORIGIN = "https://platform.deepseek.com"
    const val CALLBACK = "http://127.0.0.1:53682/oauth/callback"
    const val TOKEN_HEADER = "x-dsh-auth-token"
    private const val UA = "Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    fun base64Url(bytes: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    fun newVerifier(): String = base64Url(ByteArray(32).also { SecureRandom().nextBytes(it) })
    fun challengeOf(verifier: String): String = base64Url(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)))
    fun newState(): String = base64Url(ByteArray(32).also { SecureRandom().nextBytes(it) })

    data class SignIn(val authorizeUrl: String, val authorizeId: String)

    private fun tzOffset(): Long = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 1000L

    private fun clientHeaders(conn: HttpURLConnection) {
        conn.setRequestProperty("User-Agent", UA)
        conn.setRequestProperty("x-client-bundle-id", "")
        conn.setRequestProperty("x-client-platform", "web")
        conn.setRequestProperty("x-client-version", "1.2.0")
        conn.setRequestProperty("x-client-locale", "zh_CN")
        conn.setRequestProperty("x-client-timezone-offset", tzOffset().toString())
    }

    private fun post(method: String, body: JSONObject): JSONObject {
        val conn = URL(ORIGIN + "/auth-api/v0/dsh/" + method).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 20000
            conn.readTimeout = 30000
            conn.setRequestProperty("Content-Type", "application/json")
            clientHeaders(conn)
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
            if (code == 429) throw IllegalStateException("平台限制登录请求（429），等一分钟再试")
            if (code !in 200..299) throw IllegalStateException("HTTP $code " + text.take(160))
            val root = JSONObject(text)
            val data = root.optJSONObject("data") ?: throw IllegalStateException("平台回包异常")
            val biz = data.optJSONObject("biz_data") ?: data
            val bizCode = data.optInt("biz_code", 0)
            if (bizCode != 0) throw IllegalStateException("平台拒绝了这次请求（biz_code=$bizCode）")
            return biz
        } finally {
            conn.disconnect()
        }
    }

    fun startSignIn(codeChallenge: String, state: String): SignIn {
        val body = JSONObject().apply {
            put("code_challenge", codeChallenge)
            put("code_challenge_method", "S256")
            put("state", state)
            put("redirect_uri", CALLBACK)
            put("locale", "zh_CN")
            put("login_source", "web")
        }
        val d = post("auth_init", body)
        return SignIn(d.optString("authorize_url"), d.optString("authorize_id"))
    }

    fun exchange(code: String, verifier: String, deviceId: String): String {
        val body = JSONObject().apply {
            put("code", code)
            put("code_verifier", verifier)
            put("redirect_uri", CALLBACK)
            put("device_id", deviceId)
            put("device_model", android.os.Build.MODEL)
            put("os_version", "Android " + android.os.Build.VERSION.RELEASE)
        }
        val d = post("auth_exchange", body)
        val token = d.optString("token")
        if (token.isBlank()) throw IllegalStateException("平台没有返回登录凭据")
        return token
    }
}
