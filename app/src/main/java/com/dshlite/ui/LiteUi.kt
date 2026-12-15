package com.dshlite.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 全 App 共用的颜色与尺寸。所有页面、气泡、对话框都从这里取值。 */
val Ink = Color(0xFFEDF2EE)
val Dim = Color(0xFF8A948E)
val Blue = Color(0xFF4D6BFE)
val BlueDim = Color(0xFF27336E)
val Card = Color(0xFF14161B)
val CardHi = Color(0xFF1C2029)
val Sheet = Color(0xFF101113)
val CodeBg = Color(0xFF15181B)
val DangerColor = Color(0xFFFF8B93)
val OkColor = Color(0xFF34C759)

val R = RoundedCornerShape(16.dp)
val RBig = RoundedCornerShape(24.dp)

/** 统一文字样式：正文 14/22，辅助文字 11/16，时间 10/14。 */
val BodyStyle = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, color = Ink)
val SmallStyle = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, color = Dim)
val MetaStyle = TextStyle(fontSize = 10.sp, lineHeight = 14.sp, color = Dim)
val LabelStyle = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, color = Dim)
val TitleStyle = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, color = Ink)

/** 动效总开关：prefs.animations 为 false 时所有页面切换都应走无动画分支。 */
data class LiteMotion(val enabled: Boolean)

val LocalMotion = staticCompositionLocalOf { LiteMotion(true) }
