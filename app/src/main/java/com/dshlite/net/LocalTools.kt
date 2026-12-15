package com.dshlite.net

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ToolCall(val id: String, val name: String, val arguments: String)

object LocalTools {
    /** 运行期注入的 Context（文件与联网工具用）。 */
    var appContext: Context? = null

    const val TOOLS_SYSTEM_PROMPT =
        "你可以使用本地工具。只读工具可直接用；写文件、删文件、点击屏幕、执行命令属于危险操作，" +
        "调用前先说明你要做什么。"

    /** 工具 → 分组：info / net / read / write / device / exec */
    val GROUP_OF = mapOf(
        "get_current_time" to "info", "calc" to "info", "device_info" to "info",
        "unit_convert" to "info", "token_usage" to "info",
        "http_fetch" to "net",
        "list_files" to "read", "read_file" to "read", "glob" to "read", "grep" to "read",
        "write_file" to "write", "append_file" to "write", "edit_file" to "write",
        "make_dir" to "write", "move_file" to "write", "delete_file" to "write",
        "android_screen" to "device", "android_tap_text" to "device", "android_tap" to "device",
        "android_swipe" to "device", "android_key" to "device",
        "android_shell" to "exec",
    )

    val ALL: List<String> get() = GROUP_OF.keys.toList()

    val GROUP_LABELS = linkedMapOf(
        "info" to "信息与计算", "net" to "联网", "read" to "文件读取",
        "write" to "文件写入", "device" to "屏幕操控", "exec" to "执行 shell",
    )

    fun defaultPolicy(name: String): String = when (GROUP_OF[name]) {
        "write", "device", "exec" -> "ask"
        else -> "allow"
    }

    // ---------- 工具说明 ----------

    fun specsOpenAi(groups: Set<String> = setOf("info", "net", "read")): JSONArray = JSONArray().apply {
        fun addIf(name: String, desc: String, params: JSONObject) {
            if (GROUP_OF[name] in groups) put(fn(name, desc, params))
        }
        addIf("get_current_time", "获取当前日期和时间", emptyProps())
        addIf("calc", "计算四则运算表达式", props("expr"))
        addIf("device_info", "设备型号、Android 版本、屏幕尺寸", emptyProps())
        addIf("unit_convert", "单位换算（长度/重量/温度）", JSONObject().apply {
            put("type", "object")
            put("properties", JSONObject().apply {
                put("value", JSONObject().put("type", "number"))
                put("from", JSONObject().put("type", "string"))
                put("to", JSONObject().put("type", "string"))
            })
            put("required", JSONArray().apply { put("value"); put("from"); put("to") })
        })
        addIf("token_usage", "统计本机会话的字数与估算 token", emptyProps())
        addIf("http_fetch", "抓取一个 http(s) 链接的文本（最多 2KB）", props("url"))
        addIf("list_files", "列出 Download/DSH-Lite 下的文件", props("path"))
        addIf("read_file", "读取 Download/DSH-Lite 下的文本文件（最多 4KB）", props("path"))
        addIf("glob", "按文件名通配符查找文件，如 *.md", props("pattern"))
        addIf("grep", "在文本文件里查找包含某段文字的行", props("pattern"))
        addIf("write_file", "写入文本文件（会覆盖）", twoProps("path", "content"))
        addIf("append_file", "在文件末尾追加文本", twoProps("path", "content"))
        addIf("edit_file", "把文件里的 old 替换成 new", threeProps("path", "old", "new"))
        addIf("make_dir", "创建目录", props("path"))
        addIf("move_file", "移动或重命名文件", twoProps("from", "to"))
        addIf("delete_file", "删除文件（不可恢复）", props("path"))
        addIf("android_screen", "读取当前屏幕上的文字及坐标", emptyProps())
        addIf("android_tap_text", "按文字点击屏幕控件", props("text"))
        addIf("android_tap", "按坐标点击", numProps("x", "y"))
        addIf("android_swipe", "按坐标滑动", numProps("x1", "y1", "x2", "y2"))
        addIf("android_key", "系统键：back/home/recents/notifications", props("name"))
        addIf("android_shell", "在 Android 上执行 shell 命令", props("cmd"))
    }

    /** 同一份工具定义转成 Anthropic 兼容端点的格式（name / description / input_schema）。 */
    fun specsAnthropic(groups: Set<String> = setOf("info", "net", "read")): JSONArray {
        val openAi = specsOpenAi(groups)
        return JSONArray().apply {
            for (i in 0 until openAi.length()) {
                val fn = openAi.optJSONObject(i)?.optJSONObject("function") ?: continue
                put(JSONObject().apply {
                    put("name", fn.optString("name"))
                    put("description", fn.optString("description"))
                    put("input_schema", fn.optJSONObject("parameters") ?: emptyProps())
                })
            }
        }
    }

    private fun emptyProps(): JSONObject = JSONObject().apply {
        put("type", "object"); put("properties", JSONObject())
    }

    private fun props(name: String): JSONObject = JSONObject().apply {
        put("type", "object")
        put("properties", JSONObject().apply { put(name, JSONObject().put("type", "string")) })
        put("required", JSONArray().apply { put(name) })
    }

    private fun twoProps(a: String, b: String): JSONObject = JSONObject().apply {
        put("type", "object")
        put("properties", JSONObject().apply {
            put(a, JSONObject().put("type", "string")); put(b, JSONObject().put("type", "string"))
        })
        put("required", JSONArray().apply { put(a); put(b) })
    }

    private fun threeProps(a: String, b: String, c: String): JSONObject = JSONObject().apply {
        put("type", "object")
        put("properties", JSONObject().apply {
            put(a, JSONObject().put("type", "string")); put(b, JSONObject().put("type", "string")); put(c, JSONObject().put("type", "string"))
        })
        put("required", JSONArray().apply { put(a); put(b); put(c) })
    }

    private fun numProps(vararg names: String): JSONObject = JSONObject().apply {
        put("type", "object")
        put("properties", JSONObject().apply { names.forEach { put(it, JSONObject().put("type", "number")) } })
        put("required", JSONArray().apply { names.forEach { put(it) } })
    }

    private fun fn(name: String, desc: String, params: JSONObject): JSONObject = JSONObject().apply {
        put("type", "function")
        put("function", JSONObject().apply {
            put("name", name); put("description", desc); put("parameters", params)
        })
    }

    // ---------- 文件沙箱 ----------

    /** 文件工具的作用域是整块外部存储（/sdcard），不是某个子目录。 */
    private fun base(): File {
        val dir = android.os.Environment.getExternalStorageDirectory() ?: File("/sdcard")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun resolve(path: String): File {
        val b = base().canonicalFile
        val f = File(if (path.isBlank()) b.absolutePath else path).let {
            if (it.isAbsolute) it else File(b, path)
        }.canonicalFile
        val prefix = b.path.trimEnd('/')
        if (!(f.path == prefix || f.path.startsWith(prefix + "/"))) {
            throw IllegalStateException("只能访问 /sdcard 内的文件（系统目录无权访问）")
        }
        return f
    }

    // ---------- 执行 ----------

    private fun androidOp(tag: String, block: (com.dshlite.OpsService) -> String): String {
        val svc = com.dshlite.OpsService.instance
            ?: return "手机操控未开启：请到 设置 → 可用工具 打开开关，并在系统里授权无障碍"
        val out = block(svc)
        com.dshlite.Logx.log("ops", tag + " -> " + out.take(80))
        return out
    }

    fun execute(call: ToolCall): String = runCatching {
        val a = JSONObject(call.arguments.ifBlank { "{}" })
        when (call.name) {
            "get_current_time" -> {
                val f = SimpleDateFormat("yyyy-MM-dd HH:mm:ss EEEE", Locale.getDefault())
                f.timeZone = TimeZone.getDefault(); f.format(Date())
            }
            "calc" -> Calc.eval(a.optString("expr"))
            "device_info" -> {
                val dm = android.content.res.Resources.getSystem().displayMetrics
                "机型：" + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL +
                    "；Android " + android.os.Build.VERSION.RELEASE + "（API " + android.os.Build.VERSION.SDK_INT + "）" +
                    "；屏幕 " + dm.widthPixels + "×" + dm.heightPixels + " px"
            }
            "unit_convert" -> unitConvert(a.optDouble("value"), a.optString("from"), a.optString("to"))
            "token_usage" -> {
                val s = com.dshlite.Store.current()
                val st = com.dshlite.Usage.stats(s)
                "当前会话「" + s.title + "」：消息 " + st.messages + " 条，估算 token " + st.estTokens +
                    "，估算费用 ¥" + String.format(Locale.US, "%.4f", st.estCostYuan)
            }
            "http_fetch" -> httpFetch(a.optString("url"))
            "list_files" -> {
                val dir = resolve(a.optString("path"))
                if (!dir.isDirectory) "不是目录"
                else dir.listFiles()?.sortedBy { it.name }?.joinToString("\n") {
                    (if (it.isDirectory) "[目录] " else "") + it.name + (if (it.isFile) "  " + it.length() / 1024 + " KB" else "")
                }.orEmpty().ifBlank { "（空目录）" }
            }
            "read_file" -> resolve(a.optString("path")).let { f ->
                if (!f.isFile) "文件不存在"
                else if (f.length() > 512 * 1024) "文件太大（" + f.length() / 1024 + " KB）"
                else f.readText().take(4000).ifBlank { "（空文件）" }
            }
            "glob" -> {
                val regex = globToRegex(a.optString("pattern"))
                base().walkTopDown().maxDepth(4).filter { it.isFile && regex.matches(it.name) }
                    .take(30).joinToString("\n") { it.relativeTo(base()).path }.ifBlank { "没有匹配的文件" }
            }
            "grep" -> {
                val pat = a.optString("pattern")
                val out = ArrayList<String>()
                base().walkTopDown().maxDepth(4).filter { it.isFile && it.length() < 256 * 1024 }
                    .forEach { f ->
                        f.readLines().forEachIndexed { i, line ->
                            if (out.size < 30 && line.contains(pat, true)) out.add(f.name + ":" + (i + 1) + " " + line.take(100))
                        }
                    }
                out.joinToString("\n").ifBlank { "没有匹配" }
            }
            "write_file" -> {
                val f = resolve(a.optString("path")); f.parentFile?.mkdirs()
                f.writeText(a.optString("content")); "已写入 " + f.length() + " 字节"
            }
            "append_file" -> {
                val f = resolve(a.optString("path")); f.parentFile?.mkdirs()
                f.appendText(a.optString("content")); "已追加，当前 " + f.length() + " 字节"
            }
            "edit_file" -> {
                val f = resolve(a.optString("path"))
                if (!f.isFile) "文件不存在" else {
                    val old = a.optString("old"); val new = a.optString("new")
                    val text = f.readText()
                    if (!text.contains(old)) "没找到要替换的内容" else {
                        f.writeText(text.replace(old, new)); "已替换"
                    }
                }
            }
            "make_dir" -> {
                val f = resolve(a.optString("path")); if (f.isDirectory) "已存在" else if (f.mkdirs()) "已创建" else "创建失败"
            }
            "move_file" -> {
                val from = resolve(a.optString("from")); val to = resolve(a.optString("to"))
                if (!from.exists()) "源文件不存在" else if (from.renameTo(to)) "已移动" else "移动失败"
            }
            "delete_file" -> {
                val f = resolve(a.optString("path")); if (!f.exists()) "文件不存在" else if (f.delete()) "已删除" else "删除失败"
            }
            "android_screen" -> androidOp("读屏") { it.screenText() }
            "android_tap_text" -> androidOp("按文字点击") { it.tapText(a.optString("text")) }
            "android_tap" -> androidOp("点击") { it.tap(a.optDouble("x").toFloat(), a.optDouble("y").toFloat()) }
            "android_swipe" -> androidOp("滑动") {
                it.swipe(a.optDouble("x1").toFloat(), a.optDouble("y1").toFloat(),
                    a.optDouble("x2").toFloat(), a.optDouble("y2").toFloat(), 320)
            }
            "android_key" -> androidOp("按键") { it.key(a.optString("name")) }
            "android_shell" -> androidOp("shell") { it.shell(a.optString("cmd")) }
            else -> "未知工具：" + call.name
        }
    }.getOrElse { "工具执行失败：" + (it.message ?: "未知错误") }.take(4000).ifBlank { "（空结果）" }

    private fun unitConvert(value: Double, from: String, to: String): String {
        val f = from.lowercase(); val t = to.lowercase()
        val length = mapOf("mm" to 0.001, "cm" to 0.01, "m" to 1.0, "km" to 1000.0, "in" to 0.0254, "ft" to 0.3048)
        val weight = mapOf("g" to 1.0, "kg" to 1000.0, "lb" to 453.592, "oz" to 28.3495)
        val r = when {
            f in length && t in length -> value * length[f]!! / length[t]!!
            f in weight && t in weight -> value * weight[f]!! / weight[t]!!
            f == "c" && t == "f" -> value * 9 / 5 + 32
            f == "f" && t == "c" -> (value - 32) * 5 / 9
            f == "c" && t == "k" -> value + 273.15
            f == "k" && t == "c" -> value - 273.15
            f == t -> value
            else -> return "不支持 " + from + " → " + to
        }
        return String.format(Locale.US, "%.4f", r).trimEnd('0').trimEnd('.') + " " + to
    }

    private fun httpFetch(url: String): String {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return "只支持 http(s)"
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 8000; c.readTimeout = 10000
        c.setRequestProperty("User-Agent", "DSH-Lite")
        return try {
            val text = c.inputStream.bufferedReader().readText()
            text.take(2000)
        } finally { c.disconnect() }
    }

    private fun globToRegex(pattern: String): Regex {
        val sb = StringBuilder()
        pattern.forEach { ch ->
            when (ch) {
                '*' -> sb.append(".*")
                '?' -> sb.append('.')
                else -> sb.append(Regex.escape(ch.toString()))
            }
        }
        return Regex(sb.toString(), RegexOption.IGNORE_CASE)
    }
}
