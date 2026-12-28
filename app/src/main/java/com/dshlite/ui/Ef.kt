@file:Suppress("DEPRECATION", "DEPRECATION_ERROR")
package com.dshlite.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import kotlin.random.Random
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.IndicationInstance
import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.Stable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.dshlite.R as AppR
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

@Immutable
data class EfColors(
    val paper: Color, val panel: Color, val ink: Color, val ink2: Color,
    val rule: Color, val chip: Color, val signal: Color, val onSignal: Color,
    val trace: Color, val tagBg: Color, val tagFg: Color, val danger: Color, val scrim: Color,
)

val EfLight = EfColors(
    paper = Color(0xFFF4F4F2), panel = Color(0xFFFFFFFF), ink = Color(0xFF161616), ink2 = Color(0xFF5C5C5C),
    rule = Color(0xFFD9D9D6), chip = Color(0xFFE4E4E0), signal = Color(0xFFFFFA00), onSignal = Color(0xFF161616),
    trace = Color(0xFF161616), tagBg = Color(0xFF161616), tagFg = Color(0xFFFFFFFF),
    danger = Color(0xFFB3261E), scrim = Color(0x99161616),
)
val EfDark = EfColors(
    paper = Color(0xFF191919), panel = Color(0xFF222222), ink = Color(0xFFEDEDED), ink2 = Color(0xFFA3A3A3),
    rule = Color(0xFF353535), chip = Color(0xFF2E2E2E), signal = Color(0xFFFFFA00), onSignal = Color(0xFF161616),
    trace = Color(0xFFFFFA00), tagBg = Color(0xFF3A3A3A), tagFg = Color(0xFFEDEDED),
    danger = Color(0xFFFF8A7A), scrim = Color(0xA0000000),
)

val Signal = Color(0xFFFFFA00)
val OnSignal = Color(0xFF161616)
val CommandBar = Color(0xFF161616)
val CommandBarText = Color(0xFFEDEDED)
val CommandBarRaised = Color(0xFF242424)
val TriA = Color(0xFFFF00F0)
val TriB = Color(0xFFFFFA00)
val TriC = Color(0xFF00FFA2)

object EfThemeRevealOrigin {
    var x: Float = Float.NaN
    var y: Float = Float.NaN
}

object EfRuntime {
    var colors by mutableStateOf(EfLight)
    var dark by mutableStateOf(false)
}

val LocalEf = staticCompositionLocalOf { EfLight }

val SnapEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
val MechEasing = CubicBezierEasing(0.7f, 0f, 0.2f, 1f)
val EaseEasing = CubicBezierEasing(0.2f, 0.7f, 0.1f, 1f)

private val efFontCache = HashMap<Pair<Int, Float>, FontFamily>()

@OptIn(ExperimentalTextApi::class)
fun saira(weight: Int, width: Float = 100f): FontFamily {
    val key = weight to width
    return efFontCache.getOrPut(key) {
        FontFamily(
            Font(
                AppR.font.saira,
                weight = FontWeight(weight),
                variationSettings = FontVariation.Settings(FontVariation.weight(weight), FontVariation.width(width)),
            ),
        )
    }
}

val EfUiFont = saira(600, 112f)
val EfLabelFont = saira(600, 125f)
val EfBodyFont = FontFamily.Default

private fun efText(size: Int, line: Int, weight: FontWeight = FontWeight.Normal, font: FontFamily = EfBodyFont, color: Color? = null, spacing: Float = 0f) = TextStyle(
    fontFamily = font,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
    color = color ?: Color.Unspecified,
)

val EfTypography = Typography(
    displayLarge = efText(34, 40, FontWeight.Bold, saira(800, 112f)),
    displayMedium = efText(28, 34, FontWeight.Bold, saira(800, 112f)),
    displaySmall = efText(24, 30, FontWeight.Bold, saira(700, 112f)),
    headlineLarge = efText(26, 32, FontWeight.Bold),
    headlineMedium = efText(22, 28, FontWeight.Bold),
    headlineSmall = efText(19, 25, FontWeight.Bold),
    titleLarge = efText(20, 27, FontWeight.Bold),
    titleMedium = efText(16, 22, FontWeight.SemiBold),
    titleSmall = efText(14, 20, FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = EfBodyFont, fontSize = 16.sp, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontFamily = EfBodyFont, fontSize = 14.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontFamily = EfBodyFont, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = efText(14, 20, FontWeight.Bold),
    labelMedium = efText(12, 16, FontWeight.SemiBold),
    labelSmall = efText(11, 15, FontWeight.Medium),
)

private val EfShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp), small = RoundedCornerShape(0.dp), medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp), extraLarge = RoundedCornerShape(0.dp),
)

/**
 * 按压视觉锁存：直接监听 PressInteraction，快速点按也能在抬起后保留 holdMs，
 * 不会因为按下/抬起落在同一帧而被 Compose 合并掉。
 */
@Composable
fun rememberPressLatch(source: InteractionSource, holdMs: Long = 180L): Boolean {
    val motion = LocalMotion.current
    var visual by remember { mutableStateOf(false) }
    LaunchedEffect(source, motion.enabled) {
        var token = 0
        source.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    token++
                    visual = true
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    token++
                    val mine = token
                    launch {
                        if (motion.enabled) delay(holdMs)
                        if (token == mine) visual = false
                    }
                }
            }
        }
    }
    return visual
}

/** 通用按压视觉：与设置页返回键一致——按下黄底擦入 100ms、抬起退回 280ms，锁存 180ms。 */
@Stable
class EfPress internal constructor(
    internal val latched: MutableState<Boolean>,
    internal val wipeState: State<Float>,
) {
    val pressed: Boolean get() = latched.value
    val wipe: Float get() = wipeState.value
}

@Composable
fun rememberEfPress(source: InteractionSource): EfPress {
    val motion = LocalMotion.current
    val latched = remember { mutableStateOf(false) }
    LaunchedEffect(source, motion.enabled) {
        var token = 0
        source.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    token++
                    latched.value = true
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    token++
                    val mine = token
                    launch {
                        if (motion.enabled) delay(180)
                        if (token == mine) latched.value = false
                    }
                }
            }
        }
    }
    val wipeState = animateFloatAsState(
        if (latched.value) 1f else 0f,
        tween(if (!motion.enabled) 0 else if (latched.value) 100 else 280, easing = MechEasing),
        label = "efPressWipe",
    )
    return EfPress(latched, wipeState)
}

/** 记录行/选项统一按压：左边 trace 条 4dp（200ms snap）+ 整行右移 6dp（250ms snap）。 */
@Stable
class EfRowPress internal constructor(val pressed: Boolean, val bar: Float, val shift: Dp)

@Composable
fun rememberEfRowPress(source: InteractionSource): EfRowPress {
    val motion = LocalMotion.current
    val pressed = rememberPressLatch(source)
    val bar by animateFloatAsState(if (pressed) 1f else 0f, tween(if (motion.enabled) 200 else 0, easing = SnapEasing), label = "rowBar")
    val shift by animateDpAsState(if (pressed) 6.dp else 0.dp, tween(if (motion.enabled) 250 else 0, easing = SnapEasing), label = "rowShift")
    return EfRowPress(pressed, bar, shift)
}

/** 按钮按压：和设置页返回键同一套——按下时底色从左擦入，抬起退回，不加黑线。 */
fun DrawScope.efPressSweep(rest: Color, fill: Color, press: EfPress) {
    if (rest != Color.Transparent) drawRect(rest)
    val f = press.wipe.coerceIn(0f, 1f)
    if (f <= 0f) return
    val w = size.width * f
    // 按下：从左擦入；松开：继续向右滑出（左边界向右走），不从左边退回
    val x = if (press.pressed) 0f else size.width - w
    drawRect(fill, topLeft = androidx.compose.ui.geometry.Offset(x, 0f), size = androidx.compose.ui.geometry.Size(w, size.height))
}

/** 全局按压反馈：不用 Material 涟漪，按下时实心黄从左擦入（画在内容下面），抬起 280ms 退回。 */
@Suppress("DEPRECATION")
private object EfPressIndication : Indication {
    @Composable
    override fun rememberUpdatedInstance(interactionSource: InteractionSource): IndicationInstance {
        val press = rememberEfPress(interactionSource)
        return remember(press) {
            object : IndicationInstance {
                override fun ContentDrawScope.drawIndication() {
                    efPressSweep(Color.Transparent, Signal, press)
                    this@drawIndication.drawContent()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EfTheme(dark: Boolean, content: @Composable () -> Unit) {
    val c = if (dark) EfDark else EfLight
    EfRuntime.colors = c
    EfRuntime.dark = dark
    val scheme = if (dark) darkColorScheme(
        primary = c.ink, onPrimary = c.paper, primaryContainer = c.chip, onPrimaryContainer = c.ink,
        secondary = Signal, onSecondary = OnSignal, background = c.paper, onBackground = c.ink,
        surface = c.panel, onSurface = c.ink, surfaceVariant = c.chip, onSurfaceVariant = c.ink2,
        outline = c.rule, outlineVariant = c.rule, error = c.danger, onError = c.panel,
    ) else lightColorScheme(
        primary = c.ink, onPrimary = c.paper, primaryContainer = c.chip, onPrimaryContainer = c.ink,
        secondary = Signal, onSecondary = OnSignal, background = c.paper, onBackground = c.ink,
        surface = c.panel, onSurface = c.ink, surfaceVariant = c.chip, onSurfaceVariant = c.ink2,
        outline = c.rule, outlineVariant = c.rule, error = c.danger, onError = c.panel,
    )
    MaterialTheme(colorScheme = scheme, typography = EfTypography, shapes = EfShapes) {
        CompositionLocalProvider(
            LocalEf provides c,
            LocalIndication provides EfPressIndication,
            LocalRippleConfiguration provides null,
            LocalTextStyle provides TextStyle(
                fontFamily = saira(500, 100f),
                color = c.ink,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontFeatureSettings = "tnum",
            ),
        ) {
            content()
        }
    }
}

@Composable
fun EfSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, enabled: Boolean = true, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val motion = LocalMotion.current
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    val bg by animateColorAsState(if (checked) Signal else EfRuntime.colors.chip, tween(if (motion.enabled) 280 else 0, easing = MechEasing), label = "efSwitchBg")
    val offset by animateDpAsState(if (checked) 22.dp else 4.dp, tween(if (motion.enabled) 280 else 0, easing = MechEasing), label = "efSwitchThumb")
    Box(
        modifier
            .size(width = maxOf(52f, touch.value).dp, height = touch)
            .semantics {
                if (contentDescription != null) this.contentDescription = contentDescription
                stateDescription = if (checked) "开启" else "关闭"
            }
            .drawBehind { efPressSweep(Color.Transparent, Signal, press) }
            .efPressGraphics(source)
            .then(
                if (onCheckedChange != null) Modifier.clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }
                else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.width(42.dp).height(22.dp).clip(CutSmall).background(bg)) {
            Box(Modifier.padding(start = offset).align(Alignment.CenterStart).size(14.dp).background(if (checked) OnSignal else EfRuntime.colors.ink))
        }
    }
}

@Composable
fun EfButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, primary: Boolean = false, danger: Boolean = false, enabled: Boolean = true) {
    val c = LocalEf.current
    val motion = LocalMotion.current
    val view = LocalView.current
    val touch = minTouchDp()
    val source = remember { MutableInteractionSource() }
    val press = rememberEfPress(source)
    val pressed = press.pressed
    val rest = if (primary) Signal else c.chip
    val fill = when { primary -> c.ink.copy(alpha = 0.12f); danger -> c.danger; else -> Signal }
    val fg = when { pressed && danger -> c.panel; pressed || primary -> OnSignal; danger -> c.danger; else -> c.ink }
    Box(
        modifier.heightIn(min = touch).clip(CutButton)
            .drawBehind { efPressSweep(rest, fill, press) }
            .efPressGraphics(source)
            .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = {
                if (primary) runCatching { view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP) }
                onClick()
            })
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Text(label, style = TextStyle(fontSize = 13.sp, color = fg, fontWeight = FontWeight.Bold))
    }
}

/** 自定义按压控件共用：按下缩小 1.5% 并下沉 1px，松手恢复。 */
@Composable
fun Modifier.efPressGraphics(
    source: InteractionSource,
    sink: Boolean = true,
    scaleDown: Float = 0.985f,
): Modifier {
    val motion = LocalMotion.current
    val pressed = rememberPressLatch(source)
    val scale by animateFloatAsState(
        if (pressed) scaleDown else 1f,
        tween(if (!motion.enabled) 0 else if (pressed) 100 else 280, easing = MechEasing),
        label = "efPressScale",
    )
    val sinkDp by animateDpAsState(
        if (pressed && sink) 1.dp else 0.dp,
        tween(if (!motion.enabled) 0 else if (pressed) 100 else 280, easing = MechEasing),
        label = "efPressSink",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale; translationY = sinkDp.toPx() }
}

/**
 * 当前界面可能整体缩小过 dpScale（手表/小屏），这里反算一个布局尺寸，
 * 使点击区域在真实屏幕上仍然是至少 48 物理 dp。
 */
@Composable
fun minTouchDp(): Dp {
    val scaled = LocalDensity.current.density
    val base = LocalContext.current.resources.displayMetrics.density
    if (scaled <= 0f || base <= 0f) return 48.dp
    val ratio = (scaled / base).coerceIn(0.5f, 2f)
    return (48f / ratio).dp
}

/** 表单控件用：把 Material 默认高度补到物理 48dp。 */
@Composable
fun Modifier.minTouchHeight(): Modifier = heightIn(min = minTouchDp())

/** 标题/字标从左向右推入：只裁切绘制，不改布局。 */
fun Modifier.efDriveReveal(progress: Float): Modifier = drawWithContent {
    val p = progress.coerceIn(0f, 1f)
    if (p >= 1f) drawContent()
    else if (p > 0f) clipRect(right = size.width * p) { this@drawWithContent.drawContent() }
}

/** `//` 眉标统一从左擦入，除聊天 READY 外所有眉标都用它。 */
@Composable
fun EfEyebrow(text: String, modifier: Modifier = Modifier, style: TextStyle = EyebrowStyle) {
    val motion = LocalMotion.current
    val view = LocalView.current
    var shown by remember { mutableStateOf(false) }
    val drive by animateFloatAsState(
        if (shown) 1f else 0f,
        tween(if (motion.enabled) 620 else 0, easing = MechEasing),
        label = "eyebrowDrive",
    )
    androidx.compose.material3.Text(
        text,
        style = style,
        modifier = modifier.onGloballyPositioned { coords ->
            if (!shown) {
                val y = coords.positionInWindow().y
                if (y + coords.size.height > 0f && y < view.height) shown = true
            }
        }.efDriveReveal(drive),
    )
}

/** 终末地看板：白板，顶边 5dp 粗墨页签，右下切角。触屏不做悬停伸开。 */
@Composable
fun EfPanel(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().clip(CutPanel).background(Card).border(1.dp, Hairline, CutPanel)
    ) {
        Box(Modifier.fillMaxWidth().height(5.dp).background(Card)) {
            Box(Modifier.fillMaxWidth(0.14f).fillMaxHeight().background(Ink))
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), content = content)
    }
}

/** 设置页的英文分区眉标，后接一条细线。 */
@Composable
fun EfSectionTitle(text: String, modifier: Modifier = Modifier) {
    val motion = LocalMotion.current
    val view = LocalView.current
    var shown by remember { mutableStateOf(false) }
    val reveal by animateFloatAsState(
        if (shown) 1f else 0f,
        tween(if (motion.enabled) 620 else 0, easing = MechEasing),
        label = "sectionReveal",
    )
    val shift by animateDpAsState(
        if (shown) 0.dp else 8.dp,
        tween(if (motion.enabled) 620 else 0, easing = MechEasing),
        label = "sectionShift",
    )
    Row(
        modifier.fillMaxWidth().onGloballyPositioned { coords ->
            if (!shown) {
                val y = coords.positionInWindow().y
                if (y + coords.size.height > 0f && y < view.height) shown = true
            }
        }.graphicsLayer { alpha = reveal; translationX = shift.toPx() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Text(text, style = EyebrowStyle, modifier = Modifier.efDriveReveal(reveal))
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.weight(1f).height(1.dp).background(Hairline).graphicsLayer {
                scaleX = reveal
                transformOrigin = TransformOrigin(0f, 0.5f)
            },
        )
    }
}

/**
 * 只有用户手指点下才允许获得焦点的修饰器。
 * Android 8.1 手表在隐藏系统栏/窗口获得焦点时会把焦点塞给第一个输入框，
 * 这里默认 canFocus=false，手指按下才临时允许，并且失焦后重新锁上。
 */
@Composable
fun Modifier.efTapToFocus(requester: FocusRequester): Modifier {
    val armed = remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    return this
        .focusRequester(requester)
        .focusProperties { canFocus = armed.value }
        .onFocusChanged {
            if (it.isFocused) {
                focused = true
            } else if (focused) {
                focused = false
                armed.value = false
            }
        }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                    if (ev.type == PointerEventType.Press) armed.value = true
                }
            }
        }
}

/** 方角输入框：标签在上，白底细线，聚焦时底边 2dp trace。单行垂直居中，多行顶对齐。 */
@Composable
fun EfTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    secret: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    val requester = remember { FocusRequester() }
    val touch = minTouchDp()
    val motion = LocalMotion.current
    val focusLine by animateFloatAsState(
        if (focused) 1f else 0f,
        tween(if (motion.enabled) 180 else 0, easing = SnapEasing),
        label = "fieldFocusLine",
    )
    Column(modifier) {
        androidx.compose.material3.Text(label, style = LabelStyle.copy(fontSize = 13.sp))
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().heightIn(min = touch).background(Card).border(1.dp, Hairline, R)) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().heightIn(min = touch)
                    .efTapToFocus(requester)
                    .onFocusChanged { focused = it.isFocused },
                singleLine = singleLine,
                maxLines = maxLines,
                visualTransformation = if (secret && !revealed) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, color = Ink),
                cursorBrush = SolidColor(Ink),
                decorationBox = { inner ->
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = touch).padding(
                            start = 12.dp,
                            end = if (secret) 56.dp else 12.dp,
                            top = if (singleLine) 0.dp else 10.dp,
                            bottom = if (singleLine) 0.dp else 10.dp,
                        ),
                        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                    ) { inner() }
                },
            )
            if (secret) {
                androidx.compose.material3.Text(
                    if (revealed) "隐藏" else "显示",
                    style = TextStyle(fontSize = 10.sp, color = Ink2),
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button) {
                            revealed = !revealed
                        },
                )
            }
            Box(
                Modifier.align(Alignment.BottomStart).fillMaxWidth().height(2.dp).background(Trace).graphicsLayer {
                    scaleX = focusLine
                    transformOrigin = TransformOrigin(0f, 0.5f)
                },
            )
        }
    }
}

/** 提示：白底细框，前面一面黄色小旗。错误/注意都用这个，不用红色。 */
@Composable
fun EfNotice(text: String, modifier: Modifier = Modifier) {
    val motion = LocalMotion.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val wipe by animateFloatAsState(
        if (shown) 1f else 0f,
        tween(if (motion.enabled) 280 else 0, easing = MechEasing),
        label = "noticeWipe",
    )
    Row(
        modifier.fillMaxWidth().drawWithContent {
            clipRect(right = size.width * wipe) { this@drawWithContent.drawContent() }
        }.background(Card).border(1.dp, Hairline, R)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).background(Signal))
        Spacer(Modifier.width(8.dp))
        androidx.compose.material3.Text(text, style = MetaStyle.copy(color = Ink))
    }
}

@Composable
fun EfTriStrip(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(3.dp)) {
        Box(Modifier.weight(1f).fillMaxHeight().background(TriA))
        Box(Modifier.weight(1f).fillMaxHeight().background(TriB))
        Box(Modifier.weight(1f).fillMaxHeight().background(TriC))
    }
}

fun Modifier.efHatch(color: Color, step: androidx.compose.ui.unit.Dp = 9.2.dp) = drawBehind {
    val s = step.toPx()
    var x = -size.height
    while (x < size.width) {
        drawLine(color, androidx.compose.ui.geometry.Offset(x, size.height), androidx.compose.ui.geometry.Offset(x + size.height, 0f), 1.5.dp.toPx())
        x += s
    }
}


/** skill 的真实等高线（contour-a.svg），墨色 9%，只放在对话页空状态一处。 */
@Composable
fun EfContour(modifier: Modifier = Modifier, color: Color = LocalEf.current.ink) {
    val c = color.copy(alpha = 0.09f)
    Box(modifier.drawWithCache {
        val stroke = Stroke(1.dp.toPx())
        val paths = ArrayList<Path>(22)
        fun field(originX: Float, originY: Float, reach: Float, dir: Float, seed: Double) {
            for (i in 0 until 11) {
                val r = reach * (0.18f + i * 0.075f)
                val path = Path()
                for (a in 0..60) {
                    val t = a / 60.0 * Math.PI / 2.0
                    val wobble = (1.0 + 0.07 * kotlin.math.sin(t * 5 + seed + i * 0.6) + 0.04 * kotlin.math.sin(t * 11 + seed * 2)).toFloat()
                    val x = originX - dir * kotlin.math.cos(t).toFloat() * r * wobble
                    val y = originY + dir * kotlin.math.sin(t).toFloat() * r * wobble * 0.85f
                    if (a == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                paths.add(path)
            }
        }
        field(size.width, 0f, size.width * 0.8f, 1f, 3.1)
        field(0f, size.height, size.width * 0.9f, -1f, 7.7)
        onDrawBehind { paths.forEach { drawPath(it, c, style = stroke) } }
    })
}

/** 新页面用斜切快门从右推入（360ms，mech）；减少动效时直接显示。 */
@Composable
fun Modifier.efShutterIn(enabled: Boolean): Modifier {
    val motion = LocalMotion.current
    val progress = remember { Animatable(if (enabled && motion.enabled) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (enabled && motion.enabled) {
            progress.animateTo(1f, tween(360, easing = MechEasing))
        }
    }
    return drawWithContent {
        if (progress.value >= 0.999f) {
            drawContent()
        } else {
            val w = size.width
            val h = size.height
            val left = w * (1f - progress.value)
            val skew = h * 0.45f
            val path = Path().apply {
                moveTo(w, 0f)
                lineTo(left - skew, 0f)
                lineTo(left, h)
                lineTo(w, h)
                close()
            }
            clipPath(path) { this@drawWithContent.drawContent() }
        }
    }
}


/** LazyColumn item 内无法解析到 ColumnScope 的 AnimatedVisibility，用普通 top-level 入口。 */
@Composable
fun EfAppear(visible: Boolean, enter: androidx.compose.animation.EnterTransition, exit: androidx.compose.animation.ExitTransition = androidx.compose.animation.fadeOut(), content: @Composable androidx.compose.animation.AnimatedVisibilityScope.() -> Unit) {
    androidx.compose.animation.AnimatedVisibility(visible = visible, enter = enter, exit = exit, content = content)
}

/** 列表行一次入场：逐行右移并亮起，最多 6 行后不再拉长。 */
@Composable
fun EfReveal(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val motion = LocalMotion.current
    var shown by remember { mutableStateOf(!motion.enabled) }
    LaunchedEffect(Unit) {
        if (motion.enabled) {
            delay((index.coerceIn(0, 6) * 38).toLong())
            shown = true
        }
    }
    val alpha by animateFloatAsState(if (shown) 1f else 0f, tween(if (motion.enabled) 320 else 0, easing = SnapEasing), label = "revealAlpha")
    val shift by animateDpAsState(if (shown) 0.dp else 10.dp, tween(if (motion.enabled) 320 else 0, easing = SnapEasing), label = "revealShift")
    Box(modifier.graphicsLayer { this.alpha = alpha; translationX = shift.toPx() }) { content() }
}

/** 新消息入场（只播一次）：320ms snap，透明度 + 自下而上 10dp。 */
@Composable
fun EfMessageIn(animate: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val motion = LocalMotion.current
    var shown by remember { mutableStateOf(!animate || !motion.enabled) }
    var done by remember { mutableStateOf(!animate || !motion.enabled) }
    LaunchedEffect(animate, motion.enabled) {
        if (animate && motion.enabled) {
            shown = true
            delay(320)
            done = true
        }
    }
    val alpha by animateFloatAsState(
        if (shown) 1f else 0f,
        tween(if (motion.enabled) 320 else 0, easing = SnapEasing),
        label = "msgInAlpha",
    )
    val shift by animateDpAsState(
        if (shown) 0.dp else 10.dp,
        tween(if (motion.enabled) 320 else 0, easing = SnapEasing),
        label = "msgInShift",
    )
    // 历史消息、动画结束后的消息都不再创建 graphicsLayer，避免每条消息多一层离屏层。
    val layer = if (animate && !done && motion.enabled) {
        Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = shift.toPx()
        }
    } else Modifier
    Box(modifier.then(layer)) { content() }
}

/** 大数字落定：首次出现时用随机数字滚动，最终停在真值；只做一次。 */
@Composable
fun EfScrambleNumber(value: Long, style: TextStyle, modifier: Modifier = Modifier) {
    val motion = LocalMotion.current
    val finalText = value.toString()
    var text by remember { mutableStateOf(if (motion.enabled) "0".repeat(finalText.length) else finalText) }
    LaunchedEffect(value) {
        if (!motion.enabled) { text = finalText; return@LaunchedEffect }
        var tick = 0
        val steps = 14
        while (tick < steps) {
            val keep = (tick * finalText.length / steps).coerceIn(0, finalText.length)
            val random = buildString {
                repeat(finalText.length - keep) { append(if (tick > steps - 4) finalText[keep + it] else Random.nextInt(10)) }
            }
            text = finalText.take(keep) + random
            tick++
            delay(30)
        }
        text = finalText
    }
    androidx.compose.material3.Text(text, style = style, modifier = modifier, maxLines = 1)
}

/** 任意含数字的文本：首次出现时数字乱码落定，非数字部分保持不变。 */
@Composable
fun EfScrambleText(
    value: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val motion = LocalMotion.current
    var text by remember(value) { mutableStateOf(value) }
    LaunchedEffect(value) {
        if (!motion.enabled || value.none { it.isDigit() }) { text = value; return@LaunchedEffect }
        repeat(10) { tick ->
            text = value.mapIndexed { i, c ->
                if (c.isDigit() && i >= value.length * tick / 10) (Random.nextInt(10) + '0'.code).toChar() else c
            }.joinToString("")
            delay(32)
        }
        text = value
    }
    androidx.compose.material3.Text(text, style = style, modifier = modifier, maxLines = maxLines, overflow = overflow)
}

val CutSmall = CutCornerShape(bottomEnd = 7.dp)
val CutButton = CutCornerShape(bottomEnd = 8.dp)
val CutPanel = CutCornerShape(bottomEnd = 26.dp)
val CutSheet = CutCornerShape(topStart = 26.dp)
