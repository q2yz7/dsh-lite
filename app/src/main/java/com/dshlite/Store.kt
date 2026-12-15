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
                    put("role", m.role)
                    put("content", m.content)
                    put("reasoning", m.reasoning)
                    put("time", m.time)
                    put("attachments", JSONArray().apply { m.attachments.forEach { put(it.toJson()) } })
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
                list.add(Msg(m.optString("role"), m.optString("content"), m.optString("reasoning"),
                    time = m.optLong("time", 0L), attachments = atts))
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
    val sessions = mutableStateListOf<Session>()
    var currentId by mutableStateOf("")
    /** 任何写入 +1，用于让列表页订阅到变化。 */
    var revision by mutableStateOf(0)

    /** 每个会话上次滚动到的位置（内存，重启不保留） */
    val scrollIndex = mutableMapOf<String, Int>()

    fun init(ctx: Context) {
        appCtx = ctx.applicationContext
        sp = ctx.getSharedPreferences("dshlite", Context.MODE_PRIVATE)
        sessions.clear()
        runCatching {
            val arr = JSONArray(sp.getString("sessions", "[]") ?: "[]")
            for (i in 0 until arr.length()) sessions.add(Session.fromJson(arr.optJSONObject(i) ?: continue))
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
        val arr = JSONArray()
        sessions.forEach { arr.put(it.toJson()) }
        sp.edit().putString("sessions", arr.toString()).putString("currentId", currentId).apply()
        revision++
    }

    fun current(): Session = sessions.firstOrNull { it.id == currentId } ?: sessions.first()

    /** 当前是否就是一条空的“新对话”。 */
    fun isCurrentBlank(): Boolean = sessions.firstOrNull { it.id == currentId }?.messages?.isEmpty() == true

    /** 统一的新建入口：已在空白新对话里时不再创建，调用方提示“已经在新对话中”。 */
    fun newSession(source: String = "internal"): NewSessionResult {
        if (isCurrentBlank()) {
            Logx.log("session", "new skipped (already blank) source=" + source)
            return NewSessionResult.AlreadyBlank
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
