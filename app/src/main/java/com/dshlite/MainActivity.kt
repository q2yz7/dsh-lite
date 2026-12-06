package com.dshlite

import android.app.Activity
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.darkColorScheme
import com.dshlite.net.AccountApi
import com.dshlite.net.AnthropicApi
import com.dshlite.BuildConfig
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dshlite.net.ChatApi
import com.dshlite.net.ModelsApi
import com.dshlite.net.Msg
import com.dshlite.ui.MdText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

private val Ink = Color(0xFFEDF2EE)
private val Dim = Color(0xFF8A948E)
private val Blue = Color(0xFF4D6BFE)
private val BlueDim = Color(0xFF27336E)
private val Card = Color(0xFF121517)
private val CardHi = Color(0xFF1A1F22)

private val scheme = darkColorScheme(
    primary = Blue, onPrimary = Color.White,
    background = Color.Black, onBackground = Ink,
    surface = Color.Black, onSurface = Ink,
)

private val R = RoundedCornerShape(24.dp)
private val RBig = RoundedCornerShape(30.dp)
private val springSpec = spring<Float>(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)

private enum class Screen { Welcome, Sessions, Chat, Settings, Account }
private enum class SettingsPage { Home, Model, ChatOpt, Voice, Display, Account, Tools, Perf, Logs, About }

/**
 * 屏幕环境：compact = 手表类小屏；fontScale = 小屏自动缩小的字号倍率；
 * radiusDp = 圆屏半径（方屏为 0），用来算圆弧切掉的边角。
 */
private data class Env(
    val isRound: Boolean,
    val widthDp: Int,
    val heightDp: Int,
    val fontScale: Float,
    val compact: Boolean,
    val radiusDp: Float,
)

private val LocalEnv = staticCompositionLocalOf { Env(false, 360, 800, 1f, false, 0f) }

private fun detectEnv(c: Configuration, userFontScale: Float): Env {
    val w = c.screenWidthDp
    val h = c.screenHeightDp
    val round = c.isScreenRound
    val compact = w < 220 || h < 270
    val scale = when {
        h < 250 || w < 200 -> 0.70f
        w < 235 -> 0.85f
        else -> 1f
    }
    val radius = if (round) minOf(w, h) / 2f else 0f
    return Env(round, w, h, scale * userFontScale, compact, radius)
}

/** 圆屏：离屏幕顶/底 edge 这么远的一行，左右各被圆弧切掉多少宽度。方屏返回 0。 */
private fun roundInset(env: Env, edge: Float): Dp {
    val r = env.radiusDp
    if (!env.isRound || r <= 0f) return 0.dp
    val d = r - edge
    val half = sqrt((r * r - d * d).coerceAtLeast(0f))
    return (r - half).coerceAtLeast(0f).dp
}

/** 不依赖系统弹窗的对话框：系统 AlertDialog 最小宽 280dp，手表上会被裁掉。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppDialog(onDismiss: () -> Unit, title: String, text: String, buttons: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)).pointerInput(Unit) { detectTapGestures { onDismiss() } }.padding(16.dp), contentAlignment = Alignment.Center) {
            Column(Modifier.fillMaxWidth().widthIn(max = 320.dp).background(Color(0xFF16181B), R).padding(16.dp)) {
                Text(title, fontSize = 15.sp, color = Ink)
                Spacer(Modifier.height(6.dp))
                Text(text, fontSize = 12.sp, color = Dim)
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { buttons() }
            }
        }
    }
}

/** 小触控面积的按钮，手表上用（TextButton 最小 58×40dp，太占地方）。 */
@Composable
private fun MiniAction(label: String, color: Color, small: Boolean = false, onClick: () -> Unit) {
    Text(
        label, color = color, fontSize = if (small) 10.sp else 12.sp,
        modifier = Modifier.pointerInput(label) { detectTapGestures { onClick() } }
            .padding(horizontal = if (small) 7.dp else 10.dp, vertical = if (small) 5.dp else 8.dp),
    )
}

/** 从左边缘往右滑（不抢列表的纵向滚动）。 */
private suspend fun PointerInputScope.awaitEdgeSwipe(onOpen: () -> Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val slop = viewConfiguration.touchSlop
        var dx = 0f
        var dy = 0f
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) break
            dx = change.position.x - down.position.x
            dy = change.position.y - down.position.y
            if (abs(dx) > slop || abs(dy) > slop) break
        }
        if (dx > slop && abs(dx) > abs(dy) * 1.5f) onOpen()
    }
}

class MainActivity : ComponentActivity() {
    private lateinit var prefs: Prefs
    private var onVoice: ((String) -> Unit)? = null

    private val voiceLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val text = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            if (text.isNotBlank()) onVoice?.invoke(text)
        }
    }

    private var micGrantedCb: ((String) -> Unit)? = null

    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) micGrantedCb?.let { launchVoice(it) }
        else Toast.makeText(this, "需要麦克风权限才能语音输入", Toast.LENGTH_SHORT).show()
    }

    private fun startVoice(cb: (String) -> Unit) {
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            micGrantedCb = cb
            micPermission.launch(android.Manifest.permission.RECORD_AUDIO)
            return
        }
        launchVoice(cb)
    }

    private fun launchVoice(cb: (String) -> Unit) {
        if (!android.speech.SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "这台设备没有语音识别服务，请用键盘输入", Toast.LENGTH_LONG).show()
            return
        }
        onVoice = cb
        runCatching {
            voiceLauncher.launch(
                android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
                },
            )
        }.onFailure { Toast.makeText(this, "这台设备没有语音识别，用键盘输入", Toast.LENGTH_SHORT).show() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        Store.init(this)
        Logx.init(this)
        Logx.log("app", "start v" + BuildConfig.VERSION_NAME + " sdk=" + android.os.Build.VERSION.SDK_INT)
        val activity = this
        setContent {
            // 跟随 Configuration 变化（清单里声明了 configChanges，Activity 不会重建）
            val env = detectEnv(LocalConfiguration.current, prefs.fontFactor())
            CompositionLocalProvider(LocalEnv provides env) {
            val base = LocalDensity.current
            MaterialTheme(colorScheme = scheme) {
                Surface(color = Color.Black) {
                    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.TopCenter) {
                        CompositionLocalProvider(LocalDensity provides Density(base.density, base.fontScale * env.fontScale)) {
                            Column(
                                Modifier.widthIn(max = if (env.isRound) 300.dp else 460.dp)
                                    .fillMaxSize()
                                    .padding(horizontal = if (env.isRound) 8.dp else 0.dp),
                            ) {
                                var screen by remember { mutableStateOf(if (prefs.onboarded) Screen.Chat else Screen.Welcome) }
                                var settingsPage by remember { mutableStateOf(SettingsPage.Home) }
                                val content: @Composable (Screen) -> Unit = { cur ->
                                when (cur) {
                                    Screen.Welcome -> SetupFlow(
                                        prefs = prefs,
                                        onDone = { prefs.onboarded = true; screen = Screen.Chat },
                                    )
                                    Screen.Sessions -> SessionsScreen(
                                        onOpen = { id -> Store.currentId = id; Store.save(); screen = Screen.Chat },
                                        onNew = { Store.newSession(); screen = Screen.Chat },
                                        onBack = { screen = Screen.Chat },
                                        onDelete = { s ->
                                            if (Store.sessions.size <= 1) {
                                                Toast.makeText(activity, "至少保留一个会话", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Store.delete(s.id)
                                                Toast.makeText(activity, "已删除「" + s.title + "」", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                    )
                                    Screen.Account -> {
                                        BackHandler { screen = Screen.Chat }
                                        Column(Modifier.fillMaxSize()) {
                                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            TextButton(onClick = { screen = Screen.Chat }) { Text("‹ 返回", fontSize = 13.sp, color = Dim) }
                                            Text("DeepSeek 账号", fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 4.dp))
                                        }
                                        Column(Modifier.padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
                                            AccountPage(prefs)
                                        }
                                        }
                                    }
                                    Screen.Chat -> ChatScreen(
                                        prefs = prefs,
                                        onSessions = { screen = Screen.Sessions },
                                        onSettings = { settingsPage = SettingsPage.Home; screen = Screen.Settings },
                                        onModel = { settingsPage = SettingsPage.Model; screen = Screen.Settings },
                                        onAccount = { screen = Screen.Account },
                                        startVoice = { cb -> startVoice(cb) },
                                    )
                                    Screen.Settings -> SettingsRoot(
                                        prefs = prefs,
                                        page = settingsPage,
                                        onPage = { settingsPage = it },
                                        onBack = { screen = Screen.Chat },
                                        onReplayGuide = { prefs.onboarded = false; screen = Screen.Welcome },
                                    )
                                }
                                }
                                if (prefs.animations) {
                                    androidx.compose.animation.Crossfade(
                                        targetState = screen,
                                        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
                                    ) { cur -> content(cur) }
                                } else {
                                    content(screen)
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun Tip(title: String, sub: String) {
    val env = LocalEnv.current
    Row(Modifier.fillMaxWidth().background(Card, R).padding(horizontal = if (env.compact) 14.dp else 18.dp, vertical = if (env.compact) 10.dp else 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text(title, fontSize = 14.sp, color = Ink)
            Spacer(Modifier.height(3.dp))
            Text(sub, fontSize = 12.sp, color = Dim)
        }
    }
}

@Composable
private fun SetupFlow(prefs: Prefs, onDone: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    AnimatedVisibility(visible = page == 0, enter = fadeIn(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)), exit = fadeOut()) {
        WelcomeScreen(onNext = { page = 1 })
    }
    AnimatedVisibility(visible = page == 1, enter = slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)) { it / 3 } + fadeIn(), exit = fadeOut()) {
        SetupScreen(prefs = prefs, showSkip = true, onBack = { page = 0 }, onDone = onDone, onSkip = onDone, onReplayGuide = { page = 0 })
    }
}

@Composable
private fun WelcomeScreen(onNext: () -> Unit) {
    val env = LocalEnv.current
    // 可滚动 + 内容不满一屏时居中：手表屏矮，按钮不能被挤出屏幕
    BoxWithConstraints(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = maxHeight)
                .padding(horizontal = if (env.compact) 16.dp else 22.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text("DSH Lite", fontSize = 30.sp, color = Ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("手腕上的 AI，一屏一件事", fontSize = 13.sp, color = Dim)
            Spacer(Modifier.height(if (env.compact) 14.dp else 26.dp))
            Tip("点麦克风", "直接说话输入")
            Spacer(Modifier.height(10.dp))
            Tip("点一下输入框", "用键盘打字")
            Spacer(Modifier.height(10.dp))
            Tip("从左边往右滑", "或点右上角 ≡ 打开功能面板")
            Spacer(Modifier.height(if (env.compact) 14.dp else 30.dp))
            Button(onClick = onNext, shape = RBig, modifier = Modifier.fillMaxWidth().height(if (env.compact) 44.dp else 56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)) {
                Text("开始设置", fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun SetupScreen(prefs: Prefs, showSkip: Boolean, onBack: () -> Unit, onDone: () -> Unit, onSkip: () -> Unit, onReplayGuide: () -> Unit) {
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ 返回", fontSize = 13.sp, color = Dim) }
            Spacer(Modifier.weight(1f))
            if (showSkip) TextButton(onClick = onSkip) { Text("跳过", fontSize = 13.sp, color = Dim) }
        }
        Column(Modifier.padding(horizontal = 20.dp).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Text("连接模型", fontSize = 20.sp, color = Ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            ModelFields(prefs, onSaved = onDone)
            Spacer(Modifier.height(10.dp))
            Text("也可以用 DeepSeek 官方接口，填 Key 即可", fontSize = 11.sp, color = Dim)
        }
    }
}

/** 供应商预设：宽屏一行四个，手表排成两行两个，文字不会被挤到换行。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProviderRow(selected: String, onPick: (String) -> Unit) {
    val env = LocalEnv.current
    val perRow = if (env.compact) 2 else 4
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = perRow,
    ) {
        listOf(
            "deepseek" to "DeepSeek",
            "openai" to "OpenAI",
            "gemini" to "Gemini",
            "custom" to "自定义",
        ).forEach { (id, label) ->
            val sel = selected == id
            Box(
                Modifier.weight(1f).background(if (sel) BlueDim else Card, RoundedCornerShape(16.dp))
                    .pointerInput(id) { detectTapGestures { onPick(id) } }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, fontSize = 12.sp, color = if (sel) Color.White else Dim, maxLines = 1) }
        }
    }
}

@Composable
private fun ModelFields(prefs: Prefs, onSaved: () -> Unit) {
    var base by remember { mutableStateOf(prefs.baseUrl) }
    var key by remember { mutableStateOf(prefs.apiKey) }
    var model by remember { mutableStateOf(prefs.model) }
    var provider by remember { mutableStateOf(prefs.provider) }
    var temp by remember { mutableStateOf(prefs.temperature) }
    var topP by remember { mutableStateOf(prefs.topP) }
    var maxTok by remember { mutableStateOf(prefs.maxTokens) }
    var models by remember { mutableStateOf(listOf<String>()) }
    var loading by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val clip = LocalClipboardManager.current
    val isDeepSeek = provider == "deepseek"
    val accountMode = isDeepSeek && prefs.dsToken.isNotBlank()

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().background(BlueDim, RoundedCornerShape(20.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("当前模型", fontSize = 10.sp, color = Color(0xFFB9C4FF))
                Spacer(Modifier.height(4.dp))
                Text(prefs.effectiveModel(), fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                if (prefs.model.isBlank() || prefs.effectiveModel() != prefs.model.trim()) {
                    Spacer(Modifier.height(3.dp))
                    Text(if (prefs.model.isBlank()) "未手动填写，使用默认" else "填的是已下线的旧模型名，已自动换成默认", fontSize = 9.sp, color = Color(0xFF9AA6E8))
                }
            }
            TextButton(onClick = { model = ""; prefs.model = "" }) { Text("恢复默认", fontSize = 10.sp, color = Color(0xFFB9C4FF)) }
        }
        Spacer(Modifier.height(14.dp))
        Text("供应商", fontSize = 12.sp, color = Dim)
        Spacer(Modifier.height(6.dp))
        ProviderRow(provider) { id -> provider = id }
        Spacer(Modifier.height(12.dp))
        if (!isDeepSeek) {
            OutlinedTextField(value = base, onValueChange = { base = it }, label = { Text("接口地址", fontSize = 12.sp) },
                singleLine = true, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("API Key", fontSize = 12.sp) },
                singleLine = true, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
        } else {
            if (prefs.dsToken.isNotBlank()) {
                Text("已使用 DeepSeek 账号登录，不需要 API Key", fontSize = 11.sp, color = Color(0xFF34C759))
            } else {
                OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("API Key", fontSize = 12.sp) },
                    singleLine = true, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(10.dp))
        if (isDeepSeek) {
            // 官方现行模型：API Key 和账号登录都能调用，所以两种通道都给快捷选择
            Text("官方模型", fontSize = 12.sp, color = Dim)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("deepseek-flash" to "Flash · 快", "deepseek-v4-pro" to "Pro · 强").forEach { (id, label) ->
                    val sel = model == id
                    Box(
                        Modifier.weight(1f).background(if (sel) BlueDim else Card, RoundedCornerShape(16.dp))
                            .pointerInput(id) { detectTapGestures { model = id } }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(label, fontSize = 12.sp, color = if (sel) Color.White else Dim) }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("API Key 和账号登录都能用；也可以在下面填别的模型名", fontSize = 9.sp, color = Dim)
            Spacer(Modifier.height(4.dp))
        }
        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("模型名", fontSize = 12.sp) },
            singleLine = true, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
        if (!accountMode) {
            TextButton(onClick = {
                val t = clip.getText()?.text
                if (!t.isNullOrBlank()) { key = t.trim(); msg = "已从剪贴板填入 Key" } else msg = "剪贴板是空的"
            }) { Text("从剪贴板粘贴 Key", fontSize = 11.sp, color = Blue) }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (accountMode) {
                Text("已用账号登录，不需要 API Key", fontSize = 10.sp, color = Dim)
            } else Button(onClick = {
                if (!isDeepSeek && key.isBlank()) { msg = "先填 API Key"; return@Button }
                if (isDeepSeek && key.isBlank() && prefs.dsToken.isBlank()) { msg = "先登录账号或填 Key"; return@Button }
                loading = true; msg = ""
                scope.launch {
                    val res = runCatching { withContext(Dispatchers.IO) { ModelsApi.list(base, key) } }
                    loading = false
                    res.onSuccess { models = it; msg = if (it.isEmpty()) "没有返回模型" else "读到 " + it.size + " 个" }
                        .onFailure { msg = "读取失败：" + (it.message ?: "") }
                }
            }, enabled = !loading, shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Card, contentColor = Blue)) {
                Text(if (loading) "读取中…" else "读模型列表", fontSize = 12.sp)
            }
            if (msg.isNotBlank()) Text(msg, fontSize = 10.sp, color = Dim)
        }
        models.forEach { m ->
            Row(Modifier.fillMaxWidth().padding(top = 6.dp)
                .background(if (m == model) BlueDim else Card, RoundedCornerShape(16.dp))
                .pointerInput(m) { detectTapGestures { model = m } }
                .padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(m, fontSize = 12.sp, color = if (m == model) Color.White else Ink)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("温度 " + String.format(java.util.Locale.US, "%.1f", temp), fontSize = 12.sp, color = Dim)
        Slider(
            value = temp, onValueChange = { temp = it }, valueRange = 0f..1.5f, steps = 14,
            colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue),
        )
        Text("建议 0.3–0.7", fontSize = 9.sp, color = Dim)
        Spacer(Modifier.height(10.dp))
        Text("top_p " + String.format(java.util.Locale.US, "%.2f", topP), fontSize = 12.sp, color = Dim)
        Slider(value = topP, onValueChange = { topP = it }, valueRange = 0.1f..1f,
            colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
        Spacer(Modifier.height(6.dp))
        Text("max_tokens " + maxTok, fontSize = 12.sp, color = Dim)
        Slider(value = maxTok.toFloat(), onValueChange = { maxTok = it.toInt() }, valueRange = 512f..8192f, steps = 14,
            colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
        Spacer(Modifier.height(10.dp))
        Text("思考深度 " + listOf("不思考", "低", "高", "最高")[prefs.thinkLevel.coerceIn(0, 3)], fontSize = 12.sp, color = Dim)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("不思考", "低", "高", "最高").forEachIndexed { i, t ->
                val sel = prefs.thinkLevel == i
                Box(
                    Modifier.weight(1f).background(if (sel) BlueDim else Card, RoundedCornerShape(16.dp))
                        .pointerInput(i) { detectTapGestures { prefs.thinkLevel = i } }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(t, fontSize = 11.sp, color = if (sel) Color.White else Dim) }
            }
        }
        Text("思考等级走 Anthropic 兼容端点", fontSize = 9.sp, color = Dim)
        Spacer(Modifier.height(14.dp))
        Button(onClick = {
            prefs.provider = provider
            prefs.baseUrl = base
            prefs.apiKey = key
            prefs.model = model.trim()
            prefs.temperature = temp
            prefs.topP = topP
            prefs.maxTokens = maxTok
            if (base.trim().isEmpty() && !(provider == "deepseek" && prefs.dsToken.isNotBlank())) {
                msg = "先填接口地址"
                return@Button
            }
            if (prefs.effectiveModel().isBlank()) {
                msg = "请填写或选择模型"
                return@Button
            }
            onSaved()
        }, shape = RBig, modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)) {
            Text("保存")
        }
    }
}

@Composable
private fun SessionsScreen(onOpen: (String) -> Unit, onNew: () -> Unit, onBack: () -> Unit, onDelete: (Session) -> Unit) {
    BackHandler { onBack() }
    var pending by remember { mutableStateOf<Session?>(null) }
    val shown = pending
    if (shown != null) {
        AppDialog(
            onDismiss = { pending = null },
            title = "删除会话？",
            text = "「" + shown.title + "」及其消息会被删除，不能恢复。",
        ) {
            MiniAction("删除", Color(0xFFFF8B93)) { pending = null; onDelete(shown) }
            MiniAction("取消", Dim) { pending = null }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ 返回", fontSize = 13.sp, color = Dim) }
            Text("会话", fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 4.dp))
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onNew) { Text("＋ 新建", fontSize = 13.sp, color = Blue) }
        }
        val rev = Store.revision
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Store.sessions.toList(), key = { it.id }) { s ->
                Row(
                    Modifier.fillMaxWidth()
                        .background(if (s.id == Store.currentId) CardHi else Card, R)
                        .pointerInput(s.id) {
                            detectTapGestures(onTap = { onOpen(s.id) }, onLongPress = { pending = s })
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(s.title, fontSize = 14.sp, color = Ink)
                        Spacer(Modifier.height(3.dp))
                        Text(s.messages.size.toString() + " 条 · 长按删除", fontSize = 10.sp, color = Dim)
                    }
                    if (s.id == Store.currentId) Text("当前", fontSize = 10.sp, color = Blue)
                }
            }
        }
    }
}

@Composable
private fun SettingsRoot(prefs: Prefs, page: SettingsPage, onPage: (SettingsPage) -> Unit, onBack: () -> Unit, onReplayGuide: () -> Unit) {
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ 返回", fontSize = 13.sp, color = Dim) }
            Text(
                when (page) {
                    SettingsPage.Home -> "设置"
                    SettingsPage.Model -> "模型与接口"
                    SettingsPage.ChatOpt -> "对话选项"
                    SettingsPage.Voice -> "语音"
                    SettingsPage.Display -> "显示"
                    SettingsPage.Account -> "DeepSeek 账号"
                    SettingsPage.Tools -> "可用工具"
                    SettingsPage.Perf -> "性能"
                    SettingsPage.Logs -> "运行日志"
                    SettingsPage.About -> "关于"
                },
                fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 4.dp),
            )
        }
        Column(Modifier.padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
            when (page) {
                SettingsPage.Home -> {
                    SettingRow("模型", prefs.effectiveModel() + " · " + if (prefs.dsToken.isNotBlank()) "账号" else "API Key") { onPage(SettingsPage.Model) }
                    SettingRow("对话选项", "提示词 · 思考 · 语言 · 联网") { onPage(SettingsPage.ChatOpt) }
                    SettingRow("语音", if (prefs.readAloud) "自动朗读开" else "自动朗读关") { onPage(SettingsPage.Voice) }
                    SettingRow("显示", "字号：" + listOf("自动", "小", "大")[prefs.fontScale.coerceIn(0, 2)]) { onPage(SettingsPage.Display) }
                    SettingRow("可用工具", if (prefs.localTools) "本地工具已开" else "只读展示") { onPage(SettingsPage.Tools) }
                    SettingRow("性能", "流式节流 · 动画开关") { onPage(SettingsPage.Perf) }
                    SettingRow("运行日志", "最近 400 行运行记录") { onPage(SettingsPage.Logs) }
                    SettingRow("关于", "版本 " + BuildConfig.VERSION_NAME) { onPage(SettingsPage.About) }
                }
                SettingsPage.Model -> {
                    ModelFields(prefs, onSaved = { onBack() })
                }
                SettingsPage.ChatOpt -> {
                    var prompt by remember { mutableStateOf(prefs.systemPrompt) }
                    OutlinedTextField(value = prompt, onValueChange = { prompt = it; prefs.systemPrompt = it },
                        label = { Text("系统提示词（人设）", fontSize = 12.sp) }, maxLines = 3,
                        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text("思考过程默认状态", fontSize = 12.sp, color = Dim)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(false to "默认收起", true to "默认展开").forEach { (v, label) ->
                            val sel = prefs.thinkExpanded == v
                            Box(
                                Modifier.weight(1f).background(if (sel) BlueDim else Card, RoundedCornerShape(16.dp))
                                    .pointerInput(v) { detectTapGestures { prefs.thinkExpanded = v } }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) { Text(label, fontSize = 11.sp, color = if (sel) Color.White else Dim) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    ToggleRow("联网搜索", prefs.webSearch) { prefs.webSearch = it }
                    Text("联网走 Anthropic 原生搜索工具", fontSize = 9.sp, color = Dim)
                    Spacer(Modifier.height(12.dp))
                    Text("回答语言", fontSize = 12.sp, color = Dim)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("auto" to "跟随系统", "zh" to "中文", "en" to "English").forEach { (id, label) ->
                            val sel = prefs.lang == id
                            Box(
                                Modifier.weight(1f).background(if (sel) BlueDim else Card, RoundedCornerShape(16.dp))
                                    .pointerInput(id) { detectTapGestures { prefs.lang = id } }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) { Text(label, fontSize = 11.sp, color = if (sel) Color.White else Dim) }
                        }
                    }
                }
                SettingsPage.Display -> {
                    val env = LocalEnv.current
                    Text("字号", fontSize = 12.sp, color = Dim)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("自动", "小", "大").forEachIndexed { i, label ->
                            val sel = prefs.fontScale == i
                            Box(
                                Modifier.weight(1f).background(if (sel) BlueDim else Card, RoundedCornerShape(16.dp))
                                    .pointerInput(i) { detectTapGestures { prefs.fontScale = i } }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) { Text(label, fontSize = 11.sp, color = if (sel) Color.White else Dim) }
                        }
                    }
                    Text(
                        if (env.compact) "当前屏宽 " + env.widthDp + "dp，小屏自动缩小字号；看不清选「大」，排版挤选「小」"
                        else "手机上默认不缩放",
                        fontSize = 9.sp, color = Dim,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("屏幕：" + (if (env.isRound) "圆屏" else "方屏") + " " + env.widthDp + "×" + env.heightDp + "dp" +
                        (if (env.compact) "，紧凑布局" else ""), fontSize = 10.sp, color = Dim)
                }
                SettingsPage.Account -> {
                    AccountPage(prefs)
                }
                SettingsPage.Tools -> {
                    ToolListPage(prefs)
                }
                SettingsPage.Logs -> {
                    var logTick by remember { mutableStateOf(0) }
                    val txt = remember(logTick) { Logx.read() }
                    val clipNow = LocalClipboardManager.current
                    val ctxNow = LocalContext.current
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            clipNow.setText(AnnotatedString(txt.ifBlank { "（空）" }))
                            Toast.makeText(ctxNow, "已复制日志", Toast.LENGTH_SHORT).show()
                        }) { Text("复制", fontSize = 12.sp, color = Blue) }
                        TextButton(onClick = { Logx.clear(); logTick++; Toast.makeText(ctxNow, "已清空", Toast.LENGTH_SHORT).show() }) {
                            Text("清空", fontSize = 12.sp, color = Dim)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(txt.ifBlank { "暂无日志" }, fontSize = 10.sp, color = Dim, lineHeight = 15.sp)
                }
                SettingsPage.Perf -> {
                    Text("流式刷新间隔 " + prefs.streamIntervalMs + " ms", fontSize = 12.sp, color = Dim)
                    Slider(value = prefs.streamIntervalMs.toFloat(), onValueChange = { prefs.streamIntervalMs = it.toInt() },
                        valueRange = 32f..200f, steps = 8,
                        colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
                    Text("越小越顺，越小越费电", fontSize = 9.sp, color = Dim)
                    Spacer(Modifier.height(8.dp))
                    ToggleRow("界面动画", prefs.animations) { prefs.animations = it }
                    Text("关掉可以省电，但切换会生硬", fontSize = 9.sp, color = Dim)
                }
                SettingsPage.Voice -> {
                    ToggleRow("回答后自动朗读", prefs.readAloud) { prefs.readAloud = it }
                    Spacer(Modifier.height(10.dp))
                    Text("语速 " + String.format(java.util.Locale.US, "%.1f", prefs.ttsRate), fontSize = 12.sp, color = Dim)
                    Slider(value = prefs.ttsRate, onValueChange = { prefs.ttsRate = it }, valueRange = 0.5f..2f,
                        colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
                    Text("音调 " + String.format(java.util.Locale.US, "%.1f", prefs.ttsPitch), fontSize = 12.sp, color = Dim)
                    Slider(value = prefs.ttsPitch, onValueChange = { prefs.ttsPitch = it }, valueRange = 0.5f..2f,
                        colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
                    Text("朗读使用系统 TTS（手表外放或蓝牙耳机）；如需第三方语音，可在系统设置里切换默认 TTS 引擎", fontSize = 10.sp, color = Dim)
                }
                SettingsPage.About -> {
                    Text("DSH Lite " + BuildConfig.VERSION_NAME, fontSize = 14.sp, color = Ink)
                    Spacer(Modifier.height(6.dp))
                    Text("纯黑省电 · 无广告 · key 只存在本机", fontSize = 11.sp, color = Dim)
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onReplayGuide) { Text("重看欢迎引导", fontSize = 12.sp, color = Dim) }
                }
            }
        }
    }
}

@Composable
private fun SettingRow(title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .background(Card, R)
            .pointerInput(title) { detectTapGestures { onClick() } }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, color = Ink)
            Spacer(Modifier.height(3.dp))
            Text(sub, fontSize = 11.sp, color = Dim)
        }
        Text("›", fontSize = 16.sp, color = Dim)
    }
}

@Composable
private fun ToggleRow(title: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Card, R).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 14.sp, color = Ink, modifier = Modifier.weight(1f))
        Switch(checked = value, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Blue))
    }
}

@Composable
private fun ChatScreen(
    prefs: Prefs,
    onSessions: () -> Unit,
    onSettings: () -> Unit,
    onModel: () -> Unit,
    onAccount: () -> Unit,
    startVoice: (((String) -> Unit) -> Unit),
) {
    val session = remember(Store.currentId) { Store.current() }
    val messages = remember(session) { mutableStateListOf<Msg>().apply { addAll(session.messages) } }
    var streaming by remember { mutableStateOf("") }
    var reasoning by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var stopped by remember { mutableStateOf(false) }
    var interrupted by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var drawer by remember { mutableFloatStateOf(0f) }
    var showModelSheet by remember { mutableStateOf(false) }
    var requestId by remember { mutableIntStateOf(0) }
    var menuIndex by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()
    val savedIndex = Store.scrollIndex[session.id]
    var autoFollow by remember { mutableStateOf(savedIndex == null || savedIndex < 0) }
    val restoreIdx = if (savedIndex == null || savedIndex < 0) {
        (messages.size - 1).coerceAtLeast(0)
    } else {
        savedIndex.coerceIn(0, (messages.size - 1).coerceAtLeast(0))
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = restoreIdx)
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val ctx = LocalContext.current
    val env = LocalEnv.current
    val compactScreen = env.compact
    // 圆屏安全区：顶栏（约 40dp 高）和底栏（约 50dp 高）各按自己离圆弧的距离缩进
    val topInset = roundInset(env, 40f)
    val bottomInset = roundInset(env, 50f)
    val clipMgr = LocalClipboardManager.current
    val tts = remember { arrayOfNulls<TextToSpeech>(1) }
    LaunchedEffect(prefs.lang) {
        val t = tts[0] ?: return@LaunchedEffect
        val loc = when (prefs.lang) {
            "zh" -> java.util.Locale.SIMPLIFIED_CHINESE
            "en" -> java.util.Locale.US
            else -> java.util.Locale.getDefault()
        }
        runCatching { t.setLanguage(loc) }
    }
    DisposableEffect(Unit) {
        tts[0] = TextToSpeech(ctx) { status ->
            if (status == TextToSpeech.SUCCESS) {
                runCatching {
                    tts[0]?.setSpeechRate(prefs.ttsRate)
                    tts[0]?.setPitch(prefs.ttsPitch)
                    val loc = when (prefs.lang) {
                        "zh" -> java.util.Locale.SIMPLIFIED_CHINESE
                        "en" -> java.util.Locale.US
                        else -> java.util.Locale.getDefault()
                    }
                    runCatching { tts[0]?.setLanguage(loc) }
                }
            }
        }
        onDispose { runCatching { tts[0]?.shutdown() } }
    }
    fun speak(text: String) { runCatching { tts[0]?.speak(text.take(600), TextToSpeech.QUEUE_FLUSH, null, "dsh") } }

    DisposableEffect(session) {
        onDispose {
            runCatching {
                Store.scrollIndex[session.id] = if (listState.canScrollForward) listState.firstVisibleItemIndex else -1
            }
            stopped = true
            ChatApi.cancel()
            AnthropicApi.cancel()
        }
    }
    var backAt by remember { mutableStateOf(0L) }
    BackHandler {
        when {
            showModelSheet -> showModelSheet = false
            drawer > 0.5f -> drawer = 0f
            System.currentTimeMillis() - backAt < 2000L -> ctx.startActivity(
                android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                    addCategory(android.content.Intent.CATEGORY_HOME)
                    flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                },
            )
            else -> {
                backAt = System.currentTimeMillis()
                Toast.makeText(ctx, "再按一次返回退出", Toast.LENGTH_SHORT).show()
                onSessions()
            }
        }
    }

    fun persist() {
        session.messages.clear()
        session.messages.addAll(messages)
        Store.save()
    }

    fun send(text: String, visible: Boolean = true) {
        if (text.isBlank() || busy) return
        requestId += 1
        val myRequest = requestId
        if (visible) {
            messages.add(Msg("user", text))
            if (session.title == "新对话") session.title = text.take(12)
        }
        autoFollow = true
        input = ""
        streaming = ""
        reasoning = ""
        stopped = false
        interrupted = false
        busy = true
        persist()
        Logx.log("send", "model=" + prefs.effectiveModel() + " provider=" + prefs.provider + " think=" + prefs.thinkLevel + " tools=" + prefs.localTools)
        val useModel = prefs.effectiveModel()
        if (useModel.isBlank()) {
            Toast.makeText(ctx, "先在设置里选一个模型", Toast.LENGTH_SHORT).show()
            busy = false
            return
        }
        val history = ArrayList<Msg>()
        val sysLang = when (prefs.lang) {
            "zh" -> "请始终使用简体中文回答。"
            "en" -> "Always answer in English."
            else -> if (java.util.Locale.getDefault().language == "zh") "请始终使用简体中文回答。" else "Always answer in English."
        }
        val now = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm EEEE", java.util.Locale.getDefault()).format(java.util.Date())
        val sysText = listOf(
            prefs.systemPrompt,
            "现在的时间是 " + now + "（时区 " + java.util.TimeZone.getDefault().id + "）。",
            "回答直接给结论，不要反复自我怀疑、不要复述问题、不要重复道歉。",
            sysLang,
        ).filter { it.isNotBlank() }.joinToString("\n")
        history.add(Msg("system", sysText))
        history.addAll(messages)
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        var lastPush = 0L
        scope.launch(Dispatchers.IO) {
            val buf = StringBuilder()
            val rbuf = StringBuilder()
            var lastR = 0L
            fun onDelta(delta: String) {
                if (requestId != myRequest) return
                buf.append(delta)
                val now = System.currentTimeMillis()
                if (now - lastPush > prefs.streamIntervalMs) {
                    lastPush = now
                    val snap = buf.toString()
                    main.post { streaming = snap }
                }
            }
            fun onReason(r: String) {
                if (requestId != myRequest) return
                rbuf.append(r)
                val now = System.currentTimeMillis()
                if (now - lastR > 120) {
                    lastR = now
                    val snap = rbuf.toString()
                    main.post { reasoning = snap }
                }
            }
            try {
                // DeepSeek 联网搜索走 Anthropic 兼容端点（服务端 web_search 工具）；
                // 其余走标准接口：思考强度和本地工具可以同时用
                val useAnthropic = prefs.webSearch && prefs.provider == "deepseek"
                val effort = listOf("off", "low", "high", "max")[prefs.thinkLevel.coerceIn(0, 3)]
                val wire = ArrayList<Msg>()
                wire.addAll(history)
                var round = 0
                val useTools = prefs.localTools
                while (round < 3) {
                    if (requestId != myRequest || stopped) break
                    var pending: List<com.dshlite.net.ToolCall>? = null
                    val roundText = StringBuilder()
                    val roundReasonStart = rbuf.length
                    if (useAnthropic) {
                        AnthropicApi.stream(
                            AnthropicApi.DEFAULT_BASE, prefs.apiKey, prefs.dsToken, useModel, effort,
                            prefs.temperature.toDouble(), prefs.topP.toDouble(), prefs.maxTokens, prefs.webSearch, wire,
                            onDelta = { d -> roundText.append(d); onDelta(d) },
                            onReason = { r -> onReason(r) },
                        )
                    } else {
                        ChatApi.stream(
                            prefs.baseUrl, prefs.apiKey, prefs.dsToken, prefs.provider, useModel,
                            prefs.temperature.toDouble(), prefs.topP.toDouble(), prefs.maxTokens,
                            prefs.thinkLevel, false, wire,
                            onDelta = { d -> roundText.append(d); onDelta(d) },
                            onReason = { r -> onReason(r) },
                            tools = if (useTools) com.dshlite.net.LocalTools.specsOpenAi() else null,
                            onToolCalls = { calls -> pending = calls },
                        )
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
                    wire.add(Msg("assistant", roundText.toString(), reasoning = rbuf.substring(roundReasonStart), toolCallsJson = arr.toString()))
                    calls.forEach { c ->
                        val result = com.dshlite.net.LocalTools.execute(c)
                        Logx.log("tool", c.name + " -> " + result.take(80))
                        wire.add(Msg("tool", result, toolCallId = c.id))
                        main.post { reasoning = (reasoning + "\n调用工具：" + c.name).trim() }
                    }
                    round++
                }
            } catch (e: Exception) {
                main.post {
                    if (requestId == myRequest && !stopped) {
                        val err = "出错了：" + (e.message ?: "未知错误")
                        Logx.log("error", err)
                        messages.add(Msg("assistant", err))
                    }
                }
            } finally {
                val snap = buf.toString()
                main.post {
                    if (requestId != myRequest) return@post
                    if (!stopped && snap.isNotBlank()) {
                        messages.add(Msg("assistant", snap, rbuf.toString()))
                        if (prefs.readAloud) speak(snap)
                    }
                    streaming = ""
                    reasoning = ""
                    busy = false
                    if (!stopped) persist()
                    Logx.log("done", "chars=" + snap.length + " reason=" + rbuf.length)
                }
            }
        }
    }

    val atBottom by remember {
        androidx.compose.runtime.derivedStateOf {
            val li = listState.layoutInfo
            val last = li.visibleItemsInfo.lastOrNull()
            li.totalItemsCount > 0 && last != null &&
                last.index >= li.totalItemsCount - 1 && last.offset + last.size <= li.viewportEndOffset + 2
        }
    }

    // 用户停止滑动后，根据是否还能往下滚来更新自动跟随
    LaunchedEffect(Unit) {
        androidx.compose.runtime.snapshotFlow { listState.isScrollInProgress }.collect { scrolling ->
            if (!scrolling) autoFollow = !listState.canScrollForward
        }
    }

    // 单一贴底协程：仅由布局变化驱动
    LaunchedEffect(Unit) {
        androidx.compose.runtime.snapshotFlow {
            val li = listState.layoutInfo
            val last = li.visibleItemsInfo.lastOrNull()
            Triple(li.totalItemsCount, last?.index ?: -1, last?.let { it.offset + it.size - li.viewportEndOffset } ?: 0)
        }.collect { (total, lastIndex, overflow) ->
            if (!autoFollow || listState.isScrollInProgress || total == 0) return@collect
            runCatching {
                if (lastIndex < total - 1) {
                    listState.animateScrollToItem(total - 1)
                } else if (overflow > 1) {
                    listState.scrollBy(overflow.toFloat())
                }
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // 顶栏：圆点 + DSH（手机）｜模型名（点开切换）｜≡
            Row(
                Modifier.fillMaxWidth()
                    .padding(start = 8.dp + topInset, end = 4.dp + topInset, top = if (compactScreen) 2.dp else 6.dp, bottom = if (compactScreen) 2.dp else 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!compactScreen) {
                    Box(Modifier.size(7.dp).background(Blue, CircleShape))
                    Spacer(Modifier.size(7.dp))
                    Text("DSH", fontSize = 11.sp, color = Dim)
                    Spacer(Modifier.size(5.dp))
                }
                Text(
                    prefs.effectiveModel(), fontSize = if (compactScreen) 12.sp else 13.sp, color = Ink, fontWeight = FontWeight.Medium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).pointerInput(Unit) { detectTapGestures { showModelSheet = true } },
                )
                Spacer(Modifier.width(6.dp))
                // 固定 40×40dp 的 ≡：TextButton 最小宽 58dp，窄屏上会把模型名挤没
                Box(
                    Modifier.size(40.dp).clip(CircleShape).pointerInput(Unit) { detectTapGestures { drawer = 1f } },
                    contentAlignment = Alignment.Center,
                ) { Text("≡", fontSize = if (compactScreen) 20.sp else 22.sp, color = Ink) }
            }
            // 圆屏上消息列表两端也要往里收一点
            val listPad = if (env.isRound) maxOf(if (compactScreen) 10.dp else 14.dp, roundInset(env, 52f) + 4.dp) else if (compactScreen) 10.dp else 14.dp
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .padding(horizontal = listPad)
                    // 左边缘右滑打开抽屉（不消费事件，不影响上下滚动）
                    .pointerInput(Unit) { awaitEdgeSwipe { drawer = 1f } },
                verticalArrangement = Arrangement.spacedBy(if (compactScreen) 8.dp else 12.dp),
            ) {
                if (messages.isEmpty() && streaming.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(top = if (compactScreen) 24.dp else 46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("问点什么", fontSize = 18.sp, color = Ink)
                            Spacer(Modifier.height(6.dp))
                            Text(if (compactScreen) "打字或说话，左滑打开菜单" else "点输入框打字，点麦克风说话", fontSize = 12.sp, color = Dim)
                        }
                    }
                }
                itemsIndexed(messages, key = { _, m -> m.id }) { i, m ->
                    Bubble(
                        m,
                        onSpeak = { speak(m.content) },
                        showThinking = prefs.showThinking,
                        thinkDefault = prefs.thinkExpanded,
                        onLongPress = { menuIndex = i },
                        compact = compactScreen,
                    )
                }
                if (streaming.isNotEmpty() || reasoning.isNotEmpty()) item {
                    Bubble(Msg("assistant", streaming, reasoning), null, plain = true, showThinking = prefs.showThinking, thinkDefault = prefs.thinkExpanded, compact = compactScreen)
                }
                if (busy && streaming.isEmpty() && reasoning.isEmpty()) item {
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Dim)
                        Spacer(Modifier.size(8.dp))
                        Text("正在思考…", fontSize = 12.sp, color = Dim)
                    }
                }
            }
            if (interrupted && !busy) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.Start) {
                    TextButton(onClick = {
                        interrupted = false
                        send("请接着上面没说完的内容继续，不要重复已经说过的部分。", visible = false)
                    }) { Text("▶ 继续生成", fontSize = 11.sp, color = Blue) }
                }
            }
            InputBar(input, { input = it }, focus, keyboard, busy, sideInset = bottomInset, compact = compactScreen,
                onSend = { send(input); keyboard?.hide() },
                onStop = {
                    stopped = true
                    ChatApi.cancel()
                    if (streaming.isNotBlank()) messages.add(Msg("assistant", streaming, reasoning))
                    streaming = ""
                    reasoning = ""
                    busy = false
                    interrupted = true
                    persist()
                },
                onVoice = { startVoice { v -> send(v) } })
        }

        // ↓ 回到底部（浮层）
        if (!atBottom) {
            Box(Modifier.fillMaxSize().padding(bottom = if (compactScreen) 64.dp else 86.dp), contentAlignment = Alignment.BottomCenter) {
                Row(
                    Modifier.background(BlueDim, RoundedCornerShape(18.dp))
                        .pointerInput(Unit) { detectTapGestures {
                            autoFollow = true
                            scope.launch { runCatching { listState.animateScrollToItem((listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)) } }
                        } }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) { Text("↓ 底部", fontSize = 10.sp, color = Color.White) }
            }
        }

        // 功能抽屉（≡ 打开）
        val anim by animateFloatAsState(targetValue = drawer, animationSpec = springSpec)
        val span = maxWidth * (if (compactScreen) 0.94f else 0.82f)
        val spanPx = with(LocalDensity.current) { span.toPx() }
        if (anim > 0.01f) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f * anim))
                    .pointerInput(Unit) { detectTapGestures { drawer = 0f } },
            )
        }
        Column(
            Modifier
                .align(Alignment.CenterStart)
                .graphicsLayer { translationX = spanPx * (anim - 1f) }
                .width(span)
                .fillMaxHeight()
                .background(Color(0xFF0B0C0E), RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
                // 圆屏：面板顶部/底部离圆弧远一点，第一张卡片不会被表圈盖住
                .padding(top = if (env.isRound) 20.dp else 0.dp, bottom = if (env.isRound) 20.dp else 0.dp)
                .padding(if (compactScreen) 10.dp else 14.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text("功能", fontSize = 11.sp, color = Dim)
            Spacer(Modifier.height(8.dp))
            AccountCard(prefs) { drawer = 0f; onAccount() }
            Spacer(Modifier.height(6.dp))
            DrawerCard("模型", prefs.effectiveModel()) { drawer = 0f; onModel() }
            Spacer(Modifier.height(6.dp))
            DrawerCard("会话", "切换 / 新建 / 删除") { drawer = 0f; onSessions() }
            Spacer(Modifier.height(6.dp))
            DrawerCard("设置", "对话 · 语音 · 日志") { drawer = 0f; onSettings() }
        }

        // 长按消息菜单
        if (menuIndex >= 0 && menuIndex < messages.size) {
            val m = messages[menuIndex]
            AppDialog(
                onDismiss = { menuIndex = -1 },
                title = "这条消息",
                text = if (m.role == "user") "你发送的内容" else "模型回答",
            ) {
                MiniAction("复制", Blue) {
                    clipMgr.setText(AnnotatedString(m.content))
                    menuIndex = -1
                    Toast.makeText(ctx, "已复制", Toast.LENGTH_SHORT).show()
                }
                MiniAction("重发", Ink) {
                    if (m.role == "assistant" && !busy && menuIndex < messages.size) {
                        while (messages.size > menuIndex) messages.removeAt(messages.size - 1)
                        persist()
                        messages.lastOrNull { it.role == "user" }?.let { u ->
                            messages.removeAt(messages.size - 1)
                            persist()
                            send(u.content)
                        }
                    }
                    menuIndex = -1
                }
                MiniAction("删除", Color(0xFFFF8B93)) {
                    if (menuIndex in messages.indices) { messages.removeAt(menuIndex); persist() }
                    menuIndex = -1
                }
            }
        }

        // 模型切换面板：画在当前页面里（系统底部弹层比手表屏幕还高）
        if (showModelSheet) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).pointerInput(Unit) { detectTapGestures { showModelSheet = false } })
            ModelSheet(prefs = prefs, onClose = { showModelSheet = false }, onManage = {
                showModelSheet = false
                onModel()
            })
        }
    }
}

@Composable
private fun DrawerCard(title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Card, RoundedCornerShape(20.dp))
            .pointerInput(title) { detectTapGestures { onClick() } }
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Column {
            Text(title, fontSize = 14.sp, color = Ink, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(3.dp))
            Text(sub, fontSize = 10.sp, color = Dim)
        }
    }
}

@Composable
private fun Bubble(
    m: Msg,
    onSpeak: (() -> Unit)?,
    plain: Boolean = false,
    showThinking: Boolean = true,
    thinkDefault: Boolean = false,
    onLongPress: (() -> Unit)? = null,
    compact: Boolean = false,
) {
    val clip = LocalClipboardManager.current
    val ctx = LocalContext.current
    var thinkOpen by remember(thinkDefault) { mutableStateOf(thinkDefault) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.role == "user") Arrangement.End else Arrangement.Start) {
        Column(horizontalAlignment = if (m.role == "user") Alignment.End else Alignment.Start) {
            if (m.role == "user") {
                Text(m.content, color = Ink, fontSize = 15.sp, lineHeight = 22.sp,
                    modifier = Modifier.background(CardHi, RoundedCornerShape(22.dp))
                        .pointerInput(m.content) { detectTapGestures(onLongPress = { onLongPress?.invoke() }) }
                        .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 8.dp else 11.dp))
            } else {
                Column(
                    Modifier.fillMaxWidth().background(Card, RoundedCornerShape(20.dp))
                        .pointerInput(m.content) { detectTapGestures(onLongPress = { onLongPress?.invoke() }) }
                        .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 10.dp else 14.dp),
                ) {
                    if (m.reasoning.isNotBlank() && showThinking && plain && m.content.isBlank()) {
                        // 流式思考阶段：只显示进度，不渲染整段文本（避免长文本重排卡死）
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(10.dp), strokeWidth = 1.5.dp, color = Dim)
                            Spacer(Modifier.size(6.dp))
                            Text("思考中… 已 " + m.reasoning.length + " 字", fontSize = 11.sp, color = Dim)
                        }
                        Spacer(Modifier.height(6.dp))
                    } else if (m.reasoning.isNotBlank() && showThinking) {
                        Row(
                            Modifier.fillMaxWidth().pointerInput(Unit) {
                                detectTapGestures { thinkOpen = !thinkOpen }
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(6.dp).background(Dim, CircleShape))
                            Spacer(Modifier.size(6.dp))
                            Text(if (thinkOpen) "思考过程 ▾" else "思考过程 ▸", fontSize = 11.sp, color = Dim)
                        }
                        if (thinkOpen) {
                            Spacer(Modifier.height(6.dp))
                            Text(m.reasoning, fontSize = 12.sp, lineHeight = 18.sp, color = Color(0xFF9AA6B2))
                            Spacer(Modifier.height(8.dp))
                        } else {
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                    if (m.content.isNotBlank()) {
                        if (plain) Text(m.content + (if (m.reasoning.isNotBlank() && m.content.isBlank()) "" else ""), color = Ink, fontSize = 15.sp, lineHeight = 25.sp)
                        else MdText(m.content, 15f, 24f)
                    } else if (m.reasoning.isNotBlank()) {
                        Text("正在思考…", fontSize = 13.sp, color = Dim)
                    }
                    if (onSpeak != null && m.content.isNotBlank()) {
                        if (compact) {
                            // 手表：三个小字按钮，一行 20dp 高，不再是 3 个 40dp 高的 TextButton
                            Row(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                MiniAction("朗读", Dim, small = true) { onSpeak() }
                                MiniAction("复制", Dim, small = true) {
                                    clip.setText(AnnotatedString(m.content))
                                    Toast.makeText(ctx, "已复制", Toast.LENGTH_SHORT).show()
                                }
                                MiniAction("分享", Dim, small = true) {
                                    runCatching {
                                        ctx.startActivity(
                                            android.content.Intent.createChooser(
                                                android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(android.content.Intent.EXTRA_TEXT, m.content)
                                                },
                                                "分享回答",
                                            ),
                                        )
                                    }.onFailure { Toast.makeText(ctx, "没有可分享的应用", Toast.LENGTH_SHORT).show() }
                                }
                            }
                        } else Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
                            TextButton(onClick = onSpeak, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text("朗读", fontSize = 10.sp, color = Dim)
                            }
                            TextButton(onClick = {
                                clip.setText(AnnotatedString(m.content))
                                Toast.makeText(ctx, "已复制", Toast.LENGTH_SHORT).show()
                            }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text("复制", fontSize = 10.sp, color = Dim)
                            }
                            TextButton(onClick = {
                                runCatching {
                                    ctx.startActivity(
                                        android.content.Intent.createChooser(
                                            android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(android.content.Intent.EXTRA_TEXT, m.content)
                                            },
                                            "分享回答",
                                        ),
                                    )
                                }.onFailure { Toast.makeText(ctx, "没有可分享的应用", Toast.LENGTH_SHORT).show() }
                            }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text("分享", fontSize = 10.sp, color = Dim)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InputBar(
    input: String, onChange: (String) -> Unit, focus: FocusRequester,
    keyboard: androidx.compose.ui.platform.SoftwareKeyboardController?,
    busy: Boolean, onSend: () -> Unit, onStop: () -> Unit, onVoice: () -> Unit,
    compact: Boolean = false, sideInset: Dp = 0.dp,
) {
    // 手表：输入框从 56dp 压到 40dp，屏幕留给消息；圆屏两端按弧度缩进
    val lineH = with(LocalDensity.current) { 16.sp.toDp() }
    val fieldH = 40.dp
    val vPad = ((fieldH - lineH) / 2f).coerceAtLeast(0.dp)
    Row(Modifier.fillMaxWidth()
        .padding(start = (if (compact) 8.dp else 12.dp) + sideInset, end = (if (compact) 8.dp else 12.dp) + sideInset, top = if (compact) 4.dp else 8.dp, bottom = if (compact) 4.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val fieldColors = TextFieldDefaults.colors(
            focusedContainerColor = Card, unfocusedContainerColor = Card,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Blue,
        )
        val fieldTextStyle = LocalTextStyle.current.copy(fontSize = 13.sp, lineHeight = 16.sp, color = Ink)
        val placeholderText = if (compact) "打字 / 说话" else "点一下打字，麦克风说话"
        if (compact) {
            // Material TextField 固定最小 56dp 高，手表上改用 BasicTextField 自己排版（文字垂直居中）
            BasicTextField(
                value = input, onValueChange = onChange,
                modifier = Modifier.weight(1f).height(fieldH).background(Card, RoundedCornerShape(28.dp)).focusRequester(focus),
                singleLine = true,
                textStyle = fieldTextStyle,
                cursorBrush = SolidColor(Blue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend(); keyboard?.hide() }),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = vPad), contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) Text(placeholderText, fontSize = 12.sp, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        inner()
                    }
                },
            )
        } else TextField(
            value = input, onValueChange = onChange,
            placeholder = { Text(placeholderText, fontSize = 13.sp, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            singleLine = true, shape = RoundedCornerShape(28.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend(); keyboard?.hide() }),
            modifier = Modifier.weight(1f).focusRequester(focus),
        )
        MicButton(onClick = onVoice, compact = compact)
        Button(
            onClick = if (busy) onStop else onSend,
            enabled = busy || input.isNotBlank(),
            shape = CircleShape, modifier = Modifier.size(if (compact) 40.dp else 50.dp), contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (busy) CardHi else Blue,
                contentColor = if (busy) Ink else Color.White,
                disabledContainerColor = Card, disabledContentColor = Dim),
        ) { Text(if (busy) "■" else "↑", fontSize = 17.sp) }
    }
}

@Composable
private fun MicButton(onClick: () -> Unit, compact: Boolean = false) {
    val btnSize = if (compact) 36.dp else 46.dp
    Box(
        Modifier.size(btnSize)
            .background(Card, CircleShape)
            .pointerInput(Unit) { detectTapGestures { onClick() } },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Ink,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.38f, h * 0.08f),
                size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.48f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f),
            )
            drawArc(
                color = Ink, startAngle = 0f, sweepAngle = 180f, useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.28f),
                size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.44f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawLine(Ink, androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.72f), androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.86f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

/** 贴底面板：由调用方画在当前页面的 Box 里，最外层要能 Align（BoxScope）。 */
@Composable
private fun BoxScope.ModelSheet(prefs: Prefs, onClose: () -> Unit, onManage: () -> Unit) {
    val env = LocalEnv.current
    val compact = env.compact
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .background(Color(0xFF101113), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(horizontal = if (compact) 14.dp else 20.dp)
            .padding(top = if (compact) 10.dp else 12.dp, bottom = if (compact) 10.dp else 26.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = if (compact) 6.dp else 14.dp)) {
            Column(Modifier.weight(1f)) {
                Text("选择模型", fontSize = if (compact) 15.sp else 17.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text("当前：" + prefs.effectiveModel(), fontSize = 11.sp, color = Blue, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            MiniAction("关闭", Dim, onClick = onClose)
        }
        if (prefs.provider == "deepseek") {
            val presets = listOf("deepseek-flash" to "快 · 省", "deepseek-v4-pro" to "强")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { (id, sub) ->
                    ModelCard(id, sub, prefs.effectiveModel() == id, Modifier.weight(1f), compact) { prefs.model = id }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(20.dp)).padding(if (compact) 12.dp else 16.dp)) {
                Column {
                    Text("自定义供应商", fontSize = 13.sp, color = Ink)
                    Spacer(Modifier.height(4.dp))
                    Text("当前模型：" + prefs.model, fontSize = 11.sp, color = Dim)
                }
            }
        }
        Spacer(Modifier.height(if (compact) 10.dp else 18.dp))
        Text("思考深度", fontSize = 12.sp, color = Dim)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("不思考", "低", "高", "最高").forEachIndexed { i, t ->
                val sel = prefs.thinkLevel == i
                Box(
                    Modifier.weight(1f)
                        .background(if (sel) BlueDim else Card, RoundedCornerShape(16.dp))
                        .pointerInput(i) { detectTapGestures { prefs.thinkLevel = i } }
                        .padding(vertical = if (compact) 9.dp else 11.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(t, fontSize = 11.sp, color = if (sel) Color.White else Dim) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (prefs.thinkLevel > 0) "思考内容显示在气泡里，可以和本地工具一起用"
            else "不思考：回答更快、更省，适合简单问题",
            fontSize = 10.sp, color = Dim,
        )
        Spacer(Modifier.height(10.dp))
        MiniAction("管理模型 ›", Blue, onClick = onManage)
    }
}

@Composable
private fun ModelCard(title: String, sub: String, selected: Boolean, modifier: Modifier, compact: Boolean = false, onClick: () -> Unit) {
    Column(
        modifier
            .background(if (selected) BlueDim else Card, RoundedCornerShape(20.dp))
            .padding(1.dp)
            .background(if (selected) Color(0xFF1B2456) else Card, RoundedCornerShape(19.dp))
            .pointerInput(title) { detectTapGestures { onClick() } }
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 10.dp else 14.dp),
    ) {
        Text(title, fontSize = if (compact) 12.sp else 14.sp, color = Ink, fontWeight = FontWeight.Medium, maxLines = 2)
        Spacer(Modifier.height(4.dp))
        Text(sub, fontSize = 10.sp, color = Dim)
    }
}

@Composable
private fun AccountPage(prefs: Prefs) {
    val ctx = LocalContext.current
    var tick by remember { mutableStateOf(0) }
    val token = remember(tick) { prefs.dsToken }
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
    ) { tick++ }
    LaunchedEffect(token, tick) { if (token.isNotBlank()) AccountCache.ensure(token, force = tick > 0) }

    fun open(url: String) {
        runCatching {
            ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        }.onFailure { Toast.makeText(ctx, "这台设备没有浏览器", Toast.LENGTH_SHORT).show() }
    }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().background(if (token.isNotBlank()) Color(0xFF151A2E) else Card, R).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).background(if (token.isNotBlank()) Blue else CardHi, CircleShape), contentAlignment = Alignment.Center) {
                val av = AccountCache.avatar
                if (av != null && token.isNotBlank()) {
                    androidx.compose.foundation.Image(
                        bitmap = av, contentDescription = "头像",
                        modifier = Modifier.size(52.dp).clip(CircleShape),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    )
                } else {
                    Text(if (token.isNotBlank()) (AccountCache.name ?: "D").take(1) else "?", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(AccountCache.name ?: if (token.isNotBlank()) "DeepSeek 用户" else "未登录", fontSize = 15.sp, color = Ink)
                Spacer(Modifier.height(3.dp))
                Text(
                    if (token.isNotBlank()) AccountCache.masked.ifBlank { "账号已连接" }
                    else "登录后可用账号额度，不需要 API Key",
                    fontSize = 10.sp, color = Dim,
                )
            }
        }
        if (token.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().background(Card, R).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("余额", fontSize = 11.sp, color = Dim)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        AccountCache.balance?.let {
                            it + if (AccountCache.currency == "CNY") " 元" else " " + AccountCache.currency
                        } ?: if (AccountCache.loading) "获取中…" else "—",
                        fontSize = 20.sp, color = Ink, fontWeight = FontWeight.SemiBold,
                    )
                }
                val scope = rememberCoroutineScope()
                TextButton(onClick = { tick++; scope.launch { AccountCache.ensure(token, force = true) } }) { Text("刷新", fontSize = 11.sp, color = Blue) }
            }
            Spacer(Modifier.height(10.dp))
            SettingRow("API 用量", "打开 DeepSeek 官方用量页") { open("https://platform.deepseek.com/usage") }
            SettingRow("充值", "打开 DeepSeek 官方充值页") { open("https://platform.deepseek.com/top_up") }
            SettingRow("账号设置", "打开官方控制台") { open("https://platform.deepseek.com") }
            if (AccountCache.error.isNotBlank()) Text(AccountCache.error, fontSize = 10.sp, color = Color(0xFFFF8B93))
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { prefs.dsToken = ""; AccountCache.clear(); tick++ }) { Text("退出登录", fontSize = 12.sp, color = Dim) }
        } else {
            Spacer(Modifier.height(12.dp))
            Button(onClick = { launcher.launch(android.content.Intent(ctx, LoginActivity::class.java)) },
                shape = RBig, modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)) {
                Text("用 DeepSeek 账号登录")
            }
            Spacer(Modifier.height(8.dp))
            Text("会在应用内打开 platform.deepseek.com 授权页；密码只输入给 DeepSeek 官方页面", fontSize = 10.sp, color = Dim)
        }
    }
}

@Composable
private fun AccountCard(prefs: Prefs, onClick: () -> Unit) {
    val token = prefs.dsToken
    LaunchedEffect(token) { if (token.isNotBlank()) AccountCache.ensure(token) }
    Row(
        Modifier.fillMaxWidth()
            .background(if (token.isNotBlank()) Color(0xFF151A2E) else Card, RoundedCornerShape(20.dp))
            .pointerInput(token) { detectTapGestures { onClick() } }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).background(if (token.isNotBlank()) Blue else CardHi, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            val av = AccountCache.avatar
            if (av != null) {
                androidx.compose.foundation.Image(
                    bitmap = av, contentDescription = "头像",
                    modifier = Modifier.size(38.dp).clip(CircleShape),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                )
            } else {
                Text(
                    if (token.isNotBlank()) (AccountCache.name ?: "D").take(1) else "?",
                    fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(AccountCache.name ?: if (token.isNotBlank()) "DeepSeek 用户" else "未登录", fontSize = 13.sp, color = Ink)
            Spacer(Modifier.height(3.dp))
            Text(
                if (token.isNotBlank()) "余额：" + (AccountCache.balance?.let { it + if (AccountCache.currency == "CNY") " 元" else " " + AccountCache.currency } ?: "获取中…")
                else "点这里登录 DeepSeek",
                fontSize = 10.sp, color = if (token.isNotBlank()) Blue else Dim,
            )
        }
    }
}

@Composable
private fun AccountCardPlaceholder() {
    Row(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 14.dp)) {
        Box(Modifier.size(38.dp).background(CardHi, CircleShape))
        Spacer(Modifier.size(10.dp))
        Text("DeepSeek 账号", fontSize = 13.sp, color = Dim)
    }
}

@Composable
private fun ToolListPage(prefs: Prefs) {
    Column(Modifier.fillMaxWidth()) {
        ToggleRow("本地工具（时间 / 计算 / 设备信息）", prefs.localTools) { prefs.localTools = it }
        Spacer(Modifier.height(8.dp))
        Text("开启后模型可调用本地工具，不需要额外权限", fontSize = 9.sp, color = Dim)
        Spacer(Modifier.height(10.dp))
        ToolRow("思考过程", when {
            prefs.thinkLevel > 0 -> "已开启 · " + listOf("低", "高", "最高")[prefs.thinkLevel.coerceIn(1, 3) - 1]
            prefs.webSearch -> "已开启（联网搜索自带）"
            else -> "未开启"
        })
        ToolRow("联网搜索", if (prefs.webSearch) "已开启 · web_search 工具" else "未开启")
        ToolRow("Markdown 渲染", "已开启")
        ToolRow("朗读 / 复制 / 分享", "已开启")
        ToolRow("联网账号额度", if (prefs.dsToken.isNotBlank()) "已登录" else "未登录")
        ToolRow("本地文件 / 命令执行", "未实现（后续版本）", dim = true)
        ToolRow("云端构建", "未实现（后续版本）", dim = true)
        Spacer(Modifier.height(10.dp))
        Text("这些能力会随设置开关变化；模型不会自行调用未开启的工具。", fontSize = 10.sp, color = Dim)
    }
}

@Composable
private fun ToolRow(name: String, state: String, dim: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(Card, R).padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(name, fontSize = 13.sp, color = if (dim) Dim else Ink, modifier = Modifier.weight(1f))
        Text(state, fontSize = 10.sp, color = if (dim) Dim else Blue)
    }
}
