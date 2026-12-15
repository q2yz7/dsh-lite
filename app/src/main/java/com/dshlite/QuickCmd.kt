package com.dshlite

/** 输入框快捷指令；返回 null 表示按普通消息发送。 */
object QuickCmd {
    sealed class Cmd {
        object New : Cmd()
        object Clear : Cmd()
        object Export : Cmd()
        data class Model(val name: String) : Cmd()
        data class Think(val level: Int) : Cmd()
        object Unknown : Cmd()
    }

    fun parse(raw: String): Cmd? {
        val t = raw.trim()
        if (!t.startsWith("/")) return null
        val parts = t.split(Regex("\\s+"))
        return when (parts[0].lowercase()) {
            "/new" -> Cmd.New
            "/clear" -> Cmd.Clear
            "/export" -> Cmd.Export
            "/model" -> Cmd.Model(
                when (parts.getOrNull(1)?.lowercase()) {
                    "flash", "f" -> "deepseek-flash"
                    "pro", "v4", "p" -> "deepseek-v4-pro"
                    else -> parts.getOrNull(1).orEmpty()
                }
            )
            "/think" -> Cmd.Think(parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 3) ?: 0)
            else -> Cmd.Unknown
        }
    }
}
