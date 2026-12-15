package com.dshlite

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 会话导出：Markdown / 纯文本。 */
object Exporter {
    private val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US)

    fun fileName(session: Session, markdown: Boolean): String {
        val safe = session.title.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(20).ifBlank { "会话" }
        return "dsh-$safe-" + stamp.format(Date()) + if (markdown) ".md" else ".txt"
    }

    fun toMarkdown(session: Session, model: String): String = buildString {
        appendLine("# " + session.title)
        appendLine()
        appendLine("> 导出：" + SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date()))
        appendLine("> 模型：" + model + " ｜ 消息：" + session.messages.size + " 条")
        appendLine()
        session.messages.forEach { m ->
            if (m.role == "user") {
                appendLine("## 你")
            } else if (m.role == "assistant") {
                appendLine("## AI")
            } else {
                return@forEach
            }
            appendLine()
            appendLine(m.content.trim())
            m.attachments.forEach { a -> appendLine("[附件] " + a.name) }
            appendLine()
        }
    }

    fun toText(session: Session, model: String): String = buildString {
        appendLine(session.title)
        appendLine("模型：" + model + " ｜ " + SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date()))
        appendLine()
        session.messages.forEach { m ->
            val who = when (m.role) { "user" -> "你"; "assistant" -> "AI"; else -> return@forEach }
            appendLine(who + "：")
            appendLine(m.content.trim())
            m.attachments.forEach { a -> appendLine("[附件] " + a.name) }
            appendLine()
        }
    }

    fun save(ctx: Context, session: Session, model: String, markdown: Boolean): String {
        val body = if (markdown) toMarkdown(session, model) else toText(session, model)
        return FileSink.write(ctx, "exports", fileName(session, markdown), body)
    }
}
