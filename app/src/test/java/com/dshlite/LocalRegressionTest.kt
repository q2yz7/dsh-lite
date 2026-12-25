package com.dshlite

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import com.dshlite.net.LocalTools
import com.dshlite.net.Msg
import com.dshlite.runtime.ToolCallRecord
import com.dshlite.ui.MdBlock
import com.dshlite.ui.parseMdBlocks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w186dp-h215dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LocalRegressionTest {
    @get:Rule val rule = createComposeRule()

    @Test fun markdownTableNeverShowsRawPipes() {
        val blocks = parseMdBlocks("|工具|作用|\n|---|---|\n|calc|计算|\n|wifi_status|读取 WiFi|")
        val table = blocks.filterIsInstance<MdBlock.TableBlock>().single()
        assertEquals(listOf("工具", "作用"), table.headers)
        assertEquals(2, table.rows.size)
        assertEquals("calc", table.rows[0][0])
        assertFalse(table.rows.flatten().any { it.contains("|") || it.contains("---") })
    }

    @Test fun sessionExportIncludesDebugDetails() {
        val s = Session("export-test", "导出测试", listOf(
            Msg("user", "问题", time = 1L),
            Msg("assistant", "答案", reasoning = "推理过程", time = 2L,
                toolCalls = listOf(ToolCallRecord("t1", "calc", "{\"expr\":\"1+1\"}", "2", "success", "read", "allow", 1L, 20L))),
        ))
        val md = Exporter.toMarkdown(s, "deepseek-flash")
        assertTrue("Markdown 应包含思考", md.contains("### 思考"))
        assertTrue("Markdown 应包含工具调用", md.contains("calc") && md.contains("1+1"))
        assertTrue("Markdown 应包含时间", md.contains("1970-01-01") || md.contains("1970"))
        val json = Exporter.toDebugJson(s, "deepseek-flash", null)
        assertTrue("JSON 应包含思考", json.contains("\"reasoning\"") && json.contains("推理过程"))
        assertTrue("JSON 应包含工具调用", json.contains("\"toolCalls\"") && json.contains("calc"))
        assertTrue("JSON 应包含 App 元数据", json.contains("\"appVersion\""))
    }

    @Test fun processEventsPreserveOrder() {
        val t = ToolCallRecord("t1", "calc", "{}", "2", "success")
        val msg = Msg("assistant", "done", events = listOf(
            com.dshlite.runtime.ProcessEvent("e1", "thinking", 0, "first"),
            com.dshlite.runtime.ProcessEvent("e2", "search", 0, call = ToolCallRecord("s1", "deepseek_web_search", "{}")),
            com.dshlite.runtime.ProcessEvent("e3", "tool", 0, call = t),
            com.dshlite.runtime.ProcessEvent("e4", "thinking", 1, "second"),
        ))
        val round = Session.fromJson(Session("x", "x", listOf(msg)).toJson())
        val events = round.messages.single().events
        assertEquals(listOf("thinking", "search", "tool", "thinking"), events.map { it.kind })
        val md = Exporter.toMarkdown(round, "m")
        assertTrue(md.indexOf("first") < md.indexOf("联网搜索") && md.indexOf("联网搜索") < md.indexOf("运行"))
    }

    @Test fun webSearchDoesNotForceFlash() {
        val prefs = Prefs(ApplicationProvider.getApplicationContext())
        prefs.provider = "deepseek"
        prefs.model = "deepseek-v4-pro"
        prefs.webSearch = true
        assertEquals("deepseek-v4-pro", prefs.activeModel())
    }

    @Test fun chatExportDoesNotWriteLogFile() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val s = Session("export-split", "导出拆分", listOf(Msg("user", "hi", time = 1L)))
        val paths = Exporter.saveAll(ctx, s, "m", null)
        assertEquals(2, paths.size)
        assertTrue(paths.none { it.endsWith(".log") })
        assertTrue(paths.any { it.endsWith(".md") } && paths.any { it.endsWith(".json") })
    }

    @Test fun shizukuFailsWithoutAuthorization() {
        val result = ShizukuBridge.shell("id")
        assertTrue("未授权 Shizuku 必须失败", result.contains("未授权") || result.contains("失败"))
    }

    @Test fun contextLimitIsOneMillion() {
        val prefs = Prefs(ApplicationProvider.getApplicationContext())
        assertEquals(1_000_000, prefs.contextLimit)
    }

    @Test fun blankConversationIsDiscardedWhenSwitchingAway() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        Store.init(context)
        Store.current().messages.add(com.dshlite.net.Msg("user", "hi"))
        Store.save()
        val oldId = Store.currentId
        assertEquals(Store.NewSessionResult.Created, Store.newSession("test"))
        assertTrue("应处于空白新对话", Store.isCurrentBlank())
        val blankId = Store.currentId
        Store.openSession(oldId)
        assertTrue("切走后空白占位应被丢弃", Store.sessions.none { it.id == blankId })
    }

    @Test fun memoryIsPluginNotTool() {
        assertFalse(LocalTools.GROUP_OF.containsKey("remember"))
        assertFalse(LocalTools.GROUP_OF.containsKey("recall"))
        assertFalse(LocalTools.GROUP_OF.containsKey("forget"))
        assertFalse(LocalTools.GROUP_LABELS.containsKey("mem"))
    }

    @Test fun projectToolsDoNotLeakIntoNormalChat() {
        val prefs = Prefs(ApplicationProvider.getApplicationContext()).apply {
            localTools = true
            toolGroups = "info,read,write,project"
        }
        ProjectStore.activeId = null
        val normal = ToolAccess.effectiveGroups(prefs)
        assertFalse("project" in normal)
        assertTrue("read" in normal)
        // 项目入口已移除：即使残留 activeId，project 工具组也不能重新挂载。
        ProjectStore.activeId = "test-project"
        val project = ToolAccess.effectiveGroups(prefs)
        assertFalse("project" in project)
        assertTrue("read" in project)
        assertTrue("write" in project)
        ProjectStore.activeId = null
    }

    @Test fun segmentedButtonsFitAtWatchWidth() {
        rule.setContent { SegRow(listOf("ask" to "逐次确认", "auto" to "全自动", "deny" to "全部禁止"), "ask") {} }
        val root = rule.onRoot().fetchSemanticsNode().boundsInRoot
        val last = rule.onNodeWithText("全部禁止").fetchSemanticsNode().boundsInRoot
        assertTrue("分段按钮越界 right=" + last.right + " root=" + root.right, last.right <= root.right + 1f)
    }

    @Test fun pageTitleDoesNotOverlapBackButton() {
        rule.setContent { PageScaffold("设置", onBack = {}) { } }
        val back = rule.onNodeWithTag(Tags.BACK).fetchSemanticsNode().boundsInRoot
        val title = rule.onNodeWithText("设置").fetchSemanticsNode().boundsInRoot
        assertTrue("标题被返回键压住 title.left=" + title.left + " back.right=" + back.right,
            title.left >= back.right - 1f)
    }

    @Test fun shizukuProviderIsExportedToAvoidStartupCrash() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val info = ctx.packageManager.getProviderInfo(
            android.content.ComponentName(ctx, rikka.shizuku.ShizukuProvider::class.java), 0,
        )
        assertTrue("ShizukuProvider 必须 exported=true，否则 attachInfo 抛异常导致启动崩溃", info.exported)
        assertEquals("android.permission.INTERACT_ACROSS_USERS_FULL", info.readPermission)
        // 模拟系统在进程启动时调用 attachInfo，防止以后又把它改回 false。
        rikka.shizuku.ShizukuProvider().attachInfo(ctx, info)
    }

    @Test fun shizukuOutputDrainsBothStreamsWithoutDeadlock() {
        val p = ProcessBuilder("sh", "-c", "yes x | head -c 200000 >&2; echo done").start()
        val start = System.currentTimeMillis()
        val out = ShizukuBridge.collectOutput(p, 5000, 200)
        val elapsed = System.currentTimeMillis() - start
        assertTrue("输出应被截断", out.length <= 200)
        assertTrue("大量 stderr 不应让读取互相等待，elapsed=$elapsed", elapsed < 4000)
        assertEquals(0, p.exitValue())
    }

    @Test fun shizukuOutputTimeoutKillsProcess() {
        val p = ProcessBuilder("sh", "-c", "exec sleep 30").start()
        val start = System.currentTimeMillis()
        val out = ShizukuBridge.collectOutput(p, 300, 200)
        val elapsed = System.currentTimeMillis() - start
        assertTrue("超时应明确返回", out.contains("超时"))
        assertTrue("超时不应阻塞过久，elapsed=$elapsed", elapsed < 3000)
        assertTrue("超时后进程应被终止", p.waitFor(2, TimeUnit.SECONDS))
    }
}
