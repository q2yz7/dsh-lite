package com.dshlite

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/** 仅测试用的界面样张：真实 Compose 排版后截成 372×430 PNG，不改生产页面。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w186dp-h215dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DesignPreviewTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val bg = Color(0xFF0F0F0F)
    private val panel = Color(0xFF1A1A1A)
    private val raised = Color(0xFF242424)
    private val line = Color(0xFF2E2E31)
    private val text = Color(0xFFEBEBEB)
    private val dim = Color(0xFF8E8E93)
    private val blue = Color(0xFF4D6BFE)
    private val warn = Color(0xFFF0A23C)
    private val danger = Color(0xFFFF5D5D)
    private val rowCorner = 8.dp
    private val selectedTint = Color(0xFF22325C)
    private val selectedText = Color(0xFFB8C5FF)

    private val scheme = darkColorScheme(
        primary = blue, onPrimary = Color.White,
        background = bg, onBackground = text,
        surface = panel, onSurface = text,
        surfaceVariant = panel, onSurfaceVariant = dim,
        outline = Color(0xFF3A3A3D), outlineVariant = line,
        error = danger, onError = Color.White,
    )

    @Composable
    private fun Shell(content: @Composable () -> Unit) {
        MaterialTheme(colorScheme = scheme) {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalDensity provides Density(2f, 0.8f),
            ) {
                Box(Modifier.fillMaxSize().background(bg)) { content() }
            }
        }
    }

    @Composable
    private fun DownChevron() = ComposeCanvas(Modifier.size(9.dp)) {
        val w = size.width
        drawLine(dim, Offset(w * 0.15f, w * 0.35f), Offset(w * 0.5f, w * 0.7f), 1.3.dp.toPx())
        drawLine(dim, Offset(w * 0.5f, w * 0.7f), Offset(w * 0.85f, w * 0.35f), 1.3.dp.toPx())
    }

    @Composable
    private fun MenuIcon() = ComposeCanvas(Modifier.size(18.dp)) {
        val w = size.width
        for (i in 0..2) {
            val y = size.height * (0.25f + i * 0.25f)
            drawLine(text, Offset(w * 0.12f, y), Offset(w * 0.88f, y), 1.5.dp.toPx())
        }
    }

    @Composable
    private fun BackIcon() = ComposeCanvas(Modifier.size(20.dp)) {
        val w = size.width
        drawLine(text, Offset(w * 0.62f, w * 0.22f), Offset(w * 0.36f, w * 0.5f), 1.6.dp.toPx())
        drawLine(text, Offset(w * 0.36f, w * 0.5f), Offset(w * 0.62f, w * 0.78f), 1.6.dp.toPx())
    }

    @Composable
    private fun SimpleSwitch(on: Boolean) = ComposeCanvas(Modifier.size(width = 30.dp, height = 16.dp)) {
        val r = size.height / 2f
        drawRoundRect(if (on) blue else Color(0xFF3A3A3D), cornerRadius = androidx.compose.ui.geometry.CornerRadius(r))
        val cx = if (on) size.width - r else r
        drawCircle(Color.White, r * 0.75f, Offset(cx, r))
    }

    @Composable
    private fun TopBar(title: String, back: Boolean = false, action: String? = null) {
        Row(
            Modifier.fillMaxWidth().padding(start = 4.dp, end = 6.dp, top = 3.dp, bottom = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (back) {
                Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) { BackIcon() }
            }
            Text(
                title, color = text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = if (back) 2.dp else 8.dp),
            )
            if (action != null) Text(action, color = blue, fontSize = 10.sp, modifier = Modifier.padding(6.dp))
        }
    }

    @Composable
    private fun DividerRow() {
        Box(Modifier.fillMaxWidth().padding(start = 12.dp).height(1.dp).background(line))
    }

    @Composable
    private fun LeadIcon(kind: String) = ComposeCanvas(Modifier.size(16.dp)) {
        val c = dim
        val st = 1.3.dp.toPx()
        val w = size.width
        when (kind) {
            "chat" -> {
                drawRoundRect(c, Offset(w * 0.12f, w * 0.16f), Size(w * 0.76f, w * 0.52f), CornerRadius(w * 0.16f), style = Stroke(st))
                drawLine(c, Offset(w * 0.3f, w * 0.68f), Offset(w * 0.22f, w * 0.84f), st)
                drawLine(c, Offset(w * 0.22f, w * 0.84f), Offset(w * 0.42f, w * 0.68f), st)
            }
            "display" -> {
                drawCircle(c, w * 0.2f, Offset(w * 0.5f, w * 0.5f), style = Stroke(st))
                for (a in listOf(0f, 90f, 180f, 270f)) {
                    val rad = Math.toRadians(a.toDouble()); val dx = Math.cos(rad).toFloat(); val dy = Math.sin(rad).toFloat()
                    drawLine(c, Offset(w * (0.5f + dx * 0.32f), w * (0.5f + dy * 0.32f)), Offset(w * (0.5f + dx * 0.42f), w * (0.5f + dy * 0.42f)), st)
                }
            }
            "voice" -> {
                drawRoundRect(c, Offset(w * 0.37f, w * 0.1f), Size(w * 0.26f, w * 0.44f), CornerRadius(w * 0.13f), style = Stroke(st))
                drawArc(c, 0f, 180f, false, Offset(w * 0.23f, w * 0.28f), Size(w * 0.54f, w * 0.42f), style = Stroke(st))
                drawLine(c, Offset(w * 0.5f, w * 0.72f), Offset(w * 0.5f, w * 0.88f), st)
            }
            "tools" -> {
                drawLine(c, Offset(w * 0.22f, w * 0.78f), Offset(w * 0.62f, w * 0.38f), st * 1.6f)
                drawArc(c, 0f, 270f, false, Offset(w * 0.52f, w * 0.12f), Size(w * 0.34f, w * 0.34f), style = Stroke(st))
            }
            else -> {
                drawRoundRect(c, Offset(w * 0.16f, w * 0.14f), Size(w * 0.68f, w * 0.72f), CornerRadius(w * 0.14f), style = Stroke(st))
                drawLine(c, Offset(w * 0.32f, w * 0.38f), Offset(w * 0.68f, w * 0.38f), st)
                drawLine(c, Offset(w * 0.32f, w * 0.56f), Offset(w * 0.62f, w * 0.56f), st)
            }
        }
    }

    @Composable
    private fun FlatRow(title: String, value: String = "", icon: String? = null, switchOn: Boolean? = null) {
        Row(
            Modifier.fillMaxWidth().height(30.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                LeadIcon(icon)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                title, color = text, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (value.isNotBlank()) Text(value, color = dim, fontSize = 10.sp, maxLines = 1)
            Spacer(Modifier.width(4.dp))
            if (switchOn != null) SimpleSwitch(switchOn)
            else Text("›", color = dim, fontSize = 16.sp)
        }
    }

    @Composable
    private fun CardRow(title: String, value: String = "", icon: String? = null) {
        Box(
            Modifier.fillMaxWidth().padding(vertical = 1.dp).clip(RoundedCornerShape(rowCorner)).background(panel),
        ) { FlatRow(title, value, icon = icon) }
    }

    @Composable
    private fun GroupCard(label: String, content: @Composable () -> Unit) {
        Text(label, color = dim, fontSize = 9.sp, modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 1.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(panel)) {
            content()
        }
    }

    @Composable
    private fun ChatScreen() {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("deepseek-flash", color = text, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                DownChevron()
                Spacer(Modifier.width(10.dp))
                MenuIcon()
            }
            Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Column(Modifier.widthIn(max = 150.dp).clip(RoundedCornerShape(16.dp)).background(raised)
                        .padding(horizontal = 9.dp, vertical = 6.dp)) {
                        Text("帮我查 WiFi 为什么不稳", color = text, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("network_probe · 3 次", color = dim, fontSize = 9.sp)
                Spacer(Modifier.height(4.dp))
                Text("WiFi 已连接，但 DNS 超时。", color = text, fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(3.dp))
                Text("网关能通，域名解析失败。", color = text, fontSize = 13.sp, lineHeight = 19.sp)
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(10.dp)).background(panel).padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(5.dp).clip(RoundedCornerShape(50)).background(blue))
                Spacer(Modifier.width(6.dp))
                Text("正在执行工具 · network_probe", color = text, fontSize = 10.sp, modifier = Modifier.weight(1f))
                Text("2/5", color = blue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(Modifier.padding(horizontal = 8.dp, vertical = 3.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(panel)
                .padding(horizontal = 8.dp, vertical = 6.dp)) {
                Text("发消息", color = dim, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFF1F2B52)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("深度思考", color = selectedText, fontSize = 10.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.clip(RoundedCornerShape(10.dp)).background(raised).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("智能搜索", color = dim, fontSize = 10.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(24.dp).clip(RoundedCornerShape(50)).background(raised), contentAlignment = Alignment.Center) {
                        Text("+", color = blue, fontSize = 16.sp)
                    }
                }
            }
        }
    }

    @Composable
    private fun SettingsScreen() {
        Column(Modifier.fillMaxSize()) {
            TopBar("设置", back = true)
            Column(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 10.dp)) {
                Text("对话", color = dim, fontSize = 9.sp, modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 1.dp))
                CardRow("对话选项", icon = "chat")
                CardRow("显示", "自动", icon = "display")
                Text("扩展", color = dim, fontSize = 9.sp, modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 1.dp))
                CardRow("可用工具", "开", icon = "tools")
                CardRow("记忆", "开", icon = "memory")
            }
        }
    }

    @Composable
    private fun DisplayScreen() {
        Column(Modifier.fillMaxSize()) {
            TopBar("显示", back = true)
            Column(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 10.dp)) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(panel).padding(6.dp)) {
                    Text("预览", color = dim, fontSize = 8.sp)
                    Text("示例消息：看看字号是否舒服。", color = text, fontSize = 11.sp, lineHeight = 15.sp)
                }
                Spacer(Modifier.height(3.dp))
                Row(Modifier.fillMaxWidth().height(28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("字号", color = dim, fontSize = 10.sp, modifier = Modifier.width(34.dp))
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("自动", "小", "大").forEachIndexed { i, s ->
                            Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(8.dp)).background(if (i == 0) raised else panel), contentAlignment = Alignment.Center) {
                                Text(s, color = if (i == 0) text else dim, fontSize = 10.sp)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().height(28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("密度", color = dim, fontSize = 10.sp, modifier = Modifier.width(34.dp))
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("标准", "紧凑").forEachIndexed { i, s ->
                            Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(8.dp)).background(if (i == 0) raised else panel), contentAlignment = Alignment.Center) {
                                Text(s, color = if (i == 0) text else dim, fontSize = 10.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Row(Modifier.fillMaxWidth().height(22.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("显示回答时间", color = text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    SimpleSwitch(true)
                }
                Row(Modifier.fillMaxWidth().height(22.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("精简动效", color = text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    SimpleSwitch(false)
                }
                Row(Modifier.fillMaxWidth().height(22.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("聊天时保持常亮", color = text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    SimpleSwitch(false)
                }
            }
        }
    }

    private fun save(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        view.draw(AndroidCanvas(bitmap))
        val dir = File("/sdcard/Download/DSH-Go/design-preview-m3").apply { mkdirs() }
        FileOutputStream(File(dir, name)).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        println("PREVIEW " + name + " " + view.width + "x" + view.height)
    }

    @Test fun renderChat() {
        rule.setContent { Shell { ChatScreen() } }
        save("preview-chat.png")
    }

    @Test fun renderSettings() {
        rule.setContent { Shell { SettingsScreen() } }
        save("preview-settings.png")
    }

    @Test fun renderDisplay() {
        rule.setContent { Shell { DisplayScreen() } }
        save("preview-display.png")
    }
}
