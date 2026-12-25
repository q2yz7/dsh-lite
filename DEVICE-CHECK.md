# DSH Lite 4.0.0-beta.6 真机验收清单

> 目标：确认 beta.5 的启动闪退已修复，并完成最后 3 项真机验证。
> 不需要 PC；每项只记录实际看到的结果，没做或失败就照实写。

## 0. 先确认能打开

安装：
`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.6/DSH-Lite-4.0.0-beta.6-watch.apk`

SHA-256：
`47fa1a90f17ff7cfba459374c3a15b9f4be85b5792190d11964c35d0c8ead520`

- 覆盖安装（同签名，保留会话）。
- 打开后应进入欢迎页或聊天页。
- 如果仍打不开，请记下：手机/手表型号、Android 版本、是“安装失败”还是“点开闪退”、报错原文或截图。

## 1. Shizuku（有 Shizuku 的设备才做）

1. 设备上已安装并运行 Shizuku，且允许 DSH Lite 使用。
2. 打开 DSH Lite：设置 → 可用工具，看 Shizuku 状态和版本。
3. 点“授权”，按 Shizuku 提示允许。
4. 让模型执行 `shizuku_shell`，命令用 `id` 或 `getprop ro.build.version.sdk`。
5. 记录：状态文字（是否含版本号）、授权结果、工具返回原文。

失败时同时记录：设备 Android 版本、Shizuku 版本、授权页状态、报错原文。
Android 8.1 不能本机自启 Shizuku，需要 ADB/root 启动；没条件时记为“环境不具备”，不要算成 App 失败。

## 2. 平板长会话

1. 打开一个消息多的会话（记录大概消息数、最长一条的字数）。
2. 上下快速滚动几次；观察是否掉帧、停顿、Markdown 重新解析。
3. 流式生成时观察聊天是否卡顿；记录是否开启“思考过程展开”。
4. 可顺带记录性能页里的内存/缓存数字。

## 3. 安装后存储占用

在系统“设置 → 应用 → DSH Lite → 存储”里记录两项：

- 应用大小（App size）
- 数据大小（Data size）

新装与使用几天后各记一次更好。只做估算不能代替系统里的实测值。

参考：APK 1,788,899 字节；APK 解压后约 3.48 MB（其中 classes.dex 压缩后约 1.30 MB）。实际安装占用以系统显示为准。

## 4. 反馈模板

```text
设备/系统： 
APK 版本：4.0.0-beta.6（versionCode 68）
0. 能否打开：
1. Shizuku：状态 / 授权结果 / shizuku_shell 返回
2. 长会话：消息数 / 最长字数 / 滚动是否掉帧 / 流式是否卡
3. 存储：应用大小 / 数据大小
截图或日志：
```

日志导出：设置 → 导出日志，文件在 `Download/DSH-Lite/logs/`。
会话导出：`Download/DSH-Lite/exports/`。

## 5. 本轮静态排查结论（不是真机验证）

- 启动闪退已确认根因：`ShizukuProvider` 的 `android:exported=false`；beta.6 改为 `true`，权限仍为 `INTERACT_ACROSS_USERS_FULL`。
- `KeepAliveService` 声明了 `FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_SPECIAL_USE`、`POST_NOTIFICATIONS`；Android 14 用 `specialUse`，Android 8.1–13 走普通前台服务路径，未发现确定的静态问题。
- 长会话：消息列表已有稳定 key 和 contentType；≤20,000 字的 Markdown 在主线程同步解析，更长的走后台解析；解析缓存最多 48 条（按字号 + 全文做键）。这些只是代码级观察，真实流畅度仍以真机为准。
