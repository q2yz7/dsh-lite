# 当前状态
- 最新版本：1.0.0（versionCode 100）
- Release：https://github.com/q2yz7/dsh-lite/releases/tag/v1.0.0
- 最新安装包：`/sdcard/Download/DSH-Go/dsh-lite-1.0.0/DSH-Lite-1.0.0-watch.apk`
- 大小：1,784,519 字节；SHA-256：`ac2763ceeb6089a14e0e9bdf6ae380d239c080976e60777df7bc1d2749440eaa`
- 当前动作：1.0.0 正式版已发布（正式 Release 非 prerelease）；beta.27–29 全部修复 + 关于页“查看更早更新”展开/收起动画；交互观感与 3 项真机验证待用户验收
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
