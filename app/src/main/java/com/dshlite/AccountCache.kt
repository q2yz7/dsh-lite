package com.dshlite

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import com.dshlite.net.AccountApi

/** 账号信息的进程内缓存：头像/昵称/余额只拉一次，5 分钟内复用。 */
object AccountCache {
    var name by mutableStateOf<String?>(null)
        private set
    var masked by mutableStateOf("")
        private set
    var balance by mutableStateOf<String?>(null)
        private set
    var currency by mutableStateOf("CNY")
        private set
    var avatar by mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf("")
        private set

    private var loadedFor = ""
    private var loadedAt = 0L

    fun clear() {
        name = null; masked = ""; balance = null; currency = "CNY"
        avatar = null; error = ""; loadedFor = ""; loadedAt = 0L
    }

    suspend fun ensure(token: String, force: Boolean = false) {
        if (token.isBlank()) return
        val fresh = loadedFor == token && !force && System.currentTimeMillis() - loadedAt < 5 * 60_000L
        if (fresh || loading) return
        loading = true
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val p = AccountApi.profile(token)
                val b = AccountApi.balance(token)
                val bytes = if (p.avatarUrl.isNotBlank()) AccountApi.avatarBytes(p.avatarUrl) else null
                Triple(p, b, bytes)
            }
        }.onSuccess { (p, b, bytes) ->
            error = ""
            name = p.name
            masked = p.masked
            balance = b?.let { String.format(java.util.Locale.US, "%.2f", it.amount.toDoubleOrNull() ?: 0.0) }
            currency = b?.currency ?: "CNY"
            if (bytes != null) {
                avatar = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
            loadedFor = token
            loadedAt = System.currentTimeMillis()
        }.onFailure { error = it.message ?: "" }
        loading = false
    }

}
