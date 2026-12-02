package com.dshlite

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dshlite.net.Msg
import org.json.JSONArray
import org.json.JSONObject

class Session(val id: String, title: String, msgs: List<Msg>) {
    var title by mutableStateOf(title)
    val messages = mutableStateListOf<Msg>().also { it.addAll(msgs) }
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("messages", JSONArray().apply {
            messages.forEach { m ->
                put(JSONObject().apply {
                    put("role", m.role)
                    put("content", m.content)
                    put("reasoning", m.reasoning)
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
                list.add(Msg(m.optString("role"), m.optString("content"), m.optString("reasoning")))
            }
            return Session(o.optString("id"), o.optString("title"), list)
        }
    }
}

/** 会话与设置的本地存储（SharedPreferences，无额外依赖）。 */
object Store {
    private lateinit var sp: android.content.SharedPreferences
    val sessions = mutableStateListOf<Session>()
    var currentId by mutableStateOf("")
    /** 任何写入 +1，用于让列表页订阅到变化。 */
    var revision by mutableStateOf(0)

    /** 每个会话上次滚动到的位置（内存，重启不保留） */
    val scrollIndex = mutableMapOf<String, Int>()

    fun init(ctx: Context) {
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

    fun newSession(): Session {
        val s = Session(java.util.UUID.randomUUID().toString(), "新对话", emptyList())
        sessions.add(0, s)
        currentId = s.id
        save()
        return s
    }

    fun delete(id: String) {
        sessions.removeAll { it.id == id }
        if (sessions.isEmpty()) newSession()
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
