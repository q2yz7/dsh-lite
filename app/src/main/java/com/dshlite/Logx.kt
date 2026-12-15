package com.dshlite

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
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

    /**
     * 导出成文件：优先 Download/DSH-Lite/logs（API<29 需调用方先拿到存储权限），
     * 失败退回应用外部目录。返回实际路径。
     */
    fun export(ctx: Context): String = writeTo(ctx, exportName(), exportHead(ctx) + read())

    /** 导出文件名：dsh-lite-yyyyMMdd-HHmm.log（纯函数，方便单测）。 */
    fun exportName(now: Long = System.currentTimeMillis()): String =
        "dsh-lite-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date(now)) + ".log"

    /** 文件头部：版本 / 设备 / 系统 / 屏幕 / 导出时间（纯函数，方便单测）。 */
    fun exportHead(ctx: Context, now: Long = System.currentTimeMillis()): String {
        val dm = ctx.resources.displayMetrics
        return buildString {
            appendLine("# DSH Lite 运行日志")
            appendLine("# 导出：" + SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(now)))
            appendLine("# 版本：" + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")")
            appendLine("# 设备：" + Build.MANUFACTURER + " " + Build.MODEL)
            appendLine("# 系统：Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")")
            appendLine("# 屏幕：" + (dm.widthPixels / dm.density).toInt() + "x" + (dm.heightPixels / dm.density).toInt() + "dp")
            appendLine()
        }
    }

    /** 真正落盘：优先 Download/DSH-Lite/logs，失败退回应用外部目录；返回实际路径。 */
    fun writeTo(ctx: Context, name: String, body: String): String {
        if (Build.VERSION.SDK_INT >= 29) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/DSH-Lite/logs")
                }
                val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(body.toByteArray()) }
                    return "Download/DSH-Lite/logs/" + name
                }
            }
        } else {
            runCatching {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "DSH-Lite/logs")
                if (dir.exists() || dir.mkdirs()) {
                    val f = File(dir, name)
                    f.writeText(body)
                    return f.absolutePath
                }
            }
        }
        val fallback = File(ctx.getExternalFilesDir("logs") ?: ctx.filesDir, name)
        fallback.parentFile?.mkdirs()
        fallback.writeText(body)
        return fallback.absolutePath
    }

    @Synchronized
    fun clear() {
        lines.clear()
        dirty = true
        runCatching { file?.writeText("") }
    }
}
