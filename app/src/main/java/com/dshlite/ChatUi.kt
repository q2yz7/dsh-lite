package com.dshlite

import com.dshlite.ui.efPressSweep
import com.dshlite.ui.rememberEfPress
import com.dshlite.ui.efPressGraphics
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
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.combinedClickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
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
import com.dshlite.ui.EfEyebrow
import com.dshlite.ui.rememberPressLatch
import com.dshlite.ui.EfAppear
import com.dshlite.ui.Trace
import com.dshlite.ui.EaseEasing
import com.dshlite.ui.CommandBarRaised
import com.dshlite.ui.EfContour
import com.dshlite.ui.EfMessageIn
import com.dshlite.ui.efTapToFocus
import com.dshlite.ui.efHatch
import com.dshlite.ui.NumStyle
import com.dshlite.ui.CutPanel
import com.dshlite.ui.Scrim
import com.dshlite.ui.Panel
import com.dshlite.ui.Rule
import com.dshlite.ui.Chip
import com.dshlite.ui.SnapEasing
import com.dshlite.ui.MechEasing
import com.dshlite.ui.Paper
import com.dshlite.ui.saira
import com.dshlite.ui.OnSignal
import com.dshlite.ui.Signal
import com.dshlite.ui.EyebrowStyle
import com.dshlite.ui.CutSmall
import com.dshlite.ui.CutButton
import com.dshlite.ui.CommandBarText
import com.dshlite.ui.CommandBar
import com.dshlite.ui.MdText
import com.dshlite.ui.StreamingMdText
import com.dshlite.ui.minTouchDp
import com.dshlite.ui.EfReveal
import com.dshlite.ui.AttachmentStrip
import com.dshlite.ui.AttachmentList
import com.dshlite.ui.DisplayStyle
import com.dshlite.ui.WarnColor
import com.dshlite.ui.Hairline
import com.dshlite.ui.Ink
import com.dshlite.ui.Dim
import com.dshlite.ui.Blue
import com.dshlite.ui.BlueDim
import com.dshlite.ui.BlueLight
import com.dshlite.ui.Card
import com.dshlite.ui.CardHi
import com.dshlite.ui.DangerColor
import com.dshlite.ui.SuccessColor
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
import com.dshlite.runtime.ApprovalDecision
import com.dshlite.runtime.ChatRuntimeManager
import com.dshlite.runtime.ToolCallRecord
import com.dshlite.runtime.ProcessEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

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
    val focusManager = LocalFocusManager.current
    // 运行层独立于本页面：切去设置/会话页不会销毁它，生成和工具循环继续跑。
    val runtime = remember(session.id) { ChatRuntimeManager.get(session.id).also { it.bind(session) } }
    val messages = runtime.messages
    val initialMessageIds = remember(session.id) { messages.map { it.id }.toSet() }
    val stream = runtime.stream
    val busy = runtime.busy
    var pendingAttachments by remember { mutableStateOf(listOf<Attachment>()) }
    var input by remember { mutableStateOf("") }
    var drawerOpen by remember { mutableStateOf(false) }
    var drawerNavigating by remember { mutableStateOf(false) }
    var showModelSheet by remember { mutableStateOf(false) }
    var composerHeightPx by remember { mutableStateOf(0) }
    var exportPaths by remember { mutableStateOf<List<String>?>(null) }
    var confirmExport by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val motion = LocalMotion.current
    fun fromDrawer(navigate: () -> Unit) {
        if (drawerNavigating) return
        drawerNavigating = true
        // 点击立即开始退出，不再先等 180ms；导航等抽屉退场（240ms mech）播完再执行。
        drawerOpen = false
        scope.launch {
            if (motion.enabled) kotlinx.coroutines.delay(240)
            try {
                navigate()
            } finally {
                drawerNavigating = false
            }
        }
    }
    val ctx = LocalContext.current
    fun exportCurrent() {
        scope.launch(Dispatchers.IO) {
            val paths = runCatching { Exporter.saveAll(ctx, session, prefs.activeModel(), prefs) }.getOrNull() ?: emptyList()
            withContext(Dispatchers.Main) { exportPaths = paths }
        }
    }
    fun addImported(added: List<Attachment>, err: String?) {
        if (added.isNotEmpty()) pendingAttachments = pendingAttachments + added
        if (err != null) Toast.makeText(ctx, err, Toast.LENGTH_SHORT).show()
    }
    fun importUris(uris: List<android.net.Uri>) {
        if (uris.isEmpty()) return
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
            addImported(added, err)
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        importUris(uris)
    }
    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        importUris(uris)
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            if (pendingAttachments.size >= AttachmentStore.MAX_FILES) {
                Toast.makeText(ctx, "每条消息最多 ${AttachmentStore.MAX_FILES} 个附件", Toast.LENGTH_SHORT).show()
            } else {
                scope.launch {
                    val added = ArrayList<Attachment>()
                    var err: String? = null
                    withContext(Dispatchers.IO) {
                        runCatching { AttachmentStore.importBitmap(ctx, bmp, session.id) }
                            .onSuccess { added.add(it); Logx.log("attach", "camera photo size=" + it.size) }
                            .onFailure { err = it.message ?: "照片保存失败" }
                    }
                    addImported(added, err)
                }
            }
        }
    }
    val savedIndex = Store.scrollIndex[session.id]
    var autoFollow by remember { mutableStateOf(prefs.autoFollow && (savedIndex == null || savedIndex < 0)) }
    val restoreIdx = if (savedIndex == null || savedIndex < 0) {
        (messages.size - 1).coerceAtLeast(0)
    } else {
        savedIndex.coerceIn(0, (messages.size - 1).coerceAtLeast(0))
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = restoreIdx)
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    // 打开任何浮层/弹窗时立刻清焦点并藏键盘，手表 Android 8.1 不会再把输入法顶起来。
    LaunchedEffect(drawerOpen, showModelSheet, confirmExport, exportPaths, runtime.pendingApproval) {
        if (drawerOpen || showModelSheet || confirmExport || exportPaths != null || runtime.pendingApproval != null) {
            focusManager.clearFocus(force = true)
            keyboard?.hide()
        }
    }
    val env = LocalEnv.current
    val compactScreen = env.compact
    val touch = minTouchDp()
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
    val latestSpeak = rememberUpdatedState(newValue = { text: String -> speak(text) })
    DisposableEffect(runtime) {
        runtime.onSpeak = { latestSpeak.value(it) }
        onDispose { runtime.onSpeak = null }
    }

    DisposableEffect(session) {
        onDispose {
            runCatching {
                Store.scrollIndex[session.id] = if (listState.canScrollForward) listState.firstVisibleItemIndex else -1
            }
        }
    }
    var backAt by remember { mutableStateOf(0L) }
    BackHandler {
        when {
            showModelSheet -> showModelSheet = false
            drawerOpen -> drawerOpen = false
            System.currentTimeMillis() - backAt < 2000L -> ctx.startActivity(
                android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                    addCategory(android.content.Intent.CATEGORY_HOME)
                    flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                },
            )
            else -> {
                backAt = System.currentTimeMillis()
                Toast.makeText(ctx, "再按一次返回退出", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun persist() {
        runtime.persist(session)
    }

    fun send(text: String, visible: Boolean = true) {
        if (runtime.busy) return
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
                QuickCmd.Cmd.Clear -> {
                    runtime.clear(session)
                    input = ""
                    Toast.makeText(ctx, "已清空", Toast.LENGTH_SHORT).show()
                    return
                }
                QuickCmd.Cmd.Export -> {
                    input = ""
                    confirmExport = true
                    return
                }
                is QuickCmd.Cmd.Model -> { prefs.model = cmd.name; input = ""; Toast.makeText(ctx, "模型：" + cmd.name, Toast.LENGTH_SHORT).show(); return }
                is QuickCmd.Cmd.Think -> { prefs.thinkLevel = cmd.level; input = ""; Toast.makeText(ctx, "思考强度：" + thinkLevelLabel(cmd.level), Toast.LENGTH_SHORT).show(); return }
                QuickCmd.Cmd.Unknown -> {
                    input = ""
                    Toast.makeText(ctx, "可用：/new /clear /export /model /think", Toast.LENGTH_LONG).show()
                    return
                }
            }
        }
        if (text.isBlank() && pendingAttachments.isEmpty()) return
        if (prefs.effectiveModel().isBlank()) {
            Toast.makeText(ctx, "先在设置里选一个模型", Toast.LENGTH_SHORT).show()
            return
        }
        val outgoing = if (visible) pendingAttachments else emptyList()
        val ok = runtime.send(
            prefs, session, text, visible, outgoing,
            hiddenPrompt = if (!visible) text.ifBlank { "请接着上面没说完的内容继续，不要重复已经说过的部分。" } else null,
        )
        if (!ok) {
            Toast.makeText(ctx, "另一个会话正在生成，请先停止", Toast.LENGTH_SHORT).show()
            return
        }
        if (prefs.autoFollow) autoFollow = true
        if (visible) {
            pendingAttachments = emptyList()
            input = ""
        }
    }

    // 到底：最后一条已完整进入视口。底部有输入栏的 contentPadding，
    // 不能只看 canScrollForward，否则最后一条已露出时按钮仍不消失。
    val atBottom by remember {
        androidx.compose.runtime.derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()
            last == null || !listState.canScrollForward ||
                (last.index == info.totalItemsCount - 1 && last.offset + last.size <= info.viewportEndOffset + 1)
        }
    }

    // 只有"用户手指拖动"才取消自动跟随；程序滚动（贴底/流式补位）不算，
    // 否则流式输出时会把自己判成"用户上滑"，随后被拉回底部。
    LaunchedEffect(Unit) {
        listState.interactionSource.interactions.collect { it ->
            when (it) {
                is DragInteraction.Start -> autoFollow = false
                is DragInteraction.Stop, is DragInteraction.Cancel -> {
                    if (!listState.canScrollForward && prefs.autoFollow) autoFollow = true
                }
            }
        }
    }

    // 输出中只跟随“正在生成的最后一条”；结束后只收尾一次。
    // 不上滑时任何内容增长、忙碌条/输入栏高度变化都要立即贴底，避免卡在中间。
    LaunchedEffect(Unit) {
        androidx.compose.runtime.snapshotFlow {
            val li = listState.layoutInfo
            val last = li.visibleItemsInfo.lastOrNull()
            Triple(li.totalItemsCount, last?.index ?: -1, last?.let { it.offset + it.size - li.viewportEndOffset } ?: 0) to runtime.busy
        }.collect { (state, isBusy) ->
            val (total, lastIndex, overflow) = state
            if (!autoFollow || !isBusy || total == 0) return@collect
            if (lastIndex < total - 1 || overflow > 1) {
                runCatching { listState.scrollToItem(total - 1, scrollOffset = 1_000_000) }
            }
        }
    }
    // 忙碌条出现/收起会改输入栏高度，导致底部 padding 变化；单独盯住它。
    LaunchedEffect(composerHeightPx, busy) {
        if (autoFollow && busy) {
            val total = listState.layoutInfo.totalItemsCount
            if (total > 0) runCatching { listState.scrollToItem(total - 1, scrollOffset = 1_000_000) }
        }
    }
    // 输出结束、消息落盘后再补一次，防止最后一帧贴在旧的底部。
    LaunchedEffect(busy) {
        if (!busy && autoFollow) {
            val total = listState.layoutInfo.totalItemsCount
            if (total > 0) runCatching { listState.scrollToItem(total - 1, scrollOffset = 1_000_000) }
        }
    }
    // 流式正文变化时自动贴底。用 snapshotFlow 而不是在组合里读 stream，避免每个 tick 让整屏重组。
    LaunchedEffect(Unit) {
        androidx.compose.runtime.snapshotFlow {
            Triple(stream.content.length + stream.reasoning.length, runtime.busy, stream.active)
        }.collect { (_, isBusy, isActive) ->
            if (!autoFollow || !(isBusy || isActive)) return@collect
            withFrameNanos { }
            withFrameNanos { }
            val total = listState.layoutInfo.totalItemsCount
            if (total > 0) runCatching { listState.scrollToItem(total - 1, scrollOffset = 1_000_000) }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // Endfield command bar：深色栏 + // CHAT 眉标 + 模型名 + 切角菜单。
            Column(Modifier.fillMaxWidth().background(CommandBar)) {
                Row(
                    Modifier.fillMaxWidth()
                        .padding(start = 8.dp + topInset, end = 4.dp + topInset, top = 1.dp, bottom = 1.dp)
                        .heightIn(min = touch),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val modelSource = remember { MutableInteractionSource() }
                    val modelPress = rememberEfPress(modelSource)
                    val modelFg = if (modelPress.pressed) OnSignal else CommandBarText
                    Row(
                        Modifier.heightIn(min = touch).clip(CutSmall)
                            .drawBehind { efPressSweep(Color.Transparent, Signal, modelPress) }
                            .efPressGraphics(modelSource)
                            .semantics { contentDescription = "选择模型" }
                            .clickable(interactionSource = modelSource, indication = null, role = Role.Button) { showModelSheet = true }.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.widthIn(max = if (compactScreen) 116.dp else 220.dp)) {
                            Text("CHAT", style = EyebrowStyle.copy(fontSize = if (compactScreen) 8.sp else 9.sp, lineHeight = if (compactScreen) 10.sp else 15.sp, color = OnSignal, letterSpacing = 1.4.sp), modifier = Modifier.clip(CutSmall).background(Signal).padding(horizontal = if (compactScreen) 4.dp else 5.dp, vertical = 1.dp), maxLines = 1)
                            Text(
                                prefs.activeModel(), fontFamily = saira(700, 112f),
                                fontSize = if (compactScreen) 11.sp else 14.sp, lineHeight = if (compactScreen) 13.sp else 18.sp, color = modelFg,
                                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text("▾", color = modelFg, fontSize = if (compactScreen) 11.sp else 14.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    val menuSource = remember { MutableInteractionSource() }
                    val menuPress = rememberEfPress(menuSource)
                    Box(
                        Modifier.size(touch).clip(CutSmall)
                            .drawBehind { efPressSweep(Color.Transparent, Signal, menuPress) }
                            .efPressGraphics(menuSource)
                            .semantics { contentDescription = "打开菜单" }
                            .clickable(interactionSource = menuSource, indication = null, role = Role.Button) { drawerOpen = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.size(if (compactScreen) 15.dp else 18.dp)) {
                            val st = 1.5.dp.toPx()
                            val ic = if (menuPress.pressed) OnSignal else CommandBarText
                            for (i in 0..2) {
                                val y = size.height * (0.25f + i * 0.25f)
                                drawLine(ic, Offset(size.width * 0.12f, y), Offset(size.width * 0.88f, y), st)
                            }
                        }
                    }
                }
            }
            // 圆屏上消息列表两端也要往里收一点
            val listPad = if (env.isRound) maxOf(if (compactScreen) 10.dp else 14.dp, roundInset(env, 52f) + 4.dp) else if (compactScreen) 8.dp else 14.dp
            Box(Modifier.weight(1f).fillMaxWidth()) {
                EfContour(Modifier.matchParentSize())
                val bottomPad = with(LocalDensity.current) { composerHeightPx.toDp() }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().fillMaxWidth()
                    .padding(horizontal = listPad)
                    // 右半屏从左往右滑打开抽屉（不消费事件，不影响上下滚动）
                    .pointerInput(Unit) { awaitRightHalfSwipe { drawerOpen = true } }
                    // 手指按下即暂停自动跟随，避免流式刷新抢走思考链的点击。
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                if (ev.type == PointerEventType.Press) {
                                    autoFollow = false
                                    focusManager.clearFocus(force = true)
                                }
                            }
                        }
                    }
                    .testTag(Tags.CHAT_LIST),
                contentPadding = PaddingValues(bottom = bottomPad),
                verticalArrangement = Arrangement.spacedBy(
                    when (prefs.density) {
                        "compact" -> 4.dp
                        "comfortable" -> if (compactScreen) 10.dp else 16.dp
                        else -> if (compactScreen) 6.dp else 10.dp
                    },
                ),
            ) {
                if (messages.isEmpty() && !busy) {
                    item {
                        var readyIn by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { readyIn = true }
                        EfAppear(
                            visible = readyIn,
                            enter = fadeIn(tween(if (motion.enabled) 280 else 0, easing = EaseEasing)) +
                                slideInVertically(tween(if (motion.enabled) 360 else 0, easing = SnapEasing)) { it / 8 },
                        ) {
                        Column(
                            Modifier.fillMaxWidth().padding(top = if (compactScreen) 10.dp else 56.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("// READY", style = EyebrowStyle.copy(fontSize = 11.sp))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "欢迎回来，想从哪里开始？",
                                style = TitleStyle.copy(fontSize = if (compactScreen) 15.sp else 22.sp),
                                textAlign = TextAlign.Center, maxLines = 2,
                            )
                            Spacer(Modifier.height(if (compactScreen) 4.dp else 8.dp))
                            Text("从下方输入，或在右半屏从左往右滑打开菜单", style = SmallStyle, textAlign = TextAlign.Center)
                        }
                        }
                    }
                }
                itemsIndexed(messages, key = { _, m -> m.id }, contentType = { _, m -> if (m.role == "user") 0 else if (m.events.isNotEmpty()) 1 else 2 }) { i, m ->
                    val moreMenu: (@Composable (dismiss: () -> Unit) -> Unit)? = if (m.role == "assistant") {
                        { dismiss ->
                            var menuShown by remember { mutableStateOf(false) }
                            LaunchedEffect(Unit) { menuShown = true }
                            val menuAlpha by animateFloatAsState(
                                if (menuShown) 1f else 0f,
                                tween(if (motion.enabled) 160 else 0, easing = SnapEasing),
                                label = "msgMenuAlpha",
                            )
                            Column(Modifier.widthIn(max = 176.dp).graphicsLayer {
                                alpha = menuAlpha
                                translationY = (1f - menuAlpha) * 6.dp.toPx()
                            }) {
                                DialogOption("全部复制", Blue) {
                                    clipMgr.setText(AnnotatedString(m.content))
                                    dismiss()
                                    Toast.makeText(ctx, "已复制", Toast.LENGTH_SHORT).show()
                                }
                                val lastUser = if (i > 0) (i - 1 downTo 0).firstOrNull { messages[it].role == "user" } else null
                                if (lastUser != null) {
                                    DialogOption("重新生成", Ink) {
                                        if (!busy) {
                                            val u = messages[lastUser]
                                            while (messages.size > lastUser) messages.removeAt(messages.size - 1)
                                            persist()
                                            pendingAttachments = u.attachments
                                            send(u.content)
                                        }
                                        dismiss()
                                    }
                                }
                                DialogOption("删除", DangerColor) {
                                    if (i in messages.indices) { messages.removeAt(i); persist() }
                                    dismiss()
                                    Toast.makeText(ctx, "已删除", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    } else null
                    Box {
                        EfMessageIn(animate = m.id !in initialMessageIds, modifier = Modifier.fillMaxWidth()) {
                        Bubble(
                            m,
                            onSpeak = { speak(m.content) },
                            showThinking = prefs.showThinking,
                            thinkDefault = prefs.thinkExpanded,
                            showAssistantTime = prefs.showAssistantTime,
                            moreMenu = moreMenu,
                            compact = compactScreen,
                            densityCompact = prefs.compactMessages(),
                        )
                        }
                    }
                }
                if (stream.active || runtime.activeTools.isNotEmpty()) {
                    item(key = "streaming") {
                        Box {
                            StreamingBubble(stream, busy, prefs.showThinking, prefs.thinkExpanded, compactScreen,
                                prefs.compactMessages(), runtime.activeTools)
                        }
                    }
                }
            }
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .onSizeChanged { composerHeightPx = it.height },
                ) {
            AnimatedVisibility(
                visible = busy,
                enter = expandVertically(tween(if (motion.enabled) 180 else 0, easing = MechEasing)) +
                    fadeIn(tween(if (motion.enabled) 160 else 0, easing = MechEasing)),
                exit = shrinkVertically(tween(if (motion.enabled) 140 else 0, easing = MechEasing)) +
                    fadeOut(tween(if (motion.enabled) 250 else 0, easing = MechEasing)),
            ) {
                val pending = runtime.pendingApproval != null
                val tools = runtime.activeTools
                val title = when {
                    pending -> "等待你确认"
                    tools.isNotEmpty() -> "正在执行工具"
                    stream.active -> "正在生成回答"
                    else -> "正在思考"
                }
                val sub = when {
                    pending -> "有工具需要授权"
                    tools.isNotEmpty() -> tools.lastOrNull()?.name.orEmpty()
                    else -> ""
                }
                val scan by rememberInfiniteTransition(label = "busyScan").animateFloat(
                    0f, 1f,
                    infiniteRepeatable(tween(if (motion.enabled) 1100 else 0, easing = LinearEasing), RepeatMode.Restart),
                    label = "busyScanX",
                )
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp).clip(R).background(Panel)
                            .border(1.dp, Rule, R).efHatch(Ink.copy(alpha = 0.06f)).padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(6.dp).background(Signal))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(title, style = SmallStyle.copy(color = Ink, fontWeight = FontWeight.SemiBold))
                            if (sub.isNotBlank()) Text(sub, style = MetaStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (tools.isNotEmpty()) {
                            Text(tools.size.toString(), style = MetaStyle.copy(color = Ink, fontSize = 14.sp))
                        } else {
                            Text("进行中", style = MetaStyle.copy(color = Ink))
                        }
                    }
                    if (motion.enabled) {
                        Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(2.dp).drawBehind {
                            drawRect(Chip)
                            val w = size.width * 0.22f
                            drawRect(Signal, topLeft = androidx.compose.ui.geometry.Offset((size.width - w) * scan, 0f),
                                size = androidx.compose.ui.geometry.Size(w, size.height))
                        })
                    }
                }
            }
            if (runtime.interrupted && !busy) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.Start) {
                    MiniAction("▶ 继续生成", Blue) {
                        send("请接着上面没说完的内容继续，不要重复已经说过的部分。", visible = false)
                    }
                }
            }
            AttachmentStrip(pendingAttachments) { a ->
                AttachmentStore.remove(a)
                pendingAttachments = pendingAttachments.filterNot { it.id == a.id }
            }
            InputBar(
                input, { input = it }, focus, keyboard, busy, sideInset = bottomInset, compact = compactScreen,
                hasAttachments = pendingAttachments.isNotEmpty(),
                showThink = prefs.provider == "deepseek",
                thinkOn = prefs.thinkLevel > 0,
                thinkLabel = "思考",
                onToggleThink = { prefs.thinkLevel = if (prefs.thinkLevel > 0) 0 else prefs.thinkLevelResume },
                searchOn = prefs.webSearch && prefs.provider == "deepseek",
                onToggleSearch = {
                    if (prefs.provider == "deepseek") prefs.webSearch = !prefs.webSearch
                    else Toast.makeText(ctx, "联网搜索仅 DeepSeek 支持", Toast.LENGTH_SHORT).show()
                },
                onPickCamera = {
                    runCatching { cameraLauncher.launch(null) }
                        .onFailure { Toast.makeText(ctx, "这台设备没有相机", Toast.LENGTH_SHORT).show() }
                },
                onPickGallery = { runCatching { galleryLauncher.launch(arrayOf("image/*")) }
                    .onFailure { Toast.makeText(ctx, "打不开相册", Toast.LENGTH_SHORT).show() } },
                onPickFile = { runCatching { fileLauncher.launch(arrayOf("*/*")) }
                    .onFailure { Toast.makeText(ctx, "打不开文件选择器", Toast.LENGTH_SHORT).show() } },
                onSend = { send(input); focusManager.clearFocus(force = true); keyboard?.hide() },
                onStop = {
                    runtime.stop(prefs, session)
                },
            )
                }
            }
        }

        // ↓ 回到底部（切角方块，浮在输入区上方）
        AnimatedVisibility(
            visible = !atBottom && listState.canScrollForward,
            enter = fadeIn(tween(if (motion.enabled) 160 else 0)) + slideInVertically(tween(if (motion.enabled) 180 else 0, easing = SnapEasing)) { it / 4 },
            exit = fadeOut(tween(if (motion.enabled) 250 else 0)) + slideOutVertically(tween(if (motion.enabled) 140 else 0, easing = MechEasing)) { it / 4 },
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                Modifier.fillMaxSize().padding(
                    bottom = with(LocalDensity.current) { composerHeightPx.toDp() } + (if (compactScreen) 4.dp else 8.dp),
                    end = 10.dp + roundInset(env, 54f),
                ),
                contentAlignment = Alignment.BottomEnd,
            ) {
                val scrollSource = remember { MutableInteractionSource() }
                val scrollPress = rememberEfPress(scrollSource)
                Box(
                    Modifier.size(touch).testTag(Tags.SCROLL_DOWN)
                        .semantics { contentDescription = "回到底部" }
                        .clickable(interactionSource = scrollSource, indication = null, role = Role.Button) {
                            if (prefs.autoFollow) autoFollow = true
                            scope.launch { runCatching { scrollToBottom(listState, animate = false) } }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(if (compactScreen) 34.dp else 40.dp).clip(CutSmall)
                            .background(Card).border(1.dp, Rule, CutSmall)
                            .drawBehind { efPressSweep(Card, Signal, scrollPress) }
                            .efPressGraphics(scrollSource),
                        contentAlignment = Alignment.Center,
                    ) { IconDown(if (scrollPress.pressed) OnSignal else Blue) }
                }
            }
        }

        // 工具调用确认：完整参数、单次/本会话/永久允许，避免长命令被截断后误批。
        runtime.pendingApproval?.let { pa ->
            val riskLabel = when (pa.risk) {
                "shell" -> "风险：执行 shell 命令"
                "phone" -> "风险：操作手机屏幕"
                "write" -> "风险：写入/修改/删除文件"
                else -> "只读工具"
            }
            AppDialog(
                onDismiss = {},
                dismissible = false,
                title = "允许调用 " + pa.call.name + "？",
                text = riskLabel + "\n\n" + pa.call.arguments.ifBlank { "{}" }.let { if (it.length > 600) it.take(600) + "…" else it },
            ) { close, _ ->
                MiniAction("拒绝", DangerColor) { close { runtime.resolveApproval(ApprovalDecision.DENY) } }
                MiniAction("仅本次", Blue) { close { runtime.resolveApproval(ApprovalDecision.ONCE) } }
                MiniAction("本会话允许", Blue) { close { runtime.resolveApproval(ApprovalDecision.SESSION) } }
                MiniAction("永久允许", OkColor) { close { runtime.resolveApproval(ApprovalDecision.ALWAYS) } }
            }
        }

        if (confirmExport) {
            AppDialog(
                onDismiss = { confirmExport = false },
                title = "导出",
                text = "会话导出只生成 Markdown + JSON，到 Download/DSH-Lite/exports/；日志单独导出为 .log，不混进聊天记录。",
            ) { close, cancel ->
                MiniAction("取消", Dim) { cancel() }
                MiniAction("日志", Dim) {
                    close {
                        confirmExport = false
                        scope.launch(Dispatchers.IO) {
                            val path = runCatching { Logx.export(ctx) }.getOrNull().orEmpty()
                            withContext(Dispatchers.Main) { exportPaths = listOfNotNull(path.takeIf { it.isNotBlank() }) }
                        }
                    }
                }
                MiniAction("会话", Blue) { close { confirmExport = false; exportCurrent() } }
            }
        }

        exportPaths?.let { paths ->
            val ok = paths.isNotEmpty()
            AppDialog(
                onDismiss = { exportPaths = null },
                title = if (ok) "导出完成" else "导出失败",
                text = if (ok) paths.joinToString("\n") else "检查存储权限后重试。",
            ) { close, _ ->
                if (ok) MiniAction("复制路径", Blue) {
                    runCatching {
                        val cm = ctx.getSystemService(android.content.ClipboardManager::class.java)
                        cm?.setPrimaryClip(android.content.ClipData.newPlainText("export", paths.joinToString("\n")))
                    }
                    Toast.makeText(ctx, "路径已复制", Toast.LENGTH_SHORT).show()
                }
                MiniAction("好", Blue) { close { exportPaths = null } }
            }
        }

        // 功能抽屉（≡ 打开）：用 AnimatedVisibility 管理滑动，不在 ChatScreen 每帧重组。
        val span = maxWidth * (if (compactScreen) 0.94f else 0.82f)
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(if (motion.enabled) tween(200) else tween(0)),
            exit = fadeOut(if (motion.enabled) tween(160) else tween(0)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                Modifier.fillMaxSize().background(Scrim)
                    .pointerInput(Unit) { detectTapGestures { drawerOpen = false } },
            )
        }
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInHorizontally(if (motion.enabled) tween(360, easing = MechEasing) else tween(0)) { -it },
            exit = slideOutHorizontally(if (motion.enabled) tween(240, easing = MechEasing) else tween(0)) { -it },
            modifier = Modifier.align(Alignment.CenterStart).fillMaxHeight(),
        ) {
            Column(
                Modifier
                    .width(span)
                    .fillMaxHeight()
                    .background(CommandBar)
                    .padding(top = if (env.isRound && !compactScreen) 20.dp else 0.dp, bottom = if (env.isRound && !compactScreen) 20.dp else 0.dp)
                    .padding(horizontal = if (compactScreen) 8.dp else 14.dp, vertical = if (compactScreen) 4.dp else 14.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                if (!compactScreen) {
                    EfEyebrow("// MENU", style = EyebrowStyle.copy(fontSize = 10.sp, color = CommandBarText.copy(alpha = 0.62f)))
                    Spacer(Modifier.height(8.dp))
                }
                EfReveal(0) { AccountCard(prefs) { fromDrawer { onAccount() } } }
                Spacer(Modifier.height(8.dp))
                EfReveal(1) { DrawerCard("00", "对话", "当前", current = true) { drawerOpen = false } }
                EfReveal(2) { DrawerCard("01", "模型", prefs.activeModel()) { fromDrawer { onModel() } } }
                EfReveal(3) { DrawerCard("02", "会话", "切换 / 管理") { fromDrawer { onSessions() } } }
                EfReveal(4) { DrawerCard("03", "用量", "按会话统计") { fromDrawer { onUsage() } } }
                EfReveal(5) { DrawerCard("04", "设置", "模型 / 显示 / 工具") { fromDrawer { onSettings() } } }
                EfReveal(6) { DrawerCard("05", "导出", "会话 / 日志") { fromDrawer { confirmExport = true } } }
                Spacer(Modifier.height(if (compactScreen) 0.dp else 24.dp))
            }
        }

        // 模型切换面板：画在当前页面里（系统底部弹层比手表屏幕还高）
        AnimatedVisibility(
            visible = showModelSheet,
            enter = fadeIn(tween(if (motion.enabled) 200 else 0, easing = MechEasing)),
            exit = fadeOut(tween(if (motion.enabled) 160 else 0, easing = MechEasing)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize().background(Scrim).pointerInput(Unit) { detectTapGestures { showModelSheet = false } })
        }
        AnimatedVisibility(
            visible = showModelSheet,
            enter = if (motion.enabled) slideInVertically(tween(360, easing = MechEasing)) { it }
            else slideInVertically(tween(0)) { it },
            exit = if (motion.enabled) slideOutVertically(tween(240, easing = MechEasing)) { it }
            else slideOutVertically(tween(0)) { it },
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize()) {
                ModelSheet(prefs = prefs, onClose = { showModelSheet = false }, onManage = {
                    showModelSheet = false
                    onModel()
                })
            }
        }
    }
}

@Composable
internal fun DrawerCard(index: String, title: String, sub: String, current: Boolean = false, onClick: () -> Unit) {
    val compact = LocalEnv.current.compact
    val motion = LocalMotion.current
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val pressed = rememberPressLatch(source)
    val bar by animateFloatAsState(if (pressed) 1f else 0f, tween(if (motion.enabled) 200 else 0, easing = SnapEasing), label = "drawerBar")
    val shift by animateDpAsState(if (pressed) 6.dp else 0.dp, tween(if (motion.enabled) 250 else 0, easing = SnapEasing), label = "drawerShift")
    val bg by animateColorAsState(
        if (current) Signal else if (pressed) CommandBarRaised else Color.Transparent,
        tween(if (motion.enabled) 100 else 0, easing = SnapEasing),
        label = "drawerBg",
    )
    val barColor = Signal
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = touch).clip(CutSmall)
                .background(bg)
                .drawBehind { if (!current && bar > 0f) drawRect(barColor, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height * bar)) }
                .graphicsLayer { translationX = shift.toPx() }
                .clickable(interactionSource = source, indication = null, role = Role.Button) { onClick() }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(index, style = NumStyle.copy(color = if (current) OnSignal else CommandBarText.copy(alpha = 0.5f)), modifier = Modifier.width(24.dp))
            Text(
                title, style = TextStyle(fontSize = if (compact) 13.sp else 15.sp, lineHeight = if (compact) 16.sp else 20.sp, fontWeight = FontWeight.Bold,
                    color = if (current) OnSignal else CommandBarText), modifier = Modifier.weight(1f),
            )
            Text(
                sub, style = TextStyle(fontSize = if (compact) 9.sp else 11.sp, lineHeight = if (compact) 12.sp else 15.sp, color = if (current) OnSignal.copy(alpha = 0.7f) else CommandBarText.copy(alpha = 0.5f)),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        if (!current) Box(Modifier.fillMaxWidth().height(1.dp).background(CommandBarText.copy(alpha = 0.14f)))
    }
}

/** 把原始 HTTP 报错压成一句人话；完整原文仍写进运行日志，长按可复制。 */
internal fun friendlyError(raw: String): String {
    val r = raw.trim()
    return when {
        r.contains("HTTP 401") -> "认证失败：API Key 无效或未填写，或账号登录已过期。到 设置 → 模型 里填 Key 或登录账号。"
        r.contains("HTTP 402") || r.contains("HTTP 429") -> "额度不足或请求过于频繁，检查余额或稍后再试。"
        r.contains("HTTP 400") -> "请求被拒绝（HTTP 400）：" + r.take(160)
        else -> "出错了：" + r.take(200)
    }
}

@Composable
internal fun IconBtn(
    icon: @Composable (Color) -> Unit,
    contentDescription: String,
    size: androidx.compose.ui.unit.Dp = minTouchDp(),
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    Box(
        Modifier.size(size).clip(CutSmall)
            .drawBehind { efPressSweep(Color.Transparent, Signal, press) }
            .efPressGraphics(source)
            .semantics { this.contentDescription = contentDescription }
            .clickable(interactionSource = source, indication = null, role = Role.Button) { onClick() },
        contentAlignment = Alignment.Center,
    ) { icon(if (press.pressed) OnSignal else Dim) }
}

@Composable
internal fun IconSpeaker(c: Color = Dim) = Canvas(Modifier.size(13.dp)) {
    val s = size.width; val st = 1.5.dp.toPx()
    drawRoundRect(c, Offset(s * 0.12f, s * 0.38f), Size(s * 0.2f, s * 0.24f), CornerRadius(1.dp.toPx()), style = Stroke(st))
    val path = Path().apply {
        moveTo(s * 0.34f, s * 0.38f); lineTo(s * 0.58f, s * 0.2f); lineTo(s * 0.58f, s * 0.8f); lineTo(s * 0.34f, s * 0.62f); close()
    }
    drawPath(path, c, style = Stroke(st))
    drawArc(c, -55f, 110f, false, Offset(s * 0.56f, s * 0.28f), Size(s * 0.34f, s * 0.44f), style = Stroke(st))
}

@Composable
internal fun IconCopy(c: Color = Dim) = Canvas(Modifier.size(13.dp)) {
    val s = size.width; val st = 1.5.dp.toPx()
    drawRoundRect(c, Offset(s * 0.16f, s * 0.16f), Size(s * 0.48f, s * 0.56f), CornerRadius(2.dp.toPx()), style = Stroke(st))
    drawRoundRect(c, Offset(s * 0.32f, s * 0.3f), Size(s * 0.5f, s * 0.56f), CornerRadius(2.dp.toPx()), style = Stroke(st))
}

@Composable
internal fun IconShare(c: Color = Dim) = Canvas(Modifier.size(13.dp)) {
    val s = size.width; val st = 1.5.dp.toPx()
    drawCircle(c, s * 0.09f, Offset(s * 0.22f, s * 0.52f), style = Stroke(st))
    drawCircle(c, s * 0.09f, Offset(s * 0.78f, s * 0.24f), style = Stroke(st))
    drawCircle(c, s * 0.09f, Offset(s * 0.78f, s * 0.8f), style = Stroke(st))
    drawLine(c, Offset(s * 0.3f, s * 0.47f), Offset(s * 0.7f, s * 0.27f), st)
    drawLine(c, Offset(s * 0.3f, s * 0.57f), Offset(s * 0.7f, s * 0.75f), st)
}

@Composable
internal fun IconMore(c: Color = Dim) = Canvas(Modifier.size(13.dp)) {
    val s = size.width
    listOf(0.3f, 0.5f, 0.7f).forEach { x -> drawCircle(c, s * 0.06f, Offset(s * x, s * 0.5f)) }
}

/** 工具调用区：默认一行摘要，展开后是紧凑的每次调用，再点单条看完整参数/结果。 */
@Composable
private fun ProcessTimeline(events: List<ProcessEvent>, compact: Boolean, showThinking: Boolean, thinkDefault: Boolean) {
    Column(Modifier.fillMaxWidth()) {
        events.forEach { e ->
            when (e.kind) {
                "thinking" -> if (showThinking && e.text.isNotBlank()) {
                    ProcessThinkingRow(e, compact, thinkDefault)
                }
                "search" -> e.call?.let {
                    ToolCallRow(it, compact, prefix = "联网搜索")
                }
                "tool" -> e.call?.let {
                    ToolCallRow(it, compact, prefix = "运行")
                }
            }
            if (e.kind == "thinking" || e.call != null) Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ProcessThinkingRow(e: ProcessEvent, compact: Boolean, defaultOpen: Boolean) {
    var open by remember(e.id) { mutableStateOf(defaultOpen) }
    val motion = LocalMotion.current
    Column(
        Modifier.fillMaxWidth().clip(R).background(Card).border(1.dp, Hairline, R)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = minTouchDp()).clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
            Text("思考", style = MetaStyle.copy(color = Ink, fontSize = 12.sp), modifier = Modifier.weight(1f))
            Text("第 ${e.round + 1} 轮", style = MetaStyle)
            Spacer(Modifier.width(4.dp))
            Text(if (open) "▾" else "▸", fontSize = 10.sp, color = Dim)
        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(tween(if (motion.enabled) 180 else 0, easing = MechEasing)) +
                fadeIn(tween(if (motion.enabled) 250 else 0, easing = MechEasing)),
            exit = shrinkVertically(tween(if (motion.enabled) 140 else 0, easing = MechEasing)) +
                fadeOut(tween(if (motion.enabled) 100 else 0, easing = MechEasing)),
        ) {
            Column {
                Spacer(Modifier.height(4.dp))
                SelectionContainer {
                    Text(e.text, fontSize = 11.sp, lineHeight = 16.sp, color = Ink)
                }
            }
        }
    }
}

@Composable
internal fun ToolCallCards(records: List<ToolCallRecord>, compact: Boolean) {
    if (records.isEmpty()) return
    var open by remember { mutableStateOf(false) }
    val motion = LocalMotion.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val appear by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = if (motion.enabled) tween(320, easing = SnapEasing) else tween(0),
        label = "toolCardsAppear",
    )
    val ok = records.count { it.status == "success" }
    val bad = records.count { it.status in setOf("failed", "denied", "off") }
    val run = records.count { it.status in setOf("running", "awaiting") }
    Column(
        Modifier.fillMaxWidth().clip(R).background(Card).border(1.dp, Hairline, R)
            .graphicsLayer { alpha = appear }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = minTouchDp()).clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
            val searchCount = records.count { it.name == "deepseek_web_search" || it.name == "deepseek_read_url" }
            val localCount = records.size - searchCount
            val header = when {
                searchCount > 0 && localCount == 0 -> "联网搜索 $searchCount 次"
                searchCount > 0 -> "工具 $localCount 次 │ 联网 $searchCount 次"
                else -> "工具 $localCount 次"
            }
            Text(header, style = MetaStyle.copy(color = Ink, fontSize = 12.sp), modifier = Modifier.weight(1f))
            val summary = buildString {
                if (run > 0) append("运行 ").append(run).append(" ")
                if (ok > 0) append("成功 ").append(ok).append(" ")
                if (bad > 0) append("异常 ").append(bad).append(" ")
            }.trim()
            if (summary.isNotBlank()) Text(summary, style = MetaStyle)
            Spacer(Modifier.width(4.dp))
            Text(if (open) "▾" else "▸", fontSize = 10.sp, color = Dim)
        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(tween(if (motion.enabled) 180 else 0, easing = MechEasing)) +
                fadeIn(tween(if (motion.enabled) 250 else 0, easing = MechEasing)),
            exit = shrinkVertically(tween(if (motion.enabled) 140 else 0, easing = MechEasing)) +
                fadeOut(tween(if (motion.enabled) 100 else 0, easing = MechEasing)),
        ) {
            Column {
                Spacer(Modifier.height(4.dp))
                records.forEach { rec -> ToolCallRow(rec, compact) }
            }
        }
    }
}

@Composable
private fun ToolCallRow(rec: ToolCallRecord, compact: Boolean, prefix: String = "运行") {
    var open by remember(rec.id) { mutableStateOf(false) }
    val motion = LocalMotion.current
    val (statusText, statusColor) = when (rec.status) {
        "awaiting" -> "等待确认" to Ink
        "running" -> "执行中" to Ink
        "success" -> "成功" to SuccessColor
        "failed" -> "失败" to DangerColor
        "denied" -> "已拒绝" to Ink
        "off" -> "未发送" to Dim
        else -> rec.status to Dim
    }
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp).clip(R)
            .background(Panel).border(1.dp, Hairline, R)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = minTouchDp()).clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
            Text(
                prefix + " │ " + when (rec.name) { "deepseek_web_search" -> "联网搜索"; "deepseek_read_url" -> "阅读链接"; else -> rec.name },
                style = TextStyle(fontSize = 10.sp, color = Ink),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(statusText, style = MetaStyle.copy(color = statusColor))
            Spacer(Modifier.width(3.dp))
            Text(if (open) "▾" else "▸", fontSize = 9.sp, color = Dim)
        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(tween(if (motion.enabled) 180 else 0, easing = MechEasing)) +
                fadeIn(tween(if (motion.enabled) 250 else 0, easing = MechEasing)),
            exit = shrinkVertically(tween(if (motion.enabled) 140 else 0, easing = MechEasing)) +
                fadeOut(tween(if (motion.enabled) 100 else 0, easing = MechEasing)),
        ) {
            Column {
                Spacer(Modifier.height(3.dp))
                Text(
                    (if (rec.risk == "read") "只读" else rec.risk) + if (rec.durationMs > 0) " │ " + rec.durationMs + "ms" else "",
                    style = MetaStyle,
                )
                Spacer(Modifier.height(2.dp))
                Text("参数", style = MetaStyle)
                SelectionContainer {
                    Text(rec.arguments.ifBlank { "{}" }, fontSize = 10.sp, lineHeight = 14.sp, color = Ink,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                }
                if (rec.result.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text("结果", style = MetaStyle)
                    SelectionContainer {
                        Text(rec.result.take(4000), fontSize = 10.sp, lineHeight = 14.sp, color = Ink,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
internal fun StreamingBubble(
    stream: StreamUiState,
    busy: Boolean,
    showThinking: Boolean,
    thinkDefault: Boolean,
    compact: Boolean,
    densityCompact: Boolean = false,
    toolCalls: List<ToolCallRecord> = emptyList(),
) {
    val content = stream.content
    val reasoning = stream.reasoning
    if (content.isBlank() && reasoning.isBlank() && toolCalls.isEmpty()) {
        if (busy) {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).background(Signal))
                Spacer(Modifier.size(8.dp))
                Text("正在思考…", style = LabelStyle.copy(color = Ink))
            }
        }
        return
    }
    val liveEvents = ArrayList<ProcessEvent>()
    if (reasoning.isNotBlank()) liveEvents.add(ProcessEvent("live-think", "thinking", 0, text = reasoning))
    toolCalls.forEach { rec ->
        val search = rec.name == "deepseek_web_search" || rec.name == "deepseek_read_url"
        liveEvents.add(ProcessEvent("live-" + rec.id, if (search) "search" else "tool", 0, call = rec))
    }
    Bubble(
        Msg("assistant", content, reasoning, toolCalls = toolCalls, events = liveEvents),
        onSpeak = null,
        plain = true,
        showThinking = showThinking,
        thinkDefault = thinkDefault,
        showAssistantTime = false,
        compact = compact,
        densityCompact = densityCompact,
    )
}

/** 用一次测量代替 BoxWithConstraints，避免每条消息都建立一套子组合。 */
private fun Modifier.fractionMaxWidth(fraction: Float): Modifier = layout { measurable, constraints ->
    val maxW = (constraints.maxWidth * fraction).roundToInt().coerceAtLeast(0)
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = maxW))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

@Composable
internal fun Bubble(
    m: Msg,
    onSpeak: (() -> Unit)?,
    plain: Boolean = false,
    showThinking: Boolean = true,
    thinkDefault: Boolean = false,
    showAssistantTime: Boolean = true,
    moreMenu: (@Composable (dismiss: () -> Unit) -> Unit)? = null,
    compact: Boolean = false,
    densityCompact: Boolean = false,
) {
    val clip = LocalClipboardManager.current
    val ctx = LocalContext.current
    val motion = LocalMotion.current
    // 错误提示按纯文本 + 限行渲染，避免一屏原始 JSON 把界面撑爆
    val isErr = m.role == "assistant" && (m.content.startsWith("出错了") || m.content.startsWith("认证失败") ||
        m.content.startsWith("额度不足") || m.content.startsWith("请求被拒绝"))
    var thinkOpen by remember(m.id, thinkDefault) { mutableStateOf(thinkDefault) }
    var menuOpen by remember(m.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val padH = if (compact) 9.dp else 12.dp
    val padV = if (densityCompact) 5.dp else if (compact) 7.dp else 9.dp
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.role == "user") Arrangement.End else Arrangement.Start) {
        Column(
            Modifier.then(if (m.role == "user") Modifier.fractionMaxWidth(0.86f) else Modifier.fillMaxWidth()),
                horizontalAlignment = if (m.role == "user") Alignment.End else Alignment.Start,
            ) {
                if (m.role == "user") {
                    Column(
                        Modifier.background(Ink, R).padding(horizontal = padH, vertical = padV),
                        horizontalAlignment = Alignment.End,
                    ) {
                        if (m.content.isNotBlank()) {
                            SelectionContainer {
                                Text(m.content, style = BodyStyle.copy(color = Paper))
                            }
                        }
                        AttachmentList(m.attachments)
                    }
                } else {
                    Column(
                        Modifier.fillMaxWidth().background(Panel, R).border(1.dp, Rule, R).padding(
                            horizontal = if (compact) 8.dp else 10.dp,
                            vertical = if (densityCompact) 4.dp else 7.dp,
                        ),
                    ) {
                        val process = m.reasoning.trim()
                        val thinking = m.content.isBlank() && process.isNotBlank()
                        if (m.events.isNotEmpty() && !isErr) {
                            ProcessTimeline(m.events, compact, showThinking, thinkDefault)
                            Spacer(Modifier.height(5.dp))
                        } else if (showThinking && process.isNotBlank() && !isErr) {
                            // 气泡里的浅色块：思考 / 工具调用 都记录在 reasoning 里
                            Column(
                                Modifier.fillMaxWidth().clip(R)
                                    .background(Card)
                                    .border(1.dp, Hairline, R)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                            ) {
                                val thinkSource = remember { MutableInteractionSource() }
                                val thinkPress = rememberEfPress(thinkSource)
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = minTouchDp()).clip(CutSmall)
                                        .drawBehind { efPressSweep(Color.Transparent, Signal, thinkPress) }
                                        .efPressGraphics(thinkSource)
                                        .clickable(interactionSource = thinkSource, indication = null) { thinkOpen = !thinkOpen },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    EfEyebrow("// THINKING", style = EyebrowStyle.copy(fontSize = 9.sp, color = if (thinkPress.pressed) OnSignal else EyebrowStyle.color), modifier = Modifier.weight(1f))
                                    Text("思考过程", style = MetaStyle.copy(fontSize = 10.sp, color = if (thinkPress.pressed) OnSignal else Dim), modifier = Modifier.padding(end = 4.dp))
                                    Text(if (thinkOpen) "▾" else "▸", fontSize = 11.sp, color = if (thinkPress.pressed) OnSignal else Dim)
                                }
                                AnimatedVisibility(
                                    visible = thinkOpen,
                                    enter = expandVertically(tween(if (motion.enabled) 180 else 0, easing = MechEasing)) +
                                        fadeIn(tween(if (motion.enabled) 250 else 0, easing = MechEasing)),
                                    exit = shrinkVertically(tween(if (motion.enabled) 140 else 0, easing = MechEasing)) +
                                        fadeOut(tween(if (motion.enabled) 100 else 0, easing = MechEasing)),
                                ) {
                                    Column {
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            process, fontSize = 11.sp, lineHeight = 16.sp, color = Ink,
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                        }
                        if (m.events.isEmpty() && m.toolCalls.isNotEmpty()) {
                            ToolCallCards(m.toolCalls, compact)
                            Spacer(Modifier.height(5.dp))
                        }
                        if (m.content.isNotBlank()) {
                            if (isErr) {
                                SelectionContainer {
                                    Text(m.content, color = Ink, fontSize = 13.sp, lineHeight = 19.sp, maxLines = 8, overflow = TextOverflow.Ellipsis)
                                }
                            } else if (plain) {
                                SelectionContainer { StreamingMdText(m.content, 14f, 22f) }
                            } else {
                                MdText(m.content, 14f, 22f)
                            }
                        }
                        AttachmentList(m.attachments)
                        val showTime = showAssistantTime && m.time > 0 && !isErr
                        if (onSpeak != null || showTime || moreMenu != null) {
                            Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (onSpeak != null && m.content.isNotBlank()) {
                                    IconBtn(icon = { IconSpeaker(it) }, contentDescription = "朗读回答") { onSpeak() }
                                    IconBtn(icon = { IconCopy(it) }, contentDescription = "复制回答") {
                                        clip.setText(AnnotatedString(m.content))
                                        Toast.makeText(ctx, "已复制", Toast.LENGTH_SHORT).show()
                                    }
                                    IconBtn(icon = { IconShare(it) }, contentDescription = "分享回答") {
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
                                if (!compact) {
                                    if (isErr) {
                                        Box(Modifier.size(6.dp).background(DangerColor))
                                        Spacer(Modifier.width(3.dp))
                                        Text("出错", style = MetaStyle.copy(color = Ink))
                                        Spacer(Modifier.width(4.dp))
                                    } else if (m.usage != null) {
                                        Box(Modifier.size(6.dp).background(SuccessColor))
                                        Spacer(Modifier.width(3.dp))
                                        Text("完成", style = MetaStyle.copy(color = Ink))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    if (showTime) Text(SimpleDateFormat("HH:mm", Locale.US).format(Date(m.time)), style = MetaStyle)
                                }
                                if (moreMenu != null) {
                                    Box {
                                        IconBtn(icon = { IconMore(it) }, contentDescription = "更多操作") {
                                            scope.launch {
                                                if (motion.enabled) delay(180)
                                                menuOpen = true
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = menuOpen,
                                            onDismissRequest = { menuOpen = false },
                                            containerColor = Panel,
                                            tonalElevation = 0.dp,
                                            shadowElevation = 0.dp,
                                            shape = CutSmall,
                                        ) {
                                            moreMenu?.invoke { menuOpen = false }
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
internal fun InputBar(
    input: String, onChange: (String) -> Unit, focus: FocusRequester,
    keyboard: androidx.compose.ui.platform.SoftwareKeyboardController?,
    busy: Boolean,
    hasAttachments: Boolean = false,
    showThink: Boolean = true,
    thinkOn: Boolean = false, thinkLabel: String = "思考", onToggleThink: () -> Unit = {},
    searchOn: Boolean = false, onToggleSearch: () -> Unit = {},
    onPickCamera: () -> Unit = {},
    onPickGallery: () -> Unit = {},
    onPickFile: () -> Unit = {},
    onSend: () -> Unit, onStop: () -> Unit,
    compact: Boolean = false, sideInset: Dp = 0.dp,
) {
    val motion = LocalMotion.current
    var showAttach by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val focusBorder by animateColorAsState(if (focused) Trace else Hairline, tween(if (motion.enabled) 160 else 0, easing = MechEasing), label = "inputFocus")
    val touch = minTouchDp()
    val buttonSize = touch
    Column(
        Modifier.fillMaxWidth().testTag(Tags.INPUT_BAR)
            .padding(
                start = (if (compact) 3.dp else 10.dp) + sideInset,
                end = (if (compact) 3.dp else 10.dp) + sideInset,
                top = if (compact) 1.dp else 4.dp, bottom = if (compact) 1.dp else 4.dp,
            ),
    ) {
        AnimatedVisibility(
            visible = showAttach,
            enter = if (motion.enabled) expandVertically(tween(360, easing = MechEasing)) + fadeIn(tween(240, easing = MechEasing))
            else expandVertically(tween(0)) + fadeIn(tween(0)),
            exit = if (motion.enabled) shrinkVertically(tween(240, easing = MechEasing)) + fadeOut(tween(160, easing = MechEasing))
            else shrinkVertically(tween(0)) + fadeOut(tween(0)),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(bottom = 4.dp).clip(CutSmall)
                    .background(Panel).border(1.dp, Rule, CutSmall),
            ) {
                EfEyebrow(
                    "// ATTACH",
                    style = EyebrowStyle.copy(fontSize = 8.sp, lineHeight = 10.sp, letterSpacing = 1.2.sp),
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 2.dp),
                )
                val cellH = minTouchDp()
                Row(Modifier.fillMaxWidth()) {
                    AttachTile("拍照", Modifier.weight(1f), { IconCamera(it) }) { showAttach = false; onPickCamera() }
                    Box(Modifier.width(1.dp).height(cellH).background(Rule))
                    AttachTile("相册", Modifier.weight(1f), { IconGallery(it) }) { showAttach = false; onPickGallery() }
                    Box(Modifier.width(1.dp).height(cellH).background(Rule))
                    AttachTile("文件", Modifier.weight(1f), { IconAttach(it) }) { showAttach = false; onPickFile() }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(R).background(Panel)
                .border(1.dp, focusBorder, R),
        ) {
            if (!compact) {
                Row(
                    Modifier.fillMaxWidth().padding(
                        start = 8.dp, end = 8.dp, top = 4.dp, bottom = 2.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(4.dp).background(Signal))
                    Spacer(Modifier.width(4.dp))
                    EfEyebrow(
                        "// MESSAGE",
                        style = EyebrowStyle.copy(fontSize = 9.sp, lineHeight = 12.sp, letterSpacing = 1.2.sp),
                    )
                    Spacer(Modifier.weight(1f))
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Rule))
            }
            Column(
                Modifier.fillMaxWidth().padding(
                    horizontal = if (compact) 4.dp else 8.dp,
                    vertical = if (compact) 1.dp else 5.dp,
                ),
            ) {
            BasicTextField(
                value = input, onValueChange = onChange,
                modifier = Modifier.fillMaxWidth().heightIn(min = if (compact) 32.dp else touch)
                    .onFocusChanged { focused = it.isFocused }
                    .efTapToFocus(focus).testTag(Tags.INPUT),
                textStyle = LocalTextStyle.current.copy(fontSize = if (compact) 11.sp else 13.sp, lineHeight = if (compact) 14.sp else 16.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                maxLines = 2,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend(); keyboard?.hide() }),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = if (compact) 1.dp else 3.dp), contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) {
                            Text("发消息", fontSize = if (compact) 10.sp else 12.sp, lineHeight = if (compact) 12.sp else 16.sp, color = Dim,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        inner()
                    }
                },
            )
            Spacer(Modifier.height(if (compact) 1.dp else 2.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (showThink) FeaturePill(thinkLabel, thinkOn, compact = compact) { onToggleThink() }
                    FeaturePill("联网搜索", searchOn, compact = compact) { onToggleSearch() }
                }
                Spacer(Modifier.width(4.dp))
                CircleIconButton(
                    modifier = Modifier.size(buttonSize).testTag(Tags.ATTACH),
                    background = Chip,
                    onClick = { showAttach = !showAttach },
                    contentDescription = "添加附件",
                ) { lit -> IconComposerPlus(if (lit) OnSignal else Blue) }
                AnimatedVisibility(
                    visible = busy || input.isNotBlank() || hasAttachments,
                    enter = fadeIn(tween(if (motion.enabled) 140 else 0, easing = SnapEasing)) +
                        slideInHorizontally(tween(if (motion.enabled) 180 else 0, easing = SnapEasing)) { it / 2 },
                    exit = fadeOut(tween(if (motion.enabled) 250 else 0, easing = MechEasing)) +
                        slideOutHorizontally(tween(if (motion.enabled) 140 else 0, easing = MechEasing)) { it / 2 },
                ) {
                    if (busy) {
                        CircleIconButton(Modifier.size(buttonSize), background = Signal, onClick = onStop, contentDescription = "停止生成") {
                            Text("■", fontSize = if (compact) 11.sp else 13.sp, color = OnSignal)
                        }
                    } else {
                        CircleIconButton(Modifier.size(buttonSize), background = Signal, onClick = onSend, contentDescription = "发送") {
                            Text("↑", fontSize = 15.sp, color = OnSignal)
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun FeaturePill(label: String, active: Boolean, compact: Boolean = false, onClick: () -> Unit) {
    val motion = LocalMotion.current
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    val bg by animateColorAsState(
        if (active) Signal else Chip,
        tween(if (motion.enabled) 280 else 0, easing = MechEasing),
        label = "pillBg",
    )
    val fg by animateColorAsState(
        if (active) OnSignal else Ink,
        tween(if (motion.enabled) 280 else 0, easing = MechEasing),
        label = "pillFg",
    )
    Row(
        Modifier.heightIn(min = touch).clip(CutSmall)
            .drawBehind { efPressSweep(bg, Signal, press) }
            .efPressGraphics(source)
            .clickable(interactionSource = source, indication = null, role = Role.Button) { onClick() }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = if (compact) 9.sp else 11.sp, lineHeight = if (compact) 12.sp else 15.sp, color = if (active || press.pressed) OnSignal else fg, maxLines = 1, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CircleIconButton(
    modifier: Modifier = Modifier,
    background: Color,
    onClick: () -> Unit,
    contentDescription: String? = null,
    content: @Composable (pressed: Boolean) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    val fill = if (background == Signal) Ink.copy(alpha = 0.12f) else Signal
    Box(
        modifier = modifier.clip(CutSmall)
            .drawBehind { efPressSweep(background, fill, press) }
            .efPressGraphics(source)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
            .clickable(interactionSource = source, indication = null, role = Role.Button) { onClick() },
        contentAlignment = Alignment.Center,
    ) { content(press.pressed) }
}

@Composable
private fun AttachTile(label: String, modifier: Modifier, icon: @Composable (Color) -> Unit, onClick: () -> Unit) {
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    Column(
        modifier.heightIn(min = touch).clip(CutSmall)
            .drawBehind { efPressSweep(Color.Transparent, Signal, press) }
            .efPressGraphics(source)
            .clickable(interactionSource = source, indication = null, role = Role.Button) { onClick() }
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val fg = if (press.pressed) OnSignal else Ink
        icon(fg)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, lineHeight = 13.sp, color = fg, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun IconCamera(c: Color = Ink) = Canvas(Modifier.size(15.dp)) {
    val w = size.width
    val st = 1.4.dp.toPx()
    drawRoundRect(c, Offset(w * 0.12f, w * 0.28f), Size(w * 0.76f, w * 0.52f),
        CornerRadius(w * 0.12f), style = Stroke(st))
    drawRoundRect(c, Offset(w * 0.34f, w * 0.16f), Size(w * 0.32f, w * 0.16f),
        CornerRadius(w * 0.06f), style = Stroke(st))
    drawCircle(c, w * 0.15f, Offset(w * 0.5f, w * 0.54f), style = Stroke(st))
}

@Composable
private fun IconGallery(c: Color = Ink) = Canvas(Modifier.size(15.dp)) {
    val w = size.width
    val st = 1.4.dp.toPx()
    drawRoundRect(c, Offset(w * 0.12f, w * 0.16f), Size(w * 0.76f, w * 0.68f),
        CornerRadius(w * 0.1f), style = Stroke(st))
    drawCircle(c, w * 0.07f, Offset(w * 0.34f, w * 0.38f))
    val path = Path().apply {
        moveTo(w * 0.2f, w * 0.74f)
        lineTo(w * 0.44f, w * 0.48f)
        lineTo(w * 0.58f, w * 0.64f)
        lineTo(w * 0.7f, w * 0.52f)
        lineTo(w * 0.84f, w * 0.74f)
    }
    drawPath(path, c, style = Stroke(st, cap = StrokeCap.Round))
}

@Composable
private fun IconComposerPlus(c: Color = Blue) = Canvas(Modifier.size(15.dp)) {
    val w = size.width
    val st = 1.8.dp.toPx()
    drawLine(c, Offset(w * 0.2f, w * 0.5f), Offset(w * 0.8f, w * 0.5f), st, StrokeCap.Round)
    drawLine(c, Offset(w * 0.5f, w * 0.2f), Offset(w * 0.5f, w * 0.8f), st, StrokeCap.Round)
}

@Composable
private fun IconMic() = Canvas(Modifier.size(14.dp)) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        Blue, Offset(w * 0.37f, h * 0.08f), Size(w * 0.26f, h * 0.46f),
        CornerRadius(w * 0.13f), style = Stroke(1.6.dp.toPx()),
    )
    drawArc(Blue, 0f, 180f, false, Offset(w * 0.23f, h * 0.28f), Size(w * 0.54f, h * 0.44f),
        style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))
    drawLine(Blue, Offset(w * 0.5f, h * 0.72f), Offset(w * 0.5f, h * 0.88f), 1.6.dp.toPx(), StrokeCap.Round)
}

@Composable
private fun IconChevronDown() = Canvas(Modifier.size(11.dp)) {
    val w = size.width
    val st = 1.6.dp.toPx()
    drawLine(Dim, Offset(w * 0.2f, w * 0.36f), Offset(w * 0.5f, w * 0.66f), st, StrokeCap.Round)
    drawLine(Dim, Offset(w * 0.5f, w * 0.66f), Offset(w * 0.8f, w * 0.36f), st, StrokeCap.Round)
}

/** 对话空状态用的蓝色鲸鱼标记。 */
@Composable
private fun WhaleMark(modifier: Modifier) = Canvas(modifier) {
    val w = size.width
    val h = size.height
    val body = Path().apply {
        moveTo(w * 0.10f, h * 0.56f)
        cubicTo(w * 0.16f, h * 0.30f, w * 0.52f, h * 0.22f, w * 0.70f, h * 0.42f)
        cubicTo(w * 0.79f, h * 0.53f, w * 0.75f, h * 0.70f, w * 0.52f, h * 0.76f)
        cubicTo(w * 0.34f, h * 0.81f, w * 0.16f, h * 0.72f, w * 0.10f, h * 0.56f)
        close()
    }
    drawPath(body, Blue)
    val tail = Path().apply {
        moveTo(w * 0.68f, h * 0.50f)
        quadraticBezierTo(w * 0.84f, h * 0.36f, w * 0.90f, h * 0.22f)
        quadraticBezierTo(w * 0.82f, h * 0.48f, w * 0.74f, h * 0.57f)
        close()
    }
    drawPath(tail, Blue)
    drawCircle(Color.White, w * 0.028f, Offset(w * 0.36f, h * 0.50f))
    val wave = Path().apply {
        moveTo(w * 0.18f, h * 0.86f)
        quadraticBezierTo(w * 0.30f, h * 0.80f, w * 0.42f, h * 0.86f)
        quadraticBezierTo(w * 0.54f, h * 0.92f, w * 0.66f, h * 0.86f)
    }
    drawPath(wave, Blue.copy(alpha = 0.55f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
}

@Composable
internal fun IconAttach(c: Color = Dim) = Canvas(Modifier.size(17.dp)) {
    val w = size.width
    val st = 1.6.dp.toPx()
    drawRoundRect(
        c,
        Offset(w * 0.3f, w * 0.12f),
        Size(w * 0.4f, w * 0.72f),
        CornerRadius(w * 0.2f),
        style = Stroke(st),
    )
    drawRoundRect(
        c,
        Offset(w * 0.42f, w * 0.28f),
        Size(w * 0.16f, w * 0.4f),
        CornerRadius(w * 0.08f),
        style = Stroke(st),
    )
}
