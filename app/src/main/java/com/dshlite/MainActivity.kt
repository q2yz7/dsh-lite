package com.dshlite

import android.app.Activity
import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.core.content.ContextCompat
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.combinedClickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.DragInteraction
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.dshlite.ui.StreamingMdText
import com.dshlite.ui.AttachmentStrip
import com.dshlite.ui.AttachmentList
import com.dshlite.ui.Ink
import com.dshlite.ui.Dim
import com.dshlite.ui.Blue
import com.dshlite.ui.BlueDim
import com.dshlite.ui.Card
import com.dshlite.ui.CardHi
import com.dshlite.ui.DangerColor
import com.dshlite.ui.OkColor
import com.dshlite.ui.R
import com.dshlite.ui.RBig
import com.dshlite.ui.BodyStyle
import com.dshlite.ui.SmallStyle
import com.dshlite.ui.MetaStyle
import com.dshlite.ui.LabelStyle
import com.dshlite.ui.TitleStyle
import com.dshlite.ui.LiteMotion
import com.dshlite.ui.LocalMotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

private val scheme = darkColorScheme(
    primary = Blue, onPrimary = Color.White,
    background = Color.Black, onBackground = Ink,
    surface = Color.Black, onSurface = Ink,
)

private val springSpec = spring<Float>(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)

private enum class Screen { Welcome, Sessions, Chat, Settings, Account }
internal enum class SettingsPage { Home, Model, ChatOpt, Voice, Display, Account, Tools, Perf, Usage, About }

/**
 * 屏幕环境：compact = 手表类小屏；fontScale = 小屏自动缩小的字号倍率；
 * radiusDp = 圆屏半径（方屏为 0），用来算圆弧切掉的边角。
 */
internal data class Env(
    val isRound: Boolean,
    val widthDp: Int,
    val heightDp: Int,
    val fontScale: Float,
    val compact: Boolean,
    val radiusDp: Float,
)

internal val LocalEnv = staticCompositionLocalOf { Env(false, 360, 800, 1f, false, 0f) }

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
    val env = LocalEnv.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f))
                .pointerInput(Unit) { detectTapGestures { onDismiss() } }
                .padding(if (env.compact) 10.dp else 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val maxDialogHeight = maxHeight - (if (env.compact) 12.dp else 24.dp)
            Column(
                Modifier.fillMaxWidth().widthIn(max = 320.dp).heightIn(max = maxDialogHeight)
                    .background(Color(0xFF16181B), R)
                    .padding(if (env.compact) 12.dp else 16.dp),
            ) {
                Text(title, style = TitleStyle)
                Spacer(Modifier.height(6.dp))
                // 正文可滚动，按钮固定在底部：长文本不会把小屏上的确认按钮挤出视口。
                Box(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    Text(text, style = LabelStyle)
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) { buttons() }
            }
        }
    }
}

/** 小触控面积的按钮，手表上用（TextButton 最小 58×40dp，太占地方）。 */
@Composable
private fun MiniAction(label: String, color: Color, small: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.heightIn(min = if (small) 28.dp else 34.dp).clip(R).clickable { onClick() }
            .padding(horizontal = if (small) 8.dp else 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = color, fontSize = if (small) 10.sp else 12.sp)
    }
}

/** 对话框里的纵向选项行：整行可点、36dp 高。 */
@Composable
private fun DialogOption(label: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 36.dp).clip(R).background(Card)
            .clickable { onClick() }.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 12.sp, color = color)
    }
}

/** 一次动画直接滚到最底部；大 scrollOffset 会被列表自动夹到最大可滚动位置，避免两段动画中间停顿。 */
private suspend fun scrollToBottom(state: androidx.compose.foundation.lazy.LazyListState, animate: Boolean = true) {
    val total = state.layoutInfo.totalItemsCount
    if (total <= 0) return
    if (animate) {
        state.animateScrollToItem(total - 1, scrollOffset = 1_000_000)
    } else {
        state.scrollToItem(total - 1, scrollOffset = 1_000_000)
    }
}

/** 左边缘往右滑、或右边缘往左滑，都能打开抽屉。 */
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
        val fromLeft = down.position.x < size.width * 0.25f && dx > slop && abs(dx) > abs(dy) * 1.5f
        val fromRight = down.position.x > size.width * 0.75f && dx < -slop && abs(dx) > abs(dy) * 1.5f
        if (fromLeft || fromRight) onOpen()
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
        com.dshlite.net.LocalTools.appContext = applicationContext
        Logx.log("app", "start v" + BuildConfig.VERSION_NAME + " sdk=" + android.os.Build.VERSION.SDK_INT)
        Logx.log("config", "provider=" + prefs.provider + " model=" + prefs.effectiveModel() +
            " localTools=" + prefs.localTools + " androidOps=" + prefs.androidOps + " groups=" + prefs.toolGroups +
            " webSearch=" + prefs.webSearch + " animations=" + prefs.animations + " density=" + prefs.density +
            " fontScale=" + prefs.fontScale + " streamMs=" + prefs.streamIntervalMs)
        val activity = this
        setContent {
            // 跟随 Configuration 变化（清单里声明了 configChanges，Activity 不会重建）
            val env = detectEnv(LocalConfiguration.current, prefs.fontFactor())
            CompositionLocalProvider(LocalEnv provides env, LocalMotion provides LiteMotion(prefs.animations)) {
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
                                val keyboard = LocalSoftwareKeyboardController.current
                                // 设置内的返回栈交给 SettingsNav（与单测跑同一份逻辑）：
                                // 子页返回回上一级，首页返回才回对话
                                val settingsNav = remember { SettingsNav() }
                                var settingsPage by remember { mutableStateOf(SettingsPage.Home) }
                                // 打开应用/切换页面时不要自动弹输入法；只有用户点输入框才显示。
                                LaunchedEffect(screen, settingsPage) {
                                    Logx.log("nav", "screen=" + screen + " settings=" + settingsPage)
                                    keyboard?.hide()
                                }
                                fun goSettings(p: SettingsPage) { settingsPage = p; screen = Screen.Settings }
                                fun openSettings(p: SettingsPage) { settingsNav.enter(p); goSettings(settingsNav.current) }
                                fun settingsBack() {
                                    if (settingsNav.back()) goSettings(settingsNav.current) else screen = Screen.Chat
                                }
                                val content: @Composable (Screen) -> Unit = { cur ->
                                when (cur) {
                                    Screen.Welcome -> SetupFlow(
                                        prefs = prefs,
                                        onDone = { prefs.onboarded = true; screen = Screen.Chat },
                                    )
                                    Screen.Sessions -> SessionsScreen(
                                        prefs = prefs,
                                        onOpen = { id -> Store.currentId = id; Store.save(); screen = Screen.Chat },
                                        onNew = {
                                            when (Store.newSession("sessions-plus")) {
                                                Store.NewSessionResult.Created -> screen = Screen.Chat
                                                Store.NewSessionResult.AlreadyBlank ->
                                                    Toast.makeText(activity, "已经在新对话中", Toast.LENGTH_SHORT).show()
                                            }
                                        },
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
                                        PageScaffold(title = "DeepSeek 账号", onBack = { screen = Screen.Chat }) {
                                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                                                AccountPage(prefs)
                                            }
                                        }
                                    }
                                    Screen.Chat -> ChatScreen(
                                        prefs = prefs,
                                        onSessions = { screen = Screen.Sessions },
                                        onSettings = { openSettings(SettingsPage.Home) },
                                        onModel = { openSettings(SettingsPage.Model) },
                                        onAccount = { screen = Screen.Account },
                                        startVoice = { cb -> startVoice(cb) },
                                        onUsage = { openSettings(SettingsPage.Usage) },
                                    )
                                    Screen.Settings -> SettingsRoot(
                                        prefs = prefs,
                                        page = settingsPage,
                                        onPage = { p -> settingsNav.open(p); goSettings(settingsNav.current) },
                                        onBack = { settingsBack() },
                                        onReplayGuide = { prefs.onboarded = false; screen = Screen.Welcome },
                                    )
                                }
                                }
                                // 根页面直接切换：转场期间不再同时保留两个可点击页面，避免误触。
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
    val motion = LocalMotion.current
    val enter = if (motion.enabled) fadeIn(springSpec) else EnterTransition.None
    val enter2 = if (motion.enabled) {
        fadeIn(springSpec) + slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)) { it / 3 }
    } else EnterTransition.None
    val exit = if (motion.enabled) fadeOut() else ExitTransition.None
    AnimatedVisibility(visible = page == 0, enter = enter, exit = exit) {
        WelcomeScreen(onNext = { page = 1 })
    }
    AnimatedVisibility(visible = page == 1, enter = enter2, exit = exit) {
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
                .padding(horizontal = if (env.compact) 14.dp else 22.dp, vertical = if (env.compact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text("DSH Lite", fontSize = if (env.compact) 24.sp else 30.sp, color = Ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(if (env.compact) 3.dp else 6.dp))
            Text("手腕上的 AI，一屏一件事", fontSize = if (env.compact) 11.sp else 13.sp, color = Dim)
            if (env.compact) {
                // 手表屏只有 215dp 高：三张卡片会把「开始设置」挤出屏幕，压成两行提示保证按钮首屏可见
                Spacer(Modifier.height(10.dp))
                Text("输入框打字提问", fontSize = 12.sp, color = Ink)
                Spacer(Modifier.height(6.dp))
                Text("从左边往右滑打开菜单", fontSize = 12.sp, color = Ink)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onNext, shape = RBig, modifier = Modifier.fillMaxWidth().height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)) {
                    Text("开始设置", fontSize = 14.sp)
                }
            } else {
                Spacer(Modifier.height(26.dp))
                Tip("点输入框", "用键盘打字")
                Spacer(Modifier.height(10.dp))
                Tip("从左边往右滑", "或点右上角 ≡ 打开功能面板")
                Spacer(Modifier.height(30.dp))
                Button(onClick = onNext, shape = RBig, modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)) {
                    Text("开始设置", fontSize = 15.sp)
                }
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
            ModelFields(prefs, onSaved = onDone, showSaveButton = true)
            Spacer(Modifier.height(10.dp))
            Text("也可以用 DeepSeek 官方接口，填 Key 即可", fontSize = 11.sp, color = Dim)
        }
    }
}

/** 供应商预设：横向可滚动的一行胶囊，避免手表上 2×2 占掉半屏。 */
@Composable
private fun ProviderRow(selected: String, onPick: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        listOf(
            "deepseek" to "DeepSeek",
            "openai" to "OpenAI",
            "gemini" to "Gemini",
            "custom" to "自定义",
        ).forEach { (id, label) ->
            val sel = selected == id
            Box(
                Modifier.heightIn(min = 36.dp).clip(R).background(if (sel) BlueDim else Card)
                    .clickable { onPick(id) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, fontSize = 12.sp, color = if (sel) Color.White else Dim, maxLines = 1) }
        }
    }
}

@Composable
internal fun ModelFields(prefs: Prefs, onSaved: () -> Unit = {}, showSaveButton: Boolean = false) {
    val ctx = LocalContext.current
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
    val retired = setOf("deepseek-chat", "deepseek-reasoner", "deepseek-v3", "deepseek-v4-flash")

    fun switchProvider(id: String) {
        if (id == provider) return
        provider = id
        // 切换供应商必须清空上一个供应商的接口、Key、模型和已读取列表，避免串用。
        val defaults = providerDefaults(id)
        base = defaults.baseUrl
        key = defaults.apiKey
        model = defaults.model
        models = emptyList()
        msg = ""
    }

    fun commit(): Boolean {
        val effectiveBase = base.trim().let {
            if (provider == "deepseek" && it.isEmpty()) "https://api.deepseek.com/v1" else it
        }
        if (effectiveBase.isEmpty()) {
            msg = "先填接口地址"
            return false
        }
        val trimmed = model.trim()
        val effectiveModel = if (provider == "deepseek" && (trimmed.isEmpty() || trimmed in retired)) "deepseek-flash" else trimmed
        if (effectiveModel.isEmpty()) {
            msg = "请填写或选择模型"
            return false
        }
        prefs.provider = provider
        prefs.baseUrl = effectiveBase
        prefs.apiKey = key
        prefs.model = if (provider == "deepseek" && (trimmed.isEmpty() || trimmed in retired)) "" else trimmed
        prefs.temperature = temp
        prefs.topP = topP
        prefs.maxTokens = maxTok
        Logx.log("model", "provider=" + provider + " model=" + effectiveModel + " base=" + effectiveBase +
            " temp=" + temp + " topP=" + topP + " maxTokens=" + maxTok)
        return true
    }

    // 返回/离开本页即保存；不再需要底部的“保存”按钮。
    val latestCommit = rememberUpdatedState(newValue = { commit() })
    val latestMsg = rememberUpdatedState(newValue = msg)
    DisposableEffect(Unit) {
        onDispose {
            if (!latestCommit.value()) {
                runCatching { Toast.makeText(ctx, latestMsg.value.ifBlank { "配置未保存" }, Toast.LENGTH_SHORT).show() }
            }
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().background(BlueDim, RoundedCornerShape(20.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("当前模型", style = MetaStyle.copy(color = Color(0xFFB9C4FF)))
                Spacer(Modifier.height(4.dp))
                Text(prefs.effectiveModel(), fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = { model = if (provider == "deepseek") "deepseek-flash" else "" }) {
                Text("恢复默认", fontSize = 10.sp, color = Color(0xFFB9C4FF))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("供应商", style = LabelStyle)
        Spacer(Modifier.height(6.dp))
        ProviderRow(provider) { id -> switchProvider(id) }
        Spacer(Modifier.height(12.dp))
        if (!isDeepSeek) {
            OutlinedTextField(value = base, onValueChange = { base = it }, label = { Text("接口地址", style = LabelStyle) },
                singleLine = true, shape = R, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("接口密钥", style = LabelStyle) },
                singleLine = true, shape = R, modifier = Modifier.fillMaxWidth())
        } else if (!accountMode) {
            OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("接口密钥", style = LabelStyle) },
                singleLine = true, shape = R, modifier = Modifier.fillMaxWidth())
        }
        if (isDeepSeek) {
            Spacer(Modifier.height(10.dp))
            Text("官方模型", style = LabelStyle)
            Spacer(Modifier.height(6.dp))
            SegRow(listOf("deepseek-flash" to "Flash · 快", "deepseek-v4-pro" to "Pro · 强"), model) { model = it }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("模型名", style = LabelStyle) },
            singleLine = true, shape = R, modifier = Modifier.fillMaxWidth())
        if (!accountMode) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniAction("粘贴密钥", Blue) {
                    val t = clip.getText()?.text
                    if (!t.isNullOrBlank()) { key = t.trim(); msg = "已粘贴密钥" } else msg = "剪贴板是空的"
                }
                Button(onClick = {
                    if (!isDeepSeek && key.isBlank()) { msg = "先填接口密钥"; return@Button }
                    if (isDeepSeek && key.isBlank() && prefs.dsToken.isBlank()) { msg = "先登录账号或填接口密钥"; return@Button }
                    loading = true; msg = ""
                    scope.launch {
                        val res = runCatching { withContext(Dispatchers.IO) { ModelsApi.list(base, key) } }
                        loading = false
                        res.onSuccess { models = it; msg = if (it.isEmpty()) "没有返回模型" else "读到 " + it.size + " 个" }
                            .onFailure { msg = "读取失败：" + (it.message ?: "") }
                    }
                }, enabled = !loading, shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Card, contentColor = Blue)) {
                    Text(if (loading) "读取中…" else "读取模型列表", fontSize = 12.sp)
                }
                if (msg.isNotBlank()) Text(msg, style = MetaStyle)
            }
        } else if (msg.isNotBlank()) {
            Text(msg, style = MetaStyle)
        }
        if (models.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                models.forEach { m ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 38.dp)
                        .background(if (m == model) BlueDim else Card, R)
                        .clickable { model = m }
                        .padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(m, style = LabelStyle.copy(color = if (m == model) Color.White else Ink),
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (m == model) Text("✓", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("温度 " + String.format(java.util.Locale.US, "%.1f", temp), style = LabelStyle)
        Slider(
            value = temp, onValueChange = { temp = it }, valueRange = 0f..1.5f, steps = 14,
            colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue),
        )
        Spacer(Modifier.height(8.dp))
        Text("核采样 " + String.format(java.util.Locale.US, "%.2f", topP), style = LabelStyle)
        Slider(value = topP, onValueChange = { topP = it }, valueRange = 0.1f..1f,
            colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
        Spacer(Modifier.height(8.dp))
        Text("最大回复长度 " + maxTok, style = LabelStyle)
        Slider(value = maxTok.toFloat(), onValueChange = { maxTok = it.toInt() }, valueRange = 512f..8192f, steps = 14,
            colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
        Spacer(Modifier.height(8.dp))
        Text("思考深度 " + listOf("不思考", "低", "高", "最高")[prefs.thinkLevel.coerceIn(0, 3)], style = LabelStyle)
        SegRow(listOf("0" to "不思考", "1" to "低", "2" to "高", "3" to "最高"), prefs.thinkLevel.coerceIn(0, 3).toString()) { prefs.thinkLevel = it.toInt() }
        if (showSaveButton) {
            Spacer(Modifier.height(12.dp))
            Button(onClick = { if (commit()) onSaved() }, shape = RBig,
                modifier = Modifier.fillMaxWidth().height(44.dp).testTag(Tags.SAVE),
                colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)) {
                Text("完成")
            }
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
internal fun SessionsScreen(prefs: Prefs, onOpen: (String) -> Unit, onNew: () -> Unit, onBack: () -> Unit, onDelete: (Session) -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var q by remember { mutableStateOf("") }
    var menuFor by remember { mutableStateOf<Session?>(null) }
    var renameFor by remember { mutableStateOf<Session?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteFor by remember { mutableStateOf<Session?>(null) }

    val rev = Store.revision
    val all = Store.ordered()
    val list = if (q.isBlank()) all else all.filter { s ->
        s.title.contains(q, true) || s.messages.any { it.content.contains(q, true) }
    }

    menuFor?.let { s ->
        AppDialog(onDismiss = { menuFor = null }, title = s.title, text = "选择操作") {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DialogOption("重命名", Blue) { renameFor = s; renameText = s.title; menuFor = null }
                DialogOption(if (s.pinned) "取消置顶" else "置顶", Blue) { Store.togglePin(s.id); menuFor = null }
                DialogOption("导出", Blue) {
                    menuFor = null
                    scope.launch(Dispatchers.IO) {
                        val path = runCatching { Exporter.save(ctx, s, prefs.effectiveModel(), true) }.getOrNull()
                        withContext(Dispatchers.Main) { Toast.makeText(ctx, path?.let { "已导出：" + it } ?: "导出失败", Toast.LENGTH_LONG).show() }
                    }
                }
                DialogOption("删除", DangerColor) { deleteFor = s; menuFor = null }
            }
        }
    }
    renameFor?.let { s ->
        AppDialog(onDismiss = { renameFor = null }, title = "重命名", text = "") {
            Column {
                OutlinedTextField(value = renameText, onValueChange = { renameText = it.take(20) }, singleLine = true,
                    shape = R, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniAction("取消", Dim) { renameFor = null }
                    MiniAction("保存", Blue) { Store.rename(s.id, renameText.ifBlank { s.title }); renameFor = null }
                }
            }
        }
    }
    deleteFor?.let { s ->
        AppDialog(onDismiss = { deleteFor = null }, title = "删除会话？", text = "「" + s.title + "」及其消息会被删除，不能恢复。") {
            MiniAction("删除", DangerColor) { deleteFor = null; onDelete(s) }
            MiniAction("取消", Dim) { deleteFor = null }
        }
    }

    PageScaffold(
        title = "会话",
        onBack = onBack,
        actions = {
            Box(
                Modifier.size(40.dp).clip(CircleShape).semantics { contentDescription = "新对话" }
                    .clickable { onNew() }.testTag(Tags.NEW_SESSION),
                contentAlignment = Alignment.Center,
            ) { IconPlus() }
        },
    ) {
        Row(
            Modifier.fillMaxWidth().height(38.dp).clip(R).background(Card).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = q, onValueChange = { q = it }, singleLine = true,
                textStyle = TextStyle(color = Ink, fontSize = 13.sp),
                modifier = Modifier.weight(1f).testTag(Tags.SEARCH),
                decorationBox = { inner -> if (q.isBlank()) Text("搜索会话", fontSize = 13.sp, color = Dim); inner() },
            )
            if (q.isNotBlank()) Text("×", fontSize = 16.sp, color = Dim, modifier = Modifier.clickable { q = "" })
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(Modifier.fillMaxSize().testTag(Tags.SESSION_LIST), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (list.isEmpty()) {
                item { Text(if (q.isBlank()) "还没有会话" else "没有匹配的会话", fontSize = 12.sp, color = Dim, modifier = Modifier.padding(12.dp)) }
            }
            items(list, key = { it.id }) { s ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 46.dp).clip(R)
                        .background(if (s.id == Store.currentId) CardHi else Card)
                        .combinedClickable(onClick = { onOpen(s.id) }, onLongClick = { menuFor = s })
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (s.pinned) Text("顶", fontSize = 9.sp, color = Blue, modifier = Modifier.padding(end = 4.dp))
                            Text(s.title, fontSize = 14.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(s.messages.size.toString() + " 条消息", fontSize = 10.sp, color = Dim)
                    }
                    if (s.id == Store.currentId) Text("当前", fontSize = 10.sp, color = Blue)
                }
            }
        }
    }
}

/** 20dp 线性图标：不用字符当图标，换字体也不会歪。 */
@Composable
private fun IconBack() = Canvas(Modifier.size(20.dp)) {
    val w = size.width; val st = 1.6.dp.toPx()
    drawLine(Ink, Offset(w * 0.62f, w * 0.22f), Offset(w * 0.36f, w * 0.5f), st, StrokeCap.Round)
    drawLine(Ink, Offset(w * 0.36f, w * 0.5f), Offset(w * 0.62f, w * 0.78f), st, StrokeCap.Round)
}

@Composable
private fun IconMenu() = Canvas(Modifier.size(20.dp)) {
    val w = size.width; val st = 1.6.dp.toPx()
    listOf(0.3f, 0.5f, 0.7f).forEach { y ->
        drawLine(Ink, Offset(w * 0.18f, w * y), Offset(w * 0.82f, w * y), st, StrokeCap.Round)
    }
}

@Composable
private fun IconDown() = Canvas(Modifier.size(16.dp)) {
    val w = size.width; val st = 1.8.dp.toPx()
    drawLine(Ink, Offset(w * 0.25f, w * 0.38f), Offset(w * 0.5f, w * 0.66f), st, StrokeCap.Round)
    drawLine(Ink, Offset(w * 0.5f, w * 0.66f), Offset(w * 0.75f, w * 0.38f), st, StrokeCap.Round)
}

@Composable
private fun IconPlus() = Canvas(Modifier.size(18.dp)) {
    val w = size.width; val st = 1.6.dp.toPx()
    drawLine(Blue, Offset(w * 0.2f, w * 0.5f), Offset(w * 0.8f, w * 0.5f), st, StrokeCap.Round)
    drawLine(Blue, Offset(w * 0.5f, w * 0.2f), Offset(w * 0.5f, w * 0.8f), st, StrokeCap.Round)
}

@Composable
private fun PageScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    body: @Composable ColumnScope.() -> Unit,
) {
    val env = LocalEnv.current
    val inset = roundInset(env, 34f)
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().height(36.dp).padding(start = 8.dp + inset, end = 8.dp + inset),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).clickable { onBack() }.testTag(Tags.BACK),
                contentAlignment = Alignment.Center,
            ) { IconBack() }
            Text(
                title, fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            actions()
        }
        Column(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 14.dp).padding(bottom = 10.dp)) { body() }
    }
}

@Composable
internal fun SettingsRoot(prefs: Prefs, page: SettingsPage, onPage: (SettingsPage) -> Unit, onBack: () -> Unit, onReplayGuide: () -> Unit) {
    val sctx = LocalContext.current
    var exportState by remember { mutableStateOf("未导出") }
    var confirmExport by remember { mutableStateOf(false) }
    var exportedPath by remember { mutableStateOf<String?>(null) }
    val exportScope = rememberCoroutineScope()
    val clip = LocalClipboardManager.current
    val needPerm = Build.VERSION.SDK_INT < 29 &&
        ContextCompat.checkSelfPermission(sctx, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
    val doExport: () -> Unit = {
        exportScope.launch(Dispatchers.IO) {
            val path = runCatching { Logx.export(sctx) }.getOrNull()
            withContext(Dispatchers.Main) {
                exportState = path?.substringAfterLast('/')?.take(18) ?: "失败"
                Logx.log("export", "path=" + (path ?: "FAILED"))
                exportedPath = path ?: ""
                Toast.makeText(sctx, path?.let { "已导出：" + it } ?: "导出失败", Toast.LENGTH_LONG).show()
            }
        }
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) doExport() else Toast.makeText(sctx, "未授权，导出到应用目录", Toast.LENGTH_SHORT).show()
    }
    val onExport: () -> Unit = { confirmExport = true }
    exportedPath?.let { path ->
        AppDialog(
            onDismiss = { exportedPath = null },
            title = if (path.isNotBlank()) "日志已导出" else "导出失败",
            text = if (path.isNotBlank()) path else "没有生成日志文件",
        ) {
            if (path.isNotBlank()) MiniAction("复制路径", Blue) {
                clip.setText(AnnotatedString(path))
                Toast.makeText(sctx, "已复制路径", Toast.LENGTH_SHORT).show()
            }
            MiniAction("关闭", Dim) { exportedPath = null }
        }
    }
    if (confirmExport) {
        AppDialog(
            onDismiss = { confirmExport = false },
            title = "导出日志？",
            text = "会写一个 .log 文件到 Download/DSH-Lite/logs/，里面含版本与设备信息。",
        ) {
            MiniAction("导出", Blue) {
                confirmExport = false
                if (needPerm) permLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) else doExport()
            }
            MiniAction("取消", Dim) { confirmExport = false }
        }
    }
    BackHandler { onBack() }
    val motion = LocalMotion.current
    // 每个设置页独立保存自己的滚动位置：进子页从顶部开始，返回首页恢复原位置。
    val scrollStates = remember { mutableMapOf<SettingsPage, ScrollState>() }
    PageScaffold(
        title = when (page) {
            SettingsPage.Home -> "设置"
            SettingsPage.Model -> "模型与接口"
            SettingsPage.ChatOpt -> "对话选项"
            SettingsPage.Voice -> "语音"
            SettingsPage.Display -> "显示"
            SettingsPage.Account -> "DeepSeek 账号"
            SettingsPage.Tools -> "可用工具"
            SettingsPage.Perf -> "性能"
            SettingsPage.Usage -> "用量"
            SettingsPage.About -> "关于"
        },
        onBack = onBack,
    ) {
        val pageTransform = if (motion.enabled) {
            (slideInHorizontally(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)) { it / 8 } +
                fadeIn(springSpec)) togetherWith fadeOut(springSpec)
        } else {
            EnterTransition.None togetherWith ExitTransition.None
        }
        AnimatedContent(
            targetState = page,
            transitionSpec = { pageTransform },
            label = "settingsPage",
            modifier = Modifier.fillMaxSize().testTag(Tags.SETTINGS_ROOT),
        ) { curPage ->
            val scroll = scrollStates.getOrPut(curPage) { ScrollState(0) }
            Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            when (curPage) {
                SettingsPage.Home -> {
                    SettingRow("对话选项", "") { onPage(SettingsPage.ChatOpt) }
                    SettingRow("显示", listOf("自动", "小", "大")[prefs.fontScale.coerceIn(0, 2)]) { onPage(SettingsPage.Display) }
                    SettingRow("语音", if (prefs.readAloud) "开" else "关") { onPage(SettingsPage.Voice) }
                    SettingRow("可用工具", if (prefs.localTools) "开" else "关") { onPage(SettingsPage.Tools) }
                    SettingRow("性能", "") { onPage(SettingsPage.Perf) }
                    SettingRow("导出日志", exportState) { onExport() }
                    SettingRow("关于", BuildConfig.VERSION_NAME) { onPage(SettingsPage.About) }
                }
                SettingsPage.Model -> {
                    // 保存后留在本页并提示，不再直接弹回对话页
                    ModelFields(prefs)
                }
                SettingsPage.ChatOpt -> {
                    var prompt by remember { mutableStateOf(prefs.systemPrompt) }
                    OutlinedTextField(value = prompt, onValueChange = { prompt = it; prefs.systemPrompt = it },
                        label = { Text("系统提示词", style = LabelStyle) }, maxLines = 3,
                        shape = R, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Text("思考过程", style = LabelStyle)
                    Spacer(Modifier.height(6.dp))
                    SegRow(listOf("false" to "默认收起", "true" to "默认展开"), prefs.thinkExpanded.toString()) { prefs.thinkExpanded = it.toBoolean() }
                    Spacer(Modifier.height(8.dp))
                    if (prefs.provider == "deepseek") {
                        ToggleRow("联网搜索", prefs.webSearch) { prefs.webSearch = it }
                    } else {
                        Text("联网搜索仅 DeepSeek 支持", style = SmallStyle)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("回答语言", style = LabelStyle)
                    Spacer(Modifier.height(6.dp))
                    SegRow(listOf("auto" to "跟随系统", "zh" to "中文", "en" to "English"), prefs.lang) { prefs.lang = it }
                }
                SettingsPage.Display -> {
                    Text("字号", style = LabelStyle)
                    Spacer(Modifier.height(6.dp))
                    SegRow(listOf("0" to "自动", "1" to "小", "2" to "大"), prefs.fontScale.coerceIn(0, 2).toString()) { prefs.fontScale = it.toInt() }
                    Spacer(Modifier.height(10.dp))
                    Text("消息密度", style = LabelStyle)
                    Spacer(Modifier.height(6.dp))
                    SegRow(listOf("standard" to "标准", "compact" to "紧凑"), prefs.density) { prefs.density = it }
                    Spacer(Modifier.height(8.dp))
                    ToggleRow("显示回答时间", prefs.showAssistantTime) { prefs.showAssistantTime = it }
                }
                SettingsPage.Account -> {
                    AccountPage(prefs)
                }
                SettingsPage.Tools -> {
                    ToolSection(prefs)
                }
                SettingsPage.Perf -> {
                    Text("流式刷新间隔 " + prefs.streamIntervalMs + " ms", style = LabelStyle)
                    Slider(value = prefs.streamIntervalMs.toFloat(), onValueChange = { prefs.streamIntervalMs = it.toInt() },
                        valueRange = 32f..200f, steps = 8,
                        colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
                    Spacer(Modifier.height(8.dp))
                    ToggleRow("精简动效", prefs.animations) { prefs.animations = it }
                }
                SettingsPage.Voice -> {
                    ToggleRow("回答后自动朗读", prefs.readAloud) { prefs.readAloud = it }
                    Spacer(Modifier.height(10.dp))
                    Text("语速 " + String.format(java.util.Locale.US, "%.1f", prefs.ttsRate), style = LabelStyle)
                    Slider(value = prefs.ttsRate, onValueChange = { prefs.ttsRate = it }, valueRange = 0.5f..2f,
                        colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
                    Text("音调 " + String.format(java.util.Locale.US, "%.1f", prefs.ttsPitch), style = LabelStyle)
                    Slider(value = prefs.ttsPitch, onValueChange = { prefs.ttsPitch = it }, valueRange = 0.5f..2f,
                        colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue))
                }
                SettingsPage.Usage -> {
                    UsageSection()
                }
                SettingsPage.About -> {
                    Text("DSH Lite " + BuildConfig.VERSION_NAME, style = BodyStyle)
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onReplayGuide) { Text("重看欢迎引导", fontSize = 12.sp, color = Dim) }
                }
            }
            }
        }
    }
}

/** 用量按会话区分：默认当前会话，可点选其它会话；全部会话合计单独标注。 */
@Composable
private fun UsageSection() {
    Store.revision // 订阅会话列表变化
    var selectedId by remember { mutableStateOf(Store.currentId) }
    val selected = Store.sessions.firstOrNull { it.id == selectedId } ?: Store.current()
    val list = Store.ordered()
    Text("按会话", style = LabelStyle)
    Spacer(Modifier.height(4.dp))
    list.forEach { s ->
        Row(
            Modifier.fillMaxWidth().padding(vertical = 2.dp).heightIn(min = 36.dp).clip(R)
                .background(if (s.id == selected.id) BlueDim else Card)
                .clickable { selectedId = s.id }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(s.title, style = SmallStyle.copy(color = if (s.id == selected.id) Color.White else Ink),
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text("~" + (s.messages.sumOf { it.content.length + it.reasoning.length } / 2) + " token",
                style = MetaStyle)
        }
    }
    Spacer(Modifier.height(8.dp))
    val st = Usage.stats(selected)
    StatRow("当前会话", selected.title)
    StatRow("消息数", st.messages.toString())
    StatRow("估算 token", st.estTokens.toString())
    StatRow("估算费用", String.format(Locale.US, "¥%.4f", st.estCostYuan))
    Spacer(Modifier.height(8.dp))
    Text("全部会话合计", style = LabelStyle)
    val all = Usage.stats(Store.sessions)
    StatRow("会话数", all.sessions.toString())
    StatRow("消息数", all.messages.toString())
    StatRow("估算 token", all.estTokens.toString())
    StatRow("估算费用", String.format(Locale.US, "¥%.4f", all.estCostYuan))
}

@Composable
internal fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    val env = LocalEnv.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 1.dp).heightIn(min = if (env.compact) 38.dp else 42.dp)
            .testTag(Tags.row(title))
            .clip(R)
            .background(Card)
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 14.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f))
        if (value.isNotBlank()) {
            Text(value, fontSize = 12.sp, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 6.dp))
        }
        Text("›", fontSize = 15.sp, color = Dim)
    }
}

@Composable
internal fun SectionHeader(text: String) {
    Text(text, fontSize = 11.sp, color = Dim,
        modifier = Modifier.testTag(Tags.header(text)).padding(start = 4.dp, top = 14.dp, bottom = 6.dp))
}

/** 统一的分段选择：44dp 高、带按压反馈、选中蓝底白字。 */
@Composable
private fun SegRow(options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    val env = LocalEnv.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (id, label) ->
            val sel = id == selected
            Box(
                Modifier.weight(1f).heightIn(min = if (env.compact) 36.dp else 44.dp).clip(R)
                    .background(if (sel) BlueDim else Card)
                    .clickable { onPick(id) },
                contentAlignment = Alignment.Center,
            ) {
                Text(label, fontSize = if (env.compact) 11.sp else 12.sp, color = if (sel) Color.White else Dim,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, value: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val env = LocalEnv.current
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).background(Card, R)
            .padding(horizontal = if (env.compact) 12.dp else 14.dp, vertical = if (env.compact) 5.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = if (env.compact) 13.sp else 14.sp, color = if (enabled) Ink else Dim, modifier = Modifier.weight(1f))
        Switch(checked = value, enabled = enabled, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Blue))
    }
}

@Composable
internal fun ChatScreen(
    prefs: Prefs,
    onSessions: () -> Unit,
    onSettings: () -> Unit,
    onModel: () -> Unit,
    onAccount: () -> Unit,
    startVoice: (((String) -> Unit) -> Unit),
    onUsage: () -> Unit = {},
) {
    val session = remember(Store.currentId) { Store.current() }
    val messages = remember(session) { mutableStateListOf<Msg>().apply { addAll(session.messages) } }
    val stream = remember { StreamUiState() }
    var pendingAttachments by remember { mutableStateOf(listOf<Attachment>()) }
    var busy by remember { mutableStateOf(false) }
    var stopped by remember { mutableStateOf(false) }
    var interrupted by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var drawer by remember { mutableFloatStateOf(0f) }
    var showModelSheet by remember { mutableStateOf(false) }
    var toolAsk by remember { mutableStateOf<Pair<com.dshlite.net.ToolCall, CompletableDeferred<Boolean>>?>(null) }
    suspend fun askTool(call: com.dshlite.net.ToolCall): Boolean {
        val d = CompletableDeferred<Boolean>()
        withContext(Dispatchers.Main) { toolAsk = call to d }
        return d.await()
    }
    var requestId by remember { mutableIntStateOf(0) }
    var menuIndex by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()
    val motion = LocalMotion.current
    val ctx = LocalContext.current
    val attachLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val room = (AttachmentStore.MAX_FILES - pendingAttachments.size).coerceAtLeast(0)
                if (room <= 0) {
                    Toast.makeText(ctx, "每条消息最多 ${AttachmentStore.MAX_FILES} 个附件", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val added = ArrayList<Attachment>()
                var err: String? = null
                withContext(Dispatchers.IO) {
                    uris.take(room).forEach { uri ->
                        runCatching { AttachmentStore.import(ctx, uri, session.id) }
                            .onSuccess {
                                added.add(it)
                                Logx.log("attach", "imported " + it.name + " mime=" + it.mime + " size=" + it.size)
                            }
                            .onFailure {
                                err = it.message ?: "附件读取失败"
                                Logx.log("attach", "import failed: " + err)
                            }
                    }
                }
                pendingAttachments = pendingAttachments + added
                if (err != null) Toast.makeText(ctx, err ?: "附件读取失败", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val savedIndex = Store.scrollIndex[session.id]
    var autoFollow by remember { mutableStateOf(savedIndex == null || savedIndex < 0) }
    var scrollingToBottom by remember { mutableStateOf(false) }
    val restoreIdx = if (savedIndex == null || savedIndex < 0) {
        (messages.size - 1).coerceAtLeast(0)
    } else {
        savedIndex.coerceIn(0, (messages.size - 1).coerceAtLeast(0))
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = restoreIdx)
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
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
        if ((text.isBlank() && pendingAttachments.isEmpty()) || busy) return
        if (visible) {
            when (val cmd = QuickCmd.parse(text)) {
                null -> {}
                QuickCmd.Cmd.New -> {
                    when (Store.newSession("quickcmd")) {
                        Store.NewSessionResult.Created -> input = ""
                        Store.NewSessionResult.AlreadyBlank ->
                            Toast.makeText(ctx, "已经在新对话中", Toast.LENGTH_SHORT).show()
                    }
                    return
                }
                QuickCmd.Cmd.Clear -> { messages.clear(); persist(); input = ""; Toast.makeText(ctx, "已清空", Toast.LENGTH_SHORT).show(); return }
                QuickCmd.Cmd.Export -> {
                    input = ""
                    scope.launch(Dispatchers.IO) {
                        val path = runCatching { Exporter.save(ctx, session, prefs.effectiveModel(), true) }.getOrNull()
                        withContext(Dispatchers.Main) { Toast.makeText(ctx, path?.let { "已导出：" + it } ?: "导出失败", Toast.LENGTH_LONG).show() }
                    }
                    return
                }
                is QuickCmd.Cmd.Model -> { prefs.model = cmd.name; input = ""; Toast.makeText(ctx, "模型：" + cmd.name, Toast.LENGTH_SHORT).show(); return }
                is QuickCmd.Cmd.Think -> { prefs.thinkLevel = cmd.level; input = ""; Toast.makeText(ctx, "思考：" + cmd.level, Toast.LENGTH_SHORT).show(); return }
                QuickCmd.Cmd.Unknown -> {
                    input = ""
                    Toast.makeText(ctx, "可用：/new /clear /export /model /think", Toast.LENGTH_LONG).show()
                    return
                }
            }
        }
        requestId += 1
        val myRequest = requestId
        if (visible) {
            val outgoing = pendingAttachments
            messages.add(Msg("user", text, time = System.currentTimeMillis(), attachments = outgoing))
            pendingAttachments = emptyList()
            if (session.title == "新对话") {
                session.title = (text.ifBlank { outgoing.firstOrNull()?.name ?: "新对话" }).take(12)
            }
        }
        autoFollow = true
        input = ""
        stream.clear()
        stopped = false
        interrupted = false
        busy = true
        persist()
        val useModel = prefs.effectiveModel()
        if (useModel.isBlank()) {
            Toast.makeText(ctx, "先在设置里选一个模型", Toast.LENGTH_SHORT).show()
            busy = false
            return
        }
        val useTools = ToolAccess.useTools(prefs)
        Logx.log("send", "model=" + useModel + " provider=" + prefs.provider + " think=" + prefs.thinkLevel +
            " tools=" + useTools + " mounted=" + ToolAccess.mountedTools(prefs).joinToString(","))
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
            if (useTools) com.dshlite.net.LocalTools.TOOLS_SYSTEM_PROMPT else "",
        ).filter { it.isNotBlank() }.joinToString("\n")
        history.add(Msg("system", sysText))
        history.addAll(messages)
        scope.launch(Dispatchers.IO) {
            val main = android.os.Handler(android.os.Looper.getMainLooper())
            val buf = StringBuilder()
            val rbuf = StringBuilder()
            val lock = Any()
            val finished = java.util.concurrent.atomic.AtomicBoolean(false)
            val interval = streamIntervalMs(prefs.streamIntervalMs)

            // 固定间隔合并刷新：只让流式气泡读取 stream，避免每个 delta 都重组整页。
            val ticker = object : Runnable {
                override fun run() {
                    if (finished.get() || requestId != myRequest) return
                    val (s, r) = synchronized(lock) { buf.toString() to rbuf.toString() }
                    stream.content = s
                    stream.reasoning = r
                    if (!stream.active && (s.isNotEmpty() || r.isNotEmpty())) stream.active = true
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
            try {
                // DeepSeek 联网搜索走 Anthropic 兼容端点；该端点同时支持本地工具（tools/tool_use）。
                val useAnthropic = prefs.webSearch && prefs.provider == "deepseek"
                val effort = listOf("off", "low", "high", "max")[prefs.thinkLevel.coerceIn(0, 3)]
                val wire = ArrayList<Msg>()
                wire.addAll(history)
                var round = 0
                while (round < prefs.toolMaxSteps.coerceIn(1, 10)) {
                    if (requestId != myRequest || stopped) break
                    var pending: List<com.dshlite.net.ToolCall>? = null
                    val roundText = StringBuilder()
                    val roundReasonStart = synchronized(lock) { rbuf.length }
                    var providerData = ""
                    if (useAnthropic) {
                        providerData = AnthropicApi.stream(
                            AnthropicApi.DEFAULT_BASE, prefs.apiKey, prefs.dsToken, useModel, effort,
                            prefs.temperature.toDouble(), prefs.topP.toDouble(), prefs.maxTokens, prefs.webSearch, wire,
                            tools = if (useTools) ToolAccess.specsAnthropic(prefs) else null,
                            onDelta = { d -> roundText.append(d); onDelta(d) },
                            onReason = { r -> onReason(r) },
                            onToolCalls = { calls -> pending = calls },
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
                    val roundReason = synchronized(lock) {
                        val from = roundReasonStart.coerceIn(0, rbuf.length)
                        rbuf.substring(from)
                    }
                    wire.add(Msg("assistant", roundText.toString(), reasoning = roundReason,
                        toolCallsJson = arr.toString(), providerData = providerData))
                    calls.forEach { c ->
                        val policy = ToolAccess.policy(prefs, c.name)
                        val result = when (policy) {
                            "off" -> "该组工具已关闭：" + com.dshlite.net.LocalTools.GROUP_OF[c.name]
                            "deny" -> "已被工具权限禁用：" + c.name
                            "ask" -> if (askTool(c)) com.dshlite.net.LocalTools.execute(c) else "用户拒绝执行：" + c.name
                            else -> com.dshlite.net.LocalTools.execute(c)
                        }
                        Logx.log("tool", c.name + " [" + policy + "] -> " + result.take(80))
                        wire.add(Msg("tool", result, toolCallId = c.id))
                        synchronized(lock) { rbuf.append("\n调用工具：").append(c.name) }
                    }
                    round++
                }
            } catch (e: Exception) {
                main.post {
                    if (requestId == myRequest && !stopped) {
                        val rawErr = e.message ?: "未知错误"
                        val err = friendlyError(rawErr)
                        Logx.log("error", rawErr)
                        messages.add(Msg("assistant", err, time = System.currentTimeMillis()))
                    }
                }
            } finally {
                finished.set(true)
                val (snap, rs) = synchronized(lock) { buf.toString() to rbuf.toString() }
                main.post {
                    if (requestId != myRequest) return@post
                    if (!stopped && snap.isNotBlank()) {
                        messages.add(Msg("assistant", snap, rs, time = System.currentTimeMillis()))
                        if (prefs.readAloud) speak(snap)
                    }
                    stream.clear()
                    busy = false
                    if (!stopped) persist()
                    Logx.log("done", "chars=" + snap.length + " reason=" + rs.length)
                }
            }
        }
    }

    // 用 Compose 自带的"还能不能往下滚"判断，键盘收起、列表刚增长时也不会误报
    val atBottom by remember {
        androidx.compose.runtime.derivedStateOf { !listState.canScrollForward }
    }

    // 只有"用户手指拖动"才取消自动跟随；程序滚动（贴底/流式补位）不算，
    // 否则流式输出时会把自己判成"用户上滑"，随后被拉回底部。
    LaunchedEffect(Unit) {
        listState.interactionSource.interactions.collect { it ->
            when (it) {
                is DragInteraction.Start -> autoFollow = false
                is DragInteraction.Stop, is DragInteraction.Cancel -> {
                    if (!listState.canScrollForward) autoFollow = true
                }
            }
        }
    }

    // 单一贴底协程：仅由布局变化驱动
    LaunchedEffect(Unit) {
        androidx.compose.runtime.snapshotFlow {
            val li = listState.layoutInfo
            val last = li.visibleItemsInfo.lastOrNull()
            Triple(li.totalItemsCount, last?.index ?: -1, last?.let { it.offset + it.size - li.viewportEndOffset } ?: 0)
        }.collect { (total, lastIndex, overflow) ->
            if (!autoFollow || scrollingToBottom || listState.isScrollInProgress || total == 0) return@collect
            runCatching {
                if (lastIndex < total - 1 || overflow > 1) {
                    listState.scrollToItem(total - 1, scrollOffset = 1_000_000)
                }
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { toolAsk?.second?.complete(false); toolAsk = null }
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
                Row(
                    Modifier.weight(1f).heightIn(min = 34.dp).clickable { showModelSheet = true }
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        prefs.effectiveModel(), fontSize = if (compactScreen) 12.sp else 13.sp, color = Ink, fontWeight = FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("▾", fontSize = 10.sp, color = Dim)
                }
                Spacer(Modifier.width(6.dp))
                // 固定 40×40dp 的 ≡：TextButton 最小宽 58dp，窄屏上会把模型名挤没
                Box(
                    Modifier.size(40.dp).clip(CircleShape).pointerInput(Unit) { detectTapGestures { drawer = 1f } },
                    contentAlignment = Alignment.Center,
                ) { IconMenu() }
            }
            // 圆屏上消息列表两端也要往里收一点
            val listPad = if (env.isRound) maxOf(if (compactScreen) 10.dp else 14.dp, roundInset(env, 52f) + 4.dp) else if (compactScreen) 8.dp else 14.dp
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .padding(horizontal = listPad)
                    // 左边缘右滑打开抽屉（不消费事件，不影响上下滚动）
                    .pointerInput(Unit) { awaitEdgeSwipe { drawer = 1f } }
                    .testTag(Tags.CHAT_LIST),
                verticalArrangement = Arrangement.spacedBy(
                    if (prefs.compactMessages()) 4.dp else if (compactScreen) 6.dp else 10.dp,
                ),
            ) {
                if (messages.isEmpty() && !busy) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(top = if (compactScreen) 24.dp else 46.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("问点什么", fontSize = 18.sp, color = Ink)
                            Spacer(Modifier.height(6.dp))
                            Text(if (compactScreen) "输入问题，或从左边往右滑开菜单" else "输入问题，或长按消息操作", style = LabelStyle)
                        }
                    }
                }
                itemsIndexed(messages, key = { _, m -> m.id }) { i, m ->
                    Bubble(
                        m,
                        onSpeak = { speak(m.content) },
                        showThinking = prefs.showThinking,
                        thinkDefault = prefs.thinkExpanded,
                        showAssistantTime = prefs.showAssistantTime,
                        onLongPress = if (m.role == "assistant") ({ menuIndex = i }) else null,
                        compact = compactScreen,
                        densityCompact = prefs.compactMessages(),
                    )
                }
                if (stream.active) {
                    item(key = "streaming") {
                        StreamingBubble(stream, busy, prefs.showThinking, prefs.thinkExpanded, compactScreen, prefs.compactMessages())
                    }
                } else if (busy) {
                    item {
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Dim)
                            Spacer(Modifier.size(8.dp))
                            Text("正在思考…", style = LabelStyle)
                        }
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
            AttachmentStrip(pendingAttachments) { a ->
                AttachmentStore.remove(a)
                pendingAttachments = pendingAttachments.filterNot { it.id == a.id }
            }
            InputBar(input, { input = it }, focus, keyboard, busy, sideInset = bottomInset, compact = compactScreen,
                hasAttachments = pendingAttachments.isNotEmpty(),
                onAttach = {
                    attachLauncher.launch(arrayOf("*/*"))
                },
                onSend = { send(input); keyboard?.hide() },
                onStop = {
                    stopped = true
                    ChatApi.cancel()
                    if (stream.content.isNotBlank()) messages.add(Msg("assistant", stream.content, stream.reasoning, time = System.currentTimeMillis()))
                    stream.clear()
                    busy = false
                    interrupted = true
                    persist()
                },
                onVoice = { startVoice { v -> send(v) } })
        }

        // ↓ 回到底部（小圆按钮：胶囊会压住正文）
        if (!atBottom) {
            Box(
                Modifier.fillMaxSize().padding(
                    bottom = if (compactScreen) 54.dp else 80.dp,
                    end = 10.dp + roundInset(env, 54f),
                ),
                contentAlignment = Alignment.BottomEnd,
            ) {
                Box(
                    Modifier.size(34.dp).background(BlueDim, CircleShape).testTag(Tags.SCROLL_DOWN)
                        .pointerInput(Unit) { detectTapGestures {
                            autoFollow = true
                            scrollingToBottom = true
                            scope.launch {
                                try {
                                    runCatching { scrollToBottom(listState, motion.enabled) }
                                } finally {
                                    scrollingToBottom = false
                                }
                            }
                        } },
                    contentAlignment = Alignment.Center,
                ) { IconDown() }
            }
        }

        // 工具调用确认（ask 策略）
        toolAsk?.let { pair ->
            val call = pair.first
            val d = pair.second
            AppDialog(
                onDismiss = { toolAsk = null; d.complete(false) },
                title = "允许调用工具？",
                text = call.name + "\n" + call.arguments.take(120),
            ) {
                MiniAction("拒绝", Dim) { toolAsk = null; d.complete(false) }
                MiniAction("允许这一次", Blue) { toolAsk = null; d.complete(true) }
            }
        }

        // 功能抽屉（≡ 打开）
        val anim by animateFloatAsState(
            targetValue = drawer,
            animationSpec = if (motion.enabled) springSpec else snap(),
            label = "drawer",
        )
        val span = maxWidth * (if (compactScreen) 0.94f else 0.82f)
        val spanPx = with(LocalDensity.current) { span.toPx() }
        if (anim > 0.01f) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f * anim))
                    .pointerInput(Unit) { detectTapGestures { drawer = 0f } }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            if (dragAmount < -6f) drawer = 0f
                        }
                    },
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
            DrawerCard("用量", "按会话统计") { drawer = 0f; onUsage() }
            Spacer(Modifier.height(6.dp))
            DrawerCard("设置", "对话 · 语音 · 日志") { drawer = 0f; onSettings() }
            // 底部留白：不加的话滚到底时最后一张卡片会被屏幕边缘切掉
            Spacer(Modifier.height(if (compactScreen) 18.dp else 24.dp))
        }

        // AI 气泡右下角的小气泡菜单：仅 全部复制 / 重新生成 / 删除。
        if (menuIndex >= 0 && menuIndex < messages.size) {
            val m = messages[menuIndex]
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f))
                    .pointerInput(Unit) { detectTapGestures { menuIndex = -1 } },
            )
            Column(
                Modifier.align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = (if (compactScreen) 50.dp else 66.dp) + bottomInset)
                    .widthIn(max = 170.dp)
                    .background(Color(0xFF101113), RoundedCornerShape(18.dp))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DialogOption("全部复制", Blue) {
                    clipMgr.setText(AnnotatedString(m.content))
                    menuIndex = -1
                    Toast.makeText(ctx, "已复制", Toast.LENGTH_SHORT).show()
                }
                val lastUser = if (menuIndex > 0) {
                    (menuIndex - 1 downTo 0).firstOrNull { messages[it].role == "user" }
                } else null
                if (lastUser != null) {
                    DialogOption("重新生成", Ink) {
                        if (!busy) {
                            val u = messages[lastUser]
                            while (messages.size > lastUser) messages.removeAt(messages.size - 1)
                            persist()
                            pendingAttachments = u.attachments
                            send(u.content)
                        }
                        menuIndex = -1
                    }
                }
                DialogOption("删除", DangerColor) {
                    if (menuIndex in messages.indices) { messages.removeAt(menuIndex); persist() }
                    menuIndex = -1
                    Toast.makeText(ctx, "已删除", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 模型切换面板：画在当前页面里（系统底部弹层比手表屏幕还高）
        AnimatedVisibility(
            visible = showModelSheet,
            enter = if (motion.enabled) {
                slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)) { it } + fadeIn(springSpec)
            } else EnterTransition.None,
            exit = if (motion.enabled) {
                slideOutVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)) { it } + fadeOut()
            } else ExitTransition.None,
        ) {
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
        Modifier.fillMaxWidth().heightIn(min = 42.dp).clip(R).background(Card)
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 13.sp, color = Ink, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(sub, fontSize = 10.sp, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** 把原始 HTTP 报错压成一句人话；完整原文仍写进运行日志，长按可复制。 */
private fun friendlyError(raw: String): String {
    val r = raw.trim()
    return when {
        r.contains("HTTP 401") -> "认证失败：API Key 无效或未填写，或账号登录已过期。到 设置 → 模型 里填 Key 或登录账号。"
        r.contains("HTTP 402") || r.contains("HTTP 429") -> "额度不足或请求过于频繁，检查余额或稍后再试。"
        r.contains("HTTP 400") -> "请求被拒绝（HTTP 400）：" + r.take(160)
        else -> "出错了：" + r.take(200)
    }
}

@Composable
private fun IconBtn(icon: @Composable () -> Unit, onClick: () -> Unit) {
    Box(Modifier.size(28.dp).clip(CircleShape).clickable { onClick() }, contentAlignment = Alignment.Center) { icon() }
}

@Composable
private fun IconSpeaker() = Canvas(Modifier.size(16.dp)) {
    val s = size.width; val st = 1.5.dp.toPx()
    drawRoundRect(Dim, Offset(s * 0.12f, s * 0.38f), Size(s * 0.2f, s * 0.24f), CornerRadius(1.dp.toPx()), style = Stroke(st))
    val path = Path().apply {
        moveTo(s * 0.34f, s * 0.38f); lineTo(s * 0.58f, s * 0.2f); lineTo(s * 0.58f, s * 0.8f); lineTo(s * 0.34f, s * 0.62f); close()
    }
    drawPath(path, Dim, style = Stroke(st))
    drawArc(Dim, -55f, 110f, false, Offset(s * 0.56f, s * 0.28f), Size(s * 0.34f, s * 0.44f), style = Stroke(st))
}

@Composable
private fun IconCopy() = Canvas(Modifier.size(16.dp)) {
    val s = size.width; val st = 1.5.dp.toPx()
    drawRoundRect(Dim, Offset(s * 0.16f, s * 0.16f), Size(s * 0.48f, s * 0.56f), CornerRadius(2.dp.toPx()), style = Stroke(st))
    drawRoundRect(Dim, Offset(s * 0.32f, s * 0.3f), Size(s * 0.5f, s * 0.56f), CornerRadius(2.dp.toPx()), style = Stroke(st))
}

@Composable
private fun IconShare() = Canvas(Modifier.size(16.dp)) {
    val s = size.width; val st = 1.5.dp.toPx()
    drawCircle(Dim, s * 0.09f, Offset(s * 0.22f, s * 0.52f), style = Stroke(st))
    drawCircle(Dim, s * 0.09f, Offset(s * 0.78f, s * 0.24f), style = Stroke(st))
    drawCircle(Dim, s * 0.09f, Offset(s * 0.78f, s * 0.8f), style = Stroke(st))
    drawLine(Dim, Offset(s * 0.3f, s * 0.47f), Offset(s * 0.7f, s * 0.27f), st)
    drawLine(Dim, Offset(s * 0.3f, s * 0.57f), Offset(s * 0.7f, s * 0.75f), st)
}

@Composable
private fun IconMore() = Canvas(Modifier.size(16.dp)) {
    val s = size.width
    listOf(0.3f, 0.5f, 0.7f).forEach { x -> drawCircle(Dim, s * 0.06f, Offset(s * x, s * 0.5f)) }
}

@Composable
private fun StreamingBubble(
    stream: StreamUiState,
    busy: Boolean,
    showThinking: Boolean,
    thinkDefault: Boolean,
    compact: Boolean,
    densityCompact: Boolean = false,
) {
    val content = stream.content
    val reasoning = stream.reasoning
    if (content.isBlank() && reasoning.isBlank()) {
        if (busy) {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Dim)
                Spacer(Modifier.size(8.dp))
                Text("正在思考…", style = LabelStyle)
            }
        }
        return
    }
    Bubble(
        Msg("assistant", content, reasoning),
        onSpeak = null,
        plain = true,
        showThinking = showThinking,
        thinkDefault = thinkDefault,
        showAssistantTime = false,
        compact = compact,
        densityCompact = densityCompact,
    )
}

@Composable
private fun Bubble(
    m: Msg,
    onSpeak: (() -> Unit)?,
    plain: Boolean = false,
    showThinking: Boolean = true,
    thinkDefault: Boolean = false,
    showAssistantTime: Boolean = true,
    onLongPress: (() -> Unit)? = null,
    compact: Boolean = false,
    densityCompact: Boolean = false,
) {
    val clip = LocalClipboardManager.current
    val ctx = LocalContext.current
    // 错误提示按纯文本 + 限行渲染，避免一屏原始 JSON 把界面撑爆
    val isErr = m.role == "assistant" && (m.content.startsWith("出错了") || m.content.startsWith("认证失败") ||
        m.content.startsWith("额度不足") || m.content.startsWith("请求被拒绝"))
    var thinkOpen by remember(m.id, thinkDefault) { mutableStateOf(thinkDefault) }
    val padH = if (compact) 9.dp else 12.dp
    val padV = if (densityCompact) 5.dp else if (compact) 7.dp else 9.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val userMax = maxWidth * 0.86f
        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.role == "user") Arrangement.End else Arrangement.Start) {
            Column(
                Modifier.then(if (m.role == "user") Modifier.widthIn(max = userMax) else Modifier.fillMaxWidth()),
                horizontalAlignment = if (m.role == "user") Alignment.End else Alignment.Start,
            ) {
                if (m.role == "user") {
                    Column(
                        Modifier.background(CardHi, R).padding(horizontal = padH, vertical = padV),
                        horizontalAlignment = Alignment.End,
                    ) {
                        if (m.content.isNotBlank()) {
                            SelectionContainer {
                                Text(m.content, style = BodyStyle)
                            }
                        }
                        AttachmentList(m.attachments)
                        if (onLongPress != null) {
                            Row(Modifier.padding(top = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                                IconBtn(icon = { IconMore() }) { onLongPress.invoke() }
                            }
                        }
                    }
                } else {
                    Column(
                        Modifier.fillMaxWidth().background(Card, R).padding(horizontal = padH, vertical = padV),
                    ) {
                        val process = m.reasoning.trim()
                        val thinking = m.content.isBlank() && process.isNotBlank()
                        if (showThinking && process.isNotBlank() && !isErr) {
                            // 气泡里的浅色块：思考 / 工具调用 都记录在 reasoning 里
                            Column(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1D2127))
                                    .clickable { thinkOpen = !thinkOpen }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (thinking) "思考中…" else "思考",
                                        style = SmallStyle, modifier = Modifier.weight(1f),
                                    )
                                    Text(if (thinkOpen) "▾" else "▸", fontSize = 11.sp, color = Dim)
                                }
                                if (thinkOpen) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        process, fontSize = 11.sp, lineHeight = 16.sp, color = Color(0xFFC7CDD6),
                                    )
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                        }
                        SelectionContainer {
                            if (m.content.isNotBlank()) {
                                if (isErr) Text(m.content, color = Ink, fontSize = 13.sp, lineHeight = 19.sp, maxLines = 8, overflow = TextOverflow.Ellipsis)
                                else if (plain) StreamingMdText(m.content, 14f, 22f)
                                else MdText(m.content, 14f, 22f)
                            } else if (m.reasoning.isNotBlank()) {
                                Text("正在思考…", fontSize = 13.sp, color = Dim)
                            }
                        }
                        AttachmentList(m.attachments)
                        val showTime = showAssistantTime && m.time > 0 && !isErr
                        if (onSpeak != null || showTime || onLongPress != null) {
                            Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (onSpeak != null && m.content.isNotBlank()) {
                                    IconBtn(icon = { IconSpeaker() }) { onSpeak() }
                                    IconBtn(icon = { IconCopy() }) {
                                        clip.setText(AnnotatedString(m.content))
                                        Toast.makeText(ctx, "已复制", Toast.LENGTH_SHORT).show()
                                    }
                                    IconBtn(icon = { IconShare() }) {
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
                                Spacer(Modifier.weight(1f))
                                if (showTime) Text(SimpleDateFormat("HH:mm", Locale.US).format(Date(m.time)), style = MetaStyle)
                                if (onLongPress != null) IconBtn(icon = { IconMore() }) { onLongPress.invoke() }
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
    busy: Boolean,
    hasAttachments: Boolean = false,
    onAttach: () -> Unit = {},
    onSend: () -> Unit, onStop: () -> Unit, onVoice: () -> Unit,
    compact: Boolean = false, sideInset: Dp = 0.dp,
) {
    // 手表：输入栏压到约 34dp，屏幕留给消息；圆屏两端按弧度缩进
    val lineH = with(LocalDensity.current) { 16.sp.toDp() }
    val fieldH = if (compact) 34.dp else 44.dp
    val vPad = ((fieldH - lineH) / 2f).coerceAtLeast(0.dp)
    Row(Modifier.fillMaxWidth().testTag(Tags.INPUT_BAR)
        .padding(
            start = (if (compact) 6.dp else 10.dp) + sideInset,
            end = (if (compact) 6.dp else 10.dp) + sideInset,
            top = if (compact) 3.dp else 6.dp, bottom = if (compact) 3.dp else 6.dp,
        ),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        // 附件按钮
        Box(
            Modifier.size(if (compact) 30.dp else 38.dp).clip(CircleShape)
                .clickable { onAttach() }.testTag(Tags.ATTACH),
            contentAlignment = Alignment.Center,
        ) { IconAttach() }
        val fieldColors = TextFieldDefaults.colors(
            focusedContainerColor = Card, unfocusedContainerColor = Card,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Blue,
        )
        val fieldTextStyle = LocalTextStyle.current.copy(fontSize = 13.sp, lineHeight = 16.sp, color = Ink)
        val placeholderText = if (compact) "输入" else "输入消息"
        if (compact) {
            BasicTextField(
                value = input, onValueChange = onChange,
                modifier = Modifier.weight(1f).height(fieldH).background(Card, RoundedCornerShape(20.dp))
                    .focusRequester(focus).testTag(Tags.INPUT),
                singleLine = true,
                textStyle = fieldTextStyle,
                cursorBrush = SolidColor(Blue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend(); keyboard?.hide() }),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = vPad), contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) Text(placeholderText, fontSize = 12.sp, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        inner()
                    }
                },
            )
        } else TextField(
            value = input, onValueChange = onChange,
            placeholder = { Text(placeholderText, fontSize = 13.sp, color = Dim, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            singleLine = true, shape = RoundedCornerShape(22.dp),
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend(); keyboard?.hide() }),
            modifier = Modifier.weight(1f).focusRequester(focus).testTag(Tags.INPUT),
        )
        Button(
            onClick = if (busy) onStop else onSend,
            enabled = busy || input.isNotBlank() || hasAttachments,
            shape = CircleShape, modifier = Modifier.size(if (compact) 34.dp else 44.dp), contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (busy) CardHi else Blue,
                contentColor = if (busy) Ink else Color.White,
                disabledContainerColor = Card, disabledContentColor = Dim),
        ) { Text(if (busy) "■" else "↑", fontSize = if (compact) 15.sp else 17.sp) }
    }
}

@Composable
private fun IconAttach() = Canvas(Modifier.size(17.dp)) {
    val w = size.width
    val st = 1.6.dp.toPx()
    drawRoundRect(
        Dim,
        Offset(w * 0.3f, w * 0.12f),
        Size(w * 0.4f, w * 0.72f),
        CornerRadius(w * 0.2f),
        style = Stroke(st),
    )
    drawRoundRect(
        Dim,
        Offset(w * 0.42f, w * 0.28f),
        Size(w * 0.16f, w * 0.4f),
        CornerRadius(w * 0.08f),
        style = Stroke(st),
    )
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

@Composable
private fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 38.dp).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = Dim, modifier = Modifier.weight(1f))
        Text(value, fontSize = 13.sp, color = Ink)
    }
}

/** 工具页：开关/分组/策略放前面，历史调试工具收进可折叠的“高级”。 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ToolSection(prefs: Prefs) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var advanced by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<String?>(null) }
    var cmdOut by remember { mutableStateOf("") }
    var pairStatus by remember { mutableStateOf(if (Pairing.running) "配对进行中" else "未启动") }
    var buildStatus by remember { mutableStateOf("未触发") }
    var owner by remember { mutableStateOf("") }
    var repo by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    val files = remember(Store.revision) { ToolKit.listFiles(ctx, 5) }

    preview?.let { path ->
        AppDialog(onDismiss = { preview = null }, title = java.io.File(path).name, text = "只读预览") {
            Column(Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                Text(ToolKit.preview(path), fontSize = 10.sp, color = Ink, lineHeight = 15.sp)
            }
            MiniAction("关闭", Blue) { preview = null }
        }
    }

    ToggleRow("启用本地工具", prefs.localTools) {
        prefs.localTools = it
        Logx.log("tools", "localTools=" + prefs.localTools)
    }
    Spacer(Modifier.height(2.dp))
    ToggleRow("允许操作手机（读屏 / 点击 / shell）", prefs.androidOps) { on ->
        if (on) ToolAccess.enablePhone(prefs) else ToolAccess.disablePhone(prefs)
        Logx.log("tools", "androidOps=" + prefs.androidOps + " groups=" + prefs.toolGroups)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (OpsService.ready) "无障碍已连接" else "无障碍未授权",
            style = SmallStyle.copy(color = if (OpsService.ready) OkColor else Dim),
            modifier = Modifier.weight(1f),
        )
        MiniAction(if (OpsService.ready) "已授权" else "去授权", Blue) {
            runCatching {
                ctx.startActivity(
                    android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }.onFailure { Toast.makeText(ctx, "打不开无障碍设置", Toast.LENGTH_SHORT).show() }
        }
    }
    Spacer(Modifier.height(2.dp))
    Text(
        ToolAccess.summary(prefs),
        style = SmallStyle.copy(color = if (ToolAccess.useTools(prefs)) Blue else Dim),
    )
    Spacer(Modifier.height(4.dp))

    SectionHeader("工具分组")
    val writePerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    com.dshlite.net.LocalTools.GROUP_LABELS.forEach { (id, label) ->
        val usable = prefs.localTools && (id !in setOf("device", "exec") || prefs.androidOps)
        ToggleRow(label, prefs.groupOn(id), enabled = usable) { on ->
            if (on && id == "write" && Build.VERSION.SDK_INT < 29 &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
            ) {
                writePerm.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
            prefs.setGroup(id, on)
            Logx.log("tools", "group " + id + "=" + on)
        }
    }

    SectionHeader("调用策略")
    SegRow(
        listOf("ask" to "逐次确认", "auto" to "全自动", "deny" to "全部禁止"),
        prefs.toolPolicyGlobal,
    ) { prefs.toolPolicyGlobal = it; Logx.log("tools", "policy=" + it) }
    Spacer(Modifier.height(4.dp))
    Text("最多调用轮数", style = LabelStyle)
    Spacer(Modifier.height(4.dp))
    SegRow(listOf("3" to "3", "5" to "5", "10" to "10"), prefs.toolMaxSteps.toString()) { prefs.toolMaxSteps = it.toInt() }
    Spacer(Modifier.height(6.dp))

    SettingRow("高级工具与调试", if (advanced) "收起" else "展开") { advanced = !advanced }
    if (advanced) {
        Spacer(Modifier.height(4.dp))
        Text("本地文件 · 只读", style = LabelStyle)
        if (files.isEmpty()) Text("Download/DSH-Lite 里还没有文件", style = MetaStyle)
        files.forEach { f ->
            Row(Modifier.fillMaxWidth().heightIn(min = 38.dp).clip(R).background(Card).clickable { preview = f.path }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(f.name, fontSize = 12.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text((f.size / 1024).toString() + " KB", style = MetaStyle)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("只读命令", style = LabelStyle)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ToolKit.COMMANDS.keys.forEach { label ->
                MiniAction(label, Blue) { cmdOut = ToolKit.run(label) }
            }
        }
        if (cmdOut.isNotBlank()) {
            Text(cmdOut.take(600), fontSize = 10.sp, color = Ink, lineHeight = 15.sp, modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text("局域网配对导入 Key", style = LabelStyle)
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiniAction(if (Pairing.running) "停止配对" else "开始配对", Blue) {
                if (Pairing.running) { Pairing.stop(); pairStatus = "已停止" }
                else Pairing.start(
                    onKey = { key -> android.os.Handler(android.os.Looper.getMainLooper()).post { prefs.apiKey = key; Logx.log("pair", "key 已从局域网导入") } },
                    onStatus = { st -> android.os.Handler(android.os.Looper.getMainLooper()).post { pairStatus = st } },
                )
            }
            Spacer(Modifier.size(8.dp))
            Text(pairStatus, style = MetaStyle, maxLines = 2)
        }
        Spacer(Modifier.height(8.dp))
        Text("云端构建 · GitHub Actions", style = LabelStyle)
        OutlinedTextField(value = owner, onValueChange = { owner = it.trim() }, label = { Text("owner", style = MetaStyle) }, singleLine = true,
            shape = R, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = repo, onValueChange = { repo = it.trim() }, label = { Text("repo", style = MetaStyle) }, singleLine = true,
            shape = R, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = token, onValueChange = { token = it.trim() }, label = { Text("GitHub token", style = MetaStyle) }, singleLine = true,
            shape = R, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MiniAction("触发构建", Blue) {
                buildStatus = "提交中…"
                scope.launch(Dispatchers.IO) {
                    val r = CloudBuild.dispatch(owner, repo, token)
                    withContext(Dispatchers.Main) { buildStatus = r }
                }
            }
            MiniAction("查询状态", Dim) {
                buildStatus = "查询中…"
                scope.launch(Dispatchers.IO) {
                    val r = CloudBuild.status(owner, repo, token)
                    withContext(Dispatchers.Main) { buildStatus = r }
                }
            }
        }
        Text(buildStatus, style = MetaStyle, lineHeight = 14.sp)
    }
    Spacer(Modifier.height(10.dp))
}

/** 贴底面板：由调用方画在当前页面的 Box 里，最外层要能 Align（BoxScope）。 */
@Composable
internal fun BoxScope.ModelSheet(prefs: Prefs, onClose: () -> Unit, onManage: () -> Unit) {
    val env = LocalEnv.current
    val compact = env.compact
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .background(Color(0xFF101113), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(horizontal = if (compact) 14.dp else 20.dp)
            .padding(top = if (compact) 10.dp else 12.dp, bottom = (if (compact) 10.dp else 26.dp) + roundInset(env, 60f))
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("deepseek-flash" to "快 · 省", "deepseek-v4-pro" to "强").forEach { (id, hint) ->
                    ModelRow(id, hint, prefs.effectiveModel() == id) { prefs.model = id }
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
        SegRow(listOf("0" to "不思考", "1" to "低", "2" to "高", "3" to "最高"), prefs.thinkLevel.coerceIn(0, 3).toString()) { prefs.thinkLevel = it.toInt() }
        Spacer(Modifier.height(6.dp))
        Text(if (prefs.thinkLevel > 0) "可与本地工具同时使用" else "更快更省", fontSize = 10.sp, color = Dim)
        Spacer(Modifier.height(10.dp))
        MiniAction("管理模型 ›", Blue, onClick = onManage)
    }
}

@Composable
private fun ModelRow(name: String, hint: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 40.dp).testTag(Tags.modelRow(name)).clip(R)
            .background(if (selected) BlueDim else Card)
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, fontSize = 12.sp, color = if (selected) Color.White else Ink, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Text(hint, fontSize = 10.sp, color = if (selected) Color(0xFFB9C4FF) else Dim)
        Spacer(Modifier.size(6.dp))
        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            if (selected) Text("✓", fontSize = 12.sp, color = Color.White)
        }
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
internal fun AccountPage(prefs: Prefs) {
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
private fun ToolRow(name: String, state: String, dim: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(R).background(Card).padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(name, fontSize = 13.sp, color = if (dim) Dim else Ink, modifier = Modifier.weight(1f))
        Text(state, fontSize = 10.sp, color = if (dim) Dim else Blue)
    }
}
