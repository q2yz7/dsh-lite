package com.dshlite

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.dshlite.ui.Paper
import com.dshlite.ui.Blue
import com.dshlite.ui.Card
import com.dshlite.ui.DangerColor
import com.dshlite.ui.Dim
import com.dshlite.ui.Ink
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/** 手表上的 Vibe Coding 项目：每个项目一个文件夹 + 一段独立对话。 */
object ProjectStore {
    data class Project(val id: String, var name: String, var sessionId: String, var updatedAt: Long)

    var activeId: String? = null
    private const val FILE = "projects.json"
    private val items = ArrayList<Project>()
    private var loaded = false

    fun ensure(ctx: Context) {
        if (loaded) return
        loaded = true
        val f = File(ctx.filesDir, FILE)
        if (!f.isFile) return
        runCatching {
            val arr = JSONArray(f.readText())
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                items.add(Project(o.optString("id"), o.optString("name", "新项目"), o.optString("sessionId"), o.optLong("updatedAt")))
            }
        }.onFailure { Logx.log("project", "load failed: " + it.message) }
    }

    fun save(ctx: Context) {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id); put("name", p.name); put("sessionId", p.sessionId); put("updatedAt", p.updatedAt)
            })
        }
        runCatching { File(ctx.filesDir, FILE).writeText(arr.toString()) }
    }

    fun all(ctx: Context): List<Project> { ensure(ctx); return items.sortedByDescending { it.updatedAt } }
    fun get(ctx: Context, id: String): Project? { ensure(ctx); return items.firstOrNull { it.id == id } }

    fun isProjectSession(ctx: Context, sessionId: String): Boolean {
        ensure(ctx)
        return items.any { it.sessionId == sessionId }
    }

    fun projectDir(ctx: Context, id: String): File = File(ctx.filesDir, "projects/$id")

    fun create(ctx: Context, baseName: String = "手表小应用"): Project {
        ensure(ctx)
        val n = items.count { it.name.startsWith(baseName) } + 1
        val p = Project(UUID.randomUUID().toString(), baseName + (if (n > 1) " $n" else ""), "", System.currentTimeMillis())
        val dir = projectDir(ctx, p.id); dir.mkdirs()
        File(dir, "index.html").writeText(STARTER)
        ensureSession(ctx, p)
        items.add(0, p)
        save(ctx)
        return p
    }

    fun ensureSession(ctx: Context, p: Project) {
        if (p.sessionId.isBlank() || Store.sessions.none { it.id == p.sessionId }) {
            p.sessionId = Store.createNamedSession(p.name)
            save(ctx)
        }
    }

    fun open(ctx: Context, id: String): Boolean {
        val p = get(ctx, id) ?: return false
        ensureSession(ctx, p)
        activeId = id
        Store.currentId = p.sessionId
        Store.save()
        p.updatedAt = System.currentTimeMillis(); save(ctx)
        return true
    }

    fun touch(ctx: Context, p: Project) { p.updatedAt = System.currentTimeMillis(); save(ctx) }

    fun delete(ctx: Context, id: String) {
        val sid = items.firstOrNull { it.id == id }?.sessionId.orEmpty()
        items.removeAll { it.id == id }
        projectDir(ctx, id).deleteRecursively()
        if (activeId == id) activeId = null
        if (sid.isNotBlank() && Store.sessions.any { it.id == sid }) Store.delete(sid)
        save(ctx)
    }

    fun resolve(ctx: Context, id: String, rel: String): File? {
        val root = projectDir(ctx, id).canonicalFile
        val clean = rel.replace('\\', '/').trim().trimStart('/')
        if (clean.isBlank() || clean.split('/').any { it == ".." }) return null
        val f = File(root, clean).canonicalFile
        return if (f.path == root.path || f.path.startsWith(root.path + File.separator)) f else null
    }

    /** 写入/替换/删除前把旧文件放进 .history，最多保留 20 份。 */
    fun snapshot(ctx: Context, id: String, rel: String, file: File) {
        if (!file.isFile) return
        val h = File(projectDir(ctx, id), ".history"); h.mkdirs()
        val safe = rel.replace('/', '_').replace('\\', '_')
        file.copyTo(File(h, safe + "." + System.currentTimeMillis()), overwrite = true)
        h.listFiles()?.sortedByDescending { it.lastModified() }?.drop(20)?.forEach { runCatching { it.delete() } }
    }

    fun export(ctx: Context, id: String): String {
        val p = get(ctx, id) ?: return "项目不存在"
        val src = projectDir(ctx, id)
        val safeName = p.name.replace('/', '_').replace(' ', '_')
        val root = File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "exports/$safeName")
        root.deleteRecursively(); root.mkdirs()
        src.copyRecursively(root, overwrite = true)
        return root.absolutePath
    }

    private val STARTER = """<!doctype html>
<html lang="zh-CN"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1">
<style>
*{box-sizing:border-box} html,body{margin:0;min-height:100%;background:#0f0f0f;color:#ebebeb;font-family:-apple-system,sans-serif}
body{min-height:100vh;display:flex;align-items:center;justify-content:center;padding:18px;text-align:center}
h1{font-size:20px;line-height:1.3;margin:0 0 8px} p{font-size:12px;color:#8e8e93;line-height:1.6;margin:0}
</style></head>
<body><div><h1>手表小应用</h1><p>打开 AI 对话，告诉我想做什么<br>我会直接改这个项目</p></div></body></html>"""
}

@Composable
private fun VibeTop(title: String, onBack: () -> Unit, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(38.dp).clickable { onBack() }, contentAlignment = Alignment.Center) {
            Text("‹", fontSize = 28.sp, color = Ink)
        }
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(action, fontSize = 12.sp, color = Blue, modifier = Modifier.clickable { onAction() }.padding(8.dp))
        }
    }
}

@Composable
internal fun ProjectsScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    var pendingDelete by remember { mutableStateOf<ProjectStore.Project?>(null) }
    val projects = remember(tick) { ProjectStore.all(ctx) }
    val fmt = remember { SimpleDateFormat("MM-dd HH:mm", Locale.US) }
    Column(Modifier.fillMaxSize().background(Paper)) {
        VibeTop("项目", onBack, "＋", {
            val p = ProjectStore.create(ctx)
            if (ProjectStore.open(ctx, p.id)) onOpen(p.id)
        })
        if (projects.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("还没有作品", fontSize = 16.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("做个小工具、小游戏或手表页面", fontSize = 12.sp, color = Dim)
                    Spacer(Modifier.height(4.dp))
                    Text("比如：番茄钟、计算器、骰子", fontSize = 11.sp, color = Dim)
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier.height(40.dp).background(Blue, RoundedCornerShape(14.dp))
                            .clickable {
                                val p = ProjectStore.create(ctx)
                                if (ProjectStore.open(ctx, p.id)) onOpen(p.id)
                            }.padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("新建作品", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium) }
                }
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(projects, key = { it.id }) { p ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 54.dp).background(Card, RoundedCornerShape(16.dp))
                            .clickable {
                                if (ProjectStore.open(ctx, p.id)) onOpen(p.id)
                            }.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontSize = 14.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Text(fmt.format(Date(p.updatedAt)), fontSize = 10.sp, color = Dim)
                        }
                        Text("删除", fontSize = 11.sp, color = DangerColor,
                            modifier = Modifier.clickable { pendingDelete = p }.padding(8.dp))
                    }
                }
            }
        }
        if (projects.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(42.dp).background(Blue, RoundedCornerShape(16.dp))
                        .clickable {
                            val p = ProjectStore.create(ctx)
                            if (ProjectStore.open(ctx, p.id)) onOpen(p.id)
                        },
                    contentAlignment = Alignment.Center,
                ) { Text("新建作品", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium) }
            }
        }
    }
    pendingDelete?.let { p ->
        AppDialog(
            onDismiss = { pendingDelete = null },
            title = "删除项目？",
            text = "「" + p.name + "」的文件会被删除，不可恢复。",
        ) { close, cancel ->
            MiniAction("取消", Dim) { cancel() }
            MiniAction("删除", DangerColor) {
                close {
                    ProjectStore.delete(ctx, p.id)
                    pendingDelete = null
                    tick++
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun ProjectPreview(projectId: String, onClose: () -> Unit, onFix: (String) -> Unit) {
    val ctx = LocalContext.current
    val project = remember(projectId) { ProjectStore.ensure(ctx); ProjectStore.get(ctx, projectId) }
    var reload by remember { mutableIntStateOf(0) }
    var errors by remember { mutableStateOf(listOf<String>()) }
    Column(Modifier.fillMaxSize().background(Paper)) {
        VibeTop(project?.name ?: "预览", onClose, "刷新", { reload++ })
        if (project == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("项目不存在", color = Dim, fontSize = 12.sp)
            }
        } else {
            val entry = File(ProjectStore.projectDir(ctx, projectId), "index.html")
            if (!entry.isFile) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("还没有 index.html\n让 AI 写一个吧", color = Dim, fontSize = 12.sp)
                }
            } else {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { c ->
                        WebView(c).apply {
                            setBackgroundColor(0xFF0F0F0F.toInt())
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.allowFileAccess = true
                            settings.loadWithOverviewMode = false
                            settings.useWideViewPort = false
                            webViewClient = object : WebViewClient() {
                                override fun onReceivedError(v: WebView?, req: android.webkit.WebResourceRequest?, e: android.webkit.WebResourceError?) {
                                    super.onReceivedError(v, req, e)
                                    errors = (errors + (e?.description?.toString() ?: "加载失败").take(160)).takeLast(6)
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onConsoleMessage(m: android.webkit.ConsoleMessage?): Boolean {
                                    if (m != null && m.messageLevel() == android.webkit.ConsoleMessage.MessageLevel.ERROR) {
                                        errors = (errors + (m.message() ?: "JS 报错").take(160)).takeLast(6)
                                    }
                                    return true
                                }
                            }
                            tag = 0
                            loadUrl("file://" + entry.absolutePath)
                        }
                    },
                    update = { wv ->
                        val want = reload
                        if (wv.tag != want) { wv.tag = want; wv.reload() }
                    },
                )
                }
            }
        }
        if (errors.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().background(Color(0xFF3A1F23)).padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("预览有错误", fontSize = 11.sp, color = Color(0xFFFFB4B4), modifier = Modifier.weight(1f))
                Text("让 AI 修复", fontSize = 11.sp, color = Color(0xFFFFD0D0),
                    modifier = Modifier.clickable { onFix(errors.takeLast(3).joinToString("\n")) }.padding(6.dp))
            }
        }
    }
    DisposableEffect(projectId) { onDispose { } }
}
