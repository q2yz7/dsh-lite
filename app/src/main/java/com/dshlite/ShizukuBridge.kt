package com.dshlite

import android.content.pm.PackageManager
import java.io.InputStream
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.TimeUnit
import rikka.shizuku.Shizuku

/** 可选 Shizuku 通道：只有 Shizuku 已运行且用户授权时，shell 才可用。 */
object ShizukuBridge {
    const val OUTPUT_LIMIT = 6000
    const val SHELL_TIMEOUT_MS = 60_000L

    fun available(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
    fun granted(): Boolean = available() && runCatching {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)
    fun version(): Int? = runCatching { if (available()) Shizuku.getVersion() else null }.getOrNull()
    fun request(code: Int) { if (available()) runCatching { Shizuku.requestPermission(code) } }
    fun status(): String = when {
        !available() -> "Shizuku 未运行或未安装"
        granted() -> "Shizuku 已授权（shell 身份" + (version()?.let { "，v$it" } ?: "") + "）"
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
            collectOutput(p, SHELL_TIMEOUT_MS)
        }.getOrElse {
            val cause = (it as? InvocationTargetException)?.targetException ?: it
            "Shizuku 执行失败：" + (cause.message ?: cause.javaClass.simpleName)
        }
    }

    /**
     * 同时读 stdout / stderr，避免一边写满管道后两边互相等待。
     * 输出只保留前 [limit] 个字符；超时则终止进程，返回已拿到的部分输出。
     */
    internal fun collectOutput(p: Process, timeoutMs: Long, limit: Int = OUTPUT_LIMIT): String {
        val out = StringBuilder()
        val err = StringBuilder()
        fun drain(stream: InputStream, target: StringBuilder): Thread {
            val t = Thread {
                runCatching {
                    stream.bufferedReader().use { reader ->
                        val buf = CharArray(4096)
                        while (true) {
                            val n = reader.read(buf)
                            if (n < 0) break
                            if (target.length < limit) target.append(buf, 0, minOf(n, limit - target.length))
                        }
                    }
                }
            }
            t.isDaemon = true
            t.start()
            return t
        }
        val outThread = drain(p.inputStream, out)
        val errThread = drain(p.errorStream, err)
        // ShizukuRemoteProcess 只实现了阻塞 waitFor()，没有实现带超时的 waitFor(timeout)；
        // Android 的带超时实现会调用 exitValue() 探测，Shizuku 在进程未退出时抛
        // IllegalThreadStateException("process hasn't exited")。这里改成后台线程阻塞等待 + join 超时。
        val waiter = Thread {
            runCatching { p.waitFor() }
        }
        waiter.isDaemon = true
        waiter.start()
        try {
            waiter.join(timeoutMs)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        val finished = !waiter.isAlive
        if (!finished) {
            runCatching { p.destroy() }
            runCatching { waiter.join(1000) }
        }
        runCatching { outThread.join(500) }
        runCatching { errThread.join(500) }
        val body = (out.toString() + err.toString()).ifBlank { "（无输出）" }
        val prefix = if (finished) "" else "（命令超时，已终止，可能只有部分输出）\n"
        return prefix + body.take(maxOf(0, limit - prefix.length))
    }
}
