package com.dshlite.net

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ToolCall(val id: String, val name: String, val arguments: String)

object LocalTools {
    const val TOOLS_SYSTEM_PROMPT =
        "你可以使用本地工具：get_current_time（当前时间）、calc（四则运算）、device_info（设备信息）。" +
        "需要精确时间或计算时调用工具；一次只调用必要的一个。"

    fun specsOpenAi(): JSONArray = JSONArray().apply {
        put(fn("get_current_time", "获取当前日期和时间（含时区）", emptyProps()))
        put(fn("calc", "计算四则运算表达式，支持 + - * / % 和括号", props("expr")))
        put(fn("device_info", "获取当前设备型号、Android 版本、屏幕尺寸", emptyProps()))
    }

    private fun emptyProps(): JSONObject = JSONObject().apply {
        put("type", "object")
        put("properties", JSONObject())
    }

    private fun props(name: String): JSONObject = JSONObject().apply {
        put("type", "object")
        put("properties", JSONObject().apply {
            put(name, JSONObject().apply { put("type", "string") })
        })
        put("required", JSONArray().apply { put(name) })
    }

    private fun fn(name: String, desc: String, params: JSONObject): JSONObject = JSONObject().apply {
        put("type", "function")
        put("function", JSONObject().apply {
            put("name", name)
            put("description", desc)
            put("parameters", params)
        })
    }

    fun execute(call: ToolCall): String = runCatching {
        when (call.name) {
            "get_current_time" -> {
                val f = SimpleDateFormat("yyyy-MM-dd HH:mm:ss EEEE", Locale.getDefault())
                f.timeZone = TimeZone.getDefault()
                f.format(Date())
            }
            "calc" -> {
                val args = JSONObject(call.arguments.ifBlank { "{}" })
                Calc.eval(args.optString("expr"))
            }
            "device_info" -> {
                val dm = android.content.res.Resources.getSystem().displayMetrics
                "机型：" + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL +
                    "；Android " + android.os.Build.VERSION.RELEASE + "（API " + android.os.Build.VERSION.SDK_INT + "）" +
                    "；屏幕 " + dm.widthPixels + "×" + dm.heightPixels + " px"
            }
            else -> "未知工具：" + call.name
        }
    }.getOrElse { "工具执行失败：" + (it.message ?: "未知错误") }.take(400).ifBlank { "（空结果）" }
}
