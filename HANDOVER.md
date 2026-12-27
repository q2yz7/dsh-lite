# 交接文档：DSH Lite 4.0.0-beta.11 + 未发布按压修复 WIP

> 更新时间：2026-12-28。用户要求先暂停开发、把交接写好并把进度上传 GitHub。

## 一、当前状态

- 最新已发布版本：**4.0.0-beta.11**（versionCode 73）
  - 提交：`1c1847f fix: beta.11 restore global press indication`
  - Release：https://github.com/q2yz7/dsh-lite/releases/tag/v4.0.0-beta.11
  - APK：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.11/DSH-Lite-4.0.0-beta.11-watch.apk`
  - SHA-256：`359d6272418f841f5d4a7e102fe67d226ac27854f9049e02f19f200cac697c99`
- 当前工作区：在 `1c1847f` 之上有**未发布的按压/换页 WIP**，已和本交接一起提交；**还没有 beta.12，也没有新 APK**。
- 当前构建状态：本轮 `:app:compileReleaseKotlin` 失败过一次，错误是 `SettingsUi.kt` 四处 `efPressGraphics` 未解析（缺少 import）。交接时已补上 `import com.dshlite.ui.efPressGraphics`，但**还没有重新编译验证**；不能当作可构建完成。
- 版本号仍是 `4.0.0-beta.11` / versionCode 73，changelog 仍是 beta.11，**尚未 bump 到 beta.12**。
- 用户已明确要求暂停/先交接；不要自动继续开发或构建，等用户发话。

## 二、本轮 WIP 改了什么

核心问题：点击设置行、返回键、侧边栏行时页面或抽屉立即切换，旧控件被移除，按压动画只长按才看得到；而且默认控件的黄色擦入是 72% 半透明覆盖层，几乎不可见。

已写入工作区的改动：

- `MainActivity.kt`：根页面 `AnimatedContent` 改为 360ms 整幅推入，旧页 `fadeOut(360)` 保留到转场结束。
- `SettingsUi.kt`：设置子页 `AnimatedContent` 改为 360ms 推入 + 旧页 `fadeOut(360)`；`FilterChipRow`、`SegRow`、`ToggleRow`、`PageScaffold` 返回键改为自绘实心黄色擦入（底层绘制、`efPressGraphics` 缩放/下沉）；补了 `efPressGraphics` import。
- `ChatUi.kt`：侧边栏 `fromDrawer` 先等 140ms 让行按压反馈出现，再关抽屉，再等 240ms 后跳转（抽屉退出动画原有 220ms）。
- `ui/Ef.kt`：`EfSwitch` 改为自带 `InteractionSource` + 实心黄色擦入 + `efPressGraphics`，不再依赖被 MaterialTheme 覆盖的默认 ripple（beta.11 已修过 `LocalIndication` 位置）。

记录行本身的 trace 色条（200ms）和整行右移（250ms）在之前版本已有；本轮没有改它们，靠换页快门保留旧页来让点击时看到。

## 三、立即下一步

1. 重跑 `:app:compileReleaseKotlin`，先确认补 import 后是否还有错误，再 `assembleRelease`；**不要并发/重复启动多个构建**。
2. 真机检查（用户体验优先）：
   - 正常点按设置行、返回键、侧边栏行、会话行，是否不用长按就能看到按压效果；
   - 设置行/返回键/侧边栏的按钮擦入是否明显（实心黄）；
   - 换页时旧页是否保留到动画结束、侧边栏是否先反馈再退出；
3. 用户之前指出“设置有好几个子页还没按 skill 规范设计”，但**没有指定具体页**；我们给了“逐页对照审计”方案，用户尚未确认范围/名单。不要猜着改。待用户确认后再逐页对照 `endfield-ui` skill 修改。
4. 完成后再 bump `4.0.0-beta.12` / versionCode 74、更新 changelog、构建 release、更新 STATE/progress 和 APK 清单。

## 四、构建 / 环境（重要）

```bash
cd /root/workspace/projects/dsh-lite/current
export ANDROID_HOME=/root/android-sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64
export PATH=$JAVA_HOME/bin:$PATH
/root/gradle-8.9/bin/gradle :app:assembleRelease --offline --no-daemon --max-workers=1 \
  -Pkotlin.compiler.execution.strategy=in-process \
  -Dorg.gradle.jvmargs="-Xmx640m -XX:+UseSerialGC -XX:MaxMetaspaceSize=384m"
```

- 用户平板内存紧，之前构建导致整机重启；**构建后一定执行 `pkill -x java` 清理 Gradle/Java 残留**。`--no-daemon` 仍可能留下 GradleDaemon；512m 跑 R8 会 OOM，640m 曾成功。
- 用户明确：**不截图、不跑全量测试，除非重新要求**；本轮也没有跑测试。
- 发布流程：复制 APK 到 `/sdcard/Download/DSH-Go/dsh-lite-<version>/DSH-Lite-<version>-watch.apk`，计算 SHA-256；提交推送 `main`，用 GitHub API 建 prerelease 并上传 APK。
- GitHub token 在 `/root/.dsh/.credentials.yaml` 的 `refs.GITHUB_MCP_TOKEN`；**不要把 token 打进输出**。

## 五、用户规则与例外

- 中文、简短；不要反复道歉。
- 美术/交互唯一标准：`endfield-ui` skill；设置页设计还要继续核对 skill，但**改页面前先给方案、等用户确认**。
- 例外保留：
  - 设置分区英文眉标后不加中文标题；
  - `CHAT` 徽标、账号头像保留切角；
  - 聊天忙碌黄线/扫描、欢迎页黄色标记条保留；
  - 数字动画只保留 beta.6 范围；
  - S-07 文案改动不做；
  - 抽屉副标题：设置“模型 / 显示 / 工具”，会话“切换 / 管理”。
- 用户讨厌“只有长按才看得到”的按压反馈；点击必须能看到效果。
- 全局指示：`LocalIndication provides EfPressIndication` 必须位于 `MaterialTheme` **内部**。之前放在外面被 Material3 覆盖，beta.11 才修好；不要再把它移出去。
- 用户已授权删除的旧文件：Vibe/ProjectStore、CloudBuild/Pairing、MicButton/ModelCard/AccountCardPlaceholder/ToolRow/EfTag。

## 六、关键文件

- `app/src/main/java/com/dshlite/ui/Ef.kt`：EfTheme、EfPressIndication、EfButton、EfSwitch、efPressGraphics、EfPanel、EfTextField、EfNotice。
- `SettingsUi.kt`：设置子页、FilterChipRow、SegRow、ToggleRow、PageScaffold、SettingsRoot 转场。
- `ChatUi.kt`：抽屉、fromDrawer、聊天输入/顶栏。
- `MainActivity.kt`：页面级 AnimatedContent、AppDialog、MiniAction/DialogOption。
- `STATE.md` / `progress.md` / `HANDOVER.md`：当前状态与历史。
