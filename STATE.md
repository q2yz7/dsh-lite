# 当前状态
- 最新发布版本：4.0.0-beta.20（versionCode 81）
- Release：https://github.com/q2yz7/dsh-lite/releases/tag/v4.0.0-beta.20
- 最新测试包：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.20/DSH-Lite-4.0.0-beta.20-watch.apk
- 大小：1768143 字节；SHA-256：`f1c26c2f16b8f79bb61ec05aae07fd8ac4abac3c1431a06ed975a3b472fd799b`
- 当前动作：按压统一为 EfPress（100ms 擦入带黑线 / 280ms 退回，黑线仅按下时出现并淡出）；切换/打开类按钮先播完按压再收起高亮；返回箭头黄底墨色；思考胶囊定宽；关于页更新记录补齐（beta.20，待真机验收）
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
