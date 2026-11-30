package com.dshlite

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dshlite.net.ChatApi
import com.dshlite.net.Msg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private val Black = Color(0xFF000000)
private val Card = Color(0xFF101214)
private val Mint = Color(0xFF7CF7C4)
private val Ink = Color(0xFFEDF2EE)
private val Dim = Color(0xFF8A948E)

private val scheme = darkColorScheme(
    primary = Mint,
    onPrimary = Color(0xFF06140F),
    background = Black,
    onBackground = Ink,
    surface = Black,
    onSurface = Ink,
)

class MainActivity : ComponentActivity() {
    private lateinit var prefs: Prefs
    private var onVoice: ((String) -> Unit)? = null

    private val voiceLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val text = res.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (text.isNotBlank()) onVoice?.invoke(text)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        setContent {
            MaterialTheme(colorScheme = scheme) {
                Surface(color = Black) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Black),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(Modifier.widthIn(max = 420.dp).fillMaxSize()) {
                            var ready by remember { mutableStateOf(prefs.ready) }
                            var editing by remember { mutableStateOf(false) }
                            if (!ready || editing) {
                                SetupScreen(
                                    prefs = prefs,
                                    onDone = { ready = true; editing = false },
                                )
                            } else {
                                ChatScreen(
                                    prefs = prefs,
                                    onSettings = { editing = true },
                                    startVoice = { cb ->
                                        onVoice = cb
                                        runCatching {
                                            voiceLauncher.launch(
                                                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
                                                },
                                            )
                                        }.onFailure { Toast.makeText(this@MainActivity, "这台设备没有语音识别", Toast.LENGTH_SHORT).show() }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupScreen(prefs: Prefs, onDone: () -> Unit) {
    var base by remember { mutableStateOf(prefs.baseUrl) }
    var key by remember { mutableStateOf(prefs.apiKey) }
    var model by remember { mutableStateOf(prefs.model) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Top) {
        Text("DSH Lite", fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Spacer(Modifier.height(4.dp))
        Text("填一次就能用", fontSize = 12.sp, color = Dim)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(value = base, onValueChange = { base = it }, label = { Text("接口地址") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("API Key") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("模型名") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                prefs.baseUrl = base
                prefs.apiKey = key
                prefs.model = model
                onDone()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("保存") }
    }
}

@Composable
private fun ChatScreen(prefs: Prefs, onSettings: () -> Unit, startVoice: (((String) -> Unit) -> Unit)) {
    val messages = remember { mutableStateListOf<Msg>() }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun send(text: String) {
        if (text.isBlank() || busy) return
        messages.add(Msg("user", text))
        input = ""
        val replyIndex = messages.size
        messages.add(Msg("assistant", ""))
        busy = true
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        scope.launch(Dispatchers.IO) {
            val buf = StringBuilder()
            try {
                ChatApi.stream(prefs.baseUrl, prefs.apiKey, prefs.model, messages.dropLast(1)) { delta ->
                    buf.append(delta)
                    val snapshot = buf.toString()
                    main.post { messages[replyIndex] = Msg("assistant", snapshot) }
                }
            } catch (e: Exception) {
                val msg = "出错了：" + (e.message ?: "未知错误")
                main.post { messages[replyIndex] = Msg("assistant", msg) }
            } finally {
                main.post {
                    if (messages[replyIndex].content.isBlank()) {
                        messages[replyIndex] = Msg("assistant", "（没有收到内容）")
                    }
                    busy = false
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(prefs.model, fontSize = 12.sp, color = Dim, modifier = Modifier.weight(1f))
            if (busy) CircularProgressIndicator(modifier = Modifier.height(16.dp).widthIn(max = 16.dp))
            TextButton(onClick = onSettings) { Text("设置", fontSize = 12.sp) }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages) { m ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.role == "user") Arrangement.End else Arrangement.Start) {
                    Text(
                        text = m.content.ifBlank { "…" },
                        color = if (m.role == "user") Ink else Ink,
                        fontSize = if (m.role == "assistant") 15.sp else 14.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier
                            .background(if (m.role == "user") Card else Color.Transparent, RoundedCornerShape(14.dp))
                            .padding(horizontal = if (m.role == "user") 12.dp else 0.dp, vertical = if (m.role == "user") 8.dp else 0.dp),
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("说点什么", fontSize = 13.sp) },
                modifier = Modifier.weight(1f),
                maxLines = 3,
            )
            TextButton(onClick = { startVoice { v -> send(v) } }) { Text("语音", fontSize = 12.sp) }
            Button(onClick = { send(input) }, enabled = !busy && input.isNotBlank()) { Text("发送") }
        }
    }
}
