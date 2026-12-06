# 交接文档：dsh-lite（手表 DSH 客户端）

> 写于 2026-12-04。交接给下一个 Agent 继续开发。
> 先读这一页，再动代码。规则见文末「交付规则」。

## 一、一句话现状

代码走到 **v2.0.0**，功能不少但**没有一项在真表上验证通过**；用户上一版实测反馈是「侧边栏打不开、界面完全不适配手表」，2.0.0 已针对性修（恢复被误删的抽屉、按屏高切紧凑布局），**尚未验证**。

## 二、目标用户与设备

- 用户：轩，学生，不会写代码，只做验收；**没有 PC**，全部操作在手机/平板
- 目标设备：
  - OPPO Watch 2 42mm：Android 8.1（API 27）、方屏 372×430、0.86 GB 内存、无 root
  - TicWatch Pro 3：Wear OS 3、圆屏 454×454
- 因此：minSdk 26、不能用任何需要 root/Shizuku 的本地能力、内存和字号必须按手表算

## 三、代码位置与结构

```
/root/dsh-watch-lite
├── app/src/main/java/com/dshlite/
│   ├── MainActivity.kt      1573 行 —— 全部界面 + 状态机（最大风险点，需拆分）
│   ├── Prefs.kt             设置存储，写入计数驱动 Compose 刷新
│   ├── Store.kt             会话存储（mutableStateListOf + SharedPreferences JSON）
│   ├── AccountCache.kt      账号信息 5 分钟缓存
│   ├── LoginActivity.kt     DeepSeek 账号登录（WebView 拦回调）
│   ├── Logx.kt              运行日志（400 行环形，设置→日志可看）
│   ├── ui/Md.kt             极简 Markdown 渲染
│   └── net/
│       ├── ChatApi.kt       OpenAI 兼容流式 + function calling 聚合
│       ├── AnthropicApi.kt  DeepSeek Anthropic 兼容端点（thinking + web_search）
│       ├── DeepSeekAuth.kt  auth_init / auth_exchange（PKCE）
│       ├── AccountApi.kt    账号资料与余额
│       ├── ModelsApi.kt     /models 列表
│       ├── LocalTools.kt    本地工具：时间 / 计算 / 设备信息
│       └── Calc.kt          四则运算解析（无 eval）
├── CHANGELOG.md             版本记录
├── TODO.md                  待做项
└── HANDOVER.md              本文件
```

## 四、功能清单（代码层）

| 功能 | 状态 |
|---|---|
| 流式对话（SSE） | 已实现 |
| Markdown（粗体/代码块/# - 归一化） | 已实现 |
| 多会话、自动保存、滚动位置记忆 | 已实现 |
| 思考链折叠（默认收起/展开可选） | 已实现 |
| 深度思考（Anthropic 端点，低/高/最高） | 已实现，未真机验证 |
| 联网搜索（web_search_20250305） | 已实现，未验证 |
| DeepSeek 账号登录（x-dsh-auth-token） | 已实现，未验证 |
| 模型选择（账号 flash/v4-pro；Key chat/reasoner） | 已实现 |
| 供应商预设（DeepSeek/OpenAI/Gemini/自定义） | 已实现 |
| 温度 / top_p / max_tokens | 已实现 |
| 本地工具 loop（≤3 轮，默认关闭） | 已实现，未验证 |
| 朗读（TTS，语速/音调/语言） | 已实现 |
| 中断、继续生成、长按菜单、错误重试 | 已实现 |
| 运行日志页 | 已实现 |
| 侧边栏（≡ 打开：账号/模型/会话/设置） | 2.0.0 已恢复，**未验证** |
| 手表紧凑布局（按屏高 0.70 缩放） | 2.0.0 新增，**未验证** |

## 五、已知问题（按优先级）

1. **真机验证为零**：所有 UI 结论都来自平板推测。第一件事必须在手表上跑起来看。
2. **MainActivity 单文件 1573 行**：界面、状态、网络、工具全在一起，改一处牵连多处；已有一次「删手势代码连带删掉抽屉」的事故（v1.9.0）。
3. 滚动：v1.9.0 改成 autoFollow + snapshotFlow 贴底，未真机确认；历史反馈包括「思考展开时卡住」「下滑无效」。
4. 侧边栏：v2.0.0 恢复了面板，但用户上一版反馈「打不开」，怀疑还有点击区域或 z 序问题。
5. 手表布局：紧凑模式按 `screenHeightDp < 270` 判断，OPPO 实测密度可能不同，需要看真机截图再调。
6. 语音识别：依赖系统 SpeechRecognizer；OPPO 手表可能没有该服务，代码已做可用性检查并提示。
7. release 用 debug keystore 签名（可侧载，不可上架）。

## 六、构建（手机上，无 PC）

```sh
ps -eo pid,cmd | grep "[G]radleDaemon" | awk '{print $1}' | xargs -r kill -9
export ANDROID_HOME=/root/android-sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64
export PATH=$JAVA_HOME/bin:$PATH
cd /root/dsh-watch-lite

# debug ~2 分钟
/root/gradle-8.9/bin/gradle :app:assembleDebug --no-daemon -Dorg.gradle.jvmargs="-Xmx900m"

# release（R8）8–16 分钟，内存紧张时限制 worker
/root/gradle-8.9/bin/gradle :app:assembleRelease -x lintVitalRelease \
  --no-daemon --max-workers=1 -Dorg.gradle.jvmargs="-Xmx850m"
```

- aapt2 是 x86_64，必须靠 `/root/aapt2` 包装脚本（qemu 转译）；`gradle.properties` 里 `android.aapt2FromMavenOverride=/root/aapt2`
- 产物：`app/build/outputs/apk/release/app-release.apk`，拷到 `/sdcard/Download/DSH-Go/`
- 本机已装 skill `phone-build-and-sideload`，说「编译装表」会按流程走

## 七、下一步建议（按顺序，别跳）

1. **先出 debug 包装到手表**，让用户截图：主界面、抽屉、设置页各一张
2. 按截图修布局（字号/边距/裁切），一次只改布局
3. 拆文件：`MainActivity` → `ui/ChatScreen.kt`、`ui/SettingsScreens.kt`、`agent/TurnRunner.kt`；拆之前先 grep 引用
4. 逐项验证：流式 → 思考链 → 账号 → 联网 → 工具；每项单独一轮，不要打包一起测
5. 会话搜索、导出、云端构建、局域网配对（都在 TODO.md）

## 八、交付规则（用户硬要求）

1. 动手前先复述目标，等确认
2. 一次只改一个模块；改完必须能编译，交付**可安装 APK + 路径 + 版本号**
3. 每轮汇报两栏：「做了什么」「没做什么/待确认」
4. 不说「应该没问题」，给能自证的东西（截图/日志/版本号）
5. 大改前说明动哪些文件、怎么回退
6. 用户没有 PC，不要给需要 Android Studio / 桌面 adb 的方案

## 九、相关资源

| 内容 | 位置 |
|---|---|
| 源码 | `/root/dsh-watch-lite`（git 已提交，最新 5ff2573） |
| 构建产物 | `app/build/outputs/apk/release/app-release.apk` |
| 版本记录 | `CHANGELOG.md` |
| 待做 | `TODO.md` |
| 失败复盘（上一个同类项目） | https://github.com/q2yz7/ai-personal-profile/blob/main/docs/复盘-dsh-lite.md |
| 合作规则 | https://github.com/q2yz7/ai-personal-profile/blob/main/README.md |
| 上游参考实现（GPL-3.0） | https://github.com/dsdzm/DSH-Watch |

## 十、v2.1.0 补充（2026-12-04 晚，WorkBuddy 在云端从源码构建）

- 改动只在界面层：`MainActivity.kt`、`Prefs.kt`（新增 `fontScale` 设置）、版本号 2.1.0（24）、CHANGELOG。网络 / 存储 / 工具逻辑没动。
- 提交：分支 `watch-layout`，commit `ee44153`；回退用 `git checkout master -- app/src/main/java/com/dshlite/`。
- 这次 APK 的签名是**云端构建机的 debug keystore**（`CN=Android Debug`），和手机上 `/root/.android/debug.keystore` 不是同一把——要覆盖安装就把交付包里的 `debug.keystore` 拷到手机同路径（先备份旧的）。
- 仍未真机验证。下一步：装到表上截图（主界面 / 抽屉 / 设置页 / 模型面板），按截图再调。

## 十一、v2.1.1 补充（2026-12-06，WorkBuddy 云端构建）

- 起因：Key 用户选不到 `deepseek-flash` / `deepseek-v4-pro`。根因是 `Prefs.effectiveModel()` 把这两个名字当成"账号专用"，未登录就强制换回 `deepseek-chat`；而官方已在 2026-07-24 停用 chat / reasoner。
- 改动（3 个文件）：`Prefs.kt`（统一模型名 + 旧名迁移）、`net/ChatApi.kt`（按官方格式发 `thinking` / `reasoning_effort`，带工具时回传 `reasoning_content`）、`MainActivity.kt`（预设不分通道；只有联网搜索走 Anthropic 端点）。
- 官方依据：https://api-docs.deepseek.com/zh-cn/quick_start/pricing 与 /zh-cn/guides/thinking_mode/
- **未验证**：构建时 DeepSeek 账号没额度，请求格式只对照文档、没跑通真实对话。充值后按下面顺序验证：
  1. 设置 → 模型：点「读模型列表」，应读到 deepseek-flash、deepseek-v4-pro
  2. 不思考：发一句简单问题，应没有思考内容、秒回
  3. 最高 + 本地工具：问「现在几点」，应先思考再调用工具，不出 400
  4. 联网搜索：仍走 Anthropic 端点，确认没被这次改动影响
  5. 账号登录通道：退出登录再登录，确认没坏（这次没改它，但模型名逻辑合并了）
- 回退：`git checkout 2adc9cf -- app/src/main/java/com/dshlite/ app/build.gradle.kts`。
