package com.dshlite

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("dshlite", Context.MODE_PRIVATE)
    var baseUrl: String
        get() = sp.getString("baseUrl", "https://api.deepseek.com/v1") ?: "https://api.deepseek.com/v1"
        set(v) = sp.edit().putString("baseUrl", v.trim()).apply()
    var apiKey: String
        get() = sp.getString("apiKey", "") ?: ""
        set(v) = sp.edit().putString("apiKey", v.trim()).apply()
    var model: String
        get() = sp.getString("model", "deepseek-chat") ?: "deepseek-chat"
        set(v) = sp.edit().putString("model", v.trim()).apply()
    val ready: Boolean get() = apiKey.isNotBlank() && baseUrl.isNotBlank() && model.isNotBlank()
}
