# 当前状态
- 最新发布版本：4.0.0-beta.22（versionCode 83）
- Release：https://github.com/q2yz7/dsh-lite/releases/tag/v4.0.0-beta.22
- 最新测试包：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.22/DSH-Lite-4.0.0-beta.22-watch.apk
- 大小：1768143 字节；SHA-256：`1176104f07ccdf21ea19b25f370059123441f70d32f9f567041d33a50fda43a3`
- 当前动作：全部按钮照抄设置页返回键（按下黄底 100ms 擦入 / 松开 280ms 退回 / 下沉缩放 1.5%）；思考胶囊定宽；关于页更新记录补全（beta.22，待验收）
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
