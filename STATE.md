# 当前状态

- 版本：4.0.0-beta.6（versionCode 68）
- 状态：代码、自动测试和 release 构建完成；3 项真机验证未完成，不能标为最终完成
- 最新修复：beta.5 的 `ShizukuProvider` `exported=false` 导致启动即闪退，beta.6 已改为 `true`（权限仍是 `INTERACT_ACROSS_USERS_FULL`）；新增启动回归测试
- 测试包：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.6/DSH-Lite-4.0.0-beta.6-watch.apk`
- SHA-256：`47fa1a90f17ff7cfba459374c3a15b9f4be85b5792190d11964c35d0c8ead520`
- 当前权威进度：见 `progress.md` / `HANDOVER.md`
- 待真机验证：Shizuku 授权并调用 `shizuku_shell`、平板长会话滚动、安装后存储占用
- 坑：release 固定 debug 签名（1BE8071C），换签名只能卸载重装会丢会话；本机内存紧，release 只跑一个
