package com.dshlite

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.UUID

/** 一条用户消息里的附件。文件已复制到应用私有目录，路径不依赖原始 content URI。 */
data class Attachment(
    val id: String,
    val name: String,
    val mime: String,
    val size: Long,
    val path: String,
) {
    val isImage: Boolean get() = mime.startsWith("image/")
    val isText: Boolean
        get() = mime.startsWith("text/") || mime in setOf(
            "application/json", "application/xml", "application/javascript",
            "application/x-yaml", "application/yaml", "application/csv",
        ) || name.substringAfterLast('.', "").lowercase() in setOf("md", "txt", "json", "csv", "log", "yaml", "yml", "xml", "kt", "java", "sh", "js", "ts")

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("mime", mime)
        put("size", size)
        put("path", path)
    }

    companion object {
        fun fromJson(o: JSONObject): Attachment = Attachment(
            id = o.optString("id"),
            name = o.optString("name", "附件"),
            mime = o.optString("mime"),
            size = o.optLong("size"),
            path = o.optString("path"),
        )
    }
}

object AttachmentStore {
    const val MAX_FILES = 3
    const val MAX_TEXT_BYTES = 64 * 1024
    const val MAX_INLINE_TEXT_CHARS = 16000
    const val MAX_IMAGE_EDGE = 1024
    const val MAX_IMAGE_BYTES = 3 * 1024 * 1024
    private const val IMAGE_QUALITY = 85

    private val textExt = setOf("md", "txt", "json", "csv", "log", "yaml", "yml", "xml", "kt", "java", "sh", "js", "ts")

    fun dir(ctx: Context, sessionId: String): File =
        File(File(ctx.filesDir, "attachments"), sessionId).apply { mkdirs() }

    /** 选择后立即复制到私有目录：图片压缩为 JPEG，文本保存 UTF-8 副本。 */
    fun import(ctx: Context, uri: Uri, sessionId: String): Attachment {
        val resolver = ctx.contentResolver
        val name = displayName(ctx, uri)
        val mime = resolver.getType(uri)?.lowercase().orEmpty().ifBlank { guessMime(name) }
        val id = UUID.randomUUID().toString()
        val outDir = dir(ctx, sessionId)
        return if (mime.startsWith("image/")) {
            val bmp = decodeScaled(resolver.openInputStream(uri), MAX_IMAGE_EDGE)
                ?: throw IllegalStateException("读不出图片")
            val bytes = ByteArrayOutputStream().use { out ->
                if (!bmp.compress(Bitmap.CompressFormat.JPEG, IMAGE_QUALITY, out)) throw IllegalStateException("图片压缩失败")
                out.toByteArray()
            }
            if (bytes.size > MAX_IMAGE_BYTES) throw IllegalStateException("图片压缩后仍超过 3MB")
            val f = File(outDir, "$id.jpg")
            f.writeBytes(bytes)
            Attachment(id, name, "image/jpeg", f.length(), f.absolutePath)
        } else if (isTextType(mime, name)) {
            val bytes = readLimited(resolver.openInputStream(uri), MAX_TEXT_BYTES)
            if (bytes == null) throw IllegalStateException("只能发送文本文件（最大 64KB）")
            val text = String(bytes, Charsets.UTF_8)
            if (text.indexOf('\u0000') >= 0) throw IllegalStateException("不是文本文件")
            val f = File(outDir, "$id.txt")
            f.writeText(text)
            Attachment(id, name, mime.ifBlank { "text/plain" }, f.length(), f.absolutePath)
        } else {
            throw IllegalStateException("目前只支持图片和文本文件")
        }
    }

    /** 系统相机返回的预览图直接保存为附件，避免 FileProvider 依赖。 */
    fun importBitmap(ctx: Context, source: Bitmap, sessionId: String, name: String = "照片.jpg"): Attachment {
        val maxEdge = MAX_IMAGE_EDGE
        val longest = maxOf(source.width, source.height)
        val bmp = if (longest > maxEdge) {
            val scale = maxEdge.toFloat() / longest
            Bitmap.createScaledBitmap(source, (source.width * scale).toInt().coerceAtLeast(1),
                (source.height * scale).toInt().coerceAtLeast(1), true)
        } else source
        val bytes = ByteArrayOutputStream().use { out ->
            if (!bmp.compress(Bitmap.CompressFormat.JPEG, IMAGE_QUALITY, out)) throw IllegalStateException("图片压缩失败")
            out.toByteArray()
        }
        if (bytes.size > MAX_IMAGE_BYTES) throw IllegalStateException("图片压缩后仍超过 3MB")
        val id = UUID.randomUUID().toString()
        val f = File(dir(ctx, sessionId), "$id.jpg")
        f.writeBytes(bytes)
        return Attachment(id, name, "image/jpeg", f.length(), f.absolutePath)
    }

    fun remove(att: Attachment) {
        runCatching { File(att.path).delete() }
    }

    fun deleteSession(ctx: Context, sessionId: String) {
        runCatching { File(File(ctx.filesDir, "attachments"), sessionId).deleteRecursively() }
    }

    fun readText(att: Attachment, maxChars: Int = MAX_INLINE_TEXT_CHARS): String {
        val f = File(att.path)
        if (!f.isFile) return "（附件已失效：${att.name}）"
        val text = runCatching { f.readText() }.getOrElse { return "（附件读取失败：${att.name}）" }
        return if (text.length > maxChars) text.take(maxChars) + "\n（内容过长，已截断，仅发送前 $maxChars 字）" else text
    }

    fun base64(att: Attachment): String? {
        val f = File(att.path)
        if (!f.isFile) return null
        return runCatching { Base64.encodeToString(f.readBytes(), Base64.NO_WRAP) }.getOrNull()
    }

    fun decodeThumbnail(att: Attachment, maxPx: Int = 144): Bitmap? {
        if (!att.isImage) return null
        return runCatching { decodeScaled(File(att.path).inputStream(), maxPx) }.getOrNull()
    }

    private fun displayName(ctx: Context, uri: Uri): String {
        runCatching {
            ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val n = c.getString(0)
                    if (!n.isNullOrBlank()) return n
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "附件" } ?: "附件"
    }

    private fun guessMime(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "json" -> "application/json"
            "csv" -> "text/csv"
            "md" -> "text/markdown"
            "xml" -> "application/xml"
            in textExt -> "text/plain"
            else -> ""
        }
    }

    private fun isTextType(mime: String, name: String): Boolean =
        mime.startsWith("text/") || mime in setOf("application/json", "application/xml", "application/javascript") ||
            name.substringAfterLast('.', "").lowercase() in textExt

    private fun readLimited(input: InputStream?, maxBytes: Int): ByteArray? {
        if (input == null) return null
        input.use { stream ->
            val out = ByteArrayOutputStream()
            val buf = ByteArray(8192)
            while (true) {
                val n = stream.read(buf)
                if (n < 0) break
                if (out.size() + n > maxBytes) return null
                out.write(buf, 0, n)
            }
            return out.toByteArray()
        }
    }

    private fun decodeScaled(input: InputStream?, maxEdge: Int): Bitmap? {
        if (input == null) return null
        val bytes = input.use { it.readBytes() }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (maxOf(bounds.outWidth / sample, bounds.outHeight / sample) > maxEdge * 2) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
        val longest = maxOf(bmp.width, bmp.height)
        if (longest <= maxEdge) return bmp
        val scale = maxEdge.toFloat() / longest
        val scaled = Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true)
        if (scaled !== bmp) bmp.recycle()
        return scaled
    }
}
