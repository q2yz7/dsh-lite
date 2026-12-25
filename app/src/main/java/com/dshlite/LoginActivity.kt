package com.dshlite

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Base64
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import com.dshlite.net.DeepSeekAuth
import java.util.UUID

/** 内置浏览器：完成 DeepSeek 账号授权，拦截回调后换成 token。 */
class LoginActivity : Activity() {
    private var verifier: String = ""
    private var state: String = ""
    private lateinit var web: WebView
    private lateinit var tip: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        web = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
        }
        tip = TextView(this).apply {
            setTextColor(Color.rgb(150, 150, 150))
            text = "正在打开 DeepSeek 授权页…"
            textSize = 14f
            layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = android.view.Gravity.CENTER
            }
        }
        root.addView(web)
        root.addView(tip)
        setContentView(root)

        verifier = DeepSeekAuth.newVerifier()
        state = DeepSeekAuth.newState()
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean = handle(req.url.toString())
            @Deprecated("old api")
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean = handle(url)
            override fun onPageFinished(view: WebView, url: String) { tip.visibility = android.view.View.GONE }
        }
        Thread {
            try {
                val signIn = DeepSeekAuth.startSignIn(DeepSeekAuth.challengeOf(verifier), state)
                runOnUiThread { web.loadUrl(signIn.authorizeUrl) }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "登录初始化失败：" + (e.message ?: ""), Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }.start()
    }

    private fun handle(url: String): Boolean {
        if (!url.startsWith(DeepSeekAuth.CALLBACK)) return false
        val code = url.substringAfter("code=", "").substringBefore("&")
        val retState = url.substringAfter("state=", "").substringBefore("&")
        if (code.isBlank()) {
            Toast.makeText(this, "授权未完成", Toast.LENGTH_SHORT).show()
            finish(); return true
        }
        if (retState != state) {
            Toast.makeText(this, "授权校验失败（state 不一致）", Toast.LENGTH_LONG).show()
            finish(); return true
        }
        val deviceId = getSharedPreferences("dshlite", MODE_PRIVATE).getString("dsDeviceId", null)
            ?: UUID.randomUUID().toString().also {
                getSharedPreferences("dshlite", MODE_PRIVATE).edit().putString("dsDeviceId", it).apply()
            }
        Thread {
            try {
                val token = DeepSeekAuth.exchange(code, verifier, deviceId)
                runOnUiThread {
                    // 走 Prefs/SecretBox，避免登录后先明文落盘。
                    Prefs(applicationContext).dsToken = token
                    setResult(RESULT_OK)
                    Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "换取登录凭据失败：" + (e.message ?: ""), Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }.start()
        return true
    }
}
