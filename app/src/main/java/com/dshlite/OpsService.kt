package com.dshlite

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * 无障碍服务：让模型读屏、点击、滑动、按返回键，并跑 Android shell 命令。
 * 只有用户在 设置 → 可用工具 打开开关、并在系统里授权后才可用；每个动作都写运行日志。
 */
class OpsService : AccessibilityService() {

    override fun onServiceConnected() {
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun screenText(limit: Int = 1200): String {
        val root = rootInActiveWindow ?: return "读不到当前界面（服务未授权或界面受限）"
        val sb = StringBuilder()
        collect(root, sb, 0)
        return sb.toString().take(limit).ifBlank { "（界面上没有可读文字）" }
    }

    private fun collect(n: AccessibilityNodeInfo, sb: StringBuilder, depth: Int) {
        if (depth > 12 || sb.length > 1400) return
        val label = (n.text?.toString()?.trim().orEmpty().ifBlank { n.contentDescription?.toString()?.trim().orEmpty() })
        if (label.isNotBlank()) {
            val r = Rect()
            n.getBoundsInScreen(r)
            sb.append(label.take(40)).append(" @").append((r.left + r.right) / 2).append(',')
                .append((r.top + r.bottom) / 2).append('\n')
        }
        for (i in 0 until n.childCount) n.getChild(i)?.let { collect(it, sb, depth + 1) }
    }

    fun tapText(text: String): String {
        val root = rootInActiveWindow ?: return "读不到界面"
        val node = find(root, text) ?: return "没找到「" + text + "」"
        if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return "已点击「" + text + "」"
        val r = Rect()
        node.getBoundsInScreen(r)
        return tap(((r.left + r.right) / 2).toFloat(), ((r.top + r.bottom) / 2).toFloat())
    }

    private fun find(n: AccessibilityNodeInfo, text: String): AccessibilityNodeInfo? {
        val label = n.text?.toString().orEmpty().ifBlank { n.contentDescription?.toString().orEmpty() }
        if (label.contains(text, true) && n.isClickable) return n
        for (i in 0 until n.childCount) {
            val hit = n.getChild(i)?.let { find(it, text) }
            if (hit != null) return hit
        }
        return if (label.contains(text, true)) n else null
    }

    fun tap(x: Float, y: Float): String {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 60)).build()
        return if (dispatchGesture(gesture, null, null)) "已点击 (" + x.toInt() + "," + y.toInt() + ")" else "点击失败"
    }

    fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, ms: Long): String {
        val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        val d = GestureDescription.StrokeDescription(path, 0, ms.coerceIn(120, 1200))
        val gesture = GestureDescription.Builder().addStroke(d).build()
        return if (dispatchGesture(gesture, null, null)) "已滑动" else "滑动失败"
    }

    fun key(name: String): String {
        val action = when (name.lowercase()) {
            "back" -> GLOBAL_ACTION_BACK
            "home" -> GLOBAL_ACTION_HOME
            "recents" -> GLOBAL_ACTION_RECENTS
            "notifications" -> GLOBAL_ACTION_NOTIFICATIONS
            else -> return "不支持的按键：" + name
        }
        return if (performGlobalAction(action)) "已按 " + name else "按键失败"
    }

    fun shell(cmd: String, timeoutMs: Long = 4000): String {
        if (cmd.isBlank()) return "命令为空"
        return runCatching {
            val p = ProcessBuilder("/system/bin/sh", "-c", cmd).redirectErrorStream(true).start()
            val out = StringBuilder()
            val reader = Thread {
                runCatching {
                    p.inputStream.bufferedReader().use { r ->
                        val buf = CharArray(1024)
                        while (synchronized(out) { out.length } < 1600) {
                            val n = r.read(buf)
                            if (n < 0) break
                            synchronized(out) {
                                val room = 1600 - out.length
                                if (room > 0) out.append(buf, 0, minOf(n, room))
                            }
                        }
                    }
                }
            }
            reader.isDaemon = true
            reader.start()
            val finished = p.waitFor(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)
            if (!finished) {
                p.destroy()
                runCatching { p.waitFor(300, java.util.concurrent.TimeUnit.MILLISECONDS) }
                if (p.isAlive) runCatching { p.destroyForcibly() }
                reader.join(200)
                val partial = synchronized(out) { out.toString() }
                return@runCatching "命令超时（" + timeoutMs + "ms），已终止" + if (partial.isNotBlank()) "：\n" + partial.take(800) else ""
            }
            reader.join(300)
            synchronized(out) { out.toString() }.take(1500).ifBlank { "（无输出）" }
        }.getOrElse { "执行失败：" + (it.message ?: it.javaClass.simpleName) }
    }

    companion object {
        @Volatile
        var instance: OpsService? = null
            private set

        val ready: Boolean get() = instance != null
    }
}
