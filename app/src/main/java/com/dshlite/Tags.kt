package com.dshlite

/**
 * 界面元素的测试定位标记。
 * 只在代码里加 testTag，不改外观、不进语义树以外的行为，R8 会正常裁掉未用部分。
 */
internal object Tags {
    const val SETTINGS_ROOT = "settings_root"
    const val BACK = "back"
    const val SAVE = "save"
    const val SCROLL_DOWN = "scroll_down"
    const val INPUT_BAR = "input_bar"
    const val CHAT_LIST = "chat_list"
    const val INPUT = "chat_input"
    const val ATTACH = "chat_attach"
    const val SESSION_LIST = "session_list"
    const val NEW_SESSION = "new_session"
    const val SEARCH = "search"
    fun header(text: String): String = "hdr:$text"
    fun row(title: String): String = "row:$title"
    fun modelRow(name: String): String = "model:$name"
}
