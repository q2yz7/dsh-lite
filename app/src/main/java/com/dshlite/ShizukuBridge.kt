package com.dshlite

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

/** 可选 Shizuku 通道：只有 Shizuku 已运行且用户授权时，shell 才可用。 */
object ShizukuBridge {
    fun available(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
    fun granted(): Boolean = available() && runCatching {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)
    fun request(code: Int) { if (available()) runCatching { Shizuku.requestPermission(code) } }
    fun status(): String = when {
        !available() -> "Shizuku 未运行或未安装"
        granted() -> "Shizuku 已授权（shell 身份）"
        else -> "Shizuku 已运行，等待授权"
    }
    fun shell(cmd: String): String {
        if (!granted()) return "Shizuku 未授权：在可用工具里点 Shizuku 授权"
        return runCatching {
            val m = Shizuku::class.java.getDeclaredMethod(
                "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java,
            )
            m.isAccessible = true
            val p = m.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
            val out = p.inputStream.bufferedReader().use { it.readText() }
            val err = p.errorStream.bufferedReader().use { it.readText() }
            p.waitFor()
            (out + err).ifBlank { "（无输出）" }.take(6000)
        }.getOrElse { "Shizuku 执行失败：" + (it.message ?: it.javaClass.simpleName) }
    }
}
