# 当前状态
- 最新版本：4.0.0-beta.27（versionCode 88）
- Release：https://github.com/q2yz7/dsh-lite/releases/tag/v4.0.0-beta.27
- 最新测试包：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.27/DSH-Lite-4.0.0-beta.27-watch.apk`
- 大小：1834111 字节；SHA-256：`e7aa3b3c5993afeb87c79fc0d8b4d104c55df45d9b9eac628530558cb67d5518`
- 当前动作：beta.26 对话页背景/消息动画、设置页推入返回修正、按压反馈还原 beta.24、模型页小保存按钮，待真机验收
- 权威进度：`progress.md`（`HANDOVER.md` 仅本地，不提交 GitHub）
- 用户偏好：不截图、不跑全量测试；中文简短；点击必须能看到按压反馈
- 例外：分区英文眉标不加中文标题；CHAT 徽标/头像保留切角；数字动画 beta.6 范围；S-07 文案不改
- 坑：release 固定 debug 签名；构建后清理 Java 进程（`pkill -x java`）；平板内存紧；GitHub `git push` 常卡住可改走 API
- 唯一美术/交互标准：`endfield-ui` skill（Flutter 看 `references/platforms/flutter.md`，不要照 Web/PC/iOS 文档）
- 侧边栏：移动端覆盖式抽屉，右半屏从左往右滑打开；不做常驻侧栏/悬停/PC 端效果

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
