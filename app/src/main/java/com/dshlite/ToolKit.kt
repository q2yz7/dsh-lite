package com.dshlite

import android.content.Context
import java.io.File

/** 本地只读工具：列 Download/DSH-Lite 下的文件、跑白名单只读命令。 */
object ToolKit {
    data class Entry(val name: String, val path: String, val size: Long)

    private fun baseDirs(ctx: Context): List<File> {
        val pub = File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS), "DSH-Lite")
        val ext = ctx.getExternalFilesDir(null)
        return listOfNotNull(pub.takeIf { it.isDirectory }, ext)
    }

    fun listFiles(ctx: Context, max: Int = 20): List<Entry> {
        val out = ArrayList<Entry>()
        baseDirs(ctx).forEach { dir ->
            dir.walkTopDown().maxDepth(3).forEach { f ->
                if (f.isFile && out.size < max) out.add(Entry(f.name, f.absolutePath, f.length()))
            }
        }
        return out.sortedByDescending { it.size }
    }

    fun preview(path: String, max: Int = 4000): String {
        val f = File(path)
        if (!f.isFile) return "文件不存在"
        if (f.length() > 512 * 1024) return "文件太大（" + f.length() / 1024 + " KB），暂不预览"
        return f.readText().take(max)
    }

    /** 只读白名单，不做任意 shell。 */
    val COMMANDS = linkedMapOf(
        "时间" to "date",
        "运行时长" to "uptime",
        "磁盘" to "df -h /data /storage/emulated/0",
        "内存" to "cat /proc/meminfo | head -3",
        "机型" to "getprop ro.product.model",
    )

    fun run(label: String): String {
        val cmd = COMMANDS[label] ?: return "不在白名单"
        return runCatching {
            val p = ProcessBuilder("/system/bin/sh", "-c", cmd).redirectErrorStream(true).start()
            val text = p.inputStream.bufferedReader().readText().take(2000)
            p.waitFor()
            text.ifBlank { "（无输出）" }
        }.getOrElse { "执行失败：" + (it.message ?: it.javaClass.simpleName) }
    }
}
