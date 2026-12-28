# DSH Lite

手表优先的 DeepSeek Harness 客户端。Android 原生，Kotlin + Jetpack Compose，minSdk 26。

> **当前正式版：1.0.0（versionCode 100）。**
> release 构建已通过（1.0.0 约 5 分钟）；按用户要求未跑全量测试、未截图。**Shizuku 实际调用、平板长会话流畅度、安装后存储占用还没有真机验证**；beta.23–1.0.0 的交互改动也待用户真机验收。
> 当前状态以 [progress.md](progress.md) / [STATE.md](STATE.md) 为准；[ISSUES.md](ISSUES.md) 是 beta.7 时期的审计记录，[DEVICE-CHECK.md](DEVICE-CHECK.md) 是真机验收清单。

## 下载

- Release：<https://github.com/q2yz7/dsh-lite/releases/tag/v1.0.0>
- 附件：`DSH-Lite-1.0.0-watch.apk`
- 大小：1,784,519 字节
- SHA-256：`ac2763ceeb6089a14e0e9bdf6ae380d239c080976e60777df7bc1d2749440eaa`
- 正式 Release（非 prerelease）
- 包名：`com.dshlite`

## 功能

### 对话

- OpenAI 兼容流式接口；DeepSeek / OpenAI / Gemini / 自定义供应商
- DeepSeek 账号登录或自行填写 API Key（Key 加密保存，不写进代码）
- 模型列表读取、思考深度、DeepSeek 联网搜索；思考强度只在 DeepSeek 下显示
- 思考 / 工具 / 联网搜索按 DSH 式有序事件分开显示和保存；流式与历史一致
- Markdown 渲染；长文本后台解析与解析缓存；代码块、表格；长按复制可见并能点外部关闭
- 图片附件、语音朗读（系统 TTS）
- 中断、继续生成、重试、消息操作、置顶；自动跟随最新输出可作为设置项
- 思考默认收起只显示「思考」标题，点击展开；工具/搜索同样可展开
- 会话导出只生成 Markdown + JSON；日志独立导出，不混进聊天导出；导出前二次确认
- 关于页更新记录跟随 CHANGELOG 到当前版本

### 工具与手机操控

- 本地工具按分组开关：信息、网络、文件、设备、执行、诊断、手表、项目
- 手机操控：无障碍读屏、点击文字/坐标、滑动、按键；`android_shell` 以普通 App UID 执行只读/沙箱命令
- **可选 Shizuku**：设备已运行 Shizuku 并授权后，可用 `shizuku_shell` 以 shell 身份执行；没有授权时直接失败
- 下载文件、安装 APK、振动、复制、分享文字、打开链接等手表工具
- 工具状态与权限在「设置 → 可用工具」查看和授权
- 当前没有 WiFi SSID / 定位权限；旧项目/高级工具旧页已移除

### 界面与系统

- endfield-ui 风格的纸/墨浅色与深色主题、切角、Saira 字体
- 主题、字号、显示大小（滑杆）、消息密度、聊天时常亮、自动跟随等显示设置；主题切换带圆形扩散动画
- 按压反馈按 endfield-ui Flutter 文档：按下黄底从左擦入 100ms，松手 280ms 向右滑出，下沉 1px/缩放 1.5%，黄底文字图标墨色；记录行用 trace 色条 + 右移 6px
- 侧边栏为深色命令栏/移动端覆盖式抽屉：右半屏从左往右滑打开，点击行立即开始退场、240ms 退场后跳转，逐行亮起 320ms/38ms 错开；按压条统一黄色、无 PC 悬停/常驻侧栏
- 对话页等高线背景、助手消息板底细线、新消息 320ms 入场；设置页 push/pop 转场
- 附件“+”展开面板、回到底部按钮、关于页默认 5 个版本可展开更早更新
- 所有可点控件物理热区 ≥48dp（手表也已计入密度缩放）
- 产品要求例外：完成绿 / 失败红（不使用 skill 默认状态色）
- 性能页展示真实请求耗时、首字延迟、工具耗时、token、上下文、内存和缓存；历史消息不常驻 graphicsLayer、等高线用轻量 Canvas
- Agent 运行期间前台保活服务 + 通知；任务结束/中断自动停止；后台完成/失败与等待确认通知
- 记忆插件：自动保存、手动新增/编辑/删除/清空

## 权限

Manifest 已声明：

- `INTERNET`、`ACCESS_NETWORK_STATE`
- `FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_SPECIAL_USE`、`POST_NOTIFICATIONS`
- `REQUEST_INSTALL_PACKAGES`
- `VIBRATE`
- `WRITE_EXTERNAL_STORAGE`（仅 API 28 及以下）

手机操控还需要用户在系统里开启无障碍服务；Shizuku 需要设备端另行安装并运行 Shizuku。

## 构建

本机环境：Android SDK 34、JDK 17、Gradle 8.9。当前路径：

```bash
cd /root/workspace/projects/dsh-lite/current
export ANDROID_HOME=/root/android-sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64
export PATH=$JAVA_HOME/bin:$PATH
```

测试：

```bash
/root/gradle-8.9/bin/gradle :app:testDebugUnitTest \
  --tests com.dshlite.LocalRegressionTest \
  --tests com.dshlite.SettingsNavTest \
  --tests com.dshlite.WatchUiCheckTest \
  --tests com.dshlite.DesignPreviewTest \
  --tests com.dshlite.AppStartupTest \
  --no-daemon --max-workers=1 \
  -Pkotlin.compiler.execution.strategy=in-process \
  -Dorg.gradle.jvmargs="-Xmx640m -XX:+UseSerialGC -XX:MaxMetaspaceSize=384m"
```

Release（R8，耗时数分钟，内存紧张）：

```bash
/root/gradle-8.9/bin/gradle :app:assembleRelease \
  --offline --no-daemon --max-workers=1 \
  -Pkotlin.compiler.execution.strategy=in-process \
  -Dorg.gradle.jvmargs="-Xmx640m -XX:+UseSerialGC -XX:MaxMetaspaceSize=384m"
pkill -x java
```

- 构建前先清掉旧的 `GradleDaemon` / `KotlinCompileDaemon`，一次只跑一个 release；**timeout 不要短于 10 分钟**
- 输出：`app/build/outputs/apk/release/app-release.apk`；版本核对看 `app/build/outputs/apk/release/output-metadata.json`
- 本机可在命令中加 `--offline`；Shizuku 的 api/provider/aidl/shared 四个 AAR 已放在 `app/libs/`
- `gradle.properties` 的 `android.aapt2FromMavenOverride=/root/aapt2` 是本机 aapt2 包装路径，其他机器要改成自己的或去掉
- 签名固定为 debug 证书（SHA-256 `1be8071c6ea9ddcf074f422d8ff839d5bc38b4e9c7af1b5267d6d1ffeb48811d`）；换签名不能覆盖安装，会丢会话
- `.github/workflows/build.yml` 只构建 debug APK；当前 GitHub Actions 尚未作为 release 构建方式验证

## 项目结构

```text
app/src/main/java/com/dshlite/
├── MainActivity.kt / ChatUi.kt / SettingsUi.kt   界面与设置
├── Nav.kt / Prefs.kt / Store.kt                  导航、设置、会话存储
├── ChatStream.kt / Exporter.kt / Attachments.kt  流式、导出、附件
├── ShizukuBridge.kt / KeepAliveService.kt        Shizuku、前台保活
├── MemoryPlugin.kt / ToolAccess.kt / ToolKit.kt  记忆插件与工具权限
├── runtime/AgentRuntime.kt                        对话与工具执行
├── runtime/PerfMonitor.kt                         性能统计
├── net/                                           模型 API 与工具执行
└── ui/                                            Ef 视觉部件、Markdown、附件 UI
app/src/test/java/com/dshlite/                    JVM / Robolectric 回归测试
app/libs/                                         Shizuku AAR 依赖
progress.md                                       当前进度（权威）
STATE.md                                          当前版本与默认构建
CHANGELOG.md                                      更新日志（应用内关于页同步）
DEVICE-CHECK.md                                   真机验收清单
```

## 回归测试

测试入口：`LocalRegressionTest`、`SettingsNavTest`、`WatchUiCheckTest`、`DesignPreviewTest`、`AppStartupTest`、`ShizukuBridgeTest`。

现有覆盖包括：Markdown 表格不露生管道符、过程事件顺序、搜索不强制 Flash、会话导出不含 `.log`、Shizuku 无授权时失败、ShizukuProvider 导出标记、Shizuku 输出超时/截断与 waitFor 修复（ShizukuBridgeTest 2 项通过）、MainActivity 启动、可用工具挂载、设置返回栈、手表宽度下按钮适配。

**当前未跑全量测试/未截图（按用户要求节省成本）**；1.0.0 只完成了 release 构建与发布。

## 当前未完成 / 待真机

1. 有 Shizuku 的设备授权应用并实际调用 `shizuku_shell`
2. 平板长会话滚动流畅度
3. 安装后存储占用
4. beta.23–1.0.0 的按钮按压、侧边栏、主题圆形切换、附件面板、Welcome/关于页等交互观感（等用户反馈）
5. 逐页视觉审计、部分无障碍细节、长期性能优化（P-03/P-05 等）按用户指示延后，未宣称完成

真机验证未完成前，不宣称全部真机验收通过。验收步骤和反馈模板见 [DEVICE-CHECK.md](DEVICE-CHECK.md)。

## 许可

见 [LICENSE](LICENSE)。
