package com.dshlite.check

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import java.io.File

/**
 * 把当前界面「文字化」：每个有文字的节点一行，带位置和尺寸。
 * 这是给 Agent 看的「画面」，比截图省一到两个数量级的 token。
 *
 * 坐标以 dp 计，已按最小 y 归零（长页面滚过之后也不会出现负坐标）。
 * 行首 `·` 表示该节点在视口之外（186×215dp 的圆屏上一次看不全）。
 */
object UiProbe {

    private class Row(val y: Int, val x: Int, val w: Int, val h: Int, val text: String, val off: Boolean)

    fun dump(rule: ComposeContentTestRule, densityScale: Float): List<String> {
        val root = rule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
        val rows = ArrayList<Row>()

        fun walk(n: SemanticsNode) {
            val text = if (SemanticsProperties.Text in n.config) {
                n.config[SemanticsProperties.Text].joinToString(" / ") { it.text }.trim()
            } else ""
            val pos = n.positionInRoot
            val sz = n.size
            if (text.isNotEmpty() && sz.width > 0) {
                rows.add(
                    Row(
                        y = (pos.y / densityScale).toInt(),
                        x = (pos.x / densityScale).toInt(),
                        w = (sz.width / densityScale).toInt(),
                        h = (sz.height / densityScale).toInt(),
                        text = text.take(48),
                        // boundsInRoot 会被视口裁剪，宽高为 0 即说明在屏外
                        off = n.boundsInRoot.width <= 0f,
                    )
                )
            }
            n.children.forEach { walk(it) }
        }
        walk(root)

        if (rows.isEmpty()) return listOf("（没有文字节点）")
        // 坐标是视口内的真实位置；负数表示内容已上滚
        return rows.sortedWith(compareBy({ it.y }, { it.x })).map { r ->
            (if (r.off) "· " else "  ") + "y=" + r.y.toString().padStart(3) +
                " x=" + r.x.toString().padStart(3) + "  " + r.w + "×" + r.h + "  「" + r.text + "」"
        }
    }
}

/** 汇总成一份小报告：每项一行结论 + 每屏一段清单。 */
object Report {

    private class Check(val name: String, val ok: Boolean, val detail: String)

    private val checks = LinkedHashMap<Int, Check>()
    private val dumps = LinkedHashMap<String, List<String>>()
    private val notes = ArrayList<String>()

    @Synchronized
    fun check(no: Int, name: String, ok: Boolean, detail: String) {
        checks[no] = Check(name, ok, detail)
    }

    @Synchronized
    fun screen(title: String, lines: List<String>) {
        dumps[title] = lines
    }

    @Synchronized
    fun note(text: String) {
        notes.add(text)
    }

    @Synchronized
    fun write(): File {
        val f = File("build/reports/watch-ui/report.txt")
        f.parentFile?.mkdirs()
        val sb = StringBuilder()
        sb.appendLine("# DSH Lite 界面自验报告（本机 Robolectric，未连手表）")
        sb.appendLine("# 视口 186×215dp @2x（372×430px 圆屏）；行首 · 表示在视口外")
        sb.appendLine()
        for (no in checks.keys.sorted()) {
            val c = checks[no]!!
            val mark = when {
                !c.ok -> "FAIL"
                c.detail.startsWith("部分") -> "PART"
                else -> "PASS"
            }
            sb.appendLine("[" + no + "/" + checks.size + "] " + c.name.padEnd(14, '.') + " " + mark + "  " + c.detail)
        }
        if (notes.isNotEmpty()) {
            sb.appendLine()
            notes.forEach { sb.appendLine("# " + it) }
        }
        for ((title, lines) in dumps) {
            sb.appendLine()
            sb.appendLine("--- " + title + " ---")
            lines.forEach { sb.appendLine(it) }
        }
        f.writeText(sb.toString())
        return f
    }
}
