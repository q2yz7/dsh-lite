package com.dshlite

import android.content.Context
import java.io.File

/** 内置记忆插件：自动记住用户明确说“记住”的内容，并在之后对话自动带入，不暴露成工具。 */
object MemoryPlugin {
    const val SOURCE_AUTO = "auto"
    const val SOURCE_MANUAL = "manual"

    data class Fact(
        val index: Int,
        val text: String,
        val at: Long = 0L,
        val source: String = SOURCE_MANUAL,
    )

    fun sourceLabel(source: String): String = if (source == SOURCE_AUTO) "自动" else "手动"

    private fun sourceOrManual(value: String): String =
        if (value == SOURCE_AUTO || value == SOURCE_MANUAL) value else SOURCE_MANUAL

    private fun parseLine(idx: Int, line: String): Fact? {
        val i = line.indexOf('|')
        if (i < 0) return null
        val at = line.substring(0, i).toLongOrNull() ?: 0L
        val rest = line.substring(i + 1)
        val sep = rest.indexOf('|')
        val source: String
        val text: String
        if (sep >= 0 && rest.substring(0, sep) in setOf(SOURCE_AUTO, SOURCE_MANUAL)) {
            source = rest.substring(0, sep)
            text = rest.substring(sep + 1)
        } else {
            source = SOURCE_MANUAL
            text = rest
        }
        val t = text.trim()
        return if (t.isEmpty()) null else Fact(idx, t, at, source)
    }

    private fun lineFor(at: Long, source: String, text: String): String =
        at.toString() + "|" + sourceOrManual(source) + "|" + text.replace("\n", " ")

    private fun file(ctx: Context): File {
        val dir = File(ctx.filesDir, "memory"); dir.mkdirs()
        return File(dir, "facts.txt")
    }

    fun entries(ctx: Context): List<Fact> {
        val f = file(ctx)
        if (!f.isFile) return emptyList()
        return runCatching {
            f.readLines().mapIndexedNotNull { idx, line -> parseLine(idx, line) }.takeLast(50)
        }.getOrDefault(emptyList())
    }

    fun all(ctx: Context): List<String> = entries(ctx).map { it.text }

    fun add(ctx: Context, text: String, source: String = SOURCE_MANUAL): Boolean {
        val t = text.trim().take(500)
        if (t.length < 2) return false
        val f = file(ctx)
        synchronized(this) {
            val lines = if (f.isFile) f.readLines() else emptyList()
            if (lines.any { parseLine(0, it)?.text == t }) return false
            f.appendText(lineFor(System.currentTimeMillis(), source, t) + "\n")
        }
        return true
    }

    fun update(ctx: Context, index: Int, text: String): Boolean {
        val t = text.trim().take(500)
        if (t.length < 2) return false
        val f = file(ctx)
        synchronized(this) {
            val lines = if (f.isFile) f.readLines().toMutableList() else return false
            if (index !in lines.indices) return false
            val source = parseLine(index, lines[index])?.source ?: SOURCE_MANUAL
            lines[index] = lineFor(System.currentTimeMillis(), source, t)
            f.writeText(lines.joinToString("\n") + "\n")
        }
        return true
    }

    fun remove(ctx: Context, index: Int) {
        val f = file(ctx)
        if (!f.isFile) return
        synchronized(this) {
            val lines = f.readLines().toMutableList()
            if (index in lines.indices) {
                lines.removeAt(index)
                f.writeText(lines.joinToString("\n") + if (lines.isEmpty()) "" else "\n")
            }
        }
    }

    fun clear(ctx: Context) { runCatching { file(ctx).delete() } }

    /** 用户消息里明确说“记住/记一下/请记住”时自动保存。 */
    fun capture(ctx: Context, userText: String) {
        val t = userText.trim()
        val triggers = listOf("请记住", "帮我记住", "记住", "记一下", "不要忘了")
        val trigger = triggers.firstOrNull { t.startsWith(it) || t.contains("，" + it) || t.contains("," + it) } ?: return
        val rest = t.substringAfter(trigger, "").trim().trimStart('：', ':', '，', ',', ' ')
        if (rest.length >= 2) add(ctx, rest, SOURCE_AUTO)
    }

    /** 自动带入对话的记忆；当前提问命中关键词时优先给出，否则给最近几条。 */
    fun promptBlock(ctx: Context, query: String): String {
        val items = all(ctx)
        if (items.isEmpty()) return ""
        val words = query.lowercase().split(' ', '，', ',', '。', '？', '?').filter { it.length >= 2 }
        val matched = if (words.isEmpty()) emptyList() else items.filter { s -> words.any { s.lowercase().contains(it) } }.takeLast(5)
        val chosen = if (matched.isNotEmpty()) matched else items.takeLast(5)
        return "【记忆插件】用户以前让你记住的事（自然使用，不必复述）：\n" + chosen.joinToString("\n") { "- " + it }
    }
}
