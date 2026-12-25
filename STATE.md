# 当前状态

- 版本：4.0.0-beta.7（versionCode 69）
- 状态：开发版已编译并打包；本轮只跑过 `WatchUiCheckTest`（通过），全量测试和真机验收未做
- 最新修复：物理 48dp 热区、主要数字动画、设置冲突/口径、显示页真实预览、长会话性能、后台通知、功能 bug 与死代码清理
- 测试包：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.7/DSH-Lite-4.0.0-beta.7-watch.apk`
- SHA-256：59bf2bbb6483380bf6b3992e7e923ba673491b9c17e6ba01b4baad484224244c
- 当前权威进度：见 `progress.md` / `HANDOVER.md`
- 待真机验证：Shizuku 授权并调用 `shizuku_shell`、平板长会话滚动、安装后存储占用
- 坑：release 固定 debug 签名（1BE8071C），换签名只能卸载重装会丢会话；本机内存紧，release 只跑一个
