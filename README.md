# DSH Lite

手表优先的 DSH 客户端（最小可用版）。

- 单 Activity + Jetpack Compose，minSdk 26（OPPO Watch 2 的 Android 8.1 / API 27 可直接跑）
- 纯黑背景，省电
- OpenAI 兼容接口，流式输出；key 在设置页自己填，不写进代码
- 语音输入走系统 SpeechRecognizer（没有识别的设备自动降级为文字输入）

## 构建

推送到 GitHub 后由 Actions 自动出 `app-debug.apk`，在 Actions 页面下载 artifact。

## 状态

v0.1.0 — 设置页 + 聊天 + 流式 + 语音入口
