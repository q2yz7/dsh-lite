package com.dshlite

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dshlite.net.Msg
import org.json.JSONArray
import org.json.JSONObject

class Session(val id: String, title: String, msgs: List<Msg>, pinned: Boolean = false) {
    var title by mutableStateOf(title)
    var pinned by mutableStateOf(pinned)
    val messages = mutableStateListOf<Msg>().also { it.addAll(msgs) }
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("pinned", pinned)
        put("messages", JSONArray().apply {
            messages.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("role", m.role)
                    put("content", m.content)
                    put("reasoning", m.reasoning)
                    put("time", m.time)
                    put("attachments", JSONArray().apply { m.attachments.forEach { put(it.toJson()) } })
                    put("model", m.model)
                    m.usage?.let { put("usage", it.toJson()) }
                    put("toolCalls", JSONArray().apply { m.toolCalls.forEach { put(it.toJson()) } })
                    put("events", JSONArray().apply { m.events.forEach { put(it.toJson()) } })
                })
            }
        })
    }

    companion object {
        fun fromJson(o: JSONObject): Session {
            val list = ArrayList<Msg>()
            val arr = o.optJSONArray("messages")
            if (arr != null) for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i) ?: continue
                val atts = ArrayList<Attachment>()
                val aa = m.optJSONArray("attachments")
                if (aa != null) for (j in 0 until aa.length()) {
                    aa.optJSONObject(j)?.let { atts.add(Attachment.fromJson(it)) }
                }
                val tools = ArrayList<com.dshlite.runtime.ToolCallRecord>()
                val ta = m.optJSONArray("toolCalls")
                if (ta != null) for (j in 0 until ta.length()) {
                    ta.optJSONObject(j)?.let { tools.add(com.dshlite.runtime.ToolCallRecord.fromJson(it)) }
                }
                val events = ArrayList<com.dshlite.runtime.ProcessEvent>()
                val ea = m.optJSONArray("events")
                if (ea != null) for (j in 0 until ea.length()) ea.optJSONObject(j)?.let { events.add(com.dshlite.runtime.ProcessEvent.fromJson(it)) }
                val usage = m.optJSONObject("usage")?.let { com.dshlite.runtime.TokenUsage.fromJson(it) }
                list.add(Msg(m.optString("role"), m.optString("content"), m.optString("reasoning"),
                    id = m.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    time = m.optLong("time", 0L), attachments = atts,
                    model = m.optString("model"), toolCalls = tools, events = events, usage = usage))
            }
            return Session(o.optString("id"), o.optString("title"), list, o.optBoolean("pinned", false))
        }
    }
}

/** 会话与设置的本地存储（SharedPreferences，无额外依赖）。 */
object Store {
    enum class NewSessionResult { Created, AlreadyBlank }

    private lateinit var sp: android.content.SharedPreferences
    private lateinit var appCtx: android.content.Context
    private var db: com.dshlite.data.SessionDb? = null
    private var dbLoadFailed = false
    val sessions = mutableStateListOf<Session>()
    var currentId by mutableStateOf("")
    /** 任何写入 +1，用于让列表页订阅到变化。 */
    var revision by mutableStateOf(0)

    /** 每个会话上次滚动到的位置（内存，重启不保留） */
    val scrollIndex = mutableMapOf<String, Int>()

    fun init(ctx: Context) {
        appCtx = ctx.applicationContext
        runCatching { db?.close() }
        db = com.dshlite.data.SessionDb(ctx)
        sp = ctx.getSharedPreferences("dshlite", Context.MODE_PRIVATE)
        sessions.clear()
        val loaded = runCatching { db?.loadAllJson().orEmpty() }
        dbLoadFailed = loaded.isFailure
        if (dbLoadFailed) Logx.log("store", "session DB load failed; keep old DB untouched")
        val stored = loaded.getOrDefault(emptyList())
        if (stored.isNotEmpty()) {
            stored.forEach { json ->
                runCatching { sessions.add(Session.fromJson(JSONObject(json))) }
            }
        } else {
            // 一次性从旧版 SharedPreferences 的 sessions 大 JSON 迁移。
            runCatching {
                val arr = JSONArray(sp.getString("sessions", "[]") ?: "[]")
                for (i in 0 until arr.length()) sessions.add(Session.fromJson(arr.optJSONObject(i) ?: continue))
            }
            if (sessions.isNotEmpty() && !dbLoadFailed) {
                save()
                sp.edit().remove("sessions").apply()
            }
        }
        currentId = sp.getString("currentId", "") ?: ""
        if (sessions.isEmpty()) {
            val s = Session("s" + System.currentTimeMillis(), "新对话", mutableListOf())
            sessions.add(s)
            currentId = s.id
        }
        if (sessions.none { it.id == currentId }) currentId = sessions.first().id
    }

    fun save() {
        if (dbLoadFailed) {
            // 读库失败时宁可本轮不落盘，也不能用空列表覆盖旧数据。
            sp.edit().putString("currentId", currentId).apply()
            revision++
            return
        }
        val rows = sessions.map { it.id to it.toJson().toString() }
        runCatching { db?.replaceAll(rows) }
        sp.edit().putString("currentId", currentId).remove("sessions").apply()
        revision++
    }

    /** 生成过程中只改当前会话：避免每轮都把所有会话重新序列化并整库重写。 */
    fun saveOne(session: Session) {
        if (dbLoadFailed) {
            sp.edit().putString("currentId", currentId).apply()
            revision++
            return
        }
        runCatching { db?.upsert(session.id, session.toJson().toString()) }
        sp.edit().putString("currentId", currentId).apply()
        revision++
    }

    fun current(): Session = sessions.firstOrNull { it.id == currentId } ?: sessions.first()

    /** 当前是否就是一条空的“新对话”。 */
    fun isCurrentBlank(): Boolean = sessions.firstOrNull { it.id == currentId }?.let { it.title == "新对话" && it.messages.isEmpty() } == true

    /** 切换会话；离开空白“新对话”时丢弃它，避免列表留下占位。 */
    fun openSession(id: String) {
        if (id == currentId) return
        val cur = sessions.firstOrNull { it.id == currentId }
        if (cur != null && cur.title == "新对话" && cur.messages.isEmpty() && sessions.size > 1) {
            sessions.removeAll { it.id == cur.id }
        }
        if (sessions.none { it.id == id }) return
        currentId = id
        save()
    }

    /** 统一的新建入口：已在空白新对话里时不再创建，调用方提示“已经在新对话中”。 */
    fun newSession(source: String = "internal"): NewSessionResult {
        if (isCurrentBlank()) {
            Logx.log("session", "new skipped (already blank) source=" + source)
            return NewSessionResult.AlreadyBlank
        }
        // 不在空白对话里时，优先复用已有的空白对话（兼容旧数据），并把多余的空白占位清掉。
        val blanks = sessions.filter { it.id != currentId && it.messages.isEmpty() && it.title == "新对话" }
        if (blanks.isNotEmpty()) {
            val keep = blanks.first()
            if (blanks.size > 1) { sessions.removeAll { blanks.drop(1).any { b -> b.id == it.id } } }
            currentId = keep.id
            save()
            Logx.log("session", "new reused existing blank source=" + source)
            return NewSessionResult.Created
        }
        createSession(source)
        return NewSessionResult.Created
    }

    private fun createSession(source: String): Session {
        val s = Session(java.util.UUID.randomUUID().toString(), "新对话", emptyList())
        sessions.add(0, s)
        currentId = s.id
        save()
        Logx.log("session", "new source=" + source)
        return s
    }

    fun rename(id: String, title: String) {
        sessions.firstOrNull { it.id == id }?.let { it.title = title.take(20); save() }
    }

    fun togglePin(id: String) {
        sessions.firstOrNull { it.id == id }?.let { it.pinned = !it.pinned; save() }
    }

    /** 置顶优先，其余保持原顺序。 */
    fun ordered(): List<Session> = sessions.sortedByDescending { it.pinned }

    fun delete(id: String) {
        com.dshlite.runtime.ChatRuntimeManager.remove(id)
        sessions.removeAll { it.id == id }
        runCatching { AttachmentStore.deleteSession(appCtx, id) }
        if (sessions.isEmpty()) createSession("delete-last")
        if (sessions.none { it.id == currentId }) currentId = sessions.first().id
        save()
    }

    fun touch(s: Session, firstUserText: String) {
        if (s.title == "新对话" && firstUserText.isNotBlank()) {
            s.title = firstUserText.take(12)
        }
        save()
    }
}
