package com.dshlite.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Endfield 主题令牌：颜色随 EfRuntime 切换；旧命名保留给现有组件。
val Paper get() = EfRuntime.colors.paper
val Panel get() = EfRuntime.colors.panel
val Chip get() = EfRuntime.colors.chip
val Rule get() = EfRuntime.colors.rule
val Trace get() = EfRuntime.colors.trace
val Scrim get() = EfRuntime.colors.scrim
val Ink2 get() = EfRuntime.colors.ink2

val Ink get() = EfRuntime.colors.ink
val Dim get() = EfRuntime.colors.ink2
val Blue get() = EfRuntime.colors.ink
val BlueDim get() = EfRuntime.colors.chip
val BlueLight get() = EfRuntime.colors.ink
val Card get() = EfRuntime.colors.panel
val CardHi get() = EfRuntime.colors.chip
val Sheet get() = EfRuntime.colors.panel
val CodeBg get() = EfRuntime.colors.chip
val DangerColor get() = EfRuntime.colors.danger
val SuccessColor get() = if (EfRuntime.dark) Color(0xFF6FCF97) else Color(0xFF1F8F5F)
val OkColor get() = EfRuntime.colors.trace
val WarnColor get() = EfRuntime.colors.trace
val Hairline get() = EfRuntime.colors.rule

// 全部直角：交互元素的切角用 CutSmall / CutButton；不再用圆角。
val R = RoundedCornerShape(0.dp)
val RBig = RoundedCornerShape(0.dp)

val BodyStyle get() = TextStyle(fontSize = 16.sp, lineHeight = 27.sp, color = Ink)
val SmallStyle get() = TextStyle(fontSize = 12.sp, lineHeight = 18.sp, color = Dim)
val MetaStyle get() = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, color = Dim, fontFeatureSettings = "tnum")
val LabelStyle get() = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = Dim, fontWeight = FontWeight.SemiBold)
val TitleStyle get() = TextStyle(fontSize = 20.sp, lineHeight = 27.sp, color = Ink, fontWeight = FontWeight.Bold)
val DisplayStyle get() = TextStyle(fontFamily = saira(800, 112f), fontSize = 28.sp, lineHeight = 32.sp, color = Ink, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")
val StatusTitleStyle get() = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, color = Ink, fontWeight = FontWeight.Bold)
val NumStyle get() = TextStyle(fontFamily = saira(600, 112f), fontSize = 11.sp, lineHeight = 15.sp, color = Dim, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum")
val EyebrowStyle get() = TextStyle(fontFamily = saira(600, 125f), fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 1.54.sp, color = Dim, fontWeight = FontWeight.SemiBold)

data class LiteMotion(val enabled: Boolean)
val LocalMotion = staticCompositionLocalOf { LiteMotion(true) }
