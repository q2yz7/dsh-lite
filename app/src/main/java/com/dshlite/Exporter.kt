package com.dshlite

import android.content.Context
import android.os.Build
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 会话导出：Markdown / 纯文本。 */
object Exporter {
    private val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US)

    private fun baseName(session: Session): String {
        val safe = session.title.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(20).ifBlank { "会话" }
        return "dsh-$safe-" + stamp.format(Date())
    }

    fun fileName(session: Session, markdown: Boolean): String = baseName(session) + if (markdown) ".md" else ".txt"

    fun toMarkdown(session: Session, model: String): String = buildString {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        appendLine("# " + session.title)
        appendLine()
        appendLine("> 导出：" + fmt.format(Date()))
        appendLine("> App：" + BuildConfig.VERSION_NAME + " ｜ 设备：" + Build.MODEL + " ｜ Android " + Build.VERSION.SDK_INT)
        appendLine("> 模型：" + model + " ｜ 消息：" + session.messages.size + " 条")
        appendLine("> 会话：" + session.id)
        appendLine()
        session.messages.forEach { m ->
            if (m.role != "user" && m.role != "assistant") return@forEach
            val who = if (m.role == "user") "你" else "AI"
            val whenText = if (m.time > 0L) " · " + fmt.format(Date(m.time)) else ""
            appendLine("## " + who + whenText)
            appendLine()
            if (m.content.isNotBlank()) {
                appendLine(m.content.trim())
                appendLine()
            }
            if (m.events.isNotEmpty()) {
                m.events.forEach { e ->
                    when (e.kind) {
                        "thinking" -> {
                            appendLine("### 思考 · 第 " + (e.round + 1) + " 轮")
                            appendLine()
                            appendLine(e.text.trim())
                            appendLine()
                        }
                        "search", "tool" -> e.call?.let { t ->
                            appendLine("### " + (if (e.kind == "search") "联网搜索" else "运行") + " · " + t.name + " [" + t.status + "]")
                            appendLine()
                            if (t.arguments.isNotBlank()) appendLine("- 参数：`" + t.arguments.replace("`", "'").take(2000) + "`")
                            if (t.result.isNotBlank()) appendLine("- 结果：`" + t.result.replace("`", "'").take(4000) + "`")
                            appendLine()
                        }
                    }
                }
            } else {
                if (m.reasoning.isNotBlank()) {
                    appendLine("### 思考")
                    appendLine()
                    appendLine(m.reasoning.trim())
                    appendLine()
                }
                if (m.toolCalls.isNotEmpty()) {
                    appendLine("### 工具调用")
                    appendLine()
                    m.toolCalls.forEach { t ->
                        appendLine("- " + t.name + " [" + t.status + "] ｜ " + t.durationMs + "ms")
                        if (t.arguments.isNotBlank()) appendLine("  - 参数：`" + t.arguments.replace("`", "'").take(2000) + "`")
                        if (t.result.isNotBlank()) appendLine("  - 结果：`" + t.result.replace("`", "'").take(4000) + "`")
                    }
                    appendLine()
                }
            }
            m.usage?.let { u ->
                appendLine("> 用量：输入 " + u.input + " ｜ 输出 " + u.output +
                    (if (u.estimated) " ｜ 估算" else ""))
                appendLine()
            }
            m.attachments.forEach { a -> appendLine("[附件] " + a.name) }
            if (m.attachments.isNotEmpty()) appendLine()
        }
    }

    /** 给排障用的完整结构化导出：会话内容、时间、思考、工具参数/结果与元数据。 */
    fun toDebugJson(session: Session, model: String, prefs: Prefs? = null): String = try {
        JSONObject().apply {
            put("meta", JSONObject().apply {
                put("appVersion", BuildConfig.VERSION_NAME)
                put("device", Build.MODEL)
                put("manufacturer", Build.MANUFACTURER)
                put("androidSdk", Build.VERSION.SDK_INT)
                put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).format(Date()))
                put("model", model)
                if (prefs != null) {
                    put("provider", prefs.provider)
                    put("webSearch", prefs.webSearch)
                    put("thinkLevel", prefs.thinkLevel)
                    put("localTools", prefs.localTools)
                    put("toolSteps", prefs.toolMaxSteps)
                }
            })
            put("session", session.toJson())
        }.toString(2)
    } catch (t: Throwable) {
        "{\"error\":\"" + (t.message ?: t.javaClass.simpleName).replace("\"", "'") + "\"}"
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

    /** 同时导出可读 Markdown 和可排障的完整 JSON，文件名同基名。 */
    fun saveAll(ctx: Context, session: Session, model: String, prefs: Prefs? = null): List<String> {
        val base = baseName(session)
        val md = FileSink.write(ctx, "exports", base + ".md", toMarkdown(session, model), "text/markdown")
        val json = FileSink.write(ctx, "exports", base + ".json", toDebugJson(session, model, prefs), "application/json")
        val log = runCatching { Logx.export(ctx) }.getOrNull().orEmpty()
        return listOf(md, json, log).filter { it.isNotBlank() }
    }
}
