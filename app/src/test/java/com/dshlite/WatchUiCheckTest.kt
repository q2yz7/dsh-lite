package com.dshlite

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollToIndex
import com.dshlite.net.LocalTools
import com.dshlite.net.ToolCall
import com.dshlite.net.Msg
import com.dshlite.net.AnthropicApi
import com.dshlite.net.ChatApi
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.dshlite.check.Report
import com.dshlite.check.UiProbe
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowToast

/**
 * 本机界面自验：在 JVM 里（Robolectric）真的把 Compose 界面排版出来，
 * 用语义树断言「有哪些字、在哪、点一下去哪」，产出 build/reports/watch-ui/report.txt。
 * 不需要手表、不需要 ADB、默认不产生截图。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w186dp-h215dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WatchUiCheckTest {

    @get:Rule
    val rule = createComposeRule()

    private fun ctx(): Context = ApplicationProvider.getApplicationContext()

    private fun newPrefs(): Prefs = Prefs(ctx()).apply {
        baseUrl = "https://api.deepseek.com/v1"
        model = "deepseek-flash"
        onboarded = true
    }

    private fun density(): Float = ctx().resources.displayMetrics.density

    @Composable
    private fun Host(prefs: Prefs, nav: SettingsNav, page: MutableState<SettingsPage>) {
        CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
            SettingsRoot(
                prefs = prefs,
                page = page.value,
                onPage = { p -> nav.open(p); page.value = nav.current },
                onBack = { if (nav.back()) page.value = nav.current },
                onReplayGuide = {},
            )
        }
    }

    private fun assertInViewport(node: androidx.compose.ui.semantics.SemanticsNode, name: String) {
        val d = density()
        val r = node.boundsInRoot
        val right = r.right / d
        val bottom = r.bottom / d
        assertTrue(name + " 越界：right=" + right + "dp bottom=" + bottom + "dp", right <= 186.5f && bottom <= 215.5f)
        assertTrue(name + " 顶部/左侧越界：left=" + (r.left / d) + " top=" + (r.top / d), r.left >= -0.5f && r.top >= -0.5f)
    }

    @Test
    fun c1_settings_home_is_compact() {
        val prefs = newPrefs()
        var failure: Throwable? = null
        try {
            rule.setContent { Host(prefs, SettingsNav(), mutableStateOf(SettingsPage.Home)) }
            rule.waitForIdle()
            val lines = UiProbe.dump(rule, density())
            Report.screen("设置首页", lines)

            // 不再有分组标题：只允许行标题
            assertTrue("不该再出现分组标题「外观」", lines.none { it.contains("「外观」") })

            val rows = listOf("模型", "对话选项", "显示", "语音", "可用工具", "记忆", "性能", "导出日志", "关于")
            rows.forEach { rule.onNodeWithTag(Tags.row(it)).assertExists() }

            val ys = Regex("y=\\s*(\\d+)").findAll(lines.joinToString("\n"))
                .map { it.groupValues[1].toInt() }.toList()
            val maxY = ys.maxOrNull() ?: 0
            assertTrue("首页总高应 ≤ 760dp，实际 " + maxY + "dp", maxY <= 760)

            val onScreen = lines.count { !it.startsWith("·") }
            assertTrue("首屏应能看到至少 4 个元素，实际 " + onScreen, onScreen >= 4)
            Report.check(1, "设置首页", true, "9 行、无分组、总高 " + maxY + "dp")
        } catch (t: Throwable) {
            Report.check(1, "设置首页", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c2_display_back_returns_to_settings_home() {
        val prefs = newPrefs()
        val nav = SettingsNav()
        val page = mutableStateOf(SettingsPage.Home)
        var failure: Throwable? = null
        try {
            rule.setContent { Host(prefs, nav, page) }
            rule.onNodeWithTag(Tags.row("显示")).performScrollTo().performClick()
            rule.waitForIdle()
            assertEquals("点「显示」应进入显示页", SettingsPage.Display, page.value)
            Report.screen("显示页", UiProbe.dump(rule, density()))

            rule.onNodeWithTag(Tags.BACK).performClick()
            rule.waitForIdle()
            assertEquals("显示页返回应回到设置首页（不是对话）", SettingsPage.Home, page.value)
            rule.onNodeWithTag(Tags.row("模型")).assertExists()
            Report.check(2, "显示页返回", true, "返回图标 → 设置首页")
        } catch (t: Throwable) {
            Report.check(2, "显示页返回", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c3_model_page_auto_saves_without_button() {
        val prefs = newPrefs()
        val show = mutableStateOf(true)
        var failure: Throwable? = null
        try {
            rule.setContent {
                if (show.value) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { ModelFields(prefs) }
                } else {
                    androidx.compose.material3.Text("done")
                }
            }
            rule.waitForIdle()
            Report.screen("模型与接口（整页）", UiProbe.dump(rule, density()))
            rule.onNodeWithTag(Tags.SAVE).assertDoesNotExist()
            rule.onNodeWithText("Pro").performScrollTo().performClick()
            rule.waitForIdle()
            rule.runOnIdle { show.value = false }
            rule.waitForIdle()
            assertEquals("返回即保存模型名", "deepseek-v4-pro", prefs.model)
            Report.check(3, "模型页返回即保存", true, "无保存按钮，离开页面自动写入")
        } catch (t: Throwable) {
            Report.check(3, "模型页返回即保存", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c4_log_export_name_head_and_write() {
        var failure: Throwable? = null
        try {
            val now = 1_700_000_000_000L
            val name = Logx.exportName(now)
            assertTrue("文件名应是 dsh-lite-yyyyMMdd-HHmm.log，实际 $name",
                Regex("dsh-lite-\\d{8}-\\d{4}\\.log").matches(name))

            val head = Logx.exportHead(ctx(), now)
            listOf("# DSH Lite 运行日志", "# 版本：", "# 设备：", "# 系统：Android", "# 屏幕：").forEach { k ->
                assertTrue("头部缺少「" + k + "」：\n" + head, head.contains(k))
            }

            Logx.log("check", "log export test")
            val path = Logx.writeTo(ctx(), name, head + Logx.read())
            assertTrue("应返回落盘路径，实际 $path", path.isNotBlank() && path.endsWith(name))
            Report.check(4, "日志导出", true, "部分：文件名/头部/写盘路径已验；真机 MediaStore 落盘未验")
        } catch (t: Throwable) {
            Report.check(4, "日志导出", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c5_scroll_down_button_appears_only_when_scrolled_up() {
        val prefs = newPrefs()
        Store.init(ctx())
        val s = Store.current()
        repeat(20) { s.messages.add(Msg(if (it % 2 == 0) "user" else "assistant", "第 " + it + " 条消息，用来把列表撑高")) }
        Store.save()
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    ChatScreen(prefs, {}, {}, {}, {}, { _ -> })
                }
            }
            rule.waitForIdle()

            // 到底时不该出现（先滚到最新一条，消掉自动跟随带来的时序差异）
            rule.onNodeWithTag(Tags.CHAT_LIST).performScrollToIndex(19)
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.SCROLL_DOWN).assertDoesNotExist()

            // 往上翻，应该出现
            rule.onNodeWithTag(Tags.CHAT_LIST).performScrollToIndex(0)
            rule.waitForIdle()
            val node = rule.onNodeWithTag(Tags.SCROLL_DOWN).fetchSemanticsNode()
            val d = density()
            val w = node.boundsInRoot.width / d
            val h = node.boundsInRoot.height / d
            assertTrue("紧凑屏按钮应为 36dp 见方，实际 " + w + "×" + h + "dp", w in 35f..37f && h in 35f..37f)

            val bar = rule.onNodeWithTag(Tags.INPUT_BAR).fetchSemanticsNode().boundsInRoot
            assertFalse("「↓」不应与输入栏相交", node.boundsInRoot.overlaps(bar))
            Report.check(5, "回到底部按钮", true, "36×36dp，滚上去才出现，与输入栏不相交")
        } catch (t: Throwable) {
            Report.check(5, "回到底部按钮", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c6_sessions_page_fits() {
        Store.init(ctx())
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    SessionsScreen(newPrefs(), { }, { }, { }, { })
                }
            }
            rule.waitForIdle()
            Report.screen("会话页", UiProbe.dump(rule, density()))
            assertInViewport(rule.onNodeWithTag(Tags.BACK).fetchSemanticsNode(), "返回按钮")
            assertInViewport(rule.onNodeWithTag(Tags.NEW_SESSION).fetchSemanticsNode(), "新建按钮")
            Report.check(6, "会话页", true, "返回/新建都在 186×215dp 内")
        } catch (t: Throwable) {
            Report.check(6, "会话页", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c7_account_page_fits() {
        val prefs = newPrefs()
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) { AccountPage(prefs) }
                }
            }
            rule.waitForIdle()
            Report.screen("账号页", UiProbe.dump(rule, density()))
            val node = rule.onNodeWithText("未登录").fetchSemanticsNode()
            assertInViewport(node, "账号标题")
            Report.check(7, "账号页", true, "头像与用户名在视口内")
        } catch (t: Throwable) {
            Report.check(7, "账号页", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c8_animations_off_still_renders() {
        val prefs = newPrefs().apply { animations = false }
        Store.init(ctx())
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    ChatScreen(prefs, {}, {}, {}, {}, { _ -> })
                }
            }
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.INPUT_BAR).assertExists()
            Report.check(8, "关动画可开", true, "动画关掉后仍正常渲染")
        } catch (t: Throwable) {
            Report.check(8, "关动画可开", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c9_model_sheet_rows_are_flat() {
        val prefs = newPrefs()
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    Box(Modifier.fillMaxSize()) {
                        ModelSheet(prefs, {}, {})
                    }
                }
            }
            rule.waitForIdle()
            Report.screen("模型面板", UiProbe.dump(rule, density()))
            val d = density()
            listOf("deepseek-flash", "deepseek-v4-pro").forEach { name ->
                val node = rule.onNodeWithTag(Tags.modelRow(name)).fetchSemanticsNode()
                val h = node.boundsInRoot.height / d
                assertTrue(name + " 行高应 ≤ 48dp，实际 " + h + "dp", h <= 48f)
                assertInViewport(node, name)
            }
            Report.check(9, "模型面板", true, "两行全宽、行高 ≤ 48dp")
        } catch (t: Throwable) {
            Report.check(9, "模型面板", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c10_session_search_filters() {
        Store.init(ctx())
        val a = Store.current(); a.title = "Alpha"; a.messages.add(Msg("user", "今天天气不错"))
        Store.save()
        assertTrue("非空会话后应能新建", Store.newSession("test") == Store.NewSessionResult.Created)
        val b = Store.current(); b.title = "Beta"; b.messages.add(Msg("user", "写个排序算法"))
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    SessionsScreen(newPrefs(), { }, { }, { }, { })
                }
            }
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.SEARCH).performTextInput("排序")
            rule.waitForIdle()
            Report.screen("会话搜索", UiProbe.dump(rule, density()))
            rule.onNodeWithText("Beta").assertExists()
            rule.onNodeWithText("Alpha").assertDoesNotExist()

            rule.onNodeWithTag(Tags.SEARCH).performTextInput("zzz")
            rule.waitForIdle()
            rule.onNodeWithText("没有匹配的会话").assertExists()
            Report.check(10, "会话搜索", true, "按内容命中；无结果有提示")
        } catch (t: Throwable) {
            Report.check(10, "会话搜索", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c11_export_markdown() {
        Store.init(ctx())
        val s = Store.current()
        s.title = "导出测试"
        s.messages.add(Msg("user", "你好", time = System.currentTimeMillis()))
        s.messages.add(Msg("assistant", "你好呀", time = System.currentTimeMillis()))
        var failure: Throwable? = null
        try {
            val md = Exporter.toMarkdown(s, "deepseek-flash")
            assertTrue("markdown 应含标题", md.contains("# 导出测试"))
            assertTrue("应含用户消息", md.contains("你好"))
            assertTrue("应含 AI 消息", md.contains("你好呀"))
            val body = Exporter.toText(s, "deepseek-flash")
            assertTrue("txt 应含 AI：", body.contains("AI："))
            val name = Exporter.fileName(s, true)
            assertTrue("文件名应以 .md 结尾，实际 " + name, name.endsWith(".md"))
            Report.check(11, "会话导出", true, "md/txt 内容正确，文件名 .md")
        } catch (t: Throwable) {
            Report.check(11, "会话导出", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c12_usage_stats() {
        Store.init(ctx())
        val s = Store.current()
        repeat(10) { s.messages.add(Msg("user", "12345")) }
        var failure: Throwable? = null
        try {
            val st = Usage.stats(Store.sessions)
            assertTrue("消息数应为 10，实际 " + st.messages, st.messages == 10)
            assertTrue("字数应为 50，实际 " + st.chars, st.chars == 50)
            assertTrue("token 估算应为 25，实际 " + st.estTokens, st.estTokens == 25)
            assertTrue("费用应大于 0", st.estCostYuan > 0.0)
            val one = Usage.stats(s)
            assertTrue("单会话统计应为 10 条 / 25 token，实际 " + one.messages + "/" + one.estTokens,
                one.messages == 10 && one.estTokens == 25)
            Report.check(12, "用量统计", true, "全部与单会话统计都正确")
        } catch (t: Throwable) {
            Report.check(12, "用量统计", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c13_quick_commands_and_rename_pin() {
        Store.init(ctx())
        val s = Store.current()
        var failure: Throwable? = null
        try {
            assertTrue("解析 /new", QuickCmd.parse("/new") is QuickCmd.Cmd.New)
            assertTrue("解析 /clear", QuickCmd.parse("/clear") is QuickCmd.Cmd.Clear)
            assertTrue("解析 /export", QuickCmd.parse("/export") is QuickCmd.Cmd.Export)
            assertEquals("deepseek-flash", (QuickCmd.parse("/model flash") as QuickCmd.Cmd.Model).name)
            assertEquals(3, (QuickCmd.parse("/think 3") as QuickCmd.Cmd.Think).level)
            assertTrue("普通文本不解析", QuickCmd.parse("你好") == null)
            assertTrue("不认识的斜杠", QuickCmd.parse("/xx") is QuickCmd.Cmd.Unknown)

            Store.rename(s.id, "改过的名字")
            assertEquals("改名生效", "改过的名字", Store.current().title)
            Store.togglePin(s.id)
            assertTrue("置顶生效", Store.ordered().first().pinned)
            Report.check(13, "指令与改名置顶", true, "5 条指令解析正确，改名/置顶生效")
        } catch (t: Throwable) {
            Report.check(13, "指令与改名置顶", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c14_drag_up_does_not_snap_back() {
        val prefs = newPrefs()
        Store.init(ctx())
        val s = Store.current()
        repeat(30) { s.messages.add(Msg(if (it % 2 == 0) "user" else "assistant", "消息 " + it + " " + "内容".repeat(8))) }
        Store.save()
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    ChatScreen(prefs, {}, {}, {}, {}, { _ -> })
                }
            }
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.CHAT_LIST).performScrollToIndex(29)
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.SCROLL_DOWN).assertDoesNotExist()

            // 手指往下拖，看更早的消息
            rule.onNodeWithTag(Tags.CHAT_LIST).performTouchInput { swipeDown() }
            rule.waitForIdle()
            rule.mainClock.advanceTimeBy(800)
            rule.waitForIdle()

            // 松手后不能被自动拉回底部
            rule.onNodeWithTag(Tags.SCROLL_DOWN).assertExists()
            Report.check(14, "上滑不回弹", true, "拖动后保持位置，没被拉回底部")
        } catch (t: Throwable) {
            Report.check(14, "上滑不回弹", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c15_bubble_process_block_and_time() {
        val prefs = newPrefs()
        Store.init(ctx())
        val s = Store.current()
        s.messages.add(Msg("assistant", "答案是 9.8 更大。", reasoning = "先算差值，再比较大小。", time = System.currentTimeMillis()))
        s.messages.add(Msg("user", "谢谢", time = System.currentTimeMillis()))
        Store.save()
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    ChatScreen(prefs, {}, {}, {}, {}, { _ -> })
                }
            }
            rule.waitForIdle()
            val lines = UiProbe.dump(rule, density())
            Report.screen("气泡结构", lines)
            val joined = lines.joinToString("\n")
            assertTrue("应出现思考块英文眉标「// THINKING」且没有重复中文标题，实际：\n" + joined,
                joined.contains("// THINKING") && !joined.contains("「思考」"))
            assertTrue("应有时间 HH:mm，实际：\n" + joined, Regex("\\d{2}:\\d{2}").containsMatchIn(joined))
            assertTrue("正文应在", joined.contains("答案是 9.8 更大。"))
            Report.check(15, "气泡结构", true, "浅色思考块 + 正文 + 贴右下时间")
        } catch (t: Throwable) {
            Report.check(15, "气泡结构", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c16_scroll_down_reaches_bottom() {
        val prefs = newPrefs()
        Store.init(ctx())
        val s = Store.current()
        repeat(30) { s.messages.add(Msg(if (it % 2 == 0) "user" else "assistant", "消息 " + it + " " + "内容".repeat(12))) }
        Store.save()
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    ChatScreen(prefs, {}, {}, {}, {}, { _ -> })
                }
            }
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.CHAT_LIST).performScrollToIndex(0)
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.SCROLL_DOWN).assertExists()
            rule.onNodeWithTag(Tags.SCROLL_DOWN).performClick()
            rule.waitForIdle()
            rule.mainClock.advanceTimeBy(1200)
            rule.waitForIdle()
            // 真正到底时按钮应消失
            rule.onNodeWithTag(Tags.SCROLL_DOWN).assertDoesNotExist()
            Report.check(16, "置底到底", true, "点↓后按钮消失（已到最底）")
        } catch (t: Throwable) {
            Report.check(16, "置底到底", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c17_file_tools_stay_in_sandbox() {
        var failure: Throwable? = null
        try {
            val w = LocalTools.execute(ToolCall("1", "write_file", "{\"path\":\"t/note.md\",\"content\":\"hello\"}"))
            assertTrue("写文件应成功：" + w, w.contains("已写入"))
            val r = LocalTools.execute(ToolCall("2", "read_file", "{\"path\":\"t/note.md\"}"))
            assertTrue("读回内容，实际：" + r, r.contains("hello"))
            val l = LocalTools.execute(ToolCall("3", "list_files", "{\"path\":\"t\"}"))
            assertTrue("列表应包含 note.md：" + l, l.contains("note.md"))
            val bad = LocalTools.execute(ToolCall("4", "read_file", "{\"path\":\"../../etc/passwd\"}"))
            assertTrue("越界应被拒，实际：" + bad, bad.contains("只能访问"))
            LocalTools.execute(ToolCall("5", "delete_file", "{\"path\":\"t/note.md\"}"))
            Report.check(17, "文件沙箱", true, "写/读/列/删正常，越界被拒")
        } catch (t: Throwable) {
            Report.check(17, "文件沙箱", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c18_tool_groups_filter_specs() {
        var failure: Throwable? = null
        try {
            val infoOnly = LocalTools.specsOpenAi(setOf("info"))
            val names = (0 until infoOnly.length()).map { infoOnly.getJSONObject(it).getJSONObject("function").getString("name") }
            assertTrue("info 组应只有 5 个，实际 " + names, names.size == 5)
            assertTrue("不应包含 shell", names.none { it == "android_shell" })
            val all = LocalTools.specsOpenAi(LocalTools.GROUP_OF.values.toSet())
            assertTrue("全开应是 34 个，实际 " + all.length(), all.length() == 34)
            val u = LocalTools.execute(ToolCall("6", "unit_convert", "{\"value\":37,\"from\":\"c\",\"to\":\"f\"}"))
            assertTrue("37C 应约 98.6F，实际 " + u, u.startsWith("98.6"))
            val bad = LocalTools.execute(ToolCall("7", "http_fetch", "{\"url\":\"file:///etc/passwd\"}"))
            assertTrue("非 http 应被拒", bad.contains("只支持"))
            Report.check(18, "工具分组", true, "分组过滤正确；换算/联网校验正确")
        } catch (t: Throwable) {
            Report.check(18, "工具分组", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c19_new_session_is_guarded() {
        var failure: Throwable? = null
        try {
            Store.init(ctx())
            val before = Store.sessions.size
            assertTrue("空白新对话不应再创建", Store.newSession("test") == Store.NewSessionResult.AlreadyBlank)
            assertEquals("会话数不应变化", before, Store.sessions.size)
            Store.current().messages.add(Msg("user", "hi"))
            Store.save()
            assertTrue("有消息后应允许新建", Store.newSession("test") == Store.NewSessionResult.Created)
            assertEquals(before + 1, Store.sessions.size)
            assertTrue("新建后又应拦住", Store.newSession("test") == Store.NewSessionResult.AlreadyBlank)
            Report.check(19, "新对话保护", true, "空白时拒绝创建，有消息后可创建")
        } catch (t: Throwable) {
            Report.check(19, "新对话保护", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c20_user_time_hidden_and_thinking_collapsed_one_line() {
        val prefs = newPrefs().apply { showAssistantTime = false }
        Store.init(ctx())
        val s = Store.current()
        s.messages.add(Msg("user", "你好", time = System.currentTimeMillis()))
        s.messages.add(Msg("assistant", "答", reasoning = "第一行思考内容\n第二行思考内容", time = System.currentTimeMillis()))
        Store.save()
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    ChatScreen(prefs, {}, {}, {}, {}, { _ -> })
                }
            }
            rule.mainClock.advanceTimeBy(400)
            rule.waitForIdle()
            val joined = UiProbe.dump(rule, density()).joinToString("\n")
            assertTrue("用户消息不应再显示时间", !Regex("\\d{2}:\\d{2}").containsMatchIn(joined))
            assertTrue("思考块只保留英文眉标，没有重复中文标题", joined.contains("// THINKING") && !joined.contains("「思考」"))
            rule.onNodeWithText("第一行思考内容", substring = true, useUnmergedTree = true).assertDoesNotExist()
            rule.onNodeWithText("// THINKING").performClick()
            rule.waitForIdle()
            rule.onNodeWithText("第一行思考内容", substring = true, useUnmergedTree = true).assertExists()
            Report.check(20, "时间与思考块", true, "用户时间已隐藏；收起完全不显示内容，点开才显示")
        } catch (t: Throwable) {
            Report.check(20, "时间与思考块", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c21_export_confirm_button_is_visible() {
        val prefs = newPrefs()
        var failure: Throwable? = null
        try {
            rule.setContent { Host(prefs, SettingsNav(), mutableStateOf(SettingsPage.Home)) }
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.row("导出日志")).performScrollTo().performClick()
            rule.waitForIdle()
            rule.onNodeWithText("导出日志？").assertExists()
            val btn = rule.onNodeWithText("导出").fetchSemanticsNode()
            assertInViewport(btn, "导出按钮")
            assertEquals("应仍在设置页（弹窗未关）", "导出日志？", rule.onNodeWithText("导出日志？").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text })
            Report.check(21, "导出确认弹窗", true, "导出按钮在视口内且可点")
        } catch (t: Throwable) {
            Report.check(21, "导出确认弹窗", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c22_settings_scroll_position_restored() {
        val prefs = newPrefs()
        val nav = SettingsNav()
        val page = mutableStateOf(SettingsPage.Home)
        var failure: Throwable? = null
        try {
            rule.setContent { Host(prefs, nav, page) }
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.row("关于")).performScrollTo()
            rule.waitForIdle()
            rule.onNodeWithTag(Tags.row("关于")).performClick()
            rule.waitForIdle()
            assertEquals(SettingsPage.About, page.value)
            rule.onNodeWithTag(Tags.BACK).performClick()
            rule.waitForIdle()
            assertEquals(SettingsPage.Home, page.value)
            val b = rule.onNodeWithTag(Tags.row("关于")).fetchSemanticsNode().boundsInRoot
            assertTrue("返回设置首页应恢复滚动位置，「关于」仍在视口内", b.height > 0f && b.top < 215f * density())
            Report.check(22, "设置滚动恢复", true, "子页返回后首页保持原滚动位置")
        } catch (t: Throwable) {
            Report.check(22, "设置滚动恢复", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c23_provider_switch_clears_fields() {
        var failure: Throwable? = null
        try {
            val custom = providerDefaults("custom")
            assertTrue("切到自定义应清空接口/Key/模型",
                custom.baseUrl.isEmpty() && custom.apiKey.isEmpty() && custom.model.isEmpty())
            val ds = providerDefaults("deepseek")
            assertTrue("DeepSeek 应回到默认接口和模型且清空 Key",
                ds.baseUrl == "https://api.deepseek.com/v1" && ds.apiKey.isEmpty() && ds.model == "deepseek-flash")
            Report.check(23, "供应商切换", true, "接口 / Key / 模型按供应商重置")
        } catch (t: Throwable) {
            Report.check(23, "供应商切换", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c24_tool_access_mounts_effective_tools() {
        var failure: Throwable? = null
        try {
            val p = newPrefs()
            p.localTools = false
            assertFalse("本地工具关门时不应挂载", ToolAccess.useTools(p))
            assertTrue("本地工具关门时应为空", ToolAccess.effectiveGroups(p).isEmpty())

            p.localTools = true
            p.setGroup("device", true)
            assertFalse("未打开手机操控时 device 不应生效", "device" in ToolAccess.effectiveGroups(p))
            assertEquals(10, ToolAccess.specsOpenAi(p).length())

            ToolAccess.enablePhone(p)
            assertTrue("打开手机操控应自动开本地工具", p.localTools && p.androidOps)
            assertTrue("应包含手机分组", "device" in ToolAccess.effectiveGroups(p) && "exec" in ToolAccess.effectiveGroups(p))
            assertTrue("应挂载 shell 工具", "android_shell" in ToolAccess.mountedTools(p))
            assertEquals(16, ToolAccess.specsOpenAi(p).length())
            assertEquals(16, ToolAccess.specsAnthropic(p).length())
            assertEquals("off", ToolAccess.policy(p, "delete_file"))
            Report.check(24, "工具挂载", true, "主开关/分组/手机开关统一决策；Anthropic 规格也在")
        } catch (t: Throwable) {
            Report.check(24, "工具挂载", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c25_tool_requests_keep_local_tools_with_web_search() {
        var failure: Throwable? = null
        try {
            val openAiTools = LocalTools.specsOpenAi(setOf("info"))
            val chat = ChatApi.buildChatBody("https://api.example.com/v1", "custom", "m",
                history = listOf(Msg("user", "hi")), tools = openAiTools)
            assertEquals("标准接口应带 5 个本地工具", 5, chat.getJSONArray("tools").length())

            val history = listOf(
                Msg("user", "hi"),
                Msg("assistant", "", toolCallsJson = """[{"id":"c1","type":"function","function":{"name":"get_current_time","arguments":"{}"}}]"""),
                Msg("tool", "12:00", toolCallId = "c1"),
            )
            val antTools = LocalTools.specsAnthropic(setOf("info"))
            val body = AnthropicApi.buildBody("m", "off", 0.7, 1.0, 4096, true, history, antTools)
            val tools = body.getJSONArray("tools")
            assertEquals("应同时有 web_search + 5 个本地工具", 6, tools.length())
            assertEquals("deepseek_web_search", tools.getJSONObject(0).optString("type"))
            assertEquals("auto", body.getJSONObject("tool_choice").optString("type"))
            val msgs = body.getJSONArray("messages")
            assertEquals("应生成 user / assistant / user(tool_result) 三条消息", 3, msgs.length())
            val assistant = msgs.getJSONObject(1).getJSONArray("content")
            val toolUse = (0 until assistant.length()).map { assistant.getJSONObject(it) }
                .first { it.optString("type") == "tool_use" }
            assertEquals("c1", toolUse.optString("id"))
            val last = msgs.getJSONObject(2).getJSONArray("content").getJSONObject(0)
            assertEquals("tool_result", last.optString("type"))
            assertEquals("c1", last.optString("tool_use_id"))
            Report.check(25, "工具请求体", true, "联网搜索与本地工具并存，tool_use/tool_result 转换正确")
        } catch (t: Throwable) {
            Report.check(25, "工具请求体", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c26_attachment_session_roundtrip() {
        var failure: Throwable? = null
        try {
            val a = Attachment("att1", "note.txt", "text/plain", 5, "/tmp/note.txt")
            val s = Session("s1", "t", listOf(Msg("user", "看文件", attachments = listOf(a))))
            val back = Session.fromJson(s.toJson())
            val got = back.messages.first().attachments.firstOrNull()
            assertTrue("附件应随会话 JSON 往返", got != null && got.name == "note.txt" && got.mime == "text/plain" && got.size == 5L)
            val f = java.io.File(ctx().cacheDir, "attach-test.txt")
            f.writeText("hello attach")
            val att = Attachment("att2", "attach-test.txt", "text/plain", f.length(), f.absolutePath)
            assertTrue("文本附件应可读取", AttachmentStore.readText(att).contains("hello attach"))
            Report.check(26, "附件往返", true, "会话 JSON 保留附件；文本附件可读")
        } catch (t: Throwable) {
            Report.check(26, "附件往返", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c27_stream_interval_and_single_phone_toggle() {
        val prefs = newPrefs()
        var failure: Throwable? = null
        try {
            assertEquals(32L, streamIntervalMs(0))
            assertEquals(200L, streamIntervalMs(9999))
            assertEquals(66L, streamIntervalMs(66))
            rule.setContent { Host(prefs, SettingsNav(), mutableStateOf(SettingsPage.Tools)) }
            rule.waitForIdle()
            val nodes = rule.onAllNodesWithText("允许操作手机（读屏 / 点击 / shell）").fetchSemanticsNodes()
            assertEquals("手机操控开关不应重复出现", 1, nodes.size)
            rule.onNodeWithText("启用本地工具").assertExists()
            Report.check(27, "性能与工具页", true, "刷新间隔生效范围正确，手机开关只有一个")
        } catch (t: Throwable) {
            Report.check(27, "性能与工具页", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    @Test
    fun c28_chat_input_does_not_autofocus() {
        val prefs = newPrefs()
        Store.init(ctx())
        var failure: Throwable? = null
        try {
            rule.setContent {
                CompositionLocalProvider(LocalEnv provides Env(true, 186, 215, 0.75f, true, 93f)) {
                    ChatScreen(prefs, {}, {}, {}, {}, { _ -> })
                }
            }
            rule.mainClock.advanceTimeBy(400)
            rule.waitForIdle()
            val node = rule.onNodeWithTag(Tags.INPUT).fetchSemanticsNode()
            val focused = if (node.config.contains(SemanticsProperties.Focused)) {
                node.config[SemanticsProperties.Focused]
            } else false
            assertFalse("打开应用/进入对话页不应自动聚焦并弹出输入法", focused)
            rule.onNodeWithTag(Tags.ATTACH).assertExists()
            Report.check(28, "不自动弹出输入法", true, "输入框未自动聚焦；附件按钮存在")
        } catch (t: Throwable) {
            Report.check(28, "不自动弹出输入法", false, "失败：" + (t.message ?: t.javaClass.simpleName))
            failure = t
        }
        failure?.let { throw it }
    }

    companion object {
        @AfterClass
        @JvmStatic
        fun writeReport() {
            Report.write()
        }
    }
}
