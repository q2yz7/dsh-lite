# 当前状态
- 最新发布版本：4.0.0-beta.19（versionCode 80）
- Release：https://github.com/q2yz7/dsh-lite/releases/tag/v4.0.0-beta.19
- 最新测试包：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.19/DSH-Lite-4.0.0-beta.19-watch.apk
- 大小：1768143 字节；SHA-256：`a306449c9c8def44f03f3299bfe9b9c862464289aee78aec80a8e0539b352fa6``
- 当前动作：按压为黑色 3dp 线带黄/红填充扫入（100ms 进 / 280ms 退）+ 下沉缩放；选中态统一黄色；对话框加等高线/缩小/禁空白取消；返回键保持 beta.16（beta.19，待真机验收）
- 权威进度：`progress.md`（`HANDOVER.md` 仅本地，不提交 GitHub）
- 用户偏好：不截图、不跑全量测试；中文简短；点击必须能看到按压反馈
- 例外：分区英文眉标不加中文标题；CHAT 徽标/头像保留切角；数字动画 beta.6 范围；S-07 文案不改
- 坑：release 固定 debug 签名；构建后清理 Java 进程（`pkill -x java`）；平板内存紧；GitHub `git push` 常卡住可改走 API
- 唯一美术/交互标准：`endfield-ui` skill（按压动画以 `references/platforms/android.md` 为准，不要照 Web/PC 文档）

## 默认构建（release）
```bash
export ANDROID_HOME=/root/android-sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64
export PATH=$JAVA_HOME/bin:$PATH
/root/gradle-8.9/bin/gradle :app:assembleRelease \
  --offline --no-daemon --max-workers=1 \
  -Pkotlin.compiler.execution.strategy=in-process \
  -Dorg.gradle.jvmargs="-Xmx640m -XX:+UseSerialGC -XX:MaxMetaspaceSize=384m"
pkill -x java
```
产物：`app/build/outputs/apk/release/app-release.apk`；复制到 `/sdcard/Download/DSH-Go/dsh-lite-<版本>/DSH-Lite-<版本>-watch.apk`，并同时发 GitHub Release（tag `v<版本>`，资产同名 APK）。
