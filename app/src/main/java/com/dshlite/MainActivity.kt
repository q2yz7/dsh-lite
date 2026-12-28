package com.dshlite

import com.dshlite.ui.efPressSweep
import com.dshlite.ui.rememberEfPress
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.Rect
import android.app.Activity
import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.draw.drawWithContent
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowCompat
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dshlite.net.ChatApi
import com.dshlite.net.ModelsApi
import com.dshlite.net.Msg
import com.dshlite.ui.EfEyebrow
import com.dshlite.ui.rememberPressLatch
import com.dshlite.ui.Ink2
import com.dshlite.ui.SnapEasing
import com.dshlite.ui.MechEasing
import com.dshlite.ui.saira
import com.dshlite.ui.OnSignal
import com.dshlite.ui.Signal
import com.dshlite.ui.EyebrowStyle
import com.dshlite.ui.CutSmall
import com.dshlite.ui.CutPanel
import com.dshlite.ui.Scrim
import com.dshlite.ui.Panel
import com.dshlite.ui.Rule
import com.dshlite.ui.Chip
import com.dshlite.ui.MdText
import com.dshlite.ui.StreamingMdText
import com.dshlite.ui.AttachmentStrip
import com.dshlite.ui.AttachmentList
import com.dshlite.ui.Ink
import com.dshlite.ui.efHatch
import com.dshlite.ui.Dim
import com.dshlite.ui.Blue
import com.dshlite.ui.EfTheme
import com.dshlite.ui.Paper
import com.dshlite.ui.BlueDim
import com.dshlite.ui.Card
import com.dshlite.ui.CardHi
import com.dshlite.ui.Hairline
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
import com.dshlite.ui.minTouchDp
import com.dshlite.ui.efPressGraphics
import com.dshlite.runtime.ApprovalDecision
import com.dshlite.runtime.ChatRuntimeManager
import com.dshlite.runtime.ToolCallRecord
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

internal val springSpec = androidx.compose.animation.core.tween<Float>(280, easing = com.dshlite.ui.SnapEasing)

private enum class Screen { Welcome, Sessions, Chat, Settings, Account }
internal enum class SettingsPage { Home, Model, ChatOpt, Voice, Display, Account, Tools, Advanced, Perf, Usage, Memory, About }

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
    val isWatch: Boolean = false,
    val dpScale: Float = 1f,
)

internal val LocalEnv = staticCompositionLocalOf { Env(false, 360, 800, 1f, false, 0f) }

private fun detectEnv(c: Configuration, userFontScale: Float, userUiScale: Float = 1f): Env {
    val w = c.screenWidthDp
    val h = c.screenHeightDp
    val round = c.isScreenRound
    val watch = (c.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_WATCH
    val compact = watch || w < 220 || h < 270
    val scale = when {
        watch -> 0.80f
        h < 250 || w < 200 -> 0.80f
        w < 235 -> 0.85f
        else -> 1f
    }
    // 小屏/手表把整套 dp 一起收一档，否则只缩字、按钮和栏仍然巨大。
    val dpScale = (when {
        watch -> 0.82f
        h < 250 || w < 200 -> 0.88f
        compact -> 0.94f
        else -> 1f
    }) * userUiScale.coerceIn(0.8f, 1.3f)
    val layoutW = (w / dpScale).toInt()
    val layoutH = (h / dpScale).toInt()
    val radius = if (round) minOf(layoutW, layoutH) / 2f else 0f
    return Env(round, layoutW, layoutH, scale * userFontScale, compact, radius, watch || compact, dpScale)
}

/** 圆屏：离屏幕顶/底 edge 这么远的一行，左右各被圆弧切掉多少宽度。方屏返回 0。 */
internal fun roundInset(env: Env, edge: Float): Dp {
    val r = env.radiusDp
    if (!env.isRound || r <= 0f) return 0.dp
    val d = r - edge
    val half = sqrt((r * r - d * d).coerceAtLeast(0f))
    return (r - half).coerceAtLeast(0f).dp
}

/** 不依赖系统弹窗的对话框：系统 AlertDialog 最小宽 280dp，手表上会被裁掉。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppDialog(
    onDismiss: () -> Unit,
    title: String,
    text: String,
    dismissible: Boolean = true,
    buttons: @Composable (close: (() -> Unit) -> Unit, cancel: () -> Unit) -> Unit,
) {
    val env = LocalEnv.current
    val motion = LocalMotion.current
    var shown by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    var pendingClose by remember { mutableStateOf<(() -> Unit)?>(null) }
    LaunchedEffect(Unit) { shown = true }
    val close: (() -> Unit) -> Unit = { action ->
        if (!leaving) {
            pendingClose = action
            leaving = true
        }
    }
    val cancel: () -> Unit = {
        if (!leaving) {
            pendingClose = null
            leaving = true
        }
    }
    val dismiss: () -> Unit = {
        if (dismissible && !leaving) {
            pendingClose = null
            leaving = true
        }
    }
    LaunchedEffect(leaving) {
        if (leaving) {
            // 对话框按 skill 180ms mech 退出，退出完再执行动作。
            if (motion.enabled) kotlinx.coroutines.delay(180L)
            val action = pendingClose
            pendingClose = null
            if (action != null) action() else onDismiss()
        }
    }
    val appear by animateFloatAsState(
        targetValue = if (shown && !leaving) 1f else 0f,
        animationSpec = if (motion.enabled) tween(if (leaving) 180 else 280, easing = MechEasing) else tween(0),
        label = "dialogAppear",
    )
    val scrimAppear by animateFloatAsState(
        targetValue = if (shown && !leaving) 1f else 0f,
        animationSpec = if (motion.enabled) tween(if (leaving) 160 else 200, easing = MechEasing) else tween(0),
        label = "dialogScrim",
    )
    Dialog(onDismissRequest = { dismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(Scrim.copy(alpha = Scrim.alpha * scrimAppear))
                .pointerInput(Unit) { detectTapGestures { dismiss() } }
                .padding(if (env.compact) 10.dp else 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val maxDialogHeight = maxHeight * if (env.compact) 0.62f else 0.78f
            Column(
                Modifier.fillMaxWidth().widthIn(max = if (env.compact) 238.dp else 300.dp).heightIn(max = maxDialogHeight)
                    .clip(CutPanel).background(Panel).border(1.dp, Hairline, CutPanel)
                    .graphicsLayer {
                        alpha = appear
                        translationY = (1f - appear) * 8.dp.toPx()
                    }
                    .drawWithContent {
                        if (!motion.enabled || appear >= 0.999f) drawContent()
                        else clipRect(right = size.width, bottom = size.height * appear) { this@drawWithContent.drawContent() }
                    }
                    .padding(if (env.compact) 10.dp else 16.dp),
            ) {
                Box(Modifier.fillMaxWidth().height(6.dp).efHatch(Ink.copy(alpha = 0.18f)))
                Spacer(Modifier.height(6.dp))
                EfEyebrow("// CONFIRM", style = EyebrowStyle.copy(fontSize = 10.sp))
                Spacer(Modifier.height(2.dp))
                Text(title, style = TitleStyle.copy(fontSize = if (env.compact) 15.sp else 17.sp))
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Rule))
                Spacer(Modifier.height(6.dp))
                // 正文和按钮都放在同一个可滚动区域里，选项多时不会被屏幕底部截断。
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    if (text.isNotBlank()) {
                        Text(text, style = BodyStyle.copy(fontSize = if (env.compact) 12.sp else 13.sp, lineHeight = if (env.compact) 18.sp else 20.sp))
                        Spacer(Modifier.height(10.dp))
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) { buttons(close, cancel) }
                }
            }
        }
    }
}

/** 小触控面积的按钮，手表上用（按 skill 安卓端按钮：按下 100ms 黄擦入，抬起 280ms 退回）。 */
@Composable
internal fun MiniAction(label: String, color: Color, small: Boolean = false, onClick: () -> Unit) {
    val primary = color == Blue
    val danger = color == DangerColor
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    val pressed = press.pressed
    val rest = if (primary) Signal else Chip
    val fill = when {
        primary -> Ink.copy(alpha = 0.12f)
        danger -> DangerColor
        else -> Signal
    }
    val fg = when {
        pressed && danger -> Paper
        pressed || primary -> OnSignal
        danger -> DangerColor
        else -> Ink
    }
    Box(
        Modifier.heightIn(min = touch).clip(CutSmall)
            .drawBehind { efPressSweep(rest, fill, press) }
            .efPressGraphics(source)
            .clickable(interactionSource = source, indication = null, role = Role.Button) { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = TextStyle(fontSize = 12.sp, color = fg, fontWeight = FontWeight.SemiBold))
    }
}

/** 对话框里的纵向选项行：整行可点，切角，主操作黄底。 */
@Composable
internal fun DialogOption(label: String, color: Color, onClick: () -> Unit) {
    val primary = color == Blue
    val danger = color == DangerColor
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    val pressed = press.pressed
    val rest = if (primary) Signal else Chip
    val fill = when {
        primary -> Ink.copy(alpha = 0.12f)
        danger -> DangerColor
        else -> Signal
    }
    val fg = when {
        pressed && danger -> Paper
        pressed || primary -> OnSignal
        danger -> DangerColor
        else -> Ink
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = touch).clip(CutSmall)
            .drawBehind { efPressSweep(rest, fill, press) }
            .efPressGraphics(source)
            .clickable(interactionSource = source, indication = null, role = Role.Button) { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label, style = TextStyle(fontSize = 13.sp,
                color = fg, fontWeight = FontWeight.SemiBold),
        )
    }
}

/** 一次动画直接滚到最底部；大 scrollOffset 会被列表自动夹到最大可滚动位置，避免两段动画中间停顿。 */
internal suspend fun scrollToBottom(state: androidx.compose.foundation.lazy.LazyListState, animate: Boolean = true) {
    val total = state.layoutInfo.totalItemsCount
    if (total <= 0) return
    if (animate) {
        state.animateScrollToItem(total - 1)
    } else {
        state.scrollToItem(total - 1, scrollOffset = 1_000_000)
    }
}

/**
 * 只从屏幕右半屏从左往右滑打开抽屉；不碰左右边缘，避免和系统返回手势冲突。
 */
internal suspend fun PointerInputScope.awaitRightHalfSwipe(onOpen: () -> Unit) {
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
        val fromRightHalf = down.position.x >= size.width * 0.5f
        if (fromRightHalf && dx > slop && abs(dx) > abs(dy) * 1.5f) onOpen()
    }
}

class MainActivity : ComponentActivity() {
    private lateinit var prefs: Prefs
    private var onVoice: ((String) -> Unit)? = null
    private var openSessionRequest by mutableStateOf<String?>(null)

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
        if (!android.speech.SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "这台设备没有语音识别服务，请用键盘输入", Toast.LENGTH_SHORT).show()
            return
        }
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
        // 手表 Android 8.1：窗口获得焦点时绝不自动把输入法拉起来，只有用户点输入框才显示。
        window.setSoftInputMode(
            android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN or
                android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE,
        )
        prefs = Prefs(this)
        Store.init(this)
        handleOpenIntent(intent)
        Logx.init(this)
        com.dshlite.net.LocalTools.appContext = applicationContext
        Logx.log("app", "start v" + BuildConfig.VERSION_NAME + " sdk=" + android.os.Build.VERSION.SDK_INT)
        Logx.log("config", "provider=" + prefs.provider + " model=" + prefs.effectiveModel() +
            " localTools=" + prefs.localTools + " androidOps=" + prefs.androidOps + " groups=" + prefs.toolGroups +
            " webSearch=" + prefs.webSearch + " animations=" + prefs.animations + " density=" + prefs.density +
            " fontScale=" + prefs.fontScale + " theme=" + prefs.theme + " streamMs=" + prefs.streamIntervalMs)
        val activity = this
        setContent {
            // 跟随 Configuration 变化（清单里声明了 configChanges，Activity 不会重建）
            val env = detectEnv(LocalConfiguration.current, prefs.fontFactor() * prefs.textFactor(), prefs.uiScale)
            val dark = when (prefs.theme) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            CompositionLocalProvider(LocalEnv provides env, LocalMotion provides LiteMotion(prefs.animations)) {
            val base = LocalDensity.current
            val motion = LocalMotion.current
            val rootView = LocalView.current
            var shownDark by remember { mutableStateOf(dark) }
            var revealOverlay by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
            val reveal = remember { Animatable(1f) }
            LaunchedEffect(dark) {
                if (dark == shownDark) return@LaunchedEffect
                if (!motion.enabled) { shownDark = dark; return@LaunchedEffect }
                val w = rootView.width
                val h = rootView.height
                if (w <= 0 || h <= 0) { shownDark = dark; return@LaunchedEffect }
                val bmp = runCatching {
                    val b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                    rootView.draw(android.graphics.Canvas(b))
                    b
                }.getOrNull()
                if (bmp == null) { shownDark = dark; return@LaunchedEffect }
                reveal.snapTo(0f)
                revealOverlay = bmp.asImageBitmap()
                shownDark = dark
                val maxR = kotlin.math.hypot(w / 2.0, h / 2.0).toFloat()
                val dur = (maxR / 3f).toLong().coerceIn(240L, 600L).toInt()
                reveal.animateTo(1f, tween(dur, easing = LinearEasing))
                revealOverlay = null
                reveal.snapTo(1f)
            }
            LaunchedEffect(shownDark) {
                val w = activity.window
                val bar = if (shownDark) 0xFF000000.toInt() else 0xFFF4F4F2.toInt()
                w.statusBarColor = bar
                w.navigationBarColor = bar
                var flags = w.decorView.systemUiVisibility
                flags = if (shownDark) flags and android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                        else flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                flags = if (shownDark) flags and android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
                        else flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                w.decorView.systemUiVisibility = flags
            }
            LaunchedEffect(prefs.keepScreenOn) {
                val w = activity.window
                if (prefs.keepScreenOn) w.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            LaunchedEffect(env.isWatch) {
                val w = activity.window
                WindowCompat.setDecorFitsSystemWindows(w, true)
                val ctrl = WindowInsetsControllerCompat(w, w.decorView)
                if (env.isWatch) {
                    ctrl.hide(WindowInsetsCompat.Type.systemBars())
                    ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                } else {
                    ctrl.show(WindowInsetsCompat.Type.systemBars())
                }
            }
            EfTheme(dark = shownDark) {
                Surface(color = Paper) {
                    Box(Modifier.fillMaxSize().background(Paper), contentAlignment = Alignment.TopCenter) {
                        CompositionLocalProvider(LocalDensity provides Density(base.density * env.dpScale, base.fontScale * env.fontScale)) {
                            Column(
                                Modifier.widthIn(max = if (env.isRound) 300.dp else 460.dp)
                                    .fillMaxSize()
                                    .padding(horizontal = if (env.isRound) 8.dp else 0.dp),
                            ) {
                                var screen by remember { mutableStateOf(if (prefs.onboarded) Screen.Chat else Screen.Welcome) }
                                val keyboard = LocalSoftwareKeyboardController.current
                                val focusManager = LocalFocusManager.current
                                // 设置内的返回栈交给 SettingsNav（与单测跑同一份逻辑）：
                                // 子页返回回上一级，首页返回才回对话
                                val settingsNav = remember { SettingsNav() }
                                var settingsPage by remember { mutableStateOf(SettingsPage.Home) }
                                LaunchedEffect(openSessionRequest) {
                                    val id = openSessionRequest ?: return@LaunchedEffect
                                    if (Store.sessions.any { it.id == id }) {
                                        if (Store.currentId != id) Store.openSession(id)
                                        settingsPage = SettingsPage.Home
                                        screen = Screen.Chat
                                    }
                                    openSessionRequest = null
                                }
                                // 打开应用/切换页面时不要自动弹输入法；只有用户点输入框才显示。
                                LaunchedEffect(screen, settingsPage) {
                                    Logx.log("nav", "screen=" + screen + " settings=" + settingsPage)
                                    focusManager.clearFocus(force = true)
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
                                        onOpen = { id -> Store.openSession(id); screen = Screen.Chat },
                                        onNew = {
                                            when (Store.newSession("sessions-plus")) {
                                                Store.NewSessionResult.Created -> { screen = Screen.Chat }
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
                                // 页面切换：新屏整幅推入，旧屏保留到快门结束，按压反馈不会被瞬间切断。
                                val motionEnabled = LocalMotion.current.enabled
                                Box(Modifier.fillMaxSize()) {
                                    AnimatedContent(
                                        targetState = screen,
                                        transitionSpec = {
                                            val back = targetState == Screen.Chat && initialState != Screen.Welcome
                                            if (back) {
                                                // 返回：当前设置/会话页向右滑出，露出底下的对话页；对话页不参与滑动。
                                                fadeIn(tween(if (motionEnabled) 360 else 0, easing = MechEasing)) togetherWith
                                                    slideOutHorizontally(tween(if (motionEnabled) 360 else 0, easing = MechEasing)) { it }
                                            } else {
                                                slideInHorizontally(tween(if (motionEnabled) 360 else 0, easing = MechEasing)) { it } togetherWith
                                                    fadeOut(tween(if (motionEnabled) 240 else 0))
                                            }
                                        },
                                        label = "rootScreen",
                                    ) { cur -> val exiting = cur != screen; Box(Modifier.fillMaxSize().background(Paper).zIndex(if (exiting) 1f else 0f)) { content(cur) } }
                                }
                            }
                        }
                        revealOverlay?.let { old ->
                            Image(
                                bitmap = old,
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.matchParentSize().drawWithContent {
                                    val maxR = kotlin.math.hypot(size.width / 2f, size.height / 2f)
                                    val ox = if (com.dshlite.ui.EfThemeRevealOrigin.x.isFinite()) com.dshlite.ui.EfThemeRevealOrigin.x else size.width / 2f
                                    val oy = if (com.dshlite.ui.EfThemeRevealOrigin.y.isFinite()) com.dshlite.ui.EfThemeRevealOrigin.y else size.height / 2f
                                    val r = maxR * reveal.value
                                    val path = Path().apply {
                                        addOval(Rect(Offset(ox - r, oy - r), Size(r * 2, r * 2)))
                                    }
                                    clipPath(path, ClipOp.Difference) { this@drawWithContent.drawContent() }
                                },
                            )
                        }
                    }
                }
            }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        AppVisibility.isForeground = true
    }

    override fun onStop() {
        AppVisibility.isForeground = false
        super.onStop()
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenIntent(intent)
    }

    private fun handleOpenIntent(intent: android.content.Intent?) {
        val id = intent?.getStringExtra(TaskNotifier.EXTRA_OPEN_SESSION) ?: return
        if (id.isNotBlank()) {
            openSessionRequest = id
            intent.removeExtra(TaskNotifier.EXTRA_OPEN_SESSION)
        }
    }
}
