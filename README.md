# DSH Lite

手表优先的 DSH 客户端（最小可用版）。

- 单 Activity + Jetpack Compose，minSdk 26（OPPO Watch 2 的 Android 8.1 / API 27 可直接跑）
- 纯黑背景，省电
- OpenAI 兼容接口，流式输出；key 在设置页自己填，不写进代码
- 语音输入走系统 SpeechRecognizer（没有识别的设备自动降级为文字输入）

## 开发 / 构建

### 本机构建（手机 Ubuntu，aarch64 + qemu）

环境：JDK 17、Gradle 8.9、Android SDK 34、`aapt2` 走 qemu 转译。

```bash
cd /root/dsh-watch-lite
pkill -9 -f GradleDaemon            # 先清锁，低内存机必做
ANDROID_HOME=/root/android-sdk \
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64 \
PATH=$JAVA_HOME/bin:$PATH \
/root/gradle-8.9/bin/gradle :app:assembleDebug --no-daemon -Dorg.gradle.jvmargs=-Xmx900m
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

- `aapt2` 是 x86_64 二进制，本机用 `/root/aapt2` 包装脚本经 `qemu-x86_64-static` 转译；`gradle.properties` 里 `android.aapt2FromMavenOverride=/root/aapt2` 指向它
- 核验：`/root/aapt2 dump badging <apk>` 看 versionCode / versionName / minSdk
- CI：推送到 GitHub 由 Actions 出 `app-debug.apk`（见 `.github/workflows/build.yml`）

### 版本号规则

- `app/build.gradle.kts`：`versionCode` 每次发版 +1，`versionName` 用 `1.x.y`
- 发版前在 `CHANGELOG.md` 顶部加 `## vX.Y.Z — 日期` 条目

### 发版流程

1. 本地 `assembleDebug`，侧载到手表自测
2. 用户确认后打 release：`assembleRelease`（R8 压缩，沿用 debug 签名）
3. 把 APK 复制到 `/sdcard/Download/DSH-Go/`，文件名带版本号
4. 补 CHANGELOG、git 提交并打 tag

## 状态

v1.9.0 — 滚动重构 + 运行日志页 + 回到底部按钮
