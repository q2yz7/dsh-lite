package com.dshlite.runtime

import com.dshlite.MemoryPlugin
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dshlite.Attachment
import com.dshlite.AppVisibility
import com.dshlite.Logx
import com.dshlite.Prefs
import com.dshlite.Session
import com.dshlite.Store
import com.dshlite.StreamUiState
import com.dshlite.TaskNotifier
import com.dshlite.ToolAccess
import com.dshlite.net.AnthropicApi
import com.dshlite.net.ChatApi
import com.dshlite.net.LocalTools
import com.dshlite.net.Msg
import com.dshlite.net.ToolCall
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 运行层：一次 Agent 任务的状态机（生成、思考、工具循环、审批、停止、用量）。
 * 生命周期独立于 ChatScreen；切到设置/会话页时任务继续跑，回到对话即可看到结果。
 * 目前只支持进程内保活，进程被杀后的续跑放在下一阶段接前台服务。
 */
class ChatSessionRuntime(val sessionId: String) {
    val messages = mutableStateListOf<Msg>()
    val stream = StreamUiState()
    val activeTools = mutableStateListOf<ToolCallRecord>()
    var busy by mutableStateOf(false)
    var interrupted by mutableStateOf(false)
    var pendingApproval by mutableStateOf<PendingApproval?>(null)
    var onSpeak: ((String) -> Unit)? = null

    private var loaded = false
    private var stopped = false
    private var requestId = 0
    private var approvalDeferred: CompletableDeferred<ApprovalDecision>? = null
    private val sessionAllowed = mutableSetOf<String>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val main = Handler(Looper.getMainLooper())

    fun bind(session: Session) {
        if (loaded) return
        messages.clear()
        messages.addAll(session.messages)
        loaded = true
    }

    fun persist(session: Session) {
        session.messages.clear()
        session.messages.addAll(messages)
        Store.saveOne(session)
    }

    fun clear(session: Session) {
        messages.clear()
        persist(session)
    }

    /** 删除会话时释放运行层；若它正在生成，先停止网络/审批并释放保活通知。 */
    fun dispose() {
        val wasBusy = busy
        stopped = true
        requestId++
        if (wasBusy) {
            ChatApi.cancel()
            AnthropicApi.cancel()
            LocalTools.appContext?.let { com.dshlite.KeepAliveService.Control.stop(it) }
        }
        pendingApproval = null
        approvalDeferred?.complete(ApprovalDecision.DENY)
        approvalDeferred = null
        stream.clear()
        activeTools.clear()
        busy = false
        LocalTools.appContext?.let {
            TaskNotifier.cancelApproval(it)
            TaskNotifier.cancelResult(it, sessionId)
        }
        scope.cancel()
    }

    fun resolveApproval(decision: ApprovalDecision) {
        pendingApproval = null
        LocalTools.appContext?.let { TaskNotifier.cancelApproval(it) }
        approvalDeferred?.complete(decision)
        approvalDeferred = null
    }

    fun stop(prefs: Prefs, session: Session) {
        if (!busy) return
        stopped = true
        requestId++
        ChatApi.cancel()
        AnthropicApi.cancel()
        val partial = stream.content
        val reason = stream.reasoning
        if (partial.isNotBlank()) {
            messages.add(
                Msg(
                    "assistant", partial, reason, time = System.currentTimeMillis(),
                    toolCalls = activeTools.toList(), model = prefs.effectiveModel(),
                ),
            )
        }
        stream.clear()
        activeTools.clear()
        busy = false
        LocalTools.appContext?.let { com.dshlite.KeepAliveService.Control.stop(it) }
        LocalTools.appContext?.let { TaskNotifier.cancelApproval(it) }
        interrupted = true
        pendingApproval = null
        approvalDeferred?.complete(ApprovalDecision.DENY)
        approvalDeferred = null
        persist(session)
        Logx.log("run", "stopped session=" + sessionId)
    }

    fun send(
        prefs: Prefs,
        session: Session,
        text: String,
        visible: Boolean = true,
        attachments: List<Attachment> = emptyList(),
        hiddenPrompt: String? = null,
    ): Boolean {
        if ((text.isBlank() && attachments.isEmpty() && hiddenPrompt.isNullOrBlank()) || busy) return false
        if (ChatRuntimeManager.busyOther(sessionId)) return false
        val useModel = prefs.activeModel()
        if (useModel.isBlank()) return false

        requestId++
        val myRequest = requestId
        if (visible) {
            if (prefs.memoryPlugin) LocalTools.appContext?.let { MemoryPlugin.capture(it, text) }
            messages.add(Msg("user", text, time = System.currentTimeMillis(), attachments = attachments))
            if (session.title == "新对话") {
                session.title = (text.ifBlank { attachments.firstOrNull()?.name ?: "新对话" }).take(12)
            }
        }
        stream.clear()
        activeTools.clear()
        pendingApproval = null
        stopped = false
        interrupted = false
        busy = true
        LocalTools.appContext?.let { TaskNotifier.cancelResult(it, sessionId) }
        persist(session)

        val useTools = ToolAccess.useTools(prefs)
        Logx.log(
            "send", "model=" + useModel + " provider=" + prefs.provider + " think=" + prefs.thinkLevel +
                " tools=" + useTools + " mounted=" + ToolAccess.mountedTools(prefs).joinToString(","),
        )
        val sysLang = when (prefs.lang) {
            "zh" -> "请始终使用简体中文回答。"
            "en" -> "Always answer in English."
            else -> if (Locale.getDefault().language == "zh") "请始终使用简体中文回答。" else "Always answer in English."
        }
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm EEEE", Locale.getDefault()).format(Date())
        val timeFmt = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
        val timeRows = messages.mapIndexedNotNull { idx, m ->
            if (m.time <= 0L || (m.role != "user" && m.role != "assistant")) null
            else "#" + (idx + 1) + " " + (if (m.role == "user") "用户" else "助手") + " " + timeFmt.format(Date(m.time))
        }
        val timeNote = if (timeRows.isEmpty()) "" else
            "历史消息时间由系统提供，顺序与历史一致，可直接用于回答时间问题：" + timeRows.takeLast(120).joinToString("；") + "。"
        val sysText = listOf(
            if (prefs.webSearch && prefs.provider == "deepseek")
                "重要：本轮已开启 DeepSeek 官方联网搜索服务端工具 deepseek_web_search（不属于本地工具清单，但你可以直接调用并给出引用；界面会单独展示联网搜索过程，不并入本地工具调用）。回答自己的工具/能力时必须说明已开启联网搜索，绝不能回答“没有联网搜索”或“没有联网展示”。"
            else "",
            prefs.systemPrompt,
            "现在的时间是 " + now + "（时区 " + java.util.TimeZone.getDefault().id + "）。",
            "回答直接给结论，不要反复自我怀疑、不要复述问题、不要重复道歉。",
            "这是手表小屏：回答尽量简短；不要使用 Markdown 表格，改用短列表。",
            "App 功能事实：会话导出入口在对话页抽屉的“05 导出”，或会话列表每行点“⋯”菜单里的“导出”；聊天导出只生成 Markdown+JSON 到 Download/DSH-Lite/exports/，运行日志要在同一导出面板单独点“日志”生成 .log。没有“设置→数据管理→导出对话”，也没有“导入对话/追加合并”。你只能调用你自己的工具，不能要求用户在手表上运行 adb、pkg、pm 等命令；工具由你执行。涉及本机系统/ABI/安装能力时先调用 device_info，不要凭印象推荐安装包。",
            if (prefs.memoryPlugin) LocalTools.appContext?.let { MemoryPlugin.promptBlock(it, text) }.orEmpty() else "",
            if (useTools) "当前手机操控状态：" + (if (com.dshlite.OpsService.instance != null) "无障碍已开启" else "未开启，android_screen / android_shell 会失败") +
                "。本 App 支持可选的 Shizuku shell 通道：shizuku_shell 仅在 Shizuku 已运行且用户授权后可用；android_shell 仍只是普通 App UID 沙箱。没有 Shizuku 授权时不得使用 shizuku_shell。" else "",
            if (useTools) "可用工具（真实挂载）：" + ToolAccess.mountedTools(prefs).joinToString("、") else "",
            if (prefs.webSearch && prefs.provider == "deepseek")
                "已开启 DeepSeek 联网搜索：服务端工具 deepseek_web_search（不属于本地工具清单；可在需要最新信息时直接调用并给出引用）。实际请求模型为用户选择：" + useModel + "。"
            else "",
            timeNote,
            sysLang,
            if (useTools) LocalTools.TOOLS_SYSTEM_PROMPT else "",
        ).filter { it.isNotBlank() }.joinToString("\n")

        val toolSpecTokens = if (useTools) {
            (ToolAccess.specsOpenAi(prefs).toString().length + 1) / 2
        } else 0
        val built = ContextManager.build(prefs, messages, sysText, toolSpecTokens)
        if (built.trimmedCount > 0) {
            Logx.log("context", "trimmed=" + built.trimmedCount + " estimated=" + built.estimatedInputTokens +
                " limit=" + prefs.contextLimit)
        }
        val history = ArrayList<Msg>()
        history.add(Msg("system", sysText))
        history.addAll(built.messages)
        if (!hiddenPrompt.isNullOrBlank()) history.add(Msg("user", hiddenPrompt))

        val useAnthropic = prefs.webSearch && prefs.provider == "deepseek"
        val effort = listOf("off", "low", "high", "max")[prefs.thinkLevel.coerceIn(0, 3)]
        LocalTools.appContext?.let { com.dshlite.KeepAliveService.Control.start(it) }
        scope.launch(Dispatchers.IO) {
            val buf = StringBuilder()
            val rbuf = StringBuilder()
            val lock = Any()
            val finished = AtomicBoolean(false)
            val interval = com.dshlite.streamIntervalMs(prefs.streamIntervalMs)
            val perfStart = System.currentTimeMillis()
            var perfFirst = 0L
            var perfRetries = 0
            var perfRounds = 0
            var perfError = ""

            fun snapshots(): Pair<String, String> = synchronized(lock) { buf.toString() to rbuf.toString() }
            val ticker = object : Runnable {
                override fun run() {
                    if (finished.get() || requestId != myRequest) return
                    val (s, r) = snapshots()
                    stream.content = s
                    stream.reasoning = r
                    if (!stream.active && (s.isNotEmpty() || r.isNotEmpty())) stream.active = true
                    if (perfFirst == 0L && (s.isNotEmpty() || r.isNotEmpty())) perfFirst = System.currentTimeMillis() - perfStart
                    main.postDelayed(this, interval)
                }
            }
            main.postDelayed(ticker, interval)
            fun onDelta(delta: String) {
                if (requestId != myRequest) return
                synchronized(lock) { buf.append(delta) }
            }
            fun onReason(r: String) {
                if (requestId != myRequest) return
                synchronized(lock) { rbuf.append(r) }
            }
            suspend fun updateTool(record: ToolCallRecord) {
                if (requestId != myRequest) return
                withContext(Dispatchers.Main.immediate) {
                    if (requestId != myRequest) return@withContext
                    val idx = activeTools.indexOfFirst { it.id == record.id }
                    if (idx >= 0) activeTools[idx] = record else activeTools.add(record)
                }
            }

            var totalUsage = TokenUsage(estimated = true)
            var finalRecords: List<ToolCallRecord> = emptyList()
            var finalUsage = TokenUsage(estimated = true)
            var finalEvents: List<ProcessEvent> = emptyList()
            var failed = false
            val events = ArrayList<ProcessEvent>()
            val serverRecords = ArrayList<ToolCallRecord>()
            try {
                val wire = ArrayList<Msg>()
                wire.addAll(history)
                var round = 0
                while (round < prefs.toolMaxSteps.coerceIn(1, 10)) {
                    if (requestId != myRequest || stopped) break
                    var pending: List<ToolCall>? = null
                    var roundUsage: TokenUsage? = null
                    val roundSearchStart = serverRecords.size
                    val roundText = StringBuilder()
                    val roundReasonStart = synchronized(lock) { rbuf.length }
                    var providerData = ""
                    var attempt = 0
                    while (true) {
                        try {
                            if (useAnthropic) {
                                providerData = AnthropicApi.stream(
                                    AnthropicApi.DEFAULT_BASE, prefs.apiKey, prefs.dsToken, useModel, effort,
                                    prefs.temperature.toDouble(), prefs.topP.toDouble(), prefs.maxTokens, prefs.webSearch, wire,
                                    tools = if (useTools) ToolAccess.specsAnthropic(prefs) else null,
                                    onDelta = { d -> roundText.append(d); onDelta(d) },
                                    onReason = { r -> onReason(r) },
                                    onToolCalls = { calls -> pending = calls },
                                    onUsage = { u -> roundUsage = u },
                                    onServerToolCalls = { recs ->
                                        recs.forEach { rec ->
                                            val i0 = serverRecords.indexOfFirst { it.id == rec.id }
                                            if (i0 >= 0) serverRecords[i0] = rec else serverRecords.add(rec)
                                            main.post {
                                                if (requestId == myRequest && !finished.get()) {
                                                    val j = activeTools.indexOfFirst { it.id == rec.id }
                                                    if (j >= 0) activeTools[j] = rec else activeTools.add(rec)
                                                }
                                            }
                                        }
                                    },
                                )
                            } else {
                                ChatApi.stream(
                                    prefs.baseUrl, prefs.apiKey, prefs.dsToken, prefs.provider, useModel,
                                    prefs.temperature.toDouble(), prefs.topP.toDouble(), prefs.maxTokens,
                                    prefs.thinkLevel, false, wire,
                                    onDelta = { d -> roundText.append(d); onDelta(d) },
                                    onReason = { r -> onReason(r) },
                                    tools = if (useTools) ToolAccess.specsOpenAi(prefs) else null,
                                    onToolCalls = { calls -> pending = calls },
                                    onUsage = { u -> roundUsage = u },
                                )
                            }
                            break
                        } catch (e: java.io.IOException) {
                            val noOutput = roundText.isEmpty() && pending == null &&
                                synchronized(lock) { rbuf.length == roundReasonStart }
                            if (stopped || requestId != myRequest || attempt >= 1 || !noOutput) throw e
                            attempt++; perfRetries++
                            kotlinx.coroutines.delay(700)
                        }
                    }
                    val ru = roundUsage ?: TokenUsage.estimated(roundText.length + 200)
                    totalUsage = if (totalUsage.total == 0 && totalUsage.estimated && round == 0) {
                        ru
                    } else {
                        totalUsage.plus(ru)
                    }
                    val roundReason = synchronized(lock) {
                        val from = roundReasonStart.coerceIn(0, rbuf.length)
                        rbuf.substring(from)
                    }
                    if (roundReason.isNotBlank()) {
                        events.add(ProcessEvent("think-" + myRequest + "-" + round, "thinking", round, text = roundReason))
                    }
                    for (si in roundSearchStart until serverRecords.size) {
                        val rec = serverRecords[si]
                        if (events.none { it.kind == "search" && it.call?.id == rec.id }) {
                            events.add(ProcessEvent("search-" + rec.id, "search", round, call = rec))
                        }
                    }
                    val calls = pending
                    if (calls.isNullOrEmpty() || stopped) break
                    val arr = org.json.JSONArray()
                    calls.forEach { c ->
                        arr.put(org.json.JSONObject().apply {
                            put("id", c.id)
                            put("type", "function")
                            put("function", org.json.JSONObject().apply {
                                put("name", c.name)
                                put("arguments", c.arguments.ifBlank { "{}" })
                            })
                        })
                    }
                    wire.add(Msg("assistant", roundText.toString(), reasoning = roundReason,
                        toolCallsJson = arr.toString(), providerData = providerData))
                    calls.forEach { c ->
                        val risk = ToolAccess.riskOf(c.name)
                        var policy = ToolAccess.policy(prefs, c.name)
                        if (c.name in sessionAllowed) policy = "allow"
                        var rec = ToolCallRecord(
                            id = c.id, name = c.name, arguments = c.arguments, risk = risk,
                            policy = policy, startedAt = System.currentTimeMillis(),
                            status = if (policy == "ask") "awaiting" else "running",
                        )
                        updateTool(rec)
                        var result: String
                        if (policy == "off") {
                            result = "该组工具已关闭：" + LocalTools.GROUP_OF[c.name]
                            rec = rec.copy(status = "off", result = result)
                        } else if (policy == "deny") {
                            result = "已被工具权限禁用：" + c.name
                            rec = rec.copy(status = "denied", result = result)
                        } else {
                            var decision = ApprovalDecision.ONCE
                            if (policy == "ask") {
                                val d = CompletableDeferred<ApprovalDecision>()
                                withContext(Dispatchers.Main.immediate) {
                                    approvalDeferred = d
                                    pendingApproval = PendingApproval(c, rec, policy, risk)
                                    if (!AppVisibility.isForeground) {
                                        LocalTools.appContext?.let { ctx ->
                                            TaskNotifier.approval(ctx, sessionId, session.title, c.name)
                                        }
                                    }
                                }
                                decision = d.await()
                                LocalTools.appContext?.let { TaskNotifier.cancelApproval(it) }
                            }
                            result = when (decision) {
                                ApprovalDecision.DENY -> "用户拒绝执行：" + c.name
                                ApprovalDecision.ONCE -> LocalTools.execute(c)
                                ApprovalDecision.SESSION -> {
                                    sessionAllowed.add(c.name)
                                    LocalTools.execute(c)
                                }
                                ApprovalDecision.ALWAYS -> {
                                    withContext(Dispatchers.Main.immediate) { prefs.setToolPolicy(c.name, "allow") }
                                    LocalTools.execute(c)
                                }
                            }
                            val ok = decision != ApprovalDecision.DENY &&
                                !result.startsWith("工具执行失败") && !result.startsWith("执行失败") &&
                                !result.startsWith("手机操控未开启")
                            rec = rec.copy(
                                status = if (decision == ApprovalDecision.DENY) "denied" else if (ok) "success" else "failed",
                                result = result,
                                durationMs = System.currentTimeMillis() - rec.startedAt,
                            )
                        }
                        updateTool(rec)
                        events.add(ProcessEvent("tool-" + c.id, "tool", round, call = rec))
                        Logx.log("tool", c.name + " [" + policy + "] -> " + result.take(80))
                        wire.add(Msg("tool", result, toolCallId = c.id))
                        synchronized(lock) { rbuf.append("\n调用工具：").append(c.name) }
                    }
                    round++
                    perfRounds++
                }
                finalRecords = withContext(Dispatchers.Main.immediate) { activeTools.toList() }
                    .filter { it.name != "deepseek_web_search" && it.name != "deepseek_read_url" }.distinctBy { it.id }
                finalEvents = events.toList()
                finalUsage = totalUsage
            } catch (e: Exception) {
                failed = true
                perfError = (e.message ?: e.javaClass.simpleName).take(120)
                finalUsage = totalUsage
                finalRecords = withContext(Dispatchers.Main.immediate) { activeTools.toList() }
                    .filter { it.name != "deepseek_web_search" && it.name != "deepseek_read_url" }.distinctBy { it.id }
                finalEvents = events.toList()
                main.post {
                    if (requestId == myRequest && !stopped) {
                        val rawErr = e.message ?: "未知错误"
                        val err = friendlyError(rawErr)
                        Logx.log("error", rawErr)
                        messages.add(
                            Msg(
                                "assistant", err, time = System.currentTimeMillis(),
                                toolCalls = finalRecords, events = finalEvents, model = useModel,
                            ),
                        )
                    }
                }
            } finally {
                finished.set(true)
                PerfMonitor.last = PerfMonitor.Snapshot(
                    totalMs = System.currentTimeMillis() - perfStart,
                    firstTokenMs = perfFirst,
                    rounds = perfRounds,
                    toolCount = finalRecords.size,
                    toolMs = finalRecords.sumOf { it.durationMs },
                    retries = perfRetries,
                    inputTokens = finalUsage.input,
                    outputTokens = finalUsage.output,
                    contextEstimate = built.estimatedInputTokens,
                    trimmed = built.trimmedCount,
                    model = useModel,
                    provider = prefs.provider,
                    error = perfError,
                )
                val (snap, rs) = snapshots()
                main.post {
                    if (requestId != myRequest) return@post
                    if (!stopped && !failed && (snap.isNotBlank() || finalRecords.isNotEmpty() || finalEvents.isNotEmpty())) {
                        messages.add(
                            Msg(
                                "assistant", snap, rs, time = System.currentTimeMillis(),
                                toolCalls = finalRecords, events = finalEvents, usage = finalUsage, model = useModel,
                            ),
                        )
                        if (prefs.readAloud) onSpeak?.invoke(snap)
                    }
                    stream.clear()
                    activeTools.clear()
                    busy = false
                    LocalTools.appContext?.let { com.dshlite.KeepAliveService.Control.stop(it) }
                    LocalTools.appContext?.let { ctx ->
                        if (!AppVisibility.isForeground) {
                            val hasOutput = snap.isNotBlank() || finalRecords.isNotEmpty() || finalEvents.isNotEmpty()
                            val ok = !failed && hasOutput
                            val detail = if (ok) "" else if (failed) friendlyError(perfError) else "没有返回内容"
                            TaskNotifier.result(ctx, sessionId, session.title, ok, detail)
                        }
                    }
                    if (!stopped) persist(session)
                    Logx.log("done", "chars=" + snap.length + " reason=" + rs.length +
                        " tokens=" + finalUsage.total + (if (finalUsage.estimated) "(est)" else ""))
                }
            }
        }
        return true
    }

    private fun friendlyError(raw: String): String {
        val r = raw.trim()
        return when {
            r.contains("HTTP 401") -> "认证失败：接口密钥无效或未填写，或账号登录已过期。到设置→模型里填密钥或登录账号。"
            r.contains("HTTP 402") || r.contains("HTTP 429") -> "额度不足或请求过于频繁，检查余额或稍后再试。"
            r.contains("HTTP 400") -> "请求被拒绝（HTTP 400）：" + r.take(160)
            else -> "出错了：" + r.take(200)
        }
    }
}

object ChatRuntimeManager {
    private val runtimes = HashMap<String, ChatSessionRuntime>()

    fun get(sessionId: String): ChatSessionRuntime = runtimes.getOrPut(sessionId) { ChatSessionRuntime(sessionId) }

    fun busyOther(sessionId: String): Boolean = runtimes.values.any { it.sessionId != sessionId && it.busy }

    fun remove(sessionId: String) {
        runtimes.remove(sessionId)?.dispose()
    }
}
