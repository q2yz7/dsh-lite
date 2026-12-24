package com.dshlite

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File

/** 统一往 Download/DSH-Lite/<子目录>/ 写文件；API<29 需调用方先拿到存储权限。 */
object FileSink {
    fun write(ctx: Context, subdir: String, name: String, body: String, mime: String = "text/plain"): String {
        if (Build.VERSION.SDK_INT >= 29) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/DSH-Lite/$subdir")
                }
                val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return@runCatching
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(body.toByteArray()) }
                return "Download/DSH-Lite/$subdir/$name"
            }
        } else {
            runCatching {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "DSH-Lite/$subdir")
                if (dir.exists() || dir.mkdirs()) {
                    val f = File(dir, name)
                    f.writeText(body)
                    return f.absolutePath
                }
            }
        }
        val fallback = File(ctx.getExternalFilesDir(subdir) ?: ctx.filesDir, name)
        fallback.parentFile?.mkdirs()
        fallback.writeText(body)
        return fallback.absolutePath
    }
}
