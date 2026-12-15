package com.dshlite.ui

import androidx.compose.foundation.background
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
import kotlinx.coroutines.withContext

/** 去掉行首的 Markdown 记号，避免界面上出现一堆 # 和 -。 */
fun normalizeMarkdown(src: String): String {
    val out = StringBuilder()
    for (raw in src.split("\n")) {
        var line = raw.trimEnd()
        when {
            line.matches(Regex("^#{1,6}\\s+.*")) -> line = "**" + line.replace(Regex("^#{1,6}\\s+"), "") + "**"
            line.matches(Regex("^[-*+]\\s+.*")) -> line = "• " + line.replace(Regex("^[-*+]\\s+"), "")
            line.matches(Regex("^_{3,}$|^-{3,}$|^\\*{3,}$")) -> line = "──────"
            line.matches(Regex("^>\\s?.*")) -> line = "▎ " + line.replace(Regex("^>\\s?"), "")
        }
        out.append(line).append("\n")
    }
    return out.toString().replace(Regex("\n{3,}"), "\n\n").trim()
}

/** 极简 Markdown：**粗体**、*斜体*、`行内码`、~~删除线~~。 */
fun mdAnnotated(src: String, baseSize: Float): AnnotatedString = buildAnnotatedString {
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
}

fun parseMdBlocks(text: String, fontSize: Float = 14f): List<MdBlock> {
    if (text.length > 20000) return listOf(MdBlock.TextBlock(AnnotatedString(text)))
    val parts = normalizeMarkdown(text).split("```")
    val blocks = ArrayList<MdBlock>()
    parts.forEachIndexed { idx, seg ->
        if (idx % 2 == 1) {
            val body = seg.removePrefix("kotlin").removePrefix("java").removePrefix("python").removePrefix("sh").trim('\n')
            blocks.add(MdBlock.CodeBlock(body))
        } else if (seg.isNotBlank()) {
            blocks.add(MdBlock.TextBlock(mdAnnotated(seg, fontSize)))
        }
    }
    return blocks
}

@Composable
private fun RenderBlocks(blocks: List<MdBlock>, fontSize: Float, lineHeight: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.CodeBlock -> Text(
                    block.body,
                    color = Color(0xFFD7E2DA),
                    fontSize = (fontSize - 2).sp,
                    lineHeight = (fontSize + 4).sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .background(CodeBg, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )
                is MdBlock.TextBlock -> Text(
                    block.text,
                    color = Ink,
                    fontSize = fontSize.sp,
                    lineHeight = lineHeight.sp,
                )
            }
        }
    }
}

@Composable
fun MdText(text: String, fontSize: Float = 14f, lineHeight: Float = 22f) {
    if (text.length > 20000) {
        Text(text, color = Ink, fontSize = fontSize.sp, lineHeight = lineHeight.sp)
        return
    }
    val blocks = remember(text, fontSize, lineHeight) { parseMdBlocks(text, fontSize) }
    RenderBlocks(blocks, fontSize, lineHeight)
}

/** 流式专用：解析放到后台线程，内容更新时取消上一次解析，避免每个字都卡主线程。 */
@Composable
fun StreamingMdText(text: String, fontSize: Float = 14f, lineHeight: Float = 22f) {
    if (text.length > 20000) {
        Text(text, color = Ink, fontSize = fontSize.sp, lineHeight = lineHeight.sp)
        return
    }
    val blocks by produceState<List<MdBlock>?>(initialValue = null, text, fontSize, lineHeight) {
        value = withContext(Dispatchers.Default) {
            runCatching { parseMdBlocks(text, fontSize) }.getOrDefault(emptyList())
        }
    }
    val b = blocks
    if (b == null) {
        Text(text, color = Ink, fontSize = fontSize.sp, lineHeight = lineHeight.sp)
    } else {
        RenderBlocks(b, fontSize, lineHeight)
    }
}
