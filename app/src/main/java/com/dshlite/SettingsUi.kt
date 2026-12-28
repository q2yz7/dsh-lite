package com.dshlite

import com.dshlite.ui.efPressSweep
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.dshlite.ui.efTapToFocus
import com.dshlite.ui.rememberEfPress
import com.dshlite.ui.rememberEfRowPress
import android.app.Activity
import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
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
import com.dshlite.ui.efHatch
import com.dshlite.ui.Trace
import com.dshlite.ui.CommandBarRaised
import com.dshlite.ui.CommandBarText
import com.dshlite.ui.CommandBar
import com.dshlite.ui.NumStyle
import com.dshlite.ui.EfReveal
import com.dshlite.ui.EaseEasing
import com.dshlite.ui.EfTriStrip
import com.dshlite.ui.EfScrambleNumber
import com.dshlite.ui.EfScrambleText
import com.dshlite.ui.CutSheet
import com.dshlite.ui.Scrim
import com.dshlite.ui.Panel
import com.dshlite.ui.Rule
import com.dshlite.ui.Chip
import com.dshlite.ui.SnapEasing
import com.dshlite.ui.MechEasing
import com.dshlite.ui.Paper
import com.dshlite.ui.OnSignal
import com.dshlite.ui.Signal
import com.dshlite.ui.EyebrowStyle
import com.dshlite.ui.saira
import com.dshlite.ui.CutPanel
import com.dshlite.ui.CutButton
import com.dshlite.ui.CutSmall
import com.dshlite.ui.EfButton
import com.dshlite.ui.EfSwitch
import com.dshlite.ui.MdText
import com.dshlite.ui.StreamingMdText
import com.dshlite.ui.AttachmentStrip
import com.dshlite.ui.AttachmentList
import com.dshlite.ui.WarnColor
import com.dshlite.ui.DisplayStyle
import com.dshlite.ui.Hairline
import com.dshlite.ui.StatusTitleStyle
import com.dshlite.ui.Ink
import com.dshlite.ui.Dim
import com.dshlite.ui.Blue
import com.dshlite.ui.BlueLight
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
import com.dshlite.ui.minTouchDp
import com.dshlite.ui.minTouchHeight
import com.dshlite.ui.EfPanel
import com.dshlite.ui.efPressGraphics
import com.dshlite.ui.efDriveReveal
import com.dshlite.ui.EfSectionTitle
import com.dshlite.ui.EfTextField
import com.dshlite.ui.EfNotice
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

@Composable
internal fun Tip(title: String, sub: String) {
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
internal fun SetupFlow(prefs: Prefs, onDone: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    val motion = LocalMotion.current
    val enter = if (motion.enabled) fadeIn(tween(280, easing = MechEasing)) else fadeIn(tween(0))
    val enter2 = if (motion.enabled) {
        fadeIn(tween(280, easing = MechEasing)) + slideInVertically(tween(280, easing = MechEasing)) { it / 3 }
    } else fadeIn(tween(0))
    val exit = if (motion.enabled) fadeOut() else fadeOut(tween(80))
    AnimatedVisibility(visible = page == 0, enter = enter, exit = exit) {
        WelcomeScreen(onNext = { page = 1 })
    }
    AnimatedVisibility(visible = page == 1, enter = enter2, exit = exit) {
        SetupScreen(prefs = prefs, showSkip = true, onBack = { page = 0 }, onDone = onDone, onSkip = onDone, onReplayGuide = { page = 0 })
    }
}

@Composable
internal fun WelcomeScreen(onNext: () -> Unit) {
    val env = LocalEnv.current
    val motion = LocalMotion.current
    val outline = with(LocalDensity.current) { (if (env.compact) 1.2.dp else 1.8.dp).toPx() }
    var entered by remember { mutableStateOf(false) }
    var secondLine by remember { mutableStateOf(false) }
    var taglineShown by remember { mutableStateOf(false) }
    var tipsShown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
        if (motion.enabled) delay(140)
        secondLine = true
        if (motion.enabled) delay(280)
        taglineShown = true
        if (motion.enabled) delay(140)
        tipsShown = true
    }
    val enterAlpha by animateFloatAsState(if (entered) 1f else 0f, tween(if (motion.enabled) 360 else 0, easing = SnapEasing), label = "welcomeAlpha")
    val enterOffset = with(LocalDensity.current) { 12.dp.toPx() }
    val enterY by animateFloatAsState(if (entered) 0f else enterOffset, tween(if (motion.enabled) 360 else 0, easing = SnapEasing), label = "welcomeY")
    val triSweep by animateFloatAsState(if (entered) 1f else 0f, tween(if (motion.enabled) 600 else 0, easing = EaseEasing), label = "triSweep")
    val markerSweep by animateFloatAsState(if (entered) 1f else 0f, tween(if (motion.enabled) 420 else 0, delayMillis = if (motion.enabled) 420 else 0, easing = MechEasing), label = "markerSweep")
    val wordOne by animateFloatAsState(if (entered) 1f else 0f, tween(if (motion.enabled) 620 else 0, easing = MechEasing), label = "welcomeWordOne")
    val wordTwo by animateFloatAsState(if (secondLine) 1f else 0f, tween(if (motion.enabled) 620 else 0, easing = MechEasing), label = "welcomeWordTwo")
    val taglineAlpha by animateFloatAsState(if (taglineShown) 1f else 0f, tween(if (motion.enabled) 360 else 0, easing = SnapEasing), label = "welcomeTaglineAlpha")
    val tipsAlpha by animateFloatAsState(if (tipsShown) 1f else 0f, tween(if (motion.enabled) 360 else 0, easing = SnapEasing), label = "welcomeTipsAlpha")
    val tipsShift by animateDpAsState(if (tipsShown) 0.dp else 10.dp, tween(if (motion.enabled) 360 else 0, easing = SnapEasing), label = "welcomeTipsShift")
    BoxWithConstraints(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = maxHeight)
                .graphicsLayer { alpha = enterAlpha; translationY = enterY }
                .padding(horizontal = if (env.compact) 14.dp else 22.dp, vertical = if (env.compact) 12.dp else 16.dp),
        ) {
            Spacer(Modifier.height(if (env.compact) 12.dp else 18.dp))
            Text("// WATCH AI", style = EyebrowStyle, modifier = Modifier.efDriveReveal(wordOne))
            Spacer(Modifier.height(6.dp))
            Text(
                "DSH", fontFamily = saira(800, 125f), color = Ink, fontWeight = FontWeight.Bold,
                fontSize = if (env.compact) 30.sp else 42.sp, lineHeight = if (env.compact) 32.sp else 46.sp,
                modifier = Modifier.efDriveReveal(wordOne),
            )
            Text(
                "LITE", fontFamily = saira(800, 125f), color = Ink, fontWeight = FontWeight.Bold,
                fontSize = if (env.compact) 30.sp else 42.sp, lineHeight = if (env.compact) 32.sp else 46.sp,
                style = TextStyle(
                    fontFamily = saira(800, 125f), fontSize = if (env.compact) 30.sp else 42.sp,
                    lineHeight = if (env.compact) 32.sp else 46.sp, fontWeight = FontWeight.Bold,
                    color = Ink, drawStyle = androidx.compose.ui.graphics.drawscope.Stroke(width = outline),
                ),
                modifier = Modifier.efDriveReveal(wordTwo),
            )
            Box(
                Modifier.width(76.dp).height(10.dp).graphicsLayer {
                    scaleX = wordTwo
                    transformOrigin = TransformOrigin(0f, 0.5f)
                }.efHatch(Ink.copy(alpha = 0.3f)),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "手腕上的 AI，一屏一件事",
                style = BodyStyle.copy(fontWeight = FontWeight.Bold, color = OnSignal),
                modifier = Modifier
                    .drawBehind {
                        val w = size.width * markerSweep
                        if (w > 0f) drawRect(Signal, size = androidx.compose.ui.geometry.Size(w, size.height))
                    }
                    .graphicsLayer {
                        alpha = taglineAlpha
                        translationY = (1f - taglineAlpha) * 8.dp.toPx()
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
            Spacer(Modifier.height(if (env.compact) 14.dp else 28.dp))
            Column(
                Modifier.fillMaxWidth().graphicsLayer {
                    alpha = tipsAlpha
                    translationY = tipsShift.toPx()
                },
            ) {
                Tip("点输入框", "用键盘打字")
                Spacer(Modifier.height(8.dp))
                Tip("在右半屏从左往右滑", "或点右上角 ≡ 打开功能面板")
                Spacer(Modifier.height(if (env.compact) 18.dp else 34.dp))
                EfButton("开始设置", onClick = onNext, primary = true, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
internal fun SetupScreen(prefs: Prefs, showSkip: Boolean, onBack: () -> Unit, onDone: () -> Unit, onSkip: () -> Unit, onReplayGuide: () -> Unit) {
    BackHandler { onBack() }
    PageScaffold(
        title = "连接模型",
        onBack = onBack,
        actions = {
            if (showSkip) EfButton("跳过", onClick = onSkip)
        },
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            EfEyebrow("// CONNECTION", style = EyebrowStyle)
            Spacer(Modifier.height(10.dp))
            ModelFields(prefs, onSaved = onDone, showSaveButton = true)
            Spacer(Modifier.height(12.dp))
            Text("也可以用 DeepSeek 官方接口，填 Key 即可", style = SmallStyle)
        }
    }
}

/** 切角筛选块：浅灰底，当前项黄底墨字。 */
@Composable
internal fun FilterChipRow(options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    val touch = minTouchDp()
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (id, label) ->
            val sel = selected == id
            val motion = LocalMotion.current
            val source = remember(id) { MutableInteractionSource() }
            val press = rememberEfPress(source)
            val bg by animateColorAsState(
                if (sel) Signal else Chip,
                tween(if (motion.enabled) 280 else 0, easing = MechEasing),
                label = "chipBg",
            )
            val fg by animateColorAsState(
                if (sel) OnSignal else Ink,
                tween(if (motion.enabled) 280 else 0, easing = MechEasing),
                label = "chipFg",
            )
            Box(
                Modifier.widthIn(min = touch).heightIn(min = touch).clip(CutSmall)
                    .drawBehind { efPressSweep(bg, Signal, press) }
                    .efPressGraphics(source)
                    .semantics { this.selected = sel }
                    .clickable(interactionSource = source, indication = null, role = Role.Tab) { onPick(id) }.padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, style = TextStyle(fontSize = 11.sp, color = if (sel || press.pressed) OnSignal else fg), maxLines = 1) }
        }
    }
}

/** 供应商预设：横向可滚动的切角筛选块。 */
@Composable
internal fun ProviderRow(selected: String, onPick: (String) -> Unit) {
    FilterChipRow(
        listOf(
            "deepseek" to "DeepSeek",
            "openai" to "OpenAI",
            "gemini" to "Gemini",
            "custom" to "自定义",
        ),
        selected,
        onPick,
    )
}

@Composable
internal fun ModelFields(prefs: Prefs, onSaved: () -> Unit = {}, showSaveButton: Boolean = false) {
    val ctx = LocalContext.current
    val touch = minTouchDp()
    val motion = LocalMotion.current
    var base by remember { mutableStateOf(prefs.baseUrl) }
    var key by remember { mutableStateOf(prefs.apiKey) }
    var model by remember { mutableStateOf(prefs.model) }
    var provider by remember { mutableStateOf(prefs.provider) }
    var models by remember { mutableStateOf(listOf<String>()) }
    var loading by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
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
        Logx.log("model", "provider=" + provider + " model=" + effectiveModel + " base=" + effectiveBase)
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

    val previewModel = when {
        model.trim().isNotEmpty() && !(isDeepSeek && model.trim() in retired) -> model.trim()
        isDeepSeek -> "deepseek-flash"
        else -> prefs.effectiveModel()
    }
    val providerLabel = when (provider) {
        "deepseek" -> "DeepSeek"
        "openai" -> "OpenAI"
        "gemini" -> "Gemini"
        else -> "自定义"
    }
    Column(Modifier.fillMaxWidth()) {
        EfPanel {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    EfEyebrow("// CURRENT", style = EyebrowStyle.copy(fontSize = 9.sp))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        previewModel,
                        style = TextStyle(
                            fontFamily = saira(700, 112f), fontSize = 22.sp, lineHeight = 26.sp,
                            color = Ink, fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        providerLabel + " │ " + base.ifBlank { "—" },
                        style = MetaStyle, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "搜索 " + when {
                            !isDeepSeek -> "不支持"
                            prefs.webSearch -> "开"
                            else -> "关"
                        } + " │ 思考 " + thinkLevelLabel(prefs.thinkLevel) + " │ 工具 " + ToolAccess.mountedTools(prefs).size,
                        style = MetaStyle, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                MiniAction("恢复默认", Dim) { model = if (provider == "deepseek") "deepseek-flash" else "" }
            }
        }
        Spacer(Modifier.height(14.dp))
        EfSectionTitle("// CONNECTION")
        Spacer(Modifier.height(8.dp))
        ProviderRow(provider) { id -> switchProvider(id) }
        Spacer(Modifier.height(10.dp))
        if (!isDeepSeek) {
            EfTextField(value = base, onValueChange = { base = it }, label = "接口地址")
            Spacer(Modifier.height(8.dp))
        }
        if (!accountMode) {
            EfTextField(value = key, onValueChange = { key = it }, label = "接口密钥", secret = true)
            Spacer(Modifier.height(8.dp))
        }
        if (isDeepSeek) {
            Text("官方模型", style = LabelStyle)
            Spacer(Modifier.height(4.dp))
            FilterChipRow(
                listOf("deepseek-flash" to "Flash", "deepseek-v4-pro" to "Pro"),
                model,
            ) { model = it }
            Spacer(Modifier.height(8.dp))
        }
        EfTextField(value = model, onValueChange = { model = it }, label = "模型名")
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MiniAction("粘贴密钥", Dim) {
                val t = clip.getText()?.text
                if (!t.isNullOrBlank()) { key = t.trim(); msg = "已粘贴密钥" } else msg = "剪贴板是空的"
            }
            MiniAction(if (loading) "读取中…" else "读取模型列表", Dim) {
                if (loading) return@MiniAction
                if (!isDeepSeek && key.isBlank()) { msg = "先填接口密钥"; return@MiniAction }
                if (isDeepSeek && key.isBlank() && prefs.dsToken.isBlank()) { msg = "先登录账号或填接口密钥"; return@MiniAction }
                loading = true; msg = ""
                scope.launch {
                    val res = runCatching { withContext(Dispatchers.IO) { ModelsApi.list(base, key) } }
                    loading = false
                    res.onSuccess { models = it; msg = if (it.isEmpty()) "没有返回模型" else "读到 " + it.size + " 个" }
                        .onFailure { msg = "读取失败：" + (it.message ?: "") }
                }
            }
            Spacer(Modifier.weight(1f))
            MiniAction(if (saving) "已保存" else "保存", Dim) {
                if (saving) return@MiniAction
                if (commit()) {
                    saving = true
                    scope.launch {
                        if (motion.enabled) delay(600)
                        if (showSaveButton) onSaved() else {
                            msg = "已保存"
                            delay(700)
                            saving = false
                        }
                    }
                }
            }
        }
        if (msg.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            EfNotice(msg)
        }
        if (models.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            EfSectionTitle("// MODELS")
            Spacer(Modifier.height(6.dp))
            Column {
                models.forEachIndexed { i, m ->
                    val selectedModel = m == model
                    val rowMotion = LocalMotion.current
                    val rowSource = remember(m) { MutableInteractionSource() }
                    val rowPressed = rememberPressLatch(rowSource)
                    val rowBar by animateFloatAsState(if (rowPressed) 1f else 0f, tween(if (rowMotion.enabled) 200 else 0, easing = SnapEasing), label = "modelRowBar")
                    val rowShift by animateDpAsState(if (rowPressed) 6.dp else 0.dp, tween(if (rowMotion.enabled) 250 else 0, easing = SnapEasing), label = "modelRowShift")
                    EfReveal(i) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = touch)
                            .drawBehind { if (rowBar > 0f) drawRect(Trace, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height * rowBar)) }
                            .graphicsLayer { translationX = rowShift.toPx() }
                            .semantics { this.selected = selectedModel }
                            .clickable(interactionSource = rowSource, indication = null, role = Role.Button) { model = m }
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.clip(CutSmall).background(if (selectedModel) Signal else Ink)
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Text(
                                String.format(Locale.US, "No.%02d", i + 1),
                                style = NumStyle.copy(color = if (selectedModel) OnSignal else Paper, fontSize = 10.sp),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            m, style = TextStyle(fontFamily = saira(600, 112f), fontSize = 13.sp, color = Ink),
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                        )
                    }
                    }
                    if (i != models.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                }
            }
        }

    }
}

/** 生成参数放在对话选项里；离开页面自动保存。 */
@Composable
private fun GenerationFields(prefs: Prefs) {
    var temp by remember { mutableStateOf(prefs.temperature) }
    var topP by remember { mutableStateOf(prefs.topP) }
    var maxTok by remember { mutableStateOf(prefs.maxTokens) }
    var think by remember { mutableStateOf(prefs.thinkLevel) }
    fun commit() {
        prefs.temperature = temp
        prefs.topP = topP
        prefs.maxTokens = maxTok
        prefs.thinkLevel = think
        Logx.log("chatopt", "temp=" + temp + " topP=" + topP + " maxTokens=" + maxTok + " think=" + think)
    }
    val latestCommit = rememberUpdatedState(newValue = { commit() })
    DisposableEffect(Unit) { onDispose { latestCommit.value() } }
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(14.dp))
        EfSectionTitle("// GENERATION")
        Spacer(Modifier.height(6.dp))
        Text("温度 " + String.format(java.util.Locale.US, "%.1f", temp), style = LabelStyle)
        LiteSlider(temp, 0f..1.5f) { temp = it }
        Spacer(Modifier.height(6.dp))
        Text("核采样 " + String.format(java.util.Locale.US, "%.2f", topP), style = LabelStyle)
        LiteSlider(topP, 0.1f..1f) { topP = it }
        Spacer(Modifier.height(6.dp))
        Text("最大回复长度 " + maxTok, style = LabelStyle)
        LiteSlider(maxTok.toFloat(), 512f..8192f) { maxTok = it.toInt() }
        if (prefs.provider == "deepseek") {
            Spacer(Modifier.height(6.dp))
            Text("思考强度 " + thinkLevelLabel(think), style = LabelStyle)
            SegRow(listOf("0" to "不思考", "1" to "低", "2" to "高", "3" to "最高"), think.coerceIn(0, 3).toString()) { think = it.toInt() }
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
internal fun SessionsScreen(prefs: Prefs, onOpen: (String) -> Unit, onNew: () -> Unit, onBack: () -> Unit, onDelete: (Session) -> Unit) {
    BackHandler { onBack() }
    val touch = minTouchDp()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var q by remember { mutableStateOf("") }
    var menuFor by remember { mutableStateOf<Session?>(null) }
    var renameFor by remember { mutableStateOf<Session?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteFor by remember { mutableStateOf<Session?>(null) }
    var confirmExportFor by remember { mutableStateOf<Session?>(null) }
    var exportPaths by remember { mutableStateOf<List<String>?>(null) }
    val clip = LocalClipboardManager.current

    val rev = Store.revision
    val all = Store.ordered()
    val list = if (q.isBlank()) all else all.filter { s ->
        s.title.contains(q, true) || s.messages.any { it.content.contains(q, true) }
    }

    menuFor?.let { s ->
        AppDialog(onDismiss = { menuFor = null }, title = s.title, text = "选择操作") { close, _ ->
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DialogOption("重命名", Blue) { close { renameFor = s; renameText = s.title; menuFor = null } }
                DialogOption(if (s.pinned) "取消置顶" else "置顶", Blue) { close { Store.togglePin(s.id); menuFor = null } }
                DialogOption("导出", Blue) {
                    close { menuFor = null; confirmExportFor = s }
                }
                DialogOption("删除", DangerColor) { close { deleteFor = s; menuFor = null } }
            }
        }
    }
    renameFor?.let { s ->
        AppDialog(onDismiss = { renameFor = null }, title = "重命名", text = "") { close, cancel ->
            Column {
                EfTextField(
                    value = renameText,
                    onValueChange = { renameText = it.take(20) },
                    label = "会话标题",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniAction("取消", Dim) { cancel() }
                    MiniAction("保存", Blue) { close { Store.rename(s.id, renameText.ifBlank { s.title }); renameFor = null } }
                }
            }
        }
    }
    deleteFor?.let { s ->
        AppDialog(onDismiss = { deleteFor = null }, title = "删除会话？", text = "「" + s.title + "」及其消息会被删除，不能恢复。") { close, cancel ->
            MiniAction("删除", DangerColor) { close { deleteFor = null; onDelete(s) } }
            MiniAction("取消", Dim) { cancel() }
        }
    }
    confirmExportFor?.let { s ->
        AppDialog(
            onDismiss = { confirmExportFor = null },
            title = "导出会话？",
            text = "「" + s.title + "」将导出 Markdown 和排障 JSON 到 Download/DSH-Lite/exports/，不包含 API Key。",
        ) { close, cancel ->
            MiniAction("取消", Dim) { cancel() }
            MiniAction("导出", Blue) {
                close {
                    confirmExportFor = null
                    scope.launch(Dispatchers.IO) {
                        val paths = runCatching { Exporter.saveAll(ctx, s, prefs.activeModel(), prefs) }.getOrNull() ?: emptyList()
                        withContext(Dispatchers.Main) { exportPaths = paths }
                    }
                }
            }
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
                clip.setText(androidx.compose.ui.text.AnnotatedString(paths.joinToString("\n")))
                Toast.makeText(ctx, "路径已复制", Toast.LENGTH_SHORT).show()
            }
            MiniAction("好", Blue) { close { exportPaths = null } }
        }
    }

    PageScaffold(
        title = "会话",
        onBack = onBack,
        meta = list.size.toString() + " 个",
        actions = {
            val newSource = remember { MutableInteractionSource() }
            val newPress = rememberEfPress(newSource)
            Box(
                Modifier.size(touch).clip(CutSmall)
                    .drawBehind { efPressSweep(Signal, Ink.copy(alpha = 0.12f), newPress) }
                    .efPressGraphics(newSource)
                    .semantics { contentDescription = "新对话" }
                    .clickable(interactionSource = newSource, indication = null, role = Role.Button) { onNew() }.testTag(Tags.NEW_SESSION),
                contentAlignment = Alignment.Center,
            ) { IconPlus() }
        },
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = touch).clip(R).background(Panel).border(1.dp, Hairline, R).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val searchRequester = remember { FocusRequester() }
            BasicTextField(
                value = q, onValueChange = { q = it }, singleLine = true,
                textStyle = TextStyle(color = Ink, fontSize = 13.sp),
                modifier = Modifier.weight(1f).heightIn(min = touch).efTapToFocus(searchRequester).testTag(Tags.SEARCH),
                decorationBox = { inner -> if (q.isBlank()) Text("搜索会话", fontSize = 13.sp, color = Dim); inner() },
            )
            if (q.isNotBlank()) {
                val clearSource = remember { MutableInteractionSource() }
                val clearPress = rememberEfPress(clearSource)
                Box(
                    Modifier.size(touch).clip(CutSmall)
                        .drawBehind { efPressSweep(Color.Transparent, Signal, clearPress) }
                        .efPressGraphics(clearSource)
                        .semantics { contentDescription = "清空搜索" }
                        .clickable(interactionSource = clearSource, indication = null, role = Role.Button) { q = "" },
                    contentAlignment = Alignment.Center,
                ) { Text("×", fontSize = 16.sp, color = if (clearPress.pressed) OnSignal else Dim) }
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(Modifier.fillMaxSize().testTag(Tags.SESSION_LIST), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (list.isEmpty()) {
                item { Text(if (q.isBlank()) "还没有会话" else "没有匹配的会话", fontSize = 12.sp, color = Dim, modifier = Modifier.padding(12.dp)) }
            }
            itemsIndexed(list, key = { _, s -> s.id }) { idx, s ->
                val selected = s.id == Store.currentId
                val motion = LocalMotion.current
                val source = remember(s.id) { MutableInteractionSource() }
                val pressed = rememberPressLatch(source)
                val pressBar by animateFloatAsState(
                    if (pressed) 1f else 0f,
                    tween(if (motion.enabled) 200 else 0, easing = SnapEasing),
                    label = "sessionBar",
                )
                val pressShift by animateDpAsState(
                    if (pressed) 6.dp else 0.dp,
                    tween(if (motion.enabled) 250 else 0, easing = SnapEasing),
                    label = "sessionShift",
                )
                val barColor = Trace
                val lastTime = s.messages.lastOrNull { it.time > 0L }?.time ?: 0L
                val date = if (lastTime > 0L) SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date(lastTime)) else "—"
                Row(
                    Modifier.fillMaxWidth().animateItem()
                        .heightIn(min = if (LocalEnv.current.compact) touch else maxOf(touch.value, 56f).dp)
                        .clip(CutSmall)
                        .background(if (selected) Signal else Chip)
                        .drawBehind {
                            if (!selected && pressBar > 0f) {
                                drawRect(barColor, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height * pressBar))
                            }
                        }
                        .graphicsLayer { translationX = pressShift.toPx() }
                        .clickable(interactionSource = source, indication = null, role = Role.Button) {
                            scope.launch { delay(180); onOpen(s.id) }
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.clip(CutSmall).background(if (selected) OnSignal else Ink)
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    ) {
                        Text(
                            String.format(Locale.US, "No.%02d", idx + 1),
                            style = NumStyle.copy(color = if (selected) Signal else Paper, fontSize = 10.sp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (s.pinned) {
                                val marker = Modifier.background(if (selected) OnSignal else Color.Transparent, CutSmall).padding(horizontal = 4.dp, vertical = 1.dp)
                                Text("置顶", style = MetaStyle.copy(color = if (selected) Signal else Ink), modifier = marker.padding(end = 5.dp))
                            }
                            Text(s.title, style = TextStyle(fontSize = 14.sp, color = if (selected) OnSignal else Ink, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, lineHeight = 18.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(
                            date + " │ " + s.messages.size + " 条消息",
                            style = MetaStyle.copy(color = if (selected) OnSignal.copy(alpha = 0.72f) else Dim),
                        )
                    }
                    if (selected) {
                        Text(
                            "当前",
                            style = MetaStyle.copy(color = Signal, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.background(OnSignal, CutSmall).padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    val menuSource = remember { MutableInteractionSource() }
                    val menuPress = rememberEfPress(menuSource)
                    Box(
                        Modifier.size(touch).clip(CutSmall)
                            .drawBehind { efPressSweep(Color.Transparent, Signal, menuPress) }
                            .efPressGraphics(menuSource)
                            .semantics { contentDescription = "会话操作" }
                            .clickable(interactionSource = menuSource, indication = null, role = Role.Button) { menuFor = s },
                        contentAlignment = Alignment.Center,
                    ) { IconMore(if (menuPress.pressed) OnSignal else Dim) }
                }
            }
        }
    }
}

/** 20dp 线性图标：不用字符当图标，换字体也不会歪。 */
@Composable
internal fun IconBack(c: Color = Ink) = Canvas(Modifier.size(20.dp)) {
    val w = size.width; val st = 1.6.dp.toPx()
    drawLine(c, Offset(w * 0.62f, w * 0.22f), Offset(w * 0.36f, w * 0.5f), st, StrokeCap.Round)
    drawLine(c, Offset(w * 0.36f, w * 0.5f), Offset(w * 0.62f, w * 0.78f), st, StrokeCap.Round)
}

@Composable
internal fun IconMenu() = Canvas(Modifier.size(20.dp)) {
    val w = size.width; val st = 1.6.dp.toPx()
    listOf(0.3f, 0.5f, 0.7f).forEach { y ->
        drawLine(Ink, Offset(w * 0.18f, w * y), Offset(w * 0.82f, w * y), st, StrokeCap.Round)
    }
}

@Composable
internal fun IconDown(c: Color = Blue) = Canvas(Modifier.size(16.dp)) {
    val w = size.width; val st = 1.8.dp.toPx()
    drawLine(c, Offset(w * 0.25f, w * 0.38f), Offset(w * 0.5f, w * 0.66f), st, StrokeCap.Round)
    drawLine(c, Offset(w * 0.5f, w * 0.66f), Offset(w * 0.75f, w * 0.38f), st, StrokeCap.Round)
}

@Composable
internal fun IconPlus(c: Color = OnSignal) = Canvas(Modifier.size(18.dp)) {
    val w = size.width; val st = 1.6.dp.toPx()
    drawLine(c, Offset(w * 0.2f, w * 0.5f), Offset(w * 0.8f, w * 0.5f), st, StrokeCap.Round)
    drawLine(c, Offset(w * 0.5f, w * 0.2f), Offset(w * 0.5f, w * 0.8f), st, StrokeCap.Round)
}

@Composable
internal fun PageScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    meta: String? = null,
    body: @Composable ColumnScope.() -> Unit,
) {
    val env = LocalEnv.current
    val touch = minTouchDp()
    val motion = LocalMotion.current
    var titleShown by remember(title) { mutableStateOf(false) }
    LaunchedEffect(title) { titleShown = true }
    val titleAlpha by animateFloatAsState(
        if (titleShown) 1f else 0f,
        tween(if (motion.enabled) 620 else 0, easing = MechEasing),
        label = "pageTitleAlpha",
    )
    val titleShift by animateDpAsState(
        if (titleShown) 0.dp else 8.dp,
        tween(if (motion.enabled) 360 else 0, easing = SnapEasing),
        label = "pageTitleShift",
    )
    val backSource = remember { MutableInteractionSource() }
    val backPress = rememberEfPress(backSource)
    val inset = roundInset(env, 34f)
    val eyebrow = when (title) {
        "设置" -> "SETTINGS"; "模型与接口" -> "MODEL"; "对话选项" -> "CONVERSATION"
        "语音" -> "VOICE"; "显示" -> "DISPLAY"; "DeepSeek 账号" -> "ACCOUNT"
        "可用工具" -> "TOOLS"; "高级工具与调试" -> "ADVANCED"; "性能" -> "PERFORMANCE"
        "用量" -> "USAGE"; "记忆" -> "MEMORY"; "关于" -> "ABOUT"; "会话" -> "SESSIONS"
        else -> null
    }
    Column(Modifier.fillMaxSize().background(Paper)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = maxOf(touch.value, if (env.compact) 40f else 56f).dp)
                .padding(start = 2.dp + inset, end = 4.dp + inset),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(touch).clip(CutSmall)
                    .drawBehind { efPressSweep(Color.Transparent, Signal, backPress) }
                    .efPressGraphics(backSource)
                    .semantics { contentDescription = "返回" }
                    .clickable(interactionSource = backSource, indication = null, role = Role.Button) { onBack() }.testTag(Tags.BACK),
                contentAlignment = Alignment.Center,
            ) { IconBack(if (backPress.pressed) OnSignal else Ink) }
            Column(
                Modifier.weight(1f).padding(start = if (env.compact) 2.dp else 4.dp)
                    .graphicsLayer { alpha = titleAlpha; translationX = -titleShift.toPx() },
            ) {
                if (eyebrow != null) Text("// $eyebrow", style = EyebrowStyle.copy(fontSize = 10.sp), modifier = Modifier.efDriveReveal(titleAlpha))
                Text(
                    title, style = TitleStyle.copy(fontSize = if (env.compact) 14.sp else 20.sp),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            if (!meta.isNullOrBlank()) {
                EfScrambleText(meta, style = NumStyle.copy(color = Dim), modifier = Modifier.padding(end = 6.dp))
            }
            actions()
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Rule))
        Column(Modifier.fillMaxWidth().weight(1f).padding(horizontal = if (env.compact) 8.dp else 14.dp).padding(bottom = if (env.compact) 6.dp else 10.dp)) { body() }
    }
}

@Composable
private fun HomeSection(text: String, count: Int) {
    val motion = LocalMotion.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val reveal by animateFloatAsState(
        if (shown) 1f else 0f,
        tween(if (motion.enabled) 360 else 0, easing = SnapEasing),
        label = "homeSectionReveal",
    )
    val hatch by animateFloatAsState(
        if (shown) 1f else 0f,
        tween(if (motion.enabled) 420 else 0, easing = MechEasing),
        label = "homeSectionHatch",
    )
    val en = when (text) { "对话" -> "CHAT"; "扩展" -> "MORE"; "系统" -> "SYSTEM"; else -> null }
    Column(
        Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp).graphicsLayer {
            alpha = reveal
            translationX = (1f - reveal) * 8.dp.toPx()
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (en != null) EfEyebrow("// $en", style = EyebrowStyle.copy(fontSize = 10.sp))
                Text(text, style = TitleStyle.copy(fontSize = 15.sp))
            }
            Text(count.toString() + " 项", style = NumStyle.copy(color = Dim))
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.fillMaxWidth().height(6.dp).efHatch(Ink.copy(alpha = 0.16f)).graphicsLayer {
                scaleX = hatch
                transformOrigin = TransformOrigin(0f, 0.5f)
            },
        )
    }
}

private data class HomeItem(
    val title: String,
    val value: String,
    val icon: String,
    val index: String,
    val page: SettingsPage,
)

private data class UsageSnapshot(
    val selected: Usage.Stats,
    val all: Usage.Stats,
    val contextTokens: Int,
    val daily: Double,
    val monthly: Double,
    val sessions: List<SessionUsage> = emptyList(),
)

private data class SessionUsage(
    val id: String,
    val title: String,
    val messages: Int,
    val tokens: Int,
    val cost: Double,
    val real: Boolean,
)

@Composable
private fun HomeGlyph(kind: String) {
    androidx.compose.foundation.Canvas(Modifier.size(16.dp)) {
        val c = Dim
        val st = 1.3.dp.toPx()
        val w = size.width
        when (kind) {
            "chat" -> {
                drawRoundRect(c, androidx.compose.ui.geometry.Offset(w * 0.12f, w * 0.16f), androidx.compose.ui.geometry.Size(w * 0.76f, w * 0.52f), androidx.compose.ui.geometry.CornerRadius(w * 0.16f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.3f, w * 0.68f), androidx.compose.ui.geometry.Offset(w * 0.22f, w * 0.84f), st)
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.22f, w * 0.84f), androidx.compose.ui.geometry.Offset(w * 0.42f, w * 0.68f), st)
            }
            "display" -> {
                drawCircle(c, w * 0.2f, androidx.compose.ui.geometry.Offset(w * 0.5f, w * 0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                for (a in listOf(0f, 90f, 180f, 270f)) {
                    val rad = Math.toRadians(a.toDouble()); val dx = Math.cos(rad).toFloat(); val dy = Math.sin(rad).toFloat()
                    drawLine(c, androidx.compose.ui.geometry.Offset(w * (0.5f + dx * 0.32f), w * (0.5f + dy * 0.32f)), androidx.compose.ui.geometry.Offset(w * (0.5f + dx * 0.42f), w * (0.5f + dy * 0.42f)), st)
                }
            }
            "voice" -> {
                drawRoundRect(c, androidx.compose.ui.geometry.Offset(w * 0.37f, w * 0.1f), androidx.compose.ui.geometry.Size(w * 0.26f, w * 0.44f), androidx.compose.ui.geometry.CornerRadius(w * 0.13f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                drawArc(c, 0f, 180f, false, androidx.compose.ui.geometry.Offset(w * 0.23f, w * 0.28f), androidx.compose.ui.geometry.Size(w * 0.54f, w * 0.42f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.5f, w * 0.72f), androidx.compose.ui.geometry.Offset(w * 0.5f, w * 0.88f), st)
            }
            "model" -> {
                drawRect(c, androidx.compose.ui.geometry.Offset(w * 0.18f, w * 0.18f), androidx.compose.ui.geometry.Size(w * 0.64f, w * 0.64f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                drawRect(c, androidx.compose.ui.geometry.Offset(w * 0.36f, w * 0.36f), androidx.compose.ui.geometry.Size(w * 0.28f, w * 0.28f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                for (t in listOf(0.32f, 0.5f, 0.68f)) {
                    drawLine(c, androidx.compose.ui.geometry.Offset(w * t, w * 0.08f), androidx.compose.ui.geometry.Offset(w * t, w * 0.18f), st)
                    drawLine(c, androidx.compose.ui.geometry.Offset(w * t, w * 0.82f), androidx.compose.ui.geometry.Offset(w * t, w * 0.92f), st)
                    drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.08f, w * t), androidx.compose.ui.geometry.Offset(w * 0.18f, w * t), st)
                    drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.82f, w * t), androidx.compose.ui.geometry.Offset(w * 0.92f, w * t), st)
                }
            }
            "tools" -> {
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.22f, w * 0.78f), androidx.compose.ui.geometry.Offset(w * 0.62f, w * 0.38f), st * 1.6f)
                drawArc(c, 0f, 270f, false, androidx.compose.ui.geometry.Offset(w * 0.52f, w * 0.12f), androidx.compose.ui.geometry.Size(w * 0.34f, w * 0.34f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
            }
            "memory" -> {
                drawRoundRect(c, androidx.compose.ui.geometry.Offset(w * 0.16f, w * 0.14f), androidx.compose.ui.geometry.Size(w * 0.68f, w * 0.72f), androidx.compose.ui.geometry.CornerRadius(w * 0.14f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.32f, w * 0.38f), androidx.compose.ui.geometry.Offset(w * 0.68f, w * 0.38f), st)
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.32f, w * 0.56f), androidx.compose.ui.geometry.Offset(w * 0.62f, w * 0.56f), st)
            }
            "perf" -> {
                drawArc(c, 190f, 160f, false, androidx.compose.ui.geometry.Offset(w * 0.15f, w * 0.25f), androidx.compose.ui.geometry.Size(w * 0.7f, w * 0.7f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.5f, w * 0.58f), androidx.compose.ui.geometry.Offset(w * 0.68f, w * 0.34f), st)
            }
            "log" -> {
                drawRoundRect(c, androidx.compose.ui.geometry.Offset(w * 0.2f, w * 0.1f), androidx.compose.ui.geometry.Size(w * 0.6f, w * 0.8f), androidx.compose.ui.geometry.CornerRadius(w * 0.1f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.34f, w * 0.36f), androidx.compose.ui.geometry.Offset(w * 0.66f, w * 0.36f), st)
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.34f, w * 0.52f), androidx.compose.ui.geometry.Offset(w * 0.66f, w * 0.52f), st)
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.34f, w * 0.68f), androidx.compose.ui.geometry.Offset(w * 0.56f, w * 0.68f), st)
            }
            else -> {
                drawCircle(c, w * 0.2f, androidx.compose.ui.geometry.Offset(w * 0.5f, w * 0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(st))
                drawLine(c, androidx.compose.ui.geometry.Offset(w * 0.5f, w * 0.42f), androidx.compose.ui.geometry.Offset(w * 0.5f, w * 0.54f), st)
                drawCircle(c, w * 0.035f, androidx.compose.ui.geometry.Offset(w * 0.5f, w * 0.66f))
            }
        }
    }
}

@Composable
private fun HomeRow(title: String, value: String, icon: String, index: String = "", onClick: () -> Unit) {
    val env = LocalEnv.current
    val motion = LocalMotion.current
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val pressed = rememberPressLatch(source)
    val bg by animateColorAsState(if (pressed) Chip else Color.Transparent, tween(if (motion.enabled) 100 else 0, easing = SnapEasing), label = "homeRowBg")
    val bar by animateFloatAsState(if (pressed) 1f else 0f, tween(if (motion.enabled) 200 else 0, easing = SnapEasing), label = "homeRowBar")
    val shift by animateDpAsState(if (pressed) 6.dp else 0.dp, tween(if (motion.enabled) 250 else 0, easing = SnapEasing), label = "homeRowShift")
    val barColor = Trace
    EfReveal(index = index.toIntOrNull() ?: 0, modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = touch).testTag(Tags.row(title)).background(bg)
                .drawBehind { if (bar > 0f) drawRect(barColor, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height * bar)) }
                .graphicsLayer { translationX = shift.toPx() }
                .clickable(interactionSource = source, indication = null, role = Role.Button) {
                    scope.launch { delay(180); onClick() }
                }.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (index.isNotBlank()) {
                Text(index, style = NumStyle, modifier = Modifier.width(24.dp))
            }
            HomeGlyph(icon)
            Spacer(Modifier.width(10.dp))
            Text(title, style = BodyStyle, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (value.isNotBlank()) Text(value, style = MetaStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.width(6.dp))
            Text("›", fontSize = 16.sp, color = Dim)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Rule))
    }
    }
}

/** 设置页的一次通电展开：大屏从上到下 clip + 淡入，手表只做短淡入。无逐行错开、无整页滑动。 */
@Composable
private fun SettingsPageEnter(compact: Boolean, content: @Composable () -> Unit) {
    val motion = LocalMotion.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        // 等页面推入完成后再开始通电扫下，避免界面还没出现就扫完。
        if (motion.enabled) delay(120)
        shown = true
    }
    val progress by animateFloatAsState(
        if (shown) 1f else 0f,
        tween(if (!motion.enabled) 0 else 520, easing = MechEasing),
        label = "settingsPageEnter",
    )
    Box(
        Modifier.fillMaxSize()
            .drawWithContent {
                if (progress >= 0.999f) {
                    drawContent()
                } else {
                    val edge = size.height * progress
                    clipRect(right = size.width, bottom = edge) { this@drawWithContent.drawContent() }
                    // 通电展开的“运行边线”：浅色墨线、深色黄线，跟随裁剪边缘下落。
                    if (progress > 0.02f) {
                        drawRect(
                            color = Trace,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, (edge - 3.dp.toPx()).coerceAtLeast(0f)),
                            size = androidx.compose.ui.geometry.Size(size.width, 3.dp.toPx()),
                        )
                    }
                }
            },
    ) { content() }
}

@Composable
internal fun SettingsRoot(prefs: Prefs, page: SettingsPage, onPage: (SettingsPage) -> Unit, onBack: () -> Unit, onReplayGuide: () -> Unit) {
    val env = LocalEnv.current
    val motionEnabled = LocalMotion.current.enabled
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
        ) { close, cancel ->
            if (path.isNotBlank()) MiniAction("复制路径", Blue) {
                close {
                    clip.setText(AnnotatedString(path))
                    Toast.makeText(sctx, "已复制路径", Toast.LENGTH_SHORT).show()
                    exportedPath = null
                }
            }
            MiniAction("关闭", Dim) { cancel() }
        }
    }
    if (confirmExport) {
        AppDialog(
            onDismiss = { confirmExport = false },
            title = "导出日志？",
            text = "会写一个 .log 文件到 Download/DSH-Lite/logs/，里面含版本与设备信息。",
        ) { close, cancel ->
            MiniAction("导出", Blue) {
                close {
                    confirmExport = false
                    if (needPerm) permLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) else doExport()
                }
            }
            MiniAction("取消", Dim) { cancel() }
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
            SettingsPage.Advanced -> "高级工具与调试"
            SettingsPage.Perf -> "性能"
            SettingsPage.Usage -> "用量"
            SettingsPage.Memory -> "记忆"
            SettingsPage.About -> "关于"
        },
        onBack = onBack,
        meta = "v" + BuildConfig.VERSION_NAME,
    ) {
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                fun depth(p: SettingsPage) = when (p) {
                    SettingsPage.Home -> 0
                    SettingsPage.Advanced -> 2
                    else -> 1
                }
                val back = depth(targetState) < depth(initialState)
                if (back) {
                    fadeIn(tween(if (motionEnabled) 360 else 0, easing = MechEasing)) togetherWith
                        slideOutHorizontally(tween(if (motionEnabled) 360 else 0, easing = MechEasing)) { it }
                } else {
                    slideInHorizontally(tween(if (motionEnabled) 360 else 0, easing = MechEasing)) { it } togetherWith
                        fadeOut(tween(if (motionEnabled) 240 else 0))
                }
            },
            label = "settingsPage",
            modifier = Modifier.fillMaxSize().testTag(Tags.SETTINGS_ROOT),
        ) { curPage ->
            val exiting = curPage != page
            val scroll = scrollStates.getOrPut(curPage) { ScrollState(0) }
            Box(Modifier.fillMaxSize().zIndex(if (exiting) 1f else 0f)) {
            SettingsPageEnter(compact = env.compact) {
            if (curPage == SettingsPage.About) {
                AboutPage(onReplayGuide)
            } else {
            Column(Modifier.fillMaxSize().background(Paper).verticalScroll(scroll)) {
            when (curPage) {
                SettingsPage.Home -> {
                    val quiet = com.dshlite.runtime.PerfMonitor.last
                    val chatRows = listOf(
                        HomeItem("模型", prefs.effectiveModel(), "model", "01", SettingsPage.Model),
                        HomeItem("对话选项", when (prefs.lang) {
                            "zh" -> "中文"
                            "en" -> "English"
                            else -> "跟随系统"
                        }, "chat", "02", SettingsPage.ChatOpt),
                        HomeItem("显示", String.format(Locale.US, "%.1fx", prefs.textScale), "display", "03", SettingsPage.Display),
                        HomeItem("语音", if (prefs.readAloud) "开" else "关", "voice", "04", SettingsPage.Voice),
                    )
                    val moreRows = listOf(
                        HomeItem("可用工具", if (prefs.localTools) "开" else "关", "tools", "05", SettingsPage.Tools),
                        HomeItem("记忆", if (prefs.memoryPlugin) "开" else "关", "memory", "06", SettingsPage.Memory),
                        HomeItem("性能", if (quiet.totalMs > 0L) "首字 " + quiet.firstTokenMs + " ms" else "无记录", "perf", "07", SettingsPage.Perf),
                    )
                    val systemRows = listOf(
                        HomeItem("关于", BuildConfig.VERSION_NAME, "info", "08", SettingsPage.About),
                    )
                    HomeSection("对话", chatRows.size)
                    chatRows.forEach { item -> HomeRow(item.title, item.value, item.icon, item.index) { onPage(item.page) } }
                    HomeSection("扩展", moreRows.size)
                    moreRows.forEach { item -> HomeRow(item.title, item.value, item.icon, item.index) { onPage(item.page) } }
                    HomeSection("系统", systemRows.size)
                    systemRows.forEach { item -> HomeRow(item.title, item.value, item.icon, item.index) { onPage(item.page) } }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("工具 ", style = MetaStyle)
                        EfScrambleNumber(ToolAccess.mountedTools(prefs).size.toLong(), style = MetaStyle.copy(color = Ink))
                        Text(" │ ", style = MetaStyle)
                        Text("会话 ", style = MetaStyle)
                        EfScrambleNumber(Store.sessions.size.toLong(), style = MetaStyle.copy(color = Ink))
                        Spacer(Modifier.weight(1f))
                    Text("v" + BuildConfig.VERSION_NAME, style = NumStyle.copy(color = Dim))
                    }
                    Box(Modifier.fillMaxWidth().padding(horizontal = 4.dp).height(6.dp).efHatch(Ink.copy(alpha = 0.16f)))
                }
                SettingsPage.Model -> {
                    // 保存后留在本页并提示，不再直接弹回对话页
                    ModelFields(prefs)
                }
                SettingsPage.ChatOpt -> {
                    var prompt by remember { mutableStateOf(prefs.systemPrompt) }
                    EfSectionTitle("// SYSTEM PROMPT")
                    Spacer(Modifier.height(6.dp))
                    EfTextField(
                        value = prompt,
                        onValueChange = { prompt = it; prefs.systemPrompt = it },
                        label = "系统提示词",
                        singleLine = false,
                        maxLines = 3,
                    )
                    if (prefs.provider == "deepseek") {
                        Spacer(Modifier.height(14.dp))
                        EfSectionTitle("// THINKING")
                        Spacer(Modifier.height(6.dp))
                        ToggleRow("显示思考过程", prefs.showThinking, description = "在回答里展示模型的思考内容") { prefs.showThinking = it }
                        Spacer(Modifier.height(4.dp))
                        SegRow(listOf("false" to "默认收起", "true" to "默认展开"), prefs.thinkExpanded.toString()) { prefs.thinkExpanded = it.toBoolean() }
                    }
                    Spacer(Modifier.height(14.dp))
                    EfSectionTitle("// SEARCH")
                    Spacer(Modifier.height(6.dp))
                    if (prefs.provider == "deepseek") {
                        ToggleRow("联网搜索", prefs.webSearch, description = "让 DeepSeek 检索网页后回答") { prefs.webSearch = it }
                    } else {
                        EfNotice("联网搜索仅 DeepSeek 支持")
                    }
                    Spacer(Modifier.height(14.dp))
                    EfSectionTitle("// LANGUAGE")
                    Spacer(Modifier.height(6.dp))
                    SegRow(listOf("auto" to "跟随系统", "zh" to "中文", "en" to "English"), prefs.lang) { prefs.lang = it }
                    GenerationFields(prefs)
                }
                SettingsPage.Display -> {
                    val current = Store.current()
                    val ordered = Store.ordered()
                    val sessionNo = (ordered.indexOfFirst { it.id == current.id }.coerceAtLeast(0) + 1)
                    val latest = current.messages.lastOrNull { it.content.isNotBlank() }
                    val previewLine = when (prefs.density) {
                        "compact" -> 18.sp
                        "comfortable" -> 25.sp
                        else -> 21.sp
                    }
                    val previewPad = when (prefs.density) {
                        "compact" -> 4.dp
                        "comfortable" -> 10.dp
                        else -> 7.dp
                    }
                    EfPanel {
                        EfEyebrow("// PREVIEW", style = EyebrowStyle.copy(fontSize = 9.sp))
                        Spacer(Modifier.height(previewPad))
                        Text(
                            latest?.content?.take(120) ?: "当前会话还没有消息",
                            style = BodyStyle.copy(lineHeight = previewLine),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth().clip(R).background(Chip).padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(String.format(Locale.US, "No.%02d", sessionNo), style = NumStyle.copy(color = Ink))
                            Spacer(Modifier.width(8.dp))
                            Text(current.title.ifBlank { "当前会话" }, style = SmallStyle.copy(color = Ink), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(current.messages.size.toString() + " 条", style = MetaStyle)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    EfSectionTitle("// THEME")
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.onGloballyPositioned { coords ->
                        val b = coords.boundsInRoot()
                        com.dshlite.ui.EfThemeRevealOrigin.x = b.center.x
                        com.dshlite.ui.EfThemeRevealOrigin.y = b.center.y
                    }) {
                        SegRow(listOf("auto" to "跟随系统", "light" to "浅色", "dark" to "深色"), prefs.theme) { prefs.theme = it }
                    }
                    Spacer(Modifier.height(14.dp))
                    EfSectionTitle("// TYPE")
                    Spacer(Modifier.height(6.dp))
                    Text("显示大小 " + String.format(Locale.US, "%.1fx", prefs.uiScale), style = LabelStyle)
                    LiteSlider(prefs.uiScale, 0.8f..1.3f) { prefs.uiScale = (Math.round(it * 10f) / 10f).coerceIn(0.8f, 1.3f) }
                    Spacer(Modifier.height(4.dp))
                    Text("字号 " + String.format(Locale.US, "%.1fx", prefs.textScale), style = LabelStyle)
                    LiteSlider(prefs.textScale, 0.8f..1.4f) { prefs.textScale = (Math.round(it * 10f) / 10f).coerceIn(0.8f, 1.4f) }
                    Spacer(Modifier.height(6.dp))
                    SegRow(listOf("comfortable" to "宽松", "standard" to "标准", "compact" to "紧凑"), prefs.density) { prefs.density = it }
                    Spacer(Modifier.height(14.dp))
                    EfSectionTitle("// BEHAVIOUR")
                    Spacer(Modifier.height(6.dp))
                    ToggleRow("显示回答时间", prefs.showAssistantTime, description = "在助手消息下方显示时间") { prefs.showAssistantTime = it }
                    ToggleRow("减少动画", !prefs.animations, description = "关闭页面、按压和数字动效") { prefs.animations = !it }
                    ToggleRow("聊天时保持常亮", prefs.keepScreenOn, description = "对话期间让屏幕保持点亮") { prefs.keepScreenOn = it }
                    ToggleRow("自动跟随最新输出", prefs.autoFollow, description = "流式输出时自动滚动到底部") { prefs.autoFollow = it }
                }
                SettingsPage.Account -> {
                    AccountPage(prefs)
                }
                SettingsPage.Tools -> {
                    ToolSection(prefs) { onPage(SettingsPage.Advanced) }
                }
                SettingsPage.Advanced -> {
                    AdvancedToolsSection(prefs)
                }
                SettingsPage.Memory -> {
                    MemoryPluginSection(prefs)
                }
                SettingsPage.Perf -> {
                    EfSectionTitle("// STREAM")
                    Spacer(Modifier.height(6.dp))
                    Text("流式刷新间隔 " + prefs.streamIntervalMs + " ms", style = LabelStyle)
                    LiteSlider(prefs.streamIntervalMs.toFloat(), 32f..200f) { prefs.streamIntervalMs = it.toInt() }
                    Spacer(Modifier.height(14.dp))
                    EfSectionTitle("// LAST RUN")
                    Spacer(Modifier.height(6.dp))
                    val perf = com.dshlite.runtime.PerfMonitor.last
                    val heapMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576L
                    var cacheMb by remember { mutableStateOf<Long?>(null) }
                    val perfScope = rememberCoroutineScope()
                    LaunchedEffect(Unit) {
                        cacheMb = withContext(Dispatchers.IO) {
                            sctx.cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() } / 1048576L
                        }
                    }
                    if (perf.totalMs == 0L) {
                        Text("还没有请求数据", style = MetaStyle)
                    } else {
                        EfPanel {
                        StatRow("耗时（首字 / 总）", perf.firstTokenMs.toString() + " / " + perf.totalMs + " ms")
                        StatRow("模型 / 接口", perf.provider + " │ " + perf.model)
                        StatRow("轮次 / 工具 / 重试", perf.rounds.toString() + " / " + perf.toolCount + " / " + perf.retries)
                        StatRow("工具耗时", perf.toolMs.toString() + " ms")
                        StatRow("输入 / 输出 token", perf.inputTokens.toString() + " / " + perf.outputTokens.toString())
                        StatRow("上下文估算 / 裁剪", perf.contextEstimate.toString() + " / " + perf.trimmed)
                        if (perf.error.isNotBlank()) StatRow("最近错误", perf.error)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    EfSectionTitle("// DEVICE")
                    Spacer(Modifier.height(6.dp))
                    StatRow("堆内存", heapMb.toString() + " MB")
                    StatRow("缓存目录", cacheMb?.let { it.toString() + " MB" } ?: "计算中…")
                    MiniAction("清理缓存", Dim) {
                        perfScope.launch {
                            withContext(Dispatchers.IO) {
                                runCatching { sctx.cacheDir.listFiles()?.forEach { it.deleteRecursively() } }
                            }
                            cacheMb = 0L
                            Toast.makeText(sctx, "缓存已清理", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                SettingsPage.Voice -> {
                    EfSectionTitle("// VOICE")
                    Spacer(Modifier.height(6.dp))
                    ToggleRow("回答后自动朗读", prefs.readAloud, description = "生成完成后用语音朗读回答") { prefs.readAloud = it }
                    Spacer(Modifier.height(14.dp))
                    EfSectionTitle("// TTS")
                    Spacer(Modifier.height(6.dp))
        Text("语速 " + String.format(java.util.Locale.US, "%.1f", prefs.ttsRate), style = LabelStyle)
                    LiteSlider(prefs.ttsRate, 0.5f..2f) { prefs.ttsRate = it }
        Text("音调 " + String.format(java.util.Locale.US, "%.1f", prefs.ttsPitch), style = LabelStyle)
                    LiteSlider(prefs.ttsPitch, 0.5f..2f) { prefs.ttsPitch = it }
                }
                SettingsPage.Usage -> {
                    UsageSection(prefs)
                }
                SettingsPage.About -> { AboutPage(onReplayGuide) }
            }
            }
            }
            }
            }
        }
    }
}

/** 内置记忆插件：不是工具，不需要模型调用。 */
@Composable
internal fun MemoryPluginSection(prefs: Prefs) {
    val ctx = LocalContext.current
    var rev by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf("") }
    var editing by remember { mutableIntStateOf(-1) }
    var editText by remember { mutableStateOf("") }
    val facts = remember(rev) { MemoryPlugin.entries(ctx) }
    EfSectionTitle("// MEMORY")
    Spacer(Modifier.height(6.dp))
    ToggleRow("启用记忆插件", prefs.memoryPlugin, description = "识别“记住……”并自动加入对话") { prefs.memoryPlugin = it }
    Text("说“记住……”会自动保存；之后对话自动带入，不需要模型调用工具。", style = SmallStyle,
        modifier = Modifier.padding(vertical = 6.dp))
    Spacer(Modifier.height(4.dp))
    EfTextField(
        value = draft,
        onValueChange = { draft = it },
        label = "手动添加记忆",
    )
    Spacer(Modifier.height(6.dp))
    MiniAction("添加", Blue) {
        if (MemoryPlugin.add(ctx, draft)) { draft = ""; rev++ }
    }
    Spacer(Modifier.height(14.dp))
    EfSectionTitle("// FACTS")
    Spacer(Modifier.height(6.dp))
    if (facts.isEmpty()) {
        Text("还没有记忆", style = MetaStyle)
    } else {
        facts.forEachIndexed { index, fact ->
            val factText = fact.text
            EfReveal(index) {
            Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                if (editing == fact.index) {
                    EfTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        label = "编辑记忆",
                        singleLine = false,
                        maxLines = 3,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniAction("保存", Blue) {
                            if (MemoryPlugin.update(ctx, fact.index, editText)) {
                                editing = -1; rev++
                                Toast.makeText(ctx, "已更新", Toast.LENGTH_SHORT).show()
                            }
                        }
                        MiniAction("取消", Dim) { editing = -1 }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(factText, fontSize = 12.sp, color = Ink, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            val whenText = if (fact.at > 0L) {
                                java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.US).format(java.util.Date(fact.at))
                            } else "—"
                            Text(MemoryPlugin.sourceLabel(fact.source) + " │ " + whenText, style = MetaStyle)
                        }
                        Spacer(Modifier.width(4.dp))
                        MiniAction("编辑", Dim) { editing = fact.index; editText = fact.text }
                        Spacer(Modifier.width(4.dp))
                        MiniAction("删除", DangerColor) {
                            MemoryPlugin.remove(ctx, fact.index); rev++
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (index != facts.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            }
            }
        }
        Spacer(Modifier.height(8.dp))
        MiniAction("清空全部记忆", DangerColor) { MemoryPlugin.clear(ctx); rev++ }
    }
}

/** 用量按会话区分：默认当前会话，可点选其它会话；全部会话合计单独标注。 */
@Composable
internal fun UsageSection(prefs: Prefs) {
    Store.revision
    var selectedId by remember { mutableStateOf(Store.currentId) }
    val selected = Store.sessions.firstOrNull { it.id == selectedId } ?: Store.current()
    val selectedCopy = remember(selected.id, Store.revision) { selected.messages.toList() }
    val allGroups = remember(Store.revision) { Store.sessions.map { it.messages.toList() } }
    var usageSnapshot by remember { mutableStateOf<UsageSnapshot?>(null) }
    LaunchedEffect(selected.id, Store.revision) {
        var cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0); cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0); cal.set(java.util.Calendar.MILLISECOND, 0)
        val dayStart = cal.timeInMillis
        cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0); cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0); cal.set(java.util.Calendar.MILLISECOND, 0)
        val monthStart = cal.timeInMillis
        val orderedNow = Store.ordered()
        val orderedGroups = orderedNow.map { it.messages.toList() }
        usageSnapshot = withContext(Dispatchers.Default) {
            UsageSnapshot(
                selected = Usage.statsMessages(listOf(selectedCopy)),
                all = Usage.statsMessages(orderedGroups),
                contextTokens = com.dshlite.runtime.ContextManager.estimateTokens(selectedCopy),
                daily = Usage.costSinceMessages(orderedGroups, dayStart),
                monthly = Usage.costSinceMessages(orderedGroups, monthStart),
                sessions = orderedNow.indices.map { i ->
                    val msgs = orderedGroups[i]
                    val st = Usage.statsMessages(listOf(msgs))
                    SessionUsage(orderedNow[i].id, orderedNow[i].title, msgs.size, st.estTokens, st.estCostYuan, st.hasRealUsage)
                },
            )
        }
    }
    var picker by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val usageMotion = LocalMotion.current
    if (picker) {
        AppDialog(onDismiss = { picker = false }, title = "选择会话", text = "") { close, _ ->
            Column(Modifier.fillMaxWidth().heightIn(max = 170.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Store.ordered().forEach { s ->
                    val isCur = s.id == selected.id
                    val rowSource = remember(s.id) { MutableInteractionSource() }
                    val rowPress = rememberEfRowPress(rowSource)
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = minTouchDp()).clip(CutSmall)
                            .background(if (rowPress.pressed) Chip else if (isCur) Card else Color.Transparent)
                            .drawBehind {
                                if (isCur || rowPress.bar > 0f) {
                                    drawRect(Trace, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height * if (isCur) 1f else rowPress.bar))
                                }
                            }
                            .graphicsLayer { translationX = rowPress.shift.toPx() }
                            .clickable(interactionSource = rowSource, indication = null, role = Role.Button) {
                                scope.launch {
                                    if (usageMotion.enabled) delay(180)
                                    close {
                                        selectedId = s.id
                                        picker = false
                                    }
                                }
                            }.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(s.title.ifBlank { "未命名会话" }, style = BodyStyle.copy(fontSize = 13.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (isCur) {
                            Text("当前", style = MetaStyle.copy(color = OnSignal), modifier = Modifier.background(Signal, CutSmall).padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                    }
                }
            }
        }
    }
    SettingRow("当前会话", selected.title) { picker = true }
    Spacer(Modifier.height(6.dp))
    val snap = usageSnapshot
    if (snap == null) {
        Text("统计中…", style = MetaStyle)
        return
    }
    val st = snap.selected
    EfPanel {
        EfEyebrow("// USAGE", style = EyebrowStyle.copy(fontSize = 9.sp))
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (st.hasRealUsage) "真实用量" else "估算用量", style = LabelStyle)
                Spacer(Modifier.height(2.dp))
                EfScrambleNumber(st.estTokens.toLong(), style = DisplayStyle)
                Text("tokens", style = MetaStyle)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(if (st.hasRealUsage) "真实费用" else "估算费用", style = LabelStyle)
                Spacer(Modifier.height(2.dp))
                EfScrambleText(String.format(Locale.US, "¥%.4f", st.estCostYuan), style = DisplayStyle.copy(fontSize = 22.sp))
            }
        }
        Spacer(Modifier.height(8.dp))
        val frac = (snap.contextTokens.toFloat() / 1_000_000f).coerceIn(0f, 1f)
        val filled = (frac * 24f).toInt().coerceIn(0, 24)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            repeat(24) { i ->
                Box(Modifier.weight(1f).height(6.dp).background(if (i < filled) Signal else Chip))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            String.format(Locale.US, "上下文 %.1f%% │ %d / 1M tokens", frac * 100f, snap.contextTokens),
            style = MetaStyle,
        )
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("会话 " + selected.title, style = MetaStyle, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(selected.messages.size.toString() + " 条消息", style = MetaStyle)
        }
    }
    Spacer(Modifier.height(8.dp))
    EfSectionTitle("// SESSIONS")
    Spacer(Modifier.height(4.dp))
    snap.sessions.forEachIndexed { idx, row ->
        val rowSource = remember(row.id) { MutableInteractionSource() }
        val rowPress = rememberEfRowPress(rowSource)
        Row(
            Modifier.fillMaxWidth().heightIn(min = minTouchDp()).clip(CutSmall)
                .background(if (rowPress.pressed) Chip else Color.Transparent)
                .drawBehind {
                    if (row.id == selected.id || rowPress.bar > 0f) {
                        drawRect(Trace, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height * if (row.id == selected.id) 1f else rowPress.bar))
                    }
                }
                .graphicsLayer { translationX = rowPress.shift.toPx() }
                .clickable(interactionSource = rowSource, indication = null, role = Role.Button) {
                    scope.launch {
                        if (usageMotion.enabled) delay(180)
                        selectedId = row.id
                    }
                }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(String.format(Locale.US, "No.%02d", idx + 1), style = NumStyle.copy(color = Dim), modifier = Modifier.width(40.dp))
            Column(Modifier.weight(1f)) {
                Text(row.title.ifBlank { "未命名会话" }, style = BodyStyle.copy(fontSize = 13.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(row.messages.toString() + " 条 │ " + row.tokens + " tokens", style = MetaStyle)
            }
            Text(String.format(Locale.US, "¥%.4f", row.cost), style = MetaStyle)
        }
    }
    Spacer(Modifier.height(10.dp))
    EfSectionTitle("// ALL SESSIONS")
    val all = snap.all
    EfPanel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("总用量", style = LabelStyle)
                EfScrambleNumber(all.estTokens.toLong(), style = DisplayStyle.copy(fontSize = 22.sp))
                Text("tokens", style = MetaStyle)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("总费用", style = LabelStyle)
                EfScrambleText(String.format(Locale.US, "¥%.4f", all.estCostYuan), style = DisplayStyle.copy(fontSize = 22.sp))
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    StatRow("数据来源", if (st.hasRealUsage) "接口真实用量" else "本地估算")
    if (st.hasRealUsage) StatRow("输入 / 输出", st.inputTokens.toString() + " / " + st.outputTokens.toString())
    StatRow("会话 / 消息", all.sessions.toString() + " / " + all.messages.toString())
    val daily = snap.daily
    val monthly = snap.monthly
    StatRow("今日费用", String.format(Locale.US, "¥%.4f", daily))
    StatRow("本月费用", String.format(Locale.US, "¥%.4f", monthly))
    Spacer(Modifier.height(14.dp))
    EfSectionTitle("// BUDGET")
    Spacer(Modifier.height(6.dp))
    Text("每日预算", style = LabelStyle)
    val presets = listOf(0f to "不限", 5f to "¥5", 10f to "¥10", 20f to "¥20")
    val dailySel = presets.minByOrNull { kotlin.math.abs(it.first - prefs.dailyBudgetYuan) }?.first ?: 0f
    SegRow(presets.map { it.first.toString() to it.second }, dailySel.toString()) {
        prefs.dailyBudgetYuan = it.toFloat()
    }
    Spacer(Modifier.height(4.dp))
    Text("每月预算", style = LabelStyle)
    val monthlySel = presets.minByOrNull { kotlin.math.abs(it.first - prefs.monthlyBudgetYuan) }?.first ?: 0f
    SegRow(presets.map { it.first.toString() to it.second }, monthlySel.toString()) {
        prefs.monthlyBudgetYuan = it.toFloat()
    }
    if (prefs.dailyBudgetYuan > 0f && daily > prefs.dailyBudgetYuan) {
        Text(
            "今日已超过预算",
            style = SmallStyle.copy(color = OnSignal, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.fillMaxWidth().background(Signal, CutSmall).padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
    if (prefs.monthlyBudgetYuan > 0f && monthly > prefs.monthlyBudgetYuan) {
        Text(
            "本月已超过预算",
            style = SmallStyle.copy(color = OnSignal, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.fillMaxWidth().background(Signal, CutSmall).padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
internal fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    val env = LocalEnv.current
    val motion = LocalMotion.current
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val pressed = rememberPressLatch(source)
    val bg by animateColorAsState(if (pressed) Chip else Color.Transparent, tween(if (motion.enabled) 100 else 0, easing = SnapEasing), label = "settingRowBg")
    val bar by animateFloatAsState(if (pressed) 1f else 0f, tween(if (motion.enabled) 200 else 0, easing = SnapEasing), label = "settingRowBar")
    val shift by animateDpAsState(if (pressed) 6.dp else 0.dp, tween(if (motion.enabled) 250 else 0, easing = SnapEasing), label = "settingRowShift")
    val barColor = Trace
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = touch).testTag(Tags.row(title)).background(bg)
                .drawBehind { if (bar > 0f) drawRect(barColor, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height * bar)) }
                .graphicsLayer { translationX = shift.toPx() }
                .clickable(interactionSource = source, indication = null, role = Role.Button) {
                    scope.launch { delay(180); onClick() }
                }.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = BodyStyle.copy(lineHeight = if (env.compact) 18.sp else 27.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (value.isNotBlank()) {
                EfScrambleText(value, style = MetaStyle, modifier = Modifier.padding(end = 6.dp))
            }
            Text("›", fontSize = 15.sp, color = Dim)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Rule))
    }
}

@Composable
internal fun SectionHeader(text: String) {
    Text(text, style = TitleStyle.copy(fontSize = 16.sp),
        modifier = Modifier.testTag(Tags.header(text)).padding(start = 4.dp, top = 18.dp, bottom = 6.dp))
}

/** 统一的分段选择：三列内一行，超过三项用两列大按钮，避免扁。 */

@Composable
private fun LiteSlider(value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    var widthPx by remember { mutableStateOf(1f) }
    var active by remember { mutableStateOf(false) }
    var pulse by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val touch = minTouchDp()
    val motion = LocalMotion.current
    val grow by animateFloatAsState(
        if (active || pulse) 1f else 0f,
        tween(if (motion.enabled) 140 else 0, easing = SnapEasing),
        label = "sliderGrow",
    )
    fun update(x: Float) {
        val f = (x / widthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        onChange(range.start + f * (range.endInclusive - range.start))
    }
    Box(
        Modifier.fillMaxWidth().height(touch)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, range)
                contentDescription = "滑块"
                setProgress { target ->
                    onChange(target.coerceIn(range.start, range.endInclusive))
                    true
                }
            }
            .pointerInput(range) {
                detectTapGestures(
                    onPress = { active = true; tryAwaitRelease(); active = false },
                    onTap = {
                        update(it.x)
                        pulse = true
                        scope.launch { delay(180); pulse = false }
                    },
                )
            }
            .pointerInput(range) {
                detectHorizontalDragGestures(
                    onDragStart = { active = true },
                    onDragEnd = { active = false },
                    onDragCancel = { active = false },
                ) { change, _ -> change.consume(); update(change.position.x) }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(24.dp)) {
            val frac = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
            val cy = size.height / 2f
            val trackH = (4.dp + 2.dp * grow).toPx()
            drawRect(Chip, androidx.compose.ui.geometry.Offset(0f, cy - trackH / 2f), androidx.compose.ui.geometry.Size(size.width, trackH))
            drawRect(Signal, androidx.compose.ui.geometry.Offset(0f, cy - trackH / 2f), androidx.compose.ui.geometry.Size(size.width * frac, trackH))
            for (i in 0..4) {
                val x = size.width * i / 4f
                drawRect(Trace.copy(alpha = 0.4f), androidx.compose.ui.geometry.Offset(x.coerceIn(0f, size.width - 1f), cy - 11.dp.toPx()), androidx.compose.ui.geometry.Size(1.dp.toPx(), 4.dp.toPx()))
            }
            val tw = (6.dp + 2.dp * grow).toPx(); val th = (20.dp + 4.dp * grow).toPx()
            val left = (size.width * frac - tw / 2f).coerceIn(0f, size.width - tw)
            drawRect(Ink, androidx.compose.ui.geometry.Offset(left, cy - th / 2f), androidx.compose.ui.geometry.Size(tw, th))
        }
    }
}

@Composable
internal fun SegRow(options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    val env = LocalEnv.current
    val touch = minTouchDp()
    @Composable
    fun chip(id: String, label: String, modifier: Modifier) {
        val sel = id == selected
        val animate = LocalMotion.current.enabled
        val source = remember(id) { MutableInteractionSource() }
        val press = rememberEfPress(source)
        val bg by animateColorAsState(if (sel) Signal else Chip, tween(if (animate) 280 else 0, easing = MechEasing), label = "segBg")
        val fg by animateColorAsState(if (sel) OnSignal else Ink, tween(if (animate) 280 else 0, easing = MechEasing), label = "segFg")
        Box(
            modifier.heightIn(min = touch).clip(CutSmall)
                .drawBehind { efPressSweep(bg, Signal, press) }
                .efPressGraphics(source)
                .semantics { this.selected = sel }
                .clickable(interactionSource = source, indication = null, role = Role.Tab) { onPick(id) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label,
                style = TextStyle(
                    fontSize = if (env.compact) 12.sp else 13.sp,
                    color = if (press.pressed) OnSignal else fg,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                ),
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
    if (options.size > 3) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            options.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEach { (id, label) -> chip(id, label, Modifier.weight(1f)) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (id, label) -> chip(id, label, Modifier.weight(1f)) }
        }
    }
}

@Composable
internal fun ToggleRow(title: String, value: Boolean, enabled: Boolean = true, description: String? = null, onChange: (Boolean) -> Unit) {
    val env = LocalEnv.current
    val touch = minTouchDp()
    val motion = LocalMotion.current
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = touch)
                .drawBehind { efPressSweep(Color.Transparent, Signal, press) }
                .efPressGraphics(source)
                .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Switch) { onChange(!value) }
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = BodyStyle.copy(fontSize = if (env.compact) 14.sp else 16.sp, fontWeight = FontWeight.SemiBold, color = if (press.pressed) OnSignal else if (enabled) Ink else Dim))
                if (!description.isNullOrBlank()) {
                    Text(description, style = SmallStyle.copy(fontSize = 11.sp, lineHeight = 15.sp, color = if (press.pressed) OnSignal.copy(alpha = 0.75f) else SmallStyle.color))
                }
            }
            EfSwitch(checked = value, onCheckedChange = null, enabled = enabled, contentDescription = title)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
    }
}

@Composable
internal fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 38.dp).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = Dim, modifier = Modifier.weight(1f))
        EfScrambleText(value, style = TextStyle(fontSize = 13.sp, color = Ink))
    }
}

/** 工具分组行：点标题展开单工具权限，右侧 Switch 控制整组是否发给模型。 */
@Composable
internal fun ToolGroupRow(prefs: Prefs, id: String, title: String, enabled: Boolean, onToggle: (Boolean) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val motion = LocalMotion.current
    val touch = minTouchDp()
    val tools = com.dshlite.net.LocalTools.GROUP_OF.filterValues { it == id }.keys.toList()
    val risky = id in setOf("write", "device", "exec", "watch")
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(R).background(Card, R).border(1.dp, Hairline, R)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = touch)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title + " │ " + tools.size + " 个",
                    style = TextStyle(fontSize = 13.sp, color = if (enabled) Ink else Dim),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (risky) {
                    Text(
                        "高风险",
                        style = MetaStyle.copy(color = OnSignal, fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.background(Signal, CutSmall).padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
            MiniAction(if (expanded) "收起" else "详情", Dim, small = true) { expanded = !expanded }
            EfSwitch(checked = prefs.groupOn(id), onCheckedChange = onToggle, enabled = enabled, contentDescription = title)
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(if (motion.enabled) 180 else 0, easing = MechEasing)) +
                fadeIn(tween(if (motion.enabled) 250 else 0, easing = MechEasing)),
            exit = shrinkVertically(tween(if (motion.enabled) 140 else 0, easing = MechEasing)) +
                fadeOut(tween(if (motion.enabled) 100 else 0, easing = MechEasing)),
        ) {
            Column {
            tools.forEach { tool ->
                val policy = prefs.policyOf(tool)
                val label = when (policy) {
                    "allow" -> "允许"
                    "ask" -> "询问"
                    else -> "禁止"
                }
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 34.dp)
                        .padding(start = 20.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(tool, fontSize = 11.sp, color = Dim, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    MiniAction(label + " ▾", Blue) {
                        val next = when (policy) {
                            "allow" -> "ask"
                            "ask" -> "deny"
                            else -> "allow"
                        }
                        prefs.setToolPolicy(tool, next)
                        Logx.log("tools", "policy " + tool + "=" + next)
                    }
                }
            }
            }
        }
    }
}

/** 可用工具页：只保留发送哪些工具、分组与调用策略；实验功能移到独立子页。 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun ToolSection(prefs: Prefs, onAdvanced: () -> Unit) {
    val ctx = LocalContext.current
    EfSectionTitle("// ACCESS")
    Spacer(Modifier.height(6.dp))
    ToggleRow("启用本地工具", prefs.localTools, description = "让模型调用设备与文件工具") {
        prefs.localTools = it
        Logx.log("tools", "localTools=" + prefs.localTools)
    }
    Spacer(Modifier.height(2.dp))
    ToggleRow("允许操作手机（读屏 / 点击 / shell）", prefs.androidOps, description = "读取屏幕、点击与执行 shell 命令") { on ->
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
    Spacer(Modifier.height(6.dp))
    var shizukuRev by remember { mutableIntStateOf(0) }
    val shizukuListener = remember {
        object : rikka.shizuku.Shizuku.OnRequestPermissionResultListener {
            override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) { shizukuRev++ }
        }
    }
    DisposableEffect(Unit) {
        runCatching { rikka.shizuku.Shizuku.addRequestPermissionResultListener(shizukuListener) }
        onDispose { runCatching { rikka.shizuku.Shizuku.removeRequestPermissionResultListener(shizukuListener) } }
    }
    val shizukuGranted = remember(shizukuRev) { ShizukuBridge.granted() }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(remember(shizukuRev) { ShizukuBridge.status() }, style = SmallStyle.copy(color = if (shizukuGranted) OkColor else Dim), modifier = Modifier.weight(1f))
        MiniAction("刷新", Dim) { shizukuRev++ }
        if (!shizukuGranted) MiniAction("授权", Blue) {
            if (ShizukuBridge.available()) ShizukuBridge.request(7411) else runCatching {
                ctx.startActivity(ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api"))
            }
            shizukuRev++
        }
    }
    var notifTick by remember { mutableIntStateOf(0) }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { notifTick++ }
    if (Build.VERSION.SDK_INT >= 33) {
        val notifOk = remember(notifTick) { ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (notifOk) "后台运行通知已授权" else "后台运行通知需要授权", style = SmallStyle.copy(color = if (notifOk) OkColor else Dim), modifier = Modifier.weight(1f))
            if (!notifOk) MiniAction("授权", Blue) { notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
        Spacer(Modifier.height(2.dp))
    }
    Spacer(Modifier.height(4.dp))
    Text(
        ToolAccess.summary(prefs),
        style = SmallStyle.copy(color = if (ToolAccess.useTools(prefs)) Blue else Dim),
    )
    val mounted = ToolAccess.mountedTools(prefs)
    val shownGroups = ToolAccess.effectiveGroups(prefs)
    val groupNames = com.dshlite.net.LocalTools.GROUP_LABELS.filterKeys { it in shownGroups }.values.joinToString("、")
    Text(
        if (mounted.isEmpty()) "会发给模型：无"
        else "会发给模型：${mounted.size} 个工具" + if (groupNames.isNotBlank()) "（" + groupNames + "）" else "",
        style = MetaStyle, maxLines = 2, overflow = TextOverflow.Ellipsis,
    )

    Spacer(Modifier.height(14.dp))
    EfSectionTitle("// GROUPS")
    Spacer(Modifier.height(6.dp))
    val writePerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    com.dshlite.net.LocalTools.GROUP_LABELS.entries.forEachIndexed { index, (id, label) ->
        EfReveal(index) {
            val usable = prefs.localTools && (id !in setOf("device", "exec") || prefs.androidOps)
            ToolGroupRow(prefs, id, label, usable) { on ->
                if (on && id == "write" && Build.VERSION.SDK_INT < 29 &&
                    ContextCompat.checkSelfPermission(ctx, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                ) {
                    writePerm.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
                prefs.setGroup(id, on)
                Logx.log("tools", "group " + id + "=" + on)
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    EfSectionTitle("// POLICY")
    Spacer(Modifier.height(6.dp))
    SegRow(
        listOf("ask" to "逐次确认", "auto" to "自动允许只读", "deny" to "全部禁止"),
        prefs.toolPolicyGlobal,
    ) { prefs.toolPolicyGlobal = it; Logx.log("tools", "policy=" + it) }
    if (prefs.toolPolicyGlobal == "auto") {
        Spacer(Modifier.height(6.dp))
        EfNotice("只读工具自动允许；写文件、屏幕操控和命令仍会逐次确认。")
    }
    Spacer(Modifier.height(4.dp))
    Text("最多调用轮数 " + prefs.toolMaxSteps + " 轮", style = LabelStyle)
    Spacer(Modifier.height(4.dp))
    LiteSlider(prefs.toolMaxSteps.toFloat(), 1f..10f) { prefs.toolMaxSteps = it.toInt().coerceIn(1, 10) }
    Spacer(Modifier.height(6.dp))
    Spacer(Modifier.height(10.dp))
}

/** 历史调试功能单独成页，不再混在可用工具页里。 */
@Composable
private fun AdvancedGroup(title: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Text(title, style = LabelStyle)
    Spacer(Modifier.height(4.dp))
    Column(Modifier.fillMaxWidth().clip(R).background(Card).padding(10.dp), content = content)
    Spacer(Modifier.height(10.dp))
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun AdvancedToolsSection(prefs: Prefs) {
    val ctx = LocalContext.current
    val touch = minTouchDp()
    var preview by remember { mutableStateOf<String?>(null) }
    var cmdOut by remember { mutableStateOf("") }
    val files = remember(Store.revision) { ToolKit.listFiles(ctx, 5) }

    preview?.let { path ->
        AppDialog(onDismiss = { preview = null }, title = java.io.File(path).name, text = "只读预览") { _, cancel ->
            Column(Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                Text(ToolKit.preview(path), fontSize = 10.sp, color = Ink, lineHeight = 15.sp)
            }
            MiniAction("关闭", Blue) { cancel() }
        }
    }
    AdvancedGroup("本地文件 · 只读") {
        if (files.isEmpty()) {
            Text("Download/DSH-Lite 里还没有文件", style = MetaStyle)
        }
        files.forEachIndexed { i, f ->
            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            val fileSource = remember { MutableInteractionSource() }
            val filePress = rememberEfPress(fileSource)
            Row(
                Modifier.fillMaxWidth().heightIn(min = touch).clip(CutSmall)
                    .drawBehind { efPressSweep(Color.Transparent, Signal, filePress) }
                    .efPressGraphics(fileSource)
                    .clickable(interactionSource = fileSource, indication = null, role = Role.Button) { preview = f.path }
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(f.name, fontSize = 12.sp, color = if (filePress.pressed) OnSignal else Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text((f.size / 1024).toString() + " KB", style = MetaStyle.copy(color = if (filePress.pressed) OnSignal.copy(alpha = 0.75f) else Dim))
            }
        }
    }

    AdvancedGroup("只读命令") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ToolKit.COMMANDS.keys.forEach { label ->
                MiniAction(label, Blue) { cmdOut = ToolKit.run(label) }
            }
        }
        if (cmdOut.isNotBlank()) {
            Text(cmdOut.take(600), fontSize = 10.sp, color = Ink, lineHeight = 15.sp, modifier = Modifier.padding(top = 6.dp))
        }
    }

    Spacer(Modifier.height(14.dp))
}

/** 贴底面板：由调用方画在当前页面的 Box 里，最外层要能 Align（BoxScope）。 */
@Composable
internal fun BoxScope.ModelSheet(prefs: Prefs, onClose: () -> Unit, onManage: () -> Unit) {
    val env = LocalEnv.current
    val compact = env.compact
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .clip(CutSheet).background(Panel).border(1.dp, Hairline, CutSheet)
            .padding(horizontal = if (compact) 14.dp else 20.dp)
            .padding(top = if (compact) 10.dp else 12.dp, bottom = (if (compact) 10.dp else 26.dp) + roundInset(env, 60f))
            .verticalScroll(rememberScrollState()),
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = if (compact) 6.dp else 14.dp)) {
            Column(Modifier.weight(1f)) {
                EfEyebrow("// MODEL", style = EyebrowStyle.copy(fontSize = 10.sp))
                Spacer(Modifier.height(2.dp))
                Text("选择模型", style = TitleStyle.copy(fontSize = if (compact) 17.sp else 20.sp))
                Spacer(Modifier.height(2.dp))
                Text("当前：" + prefs.activeModel(), style = MetaStyle.copy(color = Ink), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (prefs.provider == "deepseek" && prefs.webSearch) {
                    Spacer(Modifier.height(2.dp))
                    Text("联网搜索开启时使用当前所选模型", style = SmallStyle)
                }
            }
            MiniAction("关闭", Dim, onClick = onClose)
        }
        if (prefs.provider == "deepseek") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("deepseek-flash" to "", "deepseek-v4-pro" to "").forEachIndexed { index, (id, hint) ->
                    EfReveal(index) { ModelRow(id, hint, prefs.effectiveModel() == id) { prefs.model = id } }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().background(Card, R).padding(if (compact) 12.dp else 16.dp)) {
                Column {
                    Text("自定义供应商", fontSize = 13.sp, color = Ink)
                    Spacer(Modifier.height(4.dp))
                    Text("当前模型：" + prefs.model, fontSize = 11.sp, color = Dim)
                }
            }
        }
        if (prefs.provider == "deepseek") {
            Spacer(Modifier.height(if (compact) 10.dp else 18.dp))
            EfSectionTitle("// THINKING")
            Spacer(Modifier.height(6.dp))
            SegRow(listOf("0" to "不思考", "1" to "低", "2" to "高", "3" to "最高"), prefs.thinkLevel.coerceIn(0, 3).toString()) { prefs.thinkLevel = it.toInt() }
        }
        Spacer(Modifier.height(10.dp))
        MiniAction("管理模型 ›", Blue, onClick = onManage)
    }
}

@Composable
internal fun ModelRow(name: String, hint: String, selected: Boolean, onClick: () -> Unit) {
    val touch = minTouchDp()
    val motion = LocalMotion.current
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    val bg by animateColorAsState(if (selected) Signal else Chip, tween(if (motion.enabled) 280 else 0, easing = MechEasing), label = "modelRowBg")
    val fg by animateColorAsState(if (selected) OnSignal else Ink, tween(if (motion.enabled) 280 else 0, easing = MechEasing), label = "modelRowFg")
    Row(
        Modifier.fillMaxWidth().heightIn(min = touch).testTag(Tags.modelRow(name)).clip(CutSmall)
            .drawBehind { efPressSweep(bg, Signal, press) }
            .efPressGraphics(source)
            .semantics { this.selected = selected }
            .clickable(interactionSource = source, indication = null, role = Role.Tab) { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, style = TextStyle(fontFamily = saira(600, 112f), fontSize = 13.sp, color = if (press.pressed) OnSignal else fg), maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Text(hint, style = MetaStyle.copy(color = if (press.pressed) OnSignal.copy(alpha = 0.7f) else if (selected) OnSignal.copy(alpha = 0.7f) else Dim))
    }
}

@Composable
internal fun AccountPage(prefs: Prefs) {
    val ctx = LocalContext.current
    var tick by remember { mutableStateOf(0) }
    val token = remember(tick) { prefs.dsToken }
    val scope = rememberCoroutineScope()
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
    ) { tick++ }
    LaunchedEffect(token) { if (token.isNotBlank()) AccountCache.ensure(token) }

    fun open(url: String) {
        runCatching {
            ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        }.onFailure { Toast.makeText(ctx, "这台设备没有浏览器", Toast.LENGTH_SHORT).show() }
    }

    Column(Modifier.fillMaxWidth()) {
        EfPanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(CutSmall).background(if (token.isNotBlank()) Signal else CardHi), contentAlignment = Alignment.Center) {
                    val av = AccountCache.avatar
                    if (av != null && token.isNotBlank()) {
                        androidx.compose.foundation.Image(
                            bitmap = av, contentDescription = "头像",
                            modifier = Modifier.size(52.dp).clip(CutSmall),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        )
                    } else {
                        Text(if (token.isNotBlank()) (AccountCache.name ?: "D").take(1) else "?", fontSize = 20.sp, color = if (token.isNotBlank()) OnSignal else Ink, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(AccountCache.name ?: if (token.isNotBlank()) "DeepSeek 用户" else "未登录", style = BodyStyle)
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
                Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                Spacer(Modifier.height(10.dp))
                EfEyebrow("// BALANCE", style = EyebrowStyle.copy(fontSize = 9.sp))
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        AccountCache.balance?.let {
                            it + if (AccountCache.currency == "CNY") " 元" else " " + AccountCache.currency
                        } ?: if (AccountCache.loading) "获取中…" else "—",
                        style = TextStyle(fontSize = 22.sp, color = Ink, fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f),
                    )
                    MiniAction(if (AccountCache.loading) "刷新中…" else "刷新", Dim) {
                        if (!AccountCache.loading) scope.launch { AccountCache.ensure(token, force = true) }
                    }
                }
            }
        }
        if (token.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            SettingRow("API 用量", "打开 DeepSeek 官方用量页") { open("https://platform.deepseek.com/usage") }
            SettingRow("充值", "打开 DeepSeek 官方充值页") { open("https://platform.deepseek.com/top_up") }
            SettingRow("账号设置", "打开官方控制台") { open("https://platform.deepseek.com") }
            if (AccountCache.error.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                EfNotice(AccountCache.error)
            }
            Spacer(Modifier.height(8.dp))
            MiniAction("退出登录", Dim) { prefs.dsToken = ""; AccountCache.clear(); tick++ }
        } else {
            Spacer(Modifier.height(12.dp))
            EfButton("用 DeepSeek 账号登录", onClick = { launcher.launch(android.content.Intent(ctx, LoginActivity::class.java)) },
                primary = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("会在应用内打开 platform.deepseek.com 授权页；密码只输入给 DeepSeek 官方页面", fontSize = 10.sp, color = Dim)
        }
    }
}

@Composable
internal fun AccountCard(prefs: Prefs, onClick: () -> Unit) {
    val token = prefs.dsToken
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    LaunchedEffect(token) { if (token.isNotBlank()) AccountCache.ensure(token) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = touch)
            .background(CommandBarRaised, CutSmall).border(1.dp, CommandBarText.copy(alpha = 0.18f), CutSmall)
            .semantics { contentDescription = "DeepSeek 账号" }
            .efPressGraphics(source)
            .clickable(interactionSource = source, indication = null, role = Role.Button) { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(CutSmall).background(if (token.isNotBlank()) Signal else CardHi),
            contentAlignment = Alignment.Center,
        ) {
            val av = AccountCache.avatar
            if (av != null) {
                androidx.compose.foundation.Image(
                    bitmap = av, contentDescription = "头像",
                    modifier = Modifier.size(38.dp).clip(CutSmall),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                )
            } else {
                Text(
                    if (token.isNotBlank()) (AccountCache.name ?: "D").take(1) else "?",
                    fontSize = 16.sp, color = if (token.isNotBlank()) OnSignal else Ink, fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(AccountCache.name ?: if (token.isNotBlank()) "DeepSeek 用户" else "未登录", fontSize = 13.sp, color = CommandBarText)
            Spacer(Modifier.height(3.dp))
            Text(
                if (token.isNotBlank()) "余额：" + (AccountCache.balance?.let { it + if (AccountCache.currency == "CNY") " 元" else " " + AccountCache.currency } ?: "获取中…")
                else "点这里登录 DeepSeek",
                style = TextStyle(fontSize = 10.sp, color = CommandBarText.copy(alpha = 0.58f)),
            )
        }
    }
}

private val ABOUT_CHANGELOG = """1.0.0
· 正式版发布；关于页查看更早更新展开/收起加动画

4.0.0-beta.29
· Shizuku 命令超时问题修复；历史消息不再套层、等高线轻量化、启动和滚动更顺；用量会话切换/附件面板/回到底部/⋯/刷新/关于页更新日志优化

4.0.0-beta.28
· 主题切换圆形扩散、侧边栏黄条、附件面板样式重做

4.0.0-beta.27
· 返回动画恢复（当前页右滑、目标页渐显）；模型面板/遮罩与设置通电时序按 skill 修正

4.0.0-beta.26
· 对话页等高线背景、消息底板与发出动画；设置/子页返回改成当前页向右滑出；按钮按压还原黄色擦入；模型页粘贴密钥行加保存按钮

4.0.0-beta.25
· 手表输入法不再自动弹出、密钥掩码显示、输入面板与消息操作行压缩；侧边栏式选项按压、等高线/看板页签/显示大小与字号滑杆、欢迎引导、保存动画、用量页重做、关于页性能

4.0.0-beta.24
· 侧边栏点击立即开始退出（去掉 180ms 等待），退场 240ms 播完再跳转；连点不会重复跳转
· 侧边栏逐行亮起按 skill 对齐为 320ms snap，38ms 错开，抽屉 360/240ms、遮罩 200/160ms

4.0.0-beta.23
· 按钮松开后黄底继续向右滑出，不再向左退回

4.0.0-beta.22
· 所有按钮按压松开后黄底 280ms 从右往左退回（不再瞬间消失）

4.0.0-beta.21
· 全部按钮按压统一照抄设置页返回键：黄底从左擦入 100ms、抬起 280ms 退回、下沉缩放 1.5%，去掉黑线和点击延迟
· 返回键恢复原样，黄底时箭头切墨色

4.0.0-beta.20
· 按钮按压按 skill 修正：黑线只随按下擦入出现并在末段淡出，抬起不再反向拖回；下沉缩放 100ms
· 返回键/顶栏模型胶囊/≡ 菜单/新对话等切换或打开界面的按钮：按压播完再收起高亮并切换，不再把黄块带进转场或被遮罩压暗
· 返回键黄底时箭头改墨色；思考胶囊去掉后缀等级文字，点击不再变宽变窄
· 关于页补全 beta.17~19 更新记录

4.0.0-beta.19
· 按压动画按 skill demo：3dp 黑色线带着黄色填充从左扫入（危险操作红色），按下 100ms / 抬起 280ms 退回，带下沉/缩放
· 设置页子页选中态改黄色（分段、模型行、会话行）；输入栏 思考/联网搜索 跟随筛选块同款切换动画
· 对话框背景加等高线、缩小；权限确认对话框禁止点空白/返回取消，参数文本截断

4.0.0-beta.18
· 按 endfield-ui 安卓端设计文档重做按钮按压：按下 100ms 实心黄从左擦入，抬起 280ms mech 退回，黄底内容切墨色
· 主按钮（黄底）按下叠 12% 墨色；去掉 Web/PC 端的缩放/下沉、移动白边亮条和半透明覆盖
· 顶栏 ≡ / 模型胶囊、模型行、对话框按钮、模型选择面板、发送/停止/附件等统一按压
· 保留按压锁存（快速点按也能看到），删除点击补发脉冲

4.0.0-beta.17
· 统一按压动画的中间版本（后回退，beta.18 重做）

4.0.0-beta.16
· 修复 // 眉标动画看不到：改为进入可见区域才启动 620ms 从左擦入，滚动到页内标题也会触发；聊天 READY 保持不动
· 设置行/会话行/侧边栏点击后先保留 180ms 按压反馈再执行跳转；侧边栏先等行反馈再关抽屉
· 设置页进场通电加快到 160ms，避免盖住眉标动画

4.0.0-beta.15
· 所有 // 眉标统一从左擦入，聊天 READY 除外
· 快速点击继续保留按压：所有自绘按钮/行/开关/筛选块/分段/返回/侧边栏/对话框按钮点击后补发按压脉冲
· 侧边栏行按下补背景反馈，仍保持 trace 色条 + 右移，不用黄色扫光

4.0.0-beta.14
· 侧边栏记录行去掉黄色扫光，改成和设置页选项一致的 trace 色条 + 右移 6px
· 对话框点按钮后先保留 160ms 按压反馈，再按 180ms mech 退出，避免按钮动画被截断
· 侧边栏账号卡去掉黄色覆盖

4.0.0-beta.13
· 修复快速点击看不到按压动画：按钮/记录行/开关/筛选块/分段/滑块/侧边栏点击后保留 180ms 按压视觉
· 侧边栏点击立即开始退出，面板 360/240ms、遮罩 200/160ms；行按压在抽屉退出期间继续显示

4.0.0-beta.12
· 设置行/返回键/侧边栏点击后旧页保留到换页转场结束
· 按钮/筛选块/分段/开关/返回键改为实心黄色擦入，避免半透明覆盖层看不见

4.0.0-beta.11
· 修复 MaterialTheme 覆盖 LocalIndication 导致普通控件没有按压反馈的问题
· 所有默认 clickable 现在统一下沉/缩放/黄色擦入亮边

4.0.0-beta.10
· 补齐全应用动效：欢迎页字标/提示/按钮入场，页面标题、分区标题、看板页签、输入框聚焦、提示条动画
· 所有可点击控件统一按下下沉/缩放/黄色擦入亮边；筛选块、分段、开关、滑块、整行开关补按压反馈
· 模型/工具/记忆/抽屉/模型对话框列表逐行亮起；记录行时长按 skill 调整
· 设置选项补说明文字，表单与分区视觉继续按 skill 收尾

4.0.0-beta.9
· 按 skill 重做模型与接口及设置页：看板、方形字段、筛选块、记录行、切角按钮与英文分区眉标
· 对话选项/显示/语音/工具/记忆/性能/用量/账号/关于统一版面
· 思考强度只在 DeepSeek 显示（对话框、聊天输入栏、对话选项）
· 补齐未打包修复：会话行 trace 按压、关于页更新记录拆块、表单 48dp、减少动画过渡

4.0.0-beta.8
· 记录行按压反馈改为 trace 色条 + 6px 短过渡，单击跳转，无长按
· 清理非交互容器切角；模型读取/工具策略按钮统一切角；数字动画回退到 beta.6 范围；抽屉副标题去掉过期日志

4.0.0-beta.7
· 触控热区统一到物理 48dp（手表整体缩放后仍达标）；主要数字接入落定动画
· 设置冲突/口径修正：只读自动允许、思考强度持久化、显示页真实会话预览、首页真实计数、模型页编辑中状态
· 长会话：Markdown 解析移出主线程、缓存改文本键并限内存、流式节流、缩略图缓存；后台完成/失败与等待确认通知
· 修复双击返回、自动跟随开关、删除会话释放运行层、登录 token 加密保存；移除工作区/旧调试死代码
· 本轮为开发版，未跑全量自动测试，先按 beta.7 体验验证

4.0.0-beta.6
· 修复 ShizukuProvider 导出标记导致的启动闪退；启动回归测试覆盖
· Shizuku shell 同时读取 stdout/stderr 并加超时，避免大输出卡死

4.0.0-beta.5
· 增加 Agent 运行期前台保活服务与通知；任务结束/停止后自动结束
· 补齐 StatRow 数字动画与图标按钮按压反馈

4.0.0-beta.4
· 所有 StatRow 真实数字统一落定动画；图标按钮接入黄色擦入按压反馈
· 按 skill 清理遗留圆角；验证完成绿/失败红产品覆盖

4.0.0-beta.3
· 模型页补搜索/思考/工具真实状态字段；显示页补记录行预览
· Shizuku API/provider/aidl/shared 接入，R8 缺失类修复

4.0.0-beta.2
· 尝试加入真实 Shizuku 授权与 shizuku_shell 工具；无授权失败，不伪造权限
· 不使用 Shizuku 时保持原有 App shell 路径

4.0.0-beta.1
· 4.0 统一终版：日志拆分、DSH 式过程事件、错误/流式修复、真实性能监测、动画与交互收尾
· 移除性能页上下文上限展示、WiFi SSID 工具与权限、高级调试入口；供应商按钮等宽
· 修复长 Markdown 显示星号：长文本改用后台解析，不再原样输出
· 欢迎页高亮条独立于文字扫出；输入框去掉无效 0 字计数

3.10.0
· 日志从聊天导出拆开：会话只导 MD+JSON，日志独立导出
· 修流式思维链默认收起点不开；性能页改为真实请求/工具/上下文/内存指标，删除重复统计
· 会话列表长按菜单改显式点击入口；高级调试页删掉局域网配对与云端构建
· Markdown 缓存与选择优化；记忆显示来源时间；数字落定覆盖页头字段与费用；按压反馈加重

3.9.0
· 记忆支持手动添加/编辑；滚动手势清除选择焦点；联网搜索文案与工具能力同步修正
· 3.8.0：DSH 式过程事件、错误修复、手表动画、下载/安装工具、导出日志合并、R8

3.8.0
· 消息过程按 DSH 方式有序保存：思考 / 运行 / 联网搜索分开，流式和导出同步
· 修复错误双写、空助手消息、重试与截断问题；完成=绿、失败=红
· 手表恢复完整动画：页面返回、设置通电、数字滚动、工具扫描；取消搜索强制 Flash
· 导出合并日志；可用工具加下载/安装；性能页加入真实指标；启用 R8 缩小包体

3.7.0
· 上下文固定 1M，移除 16k/32k/64k 选项
· 非聊天页继续补：设置行逐行亮起恢复；会话页头眉标；上下文 24 段真实使用条
· 欢迎页高亮条擦入、三色条扫过；对话框通电裁剪；主要按钮轻触感；按压擦入更明显

3.6.0
· 导出前二次确认（抽屉/会话列表/快捷命令）；导出结果可复制路径
· 聊天输入区重做：MESSAGE 标识、实时字数、黄色状态块、细线；统一对话框斜线纹头、标题细线和右对齐操作
· 设置进场通电展开加跟进运行线；欢迎页三色条扫过；按压擦入增强；行黄条 4dp

3.5.0
· 会话导出：抽屉新增“导出”入口；同时生成完整 Markdown 与排障 JSON（时间、模型、思考、工具参数/结果、用量、附件名），写入 Download/DSH-Lite/exports/，可复制路径
· 设置页进场：整页无滑动、无逐行，只做一次内容通电展开（大屏）；手表短淡入；根页面切换直接切换
· 非聊天页补工业元素：设置页头显示真实版本字段，分组标题带条目数与斜线纹带，会话行改为 No./日期/消息数记录行；会话页头显示会话总数

3.4.0
· 手表：整机 dp/字号整体收紧，隐藏系统状态/导航栏；聊天顶栏、输入栏、设置栏、抽屉、置底按钮按手表重排
· 抽屉去上下留白与头尾占位，内容贴满高度；设置首页逐行动画只在非手表使用
· 换页：手表直接切换，大屏只在短距离滑动；删除整屏斜切快门和双重运动
· 统一拉丁/数字字体为 Saira，中文回退系统字体；收紧行高；按压出现黄色擦入与行左侧色条
· 首屏入场、忙碌扫描、数字落定保留于大屏，手表减少重动效

3.3.0
· 宣传片动效：按压黄色擦入、单层斜切快门换页、首屏入场、处理中扫描条、置底按钮进退、设置逐行亮起、用量数字落定
· 流式期间联网搜索以工具卡实时出现；历史消息时间由系统提示提供
· 仍修复置底/跟随、READY 区域清理、会话空白占位、工具卡点击范围

3.2.2
· 流式输出时逐字强制贴底；移除 READY 左侧等高线装饰

3.2.1
· 修复置底/自动跟随：流式输出与忙碌条高度变化时持续贴底，移除消息入场动画；置底按钮立即到底
· 思考链/工具卡只有标题栏可展开，点内容不再误折叠；联网搜索以工具卡展示（服务端工具记录）
· 空白新对话切走即删、发首条消息才保留；删除 READY 上方斜线图案；输入栏按钮缩小并补按压反馈
· 系统提示告知模型联网搜索服务端工具；不要猜测历史消息时间；移除页面双重转场

3.2.0
· 侧边栏打开改为右半屏从左往右滑，去掉边缘滑动和右往左关闭；抽屉改深色编号导航，当前项黄块
· 联网搜索改用官方 deepseek_web_search；开启搜索时实际请求使用 deepseek-flash
· 聊天顶栏当前区黄块、空状态斜线纹/等高线、欢迎页实心+空心字标、设置记录行编号；Flash/Pro 文案去快强和点
· 新消息、忙碌条、发送/停止按钮、输入框聚焦、按钮/记录行按压反馈、页面斜切快门、空状态入场等动效补齐

3.1.0
· 移除顶部三色条；收窄模型名点击区域；中文统一系统字体，Saira 只留给英文眉标/模型名/数字
· 思考、工具和可用工具「详情」改为机械展开收起；消息 ⋯ 菜单改为贴在按钮旁的锚点弹出；模型选择去掉勾
· 显示页新增主题（跟随系统/浅色/深色）、字号（小/标准/大/特大）、消息密度（宽松/标准/紧凑）

3.0.0
· 终末地风格 UI：纸/墨底、单一荧光黄、切角与直角、Saira 字体、机械动效、自动明暗
· 聊天 / 抽屉 / 设置全部页面改版；移除旧项目入口；对话框加入退场动画

2.9.1
· 网络首包失败自动重试一次；语音滑条改为固定尺寸 thumb，按住不再变扁

2.9.0
· 单一蓝色强调、设置页图标分组、显示页预览；补上若干选中 / 弹窗 / 折叠动画"""

private val ABOUT_BLOCKS: List<Pair<String, String>> by lazy {
    ABOUT_CHANGELOG.split("\n\n").mapNotNull { block ->
        val lines = block.lines()
        if (lines.isEmpty() || lines.first().isBlank()) null
        else lines.first() to lines.drop(1).joinToString("\n")
    }
}

@Composable
internal fun AboutPage(onReplayGuide: () -> Unit) {
    var showAll by remember { mutableStateOf(false) }
    val visibleCount = if (showAll) ABOUT_BLOCKS.size else minOf(5, ABOUT_BLOCKS.size)
    LazyColumn(
        Modifier.fillMaxSize().background(Paper),
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(Modifier.fillMaxWidth()) {
                EfEyebrow("// DSH LITE", style = EyebrowStyle.copy(fontSize = 10.sp))
                Spacer(Modifier.height(2.dp))
                Text("DSH LITE " + BuildConfig.VERSION_NAME, style = DisplayStyle.copy(fontSize = 26.sp))
                Spacer(Modifier.height(12.dp))
                EfSectionTitle("// CHANGELOG")
            }
        }
        items(visibleCount, key = { ABOUT_BLOCKS[it].first }) { i ->
            val (title, body) = ABOUT_BLOCKS[i]
            Column(
                Modifier.fillMaxWidth().animateItem(
                    fadeInSpec = tween(320, easing = SnapEasing),
                    placementSpec = tween(240, easing = MechEasing),
                    fadeOutSpec = tween(180, easing = MechEasing),
                ),
            ) {
                Text(title, style = LabelStyle.copy(color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                if (body.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(body, style = MetaStyle.copy(lineHeight = 15.sp))
                }
            }
        }
        if (ABOUT_BLOCKS.size > 5) {
            item(key = "about-toggle") {
                androidx.compose.foundation.layout.Box(
                    Modifier.fillMaxWidth().animateItem(placementSpec = tween(240, easing = MechEasing)),
                ) {
                    EfButton(
                        if (showAll) "收起更早更新" else "查看更早更新（${ABOUT_BLOCKS.size - 5} 个版本）",
                        onClick = { showAll = !showAll },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth()) {
                EfSectionTitle("// LICENSE")
                Spacer(Modifier.height(4.dp))
                Text("界面字体 Saira 由 SIL Open Font License 1.1 授权，许可证已包含在应用内。", style = SmallStyle)
                Spacer(Modifier.height(8.dp))
                MiniAction("重看欢迎引导", Dim) { onReplayGuide() }
            }
        }
    }
}
