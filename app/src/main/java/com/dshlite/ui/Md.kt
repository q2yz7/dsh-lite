package com.dshlite.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

private val HEADING_RE = Regex("^#{1,6}\\s+.*")
private val BULLET_RE = Regex("^[-*+]\\s+.*")
private val RULE_RE = Regex("^_{3,}$|^-{3,}$|^\\*{3,}$")
private val QUOTE_RE = Regex("^>\\s?.*")
private val HEADING_PREFIX = Regex("^#{1,6}\\s+")
private val BULLET_PREFIX = Regex("^[-*+]\\s+")
private val QUOTE_PREFIX = Regex("^>\\s?")
private val BLANKS_RE = Regex("\\n{3,}")
private val TABLE_SEP_RE = Regex("^:?-{1,}:?$")

/** 去掉行首的 Markdown 记号，避免界面上出现一堆 # 和 -。 */
fun normalizeMarkdown(src: String): String {
    val out = StringBuilder()
    for (raw in src.split("\n")) {
        var line = raw.trimEnd()
        when {
            line.matches(HEADING_RE) -> line = "**" + line.replace(HEADING_PREFIX, "") + "**"
            line.matches(BULLET_RE) -> line = "• " + line.replace(BULLET_PREFIX, "")
            line.matches(RULE_RE) -> line = "──────"
            line.matches(QUOTE_RE) -> line = "▎ " + line.replace(QUOTE_PREFIX, "")
        }
        out.append(line).append("\n")
    }
    return out.toString().replace(BLANKS_RE, "\n\n").trim()
}

/** 极简 Markdown：**粗体**、*斜体*、`行内码`、~~删除线~~。 */
fun mdAnnotated(src: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    val n = src.length
    while (i < n) {
        when {
            src.startsWith("**", i) -> {
                val end = src.indexOf("**", i + 2)
                if (end > 0) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(src.substring(i + 2, end)) }
                    i = end + 2
                } else { append(src[i]); i++ }
            }
            src[i] == '`' -> {
                val end = src.indexOf('`', i + 1)
                if (end > 0) {
                    withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = CodeBg)) {
                        append(src.substring(i + 1, end))
                    }
                    i = end + 1
                } else { append(src[i]); i++ }
            }
            src.startsWith("~~", i) -> {
                val end = src.indexOf("~~", i + 2)
                if (end > 0) {
                    withStyle(SpanStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)) {
                        append(src.substring(i + 2, end))
                    }
                    i = end + 2
                } else { append(src[i]); i++ }
            }
            src[i] == '*' && i + 2 < n -> {
                val end = src.indexOf('*', i + 1)
                if (end > 0 && end - i < 40) {
                    withStyle(SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) {
                        append(src.substring(i + 1, end))
                    }
                    i = end + 1
                } else { append(src[i]); i++ }
            }
            else -> { append(src[i]); i++ }
        }
    }
}

sealed class MdBlock {
    data class TextBlock(val text: AnnotatedString) : MdBlock()
    data class CodeBlock(val body: String) : MdBlock()
    data class TableBlock(val headers: List<String>, val rows: List<List<String>>) : MdBlock()
}

private fun isTableLine(line: String): Boolean {
    val t = line.trim()
    if (t.length < 3) return false
    if (t.startsWith("|") && t.endsWith("|")) return true
    return t.count { it == '|' } >= 2
}

private fun tableCells(line: String): List<String> {
    var t = line.trim()
    if (t.startsWith("|")) t = t.substring(1)
    if (t.endsWith("|")) t = t.dropLast(1)
    return t.split('|').map { it.trim() }
}

private fun isTableSeparator(cells: List<String>): Boolean =
    cells.isNotEmpty() && cells.all { it.matches(TABLE_SEP_RE) }

private fun parseMarkdownSegment(seg: String): List<MdBlock> {
    val out = ArrayList<MdBlock>()
    val lines = seg.split("\n")
    val textBuf = StringBuilder()
    fun flushText() {
        val t = textBuf.toString().trim()
        if (t.isNotEmpty()) out.add(MdBlock.TextBlock(mdAnnotated(t)))
        textBuf.clear()
    }
    var i = 0
    while (i < lines.size) {
        if (isTableLine(lines[i])) {
            val start = i
            val raw = ArrayList<String>()
            while (i < lines.size && isTableLine(lines[i])) {
                raw.add(lines[i]); i++
            }
            val allCells = raw.map { tableCells(it) }.filter { it.any { c -> c.isNotBlank() } }
            val hasSep = allCells.any { isTableSeparator(it) }
            val data = allCells.filterNot { isTableSeparator(it) }
            if (hasSep && data.size >= 2) {
                flushText()
                out.add(MdBlock.TableBlock(data.first(), data.drop(1)))
                continue
            } else if (!hasSep && data.size >= 2) {
                flushText()
                out.add(MdBlock.TableBlock(emptyList(), data))
                continue
            }
            textBuf.append(lines.subList(start, i).joinToString("\n")).append("\n")
        } else {
            textBuf.append(lines[i]).append("\n")
            i++
        }
    }
    flushText()
    return out
}

fun parseMdBlocks(text: String): List<MdBlock> {
    val parts = normalizeMarkdown(text).split("```")
    val blocks = ArrayList<MdBlock>()
    parts.forEachIndexed { idx, seg ->
        if (idx % 2 == 1) {
            val body = seg.removePrefix("kotlin").removePrefix("java").removePrefix("python").removePrefix("sh").trim('\n')
            blocks.add(MdBlock.CodeBlock(body))
        } else if (seg.isNotBlank()) {
            blocks.addAll(parseMarkdownSegment(seg))
        }
    }
    return blocks
}

@Composable
private fun RenderTable(block: MdBlock.TableBlock, fontSize: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        block.rows.forEach { row ->
            if (row.isEmpty()) return@forEach
            Column(
                Modifier.fillMaxWidth().background(Card, R)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
            ) {
                Text(row[0], color = Ink, fontSize = (fontSize - 1).sp, lineHeight = (fontSize + 5).sp,
                    fontWeight = FontWeight.Medium)
                for (j in 1 until row.size) {
                    val value = row[j].trim()
                    if (value.isBlank()) continue
                    val header = block.headers.getOrNull(j)?.trim().orEmpty()
                    val prefix = if (block.headers.size > 2 && header.isNotBlank()) header + "：" else ""
                    Text(prefix + value, color = Dim, fontSize = (fontSize - 2).sp, lineHeight = (fontSize + 3).sp)
                }
            }
        }
    }
}

@Composable
private fun RenderBlocks(blocks: List<MdBlock>, fontSize: Float, lineHeight: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.CodeBlock -> SelectionContainer {
                    Text(
                        block.body,
                        color = Ink,
                        fontSize = (fontSize - 2).sp,
                        lineHeight = (fontSize + 4).sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .background(CodeBg, R)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
                is MdBlock.TextBlock -> SelectionContainer {
                    Text(
                        block.text,
                        color = Ink,
                        fontSize = fontSize.sp,
                        lineHeight = lineHeight.sp,
                    )
                }
                is MdBlock.TableBlock -> RenderTable(block, fontSize)
            }
        }
    }
}

private object MdCache {
    private const val MAX_ENTRIES = 96
    private const val MAX_CHARS = 512_000
    private val map = LinkedHashMap<String, List<MdBlock>>(32, 0.75f, true)
    private var chars = 0

    @Synchronized
    fun get(text: String): List<MdBlock>? = map[text]

    @Synchronized
    fun put(text: String, blocks: List<MdBlock>) {
        if (text.length > MAX_CHARS / 2) return
        map.remove(text)?.let { chars -= text.length }
        map[text] = blocks
        chars += text.length
        val it = map.entries.iterator()
        while ((map.size > MAX_ENTRIES || chars > MAX_CHARS) && it.hasNext()) {
            val entry = it.next()
            it.remove()
            chars -= entry.key.length
        }
    }

    @Synchronized
    fun getOrParse(text: String): List<MdBlock> {
        map[text]?.let { return it }
        val parsed = parseMdBlocks(text)
        put(text, parsed)
        return parsed
    }
}

@Composable
fun MdText(text: String, fontSize: Float = 14f, lineHeight: Float = 22f) {
    if (text.isBlank()) return
    val cached = remember(text) { MdCache.get(text) }
    if (cached != null) {
        RenderBlocks(cached, fontSize, lineHeight)
        return
    }
    if (text.length <= 1_400) {
        val blocks = remember(text) { MdCache.getOrParse(text) }
        RenderBlocks(blocks, fontSize, lineHeight)
        return
    }
    val blocks by produceState<List<MdBlock>?>(initialValue = null, text) {
        val parsed = withContext(Dispatchers.Default) {
            runCatching { parseMdBlocks(text) }.getOrNull()
        }
        if (parsed != null) {
            MdCache.put(text, parsed)
            value = parsed
        }
    }
    val b = blocks
    if (b == null) {
        // 后台解析中：先显示纯文本，解析完成后自动换成排版结果。
        Text(text, color = Ink, fontSize = fontSize.sp, lineHeight = lineHeight.sp)
    } else {
        RenderBlocks(b, fontSize, lineHeight)
    }
}

/**
 * 流式专用：后台节流解析最近一版文本，避免每个字/每个 tick 都重解析全文。
 * 解析中保留上一版排版结果，首次解析完成前显示纯文本。
 */
@Composable
fun StreamingMdText(text: String, fontSize: Float = 14f, lineHeight: Float = 22f) {
    val latest = rememberUpdatedState(text)
    var blocks by remember { mutableStateOf<List<MdBlock>?>(null) }
    LaunchedEffect(fontSize, lineHeight) {
        var last = ""
        while (isActive) {
            val current = latest.value
            if (current.isNotBlank() && current != last) {
                val parsed = withContext(Dispatchers.Default) {
                    runCatching { parseMdBlocks(current) }.getOrNull()
                }
                if (parsed != null) {
                    blocks = parsed
                    last = current
                }
            }
            delay(if (current.length > 4_000) 220 else 140)
        }
    }
    val b = blocks
    if (b == null) {
        Text(text, color = Ink, fontSize = fontSize.sp, lineHeight = lineHeight.sp)
    } else {
        RenderBlocks(b, fontSize, lineHeight)
    }
}
