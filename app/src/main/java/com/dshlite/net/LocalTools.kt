package com.dshlite.net

import android.content.Context
import com.dshlite.ProjectStore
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
        "你可以使用本地工具。只读工具可直接用；写文件、删文件、点击屏幕、执行命令属于危险操作，调用前先说明你要做什么。" +
        "工具不可用或缺少系统权限时必须明确说明，不要反复让用户尝试。android_shell 以普通 App 的 UID 运行，" +
        "不是 ADB/root/Shizuku shell，不能修改系统属性、拉起 adbd 或自动安装需要系统权限的包。"

    /** 工具 → 分组：info / net / read / write / device / exec */
    val GROUP_OF = mapOf(
        "get_current_time" to "info", "calc" to "info", "device_info" to "info",
        "unit_convert" to "info", "token_usage" to "info",
        "http_fetch" to "net", "download_file" to "write", "install_apk" to "device",
        "list_files" to "read", "read_file" to "read", "glob" to "read", "grep" to "read",
        "write_file" to "write", "append_file" to "write", "edit_file" to "write",
        "make_dir" to "write", "move_file" to "write", "delete_file" to "write",
        "android_screen" to "device", "android_tap_text" to "device", "android_tap" to "device",
        "android_swipe" to "device", "android_key" to "device",
        "android_shell" to "exec", "shizuku_shell" to "exec",
        "network_probe" to "diag", "device_status" to "diag",
        "vibrate" to "watch", "copy" to "watch", "share_text" to "watch", "open_url" to "watch",
        "project_list" to "project", "project_read" to "project", "project_write" to "project",
        "project_patch" to "project", "project_delete" to "project",
    )

    val ALL: List<String> get() = GROUP_OF.keys.toList()

    val GROUP_LABELS = linkedMapOf(
        "info" to "信息与计算", "net" to "联网", "read" to "文件读取",
        "write" to "文件写入", "device" to "屏幕操控", "exec" to "执行 shell",
        "diag" to "网络与设备", "watch" to "手表交互", "project" to "项目工作区",
    )

    fun defaultPolicy(name: String): String = when (GROUP_OF[name]) {
        "write", "device", "exec", "watch" -> "ask"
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
        addIf("download_file", "下载 http(s) 文件到 Download/DSH-Lite/downloads/（可下载 APK；可传 filename）", twoProps("url", "filename"))
        addIf("install_apk", "用系统安装器打开本地 APK，用户仍需在系统界面确认安装", props("path"))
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
        addIf("android_shell", "以普通 App 的 UID 执行只读/沙箱命令（非 ADB/root shell；不能改系统属性或拉起 adbd）", props("cmd"))
        addIf("shizuku_shell", "通过已授权 Shizuku 以 shell 身份执行命令；未授权会失败", props("cmd"))
        addIf("network_probe", "对主机做 ping、DNS 和 HTTP 探测", props("host"))
        addIf("device_status", "电量、存储、内存、运行时间、屏幕尺寸", emptyProps())
        addIf("vibrate", "让手表震动一次（毫秒数可选，默认 300）", numProps("ms"))
        addIf("copy", "把文字复制到剪贴板", props("text"))
        addIf("share_text", "打开系统分享面板分享文字", props("text"))
        addIf("open_url", "用系统浏览器或应用打开链接", props("url"))
        addIf("project_list", "列出当前 Vibe Coding 项目的文件", emptyProps())
        addIf("project_read", "读取当前项目文件（最多 6KB）", props("path"))
        addIf("project_write", "写入/新建当前项目文件（会覆盖，自动快照）", twoProps("path", "content"))
        addIf("project_patch", "把当前项目文件里的 old 替换成 new（自动快照）", threeProps("path", "old", "new"))
        addIf("project_delete", "删除当前项目文件（自动快照）", props("path"))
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
            "download_file" -> downloadFile(a.optString("url"), a.optString("filename"))
            "install_apk" -> installApk(a.optString("path"))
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
            "shizuku_shell" -> com.dshlite.ShizukuBridge.shell(a.optString("cmd"))
            "android_shell" -> androidOp("shell") { it.shell(a.optString("cmd")) }
            "wifi_status" -> wifiStatus()
            "network_probe" -> networkProbe(a.optString("host"))
            "device_status" -> deviceStatus()
            "vibrate" -> vibrate(a.optLong("ms", 300L))
            "copy" -> copyText(a.optString("text"))
            "share_text" -> shareText(a.optString("text"))
            "open_url" -> openUrl(a.optString("url"))
            "project_list" -> projectList()
            "project_read" -> projectRead(a.optString("path"))
            "project_write" -> projectWrite(a.optString("path"), a.optString("content"))
            "project_patch" -> projectPatch(a.optString("path"), a.optString("old"), a.optString("new"))
            "project_delete" -> projectDelete(a.optString("path"))
            else -> "未知工具：" + call.name
        }
    }.getOrElse { "工具执行失败：" + (it.message ?: "未知错误") }.take(4000).ifBlank { "（空结果）" }

    private fun projectCtx(): Pair<Context, String>? {
        val ctx = appContext ?: return null
        val id = ProjectStore.activeId ?: return null
        ProjectStore.ensure(ctx)
        return if (ProjectStore.get(ctx, id) == null) null else ctx to id
    }

    private fun projectList(): String {
        val (ctx, id) = projectCtx() ?: return "当前不在 Vibe Coding 项目里"
        val root = ProjectStore.projectDir(ctx, id)
        val files = root.walkTopDown().maxDepth(3)
            .filter { it.isFile && !it.path.contains("/.history/") }
            .take(30).map { it.relativeTo(root).path + " (" + it.length() + "B)" }.toList()
        return files.joinToString("\n").ifBlank { "项目是空的" }
    }

    private fun projectRead(path: String): String {
        val (ctx, id) = projectCtx() ?: return "当前不在 Vibe Coding 项目里"
        val f = ProjectStore.resolve(ctx, id, path) ?: return "路径不合法"
        if (!f.isFile) return "文件不存在"
        if (f.length() > 256 * 1024) return "文件太大（" + f.length() / 1024 + " KB）"
        return f.readText().take(6000)
    }

    private fun projectWrite(path: String, content: String): String {
        val (ctx, id) = projectCtx() ?: return "当前不在 Vibe Coding 项目里"
        val f = ProjectStore.resolve(ctx, id, path) ?: return "路径不合法"
        if (f.isDirectory) return "目标是目录"
        if (content.length > 60_000) return "内容太长，请分块写入或精简"
        if (f.isFile) ProjectStore.snapshot(ctx, id, path, f)
        f.parentFile?.mkdirs()
        f.writeText(content)
        ProjectStore.get(ctx, id)?.let { ProjectStore.touch(ctx, it) }
        return "已写入 " + path + "（" + content.length + " 字符），记得预览检查"
    }

    private fun projectPatch(path: String, old: String, new: String): String {
        val (ctx, id) = projectCtx() ?: return "当前不在 Vibe Coding 项目里"
        val f = ProjectStore.resolve(ctx, id, path) ?: return "路径不合法"
        if (!f.isFile) return "文件不存在"
        if (old.isBlank()) return "old 不能为空"
        val text = f.readText()
        if (!text.contains(old)) return "没找到要替换的内容，请先 project_read 确认"
        if (new.length > 60_000) return "内容太长"
        ProjectStore.snapshot(ctx, id, path, f)
        f.writeText(text.replace(old, new))
        ProjectStore.get(ctx, id)?.let { ProjectStore.touch(ctx, it) }
        return "已替换 " + path + "，记得预览检查"
    }

    private fun projectDelete(path: String): String {
        val (ctx, id) = projectCtx() ?: return "当前不在 Vibe Coding 项目里"
        val f = ProjectStore.resolve(ctx, id, path) ?: return "路径不合法"
        if (!f.exists()) return "文件不存在"
        if (f.isFile) ProjectStore.snapshot(ctx, id, path, f)
        return if (f.deleteRecursively()) "已删除 " + path else "删除失败"
    }

    private fun memoryFile(): File? {
        val ctx = appContext ?: return null
        val dir = File(ctx.filesDir, "memory"); dir.mkdirs()
        return File(dir, "facts.txt")
    }

    private fun remember(text: String): String {
        if (text.isBlank()) return "内容为空"
        val f = memoryFile() ?: return "无上下文"
        val line = System.currentTimeMillis().toString() + "|" + text.replace("\n", " ").take(500)
        synchronized(this) { f.appendText(line + "\n") }
        return "已记住：" + text.take(80)
    }

    private fun recall(query: String): String {
        val f = memoryFile() ?: return "无上下文"
        if (!f.isFile) return "还没有记忆"
        val words = query.lowercase().split(' ', '，', ',', '。').filter { it.isNotBlank() }
        val hits = synchronized(this) {
            f.readLines().mapNotNull { line ->
                val i = line.indexOf('|'); if (i < 0) null else line.substring(i + 1)
            }.filter { text -> words.isEmpty() || words.any { text.lowercase().contains(it) } }.takeLast(8)
        }
        return hits.joinToString("\n").ifBlank { "没有找到相关记忆" }
    }

    private fun forget(query: String): String {
        val f = memoryFile() ?: return "无上下文"
        if (!f.isFile) return "还没有记忆"
        val q = query.lowercase().trim()
        if (q.isEmpty()) { f.delete(); return "已清空全部记忆" }
        val lines = synchronized(this) { f.readLines() }
        val keep = lines.filterNot { it.lowercase().contains(q) }
        f.writeText(keep.joinToString("\n") + if (keep.isEmpty()) "" else "\n")
        return "已删除 " + (lines.size - keep.size) + " 条相关记忆"
    }

    private fun vibrate(ms: Long): String {
        val ctx = appContext ?: return "无上下文"
        val v = ctx.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
        return runCatching {
            if (android.os.Build.VERSION.SDK_INT >= 26) v.vibrate(android.os.VibrationEffect.createOneShot(ms.coerceIn(50L, 1500L), android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            else @Suppress("DEPRECATION") v.vibrate(ms.coerceIn(50L, 1500L))
            "已震动"
        }.getOrElse { "震动失败：" + it.message }
    }

    private fun copyText(text: String): String {
        val ctx = appContext ?: return "无上下文"
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        cm.setPrimaryClip(android.content.ClipData.newPlainText("dsh", text))
        return "已复制 " + text.length + " 字"
    }

    private fun shareText(text: String): String {
        val ctx = appContext ?: return "无上下文"
        return runCatching {
            val i = android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
                .putExtra(android.content.Intent.EXTRA_TEXT, text)
            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(android.content.Intent.createChooser(i, "分享"))
            "已打开分享面板"
        }.getOrElse { "分享失败：" + it.message }
    }

    private fun openUrl(url: String): String {
        val ctx = appContext ?: return "无上下文"
        if (!url.startsWith("http://") && !url.startsWith("https://")) return "只支持 http/https 链接"
        return runCatching {
            val i = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
            "已打开链接"
        }.getOrElse { "打开失败：" + it.message }
    }

    private fun wifiStatus(): String {
        val ctx = appContext ?: return "无上下文"
        val wm = ctx.getSystemService(Context.WIFI_SERVICE) as android.net.wifi.WifiManager
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val sb = StringBuilder("WiFi ").append(if (wm.isWifiEnabled) "已开启" else "已关闭")
        val info = runCatching { wm.connectionInfo }.getOrNull()
        if (info != null) {
            val ssid = info.ssid?.replace("\"", "").orEmpty()
            if (ssid.isNotBlank() && ssid != "<unknown ssid>") sb.append("；SSID ").append(ssid.take(40))
            else sb.append("；SSID 不可用（需要定位权限）")
            val ip = android.text.format.Formatter.formatIpAddress(info.ipAddress)
            if (ip.isNotBlank() && ip != "0.0.0.0") sb.append("；IP ").append(ip)
            sb.append("；RSSI ").append(info.rssi).append(" dBm；速度 ").append(info.linkSpeed).append(" Mbps")
        }
        val lp = runCatching { cm.getLinkProperties(cm.activeNetwork) }.getOrNull()
        if (lp != null) {
            lp.routes?.firstOrNull { it.gateway != null }?.gateway?.let { sb.append("；网关 ").append(it.hostAddress) }
            val dns = lp.dnsServers.mapNotNull { it.hostAddress }.take(3)
            if (dns.isNotEmpty()) sb.append("；DNS ").append(dns.joinToString(","))
        }
        return sb.toString().take(1200)
    }

    private fun networkProbe(hostArg: String): String {
        val raw = hostArg.trim()
        if (raw.isBlank()) return "缺少 host"
        val host = raw.removePrefix("http://").removePrefix("https://").substringBefore("/").substringBefore(":")
        val sb = StringBuilder()
        runCatching {
            val addr = java.net.InetAddress.getByName(host)
            sb.append("DNS ").append(addr.hostAddress)
            val p = ProcessBuilder("/system/bin/ping", "-c", "2", "-W", "2", host).redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().use { it.readText() }.take(800)
            p.waitFor()
            sb.append("；ping ").append(out.lines().lastOrNull { it.contains("rtt") || it.contains("avg") }?.trim() ?: "无响应")
        }.onFailure { sb.append("；DNS/ping 失败：").append(it.message ?: "未知错误") }
        runCatching {
            val url = URL(if (raw.startsWith("http")) raw else "https://$host")
            val c = url.openConnection() as HttpURLConnection
            c.connectTimeout = 3000; c.readTimeout = 3000; c.requestMethod = "HEAD"
            sb.append("；HTTP ").append(c.responseCode)
            c.disconnect()
        }.onFailure { sb.append("；HTTP 失败：").append(it.message ?: "未知错误") }
        return sb.toString().take(1000)
    }

    private fun deviceStatus(): String {
        val ctx = appContext ?: return "无上下文"
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as android.os.BatteryManager
        val batt = ctx.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        val temp = batt?.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, 0)?.div(10f)
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val mi = android.app.ActivityManager.MemoryInfo(); am.getMemoryInfo(mi)
        val stat = android.os.StatFs(ctx.filesDir.path)
        val dm = android.content.res.Resources.getSystem().displayMetrics
        return "电量 " + bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY) + "%" +
            (if (temp != null && temp > 0) "，温度 " + temp + "℃" else "") +
            "；存储可用 " + (stat.availableBytes / 1024 / 1024) + " MB / 共 " + (stat.totalBytes / 1024 / 1024) + " MB" +
            "；内存可用 " + (mi.availMem / 1024 / 1024) + " MB / 共 " + (mi.totalMem / 1024 / 1024) + " MB" +
            "；运行 " + (android.os.SystemClock.elapsedRealtime() / 60000) + " 分钟" +
            "；屏幕 " + dm.widthPixels + "×" + dm.heightPixels
    }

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

    private fun downloadFile(url: String, requested: String): String {
        if (url.isBlank()) return "下载失败：url 为空"
        val ctx = appContext ?: return "下载失败：应用上下文未初始化"
        val name = (requested.ifBlank { url.substringAfterLast('/').substringBefore('?') })
            .replace(Regex("[\\/:*?\"<>|]"), "_").take(100).ifBlank { "download.bin" }
        val dir = File(ctx.getExternalFilesDir(null) ?: base(), "downloads")
        if (!dir.exists()) dir.mkdirs()
        val out = File(dir, name)
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20000
            readTimeout = 180000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "DSH-Lite/" + com.dshlite.BuildConfig.VERSION_NAME)
        }
        val code = conn.responseCode
        if (code !in 200..299) return "下载失败：HTTP " + code
        conn.inputStream.use { input -> out.outputStream().use { output -> input.copyTo(output) } }
        return "已下载：" + out.absolutePath + "（" + out.length() + " bytes）"
    }

    private fun installApk(path: String): String {
        val ctx = appContext ?: return "安装失败：应用上下文未初始化"
        val file = resolve(path)
        if (!file.isFile || !file.name.endsWith(".apk")) return "安装失败：不是 APK 文件"
        val uri = androidx.core.content.FileProvider.getUriForFile(ctx, ctx.packageName + ".files", file)
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
        return "已打开系统安装器；请用户在手表上确认安装 " + file.name
    }

    private fun httpFetch(url: String): String {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return "只支持 http(s)"
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 8000; c.readTimeout = 10000
        c.setRequestProperty("User-Agent", "DSH-Lite")
        return try {
            val sb = StringBuilder()
            c.inputStream.bufferedReader(Charsets.UTF_8).use { r ->
                val buf = CharArray(1024)
                while (sb.length < 2000) {
                    val n = r.read(buf)
                    if (n < 0) break
                    sb.append(buf, 0, n.coerceAtMost(2000 - sb.length))
                }
            }
            sb.toString()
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
