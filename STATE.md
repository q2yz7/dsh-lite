# 当前状态
- 最新发布版本：4.0.0-beta.17（versionCode 79）
- Release：https://github.com/q2yz7/dsh-lite/releases/tag/v4.0.0-beta.17
- 最新测试包：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.17/DSH-Lite-4.0.0-beta.17-watch.apk`
- 大小：1,751,759 字节；SHA-256：`0df2ddc2e4c0ff53336632fff1ff6ce6a5d0c98d83bafb1a8d48af6888d6e6e2`
- 当前动作：按 endfield-ui skill 重做全部按钮按压动画（beta.17，已构建/发布，待真机验收）；侧边栏与设置记录行保持 trace 色条 + 右移 6px
- 权威进度：`progress.md`（`HANDOVER.md` 仅本地，不提交 GitHub）
- 用户偏好：不截图、不跑全量测试；中文简短；点击必须能看到按压反馈
- 例外：分区英文眉标不加中文标题；CHAT 徽标/头像保留切角；数字动画 beta.6 范围；S-07 文案不改
- 坑：release 固定 debug 签名；构建后清理 Java 进程（`pkill -x java`）；平板内存紧
- 唯一美术/交互标准：`endfield-ui` skill

## 默认构建（release）
```bash
export ANDROID_HOME=/root/android-sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64
export PATH=/usr/lib/jvm/java-17-openjdk-arm64/bin:$PATH
/root/gradle-8.9/bin/gradle :app:assembleRelease \
  --offline --no-daemon --max-workers=1 \
  -Pkotlin.compiler.execution.strategy=in-process \
  -Dorg.gradle.jvmargs="-Xmx640m -XX:+UseSerialGC -XX:MaxMetaspaceSize=384m"
pkill -x java
```
产物：`app/build/outputs/apk/release/app-release.apk`，复制到 `/sdcard/Download/DSH-Go/dsh-lite-<版本>/DSH-Lite-<版本>-watch.apk` 并同时发 GitHub Release（tag `v<版本>`，资产同名 APK）。
