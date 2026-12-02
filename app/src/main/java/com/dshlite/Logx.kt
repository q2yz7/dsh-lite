package com.dshlite

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/** 轻量运行日志：内存缓冲 + 后台批量落盘，最多 400 行。 */
object Logx {
    private var file: File? = null
    private val fmt = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)
    private val lines = ArrayList<String>()
    private val io = Executors.newSingleThreadExecutor()
    @Volatile private var dirty = false

    fun init(ctx: Context) {
        file = File(ctx.filesDir, "dsh-lite.log")
        runCatching { file?.takeIf { it.exists() }?.readLines()?.takeLast(400)?.let { lines.addAll(it) } }
    }

    @Synchronized
    fun log(tag: String, msg: String) {
        lines.add(fmt.format(Date()) + " [" + tag + "] " + msg.replace("\n", " "))
        while (lines.size > 400) lines.removeAt(0)
        dirty = true
        scheduleFlush()
    }

    private fun scheduleFlush() {
        io.execute {
            Thread.sleep(800)
            flush()
        }
    }

    @Synchronized
    private fun flush() {
        if (!dirty) return
        runCatching { file?.writeText(lines.joinToString("\n")) }
        dirty = false
    }

    @Synchronized
    fun read(): String = lines.joinToString("\n")

    @Synchronized
    fun clear() {
        lines.clear()
        dirty = true
        runCatching { file?.writeText("") }
    }
}
