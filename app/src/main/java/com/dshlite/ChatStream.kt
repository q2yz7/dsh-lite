package com.dshlite

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 流式输出的界面状态。只让流式气泡读取它，避免每个 delta 都让整个对话页重组。
 * 写入发生在主线程（由固定间隔的 ticker 合并刷新）。
 */
class StreamUiState {
    var content by mutableStateOf("")
    var reasoning by mutableStateOf("")
    /** 是否已有流式内容（只用于决定列表里要不要挂流式气泡，避免空列表项造成滚动抖动）。 */
    var active by mutableStateOf(false)
    val hasAny: Boolean get() = content.isNotEmpty() || reasoning.isNotEmpty()

    fun clear() {
        content = ""
        reasoning = ""
        active = false
    }
}

/** 流式刷新间隔（毫秒）：限制在 32..200ms，避免设置里出现 0 或过大值。 */
fun streamIntervalMs(value: Int): Long = value.coerceIn(32, 200).toLong()
