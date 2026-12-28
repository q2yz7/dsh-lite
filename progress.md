# DSH Lite 进度
- 更新时间：2026-12-28（1.0.0 正式版）
- 当前已发布版本：1.0.0（versionCode 100，正式 Release 非 prerelease）
- Release：https://github.com/q2yz7/dsh-lite/releases/tag/v1.0.0
- 当前安装包：`/sdcard/Download/DSH-Go/dsh-lite-1.0.0/DSH-Lite-1.0.0-watch.apk`
- 大小：1,784,519 字节；SHA-256：`ac2763ceeb6089a14e0e9bdf6ae380d239c080976e60777df7bc1d2749440eaa`
- 本地状态：release 构建成功（1.0.0 约 5m06s）；按用户要求未跑全量测试、未截图；ShizukuBridgeTest 2 项通过
- 当前验收重点：beta.27 动画修正、beta.28 主题圆形切换/侧边栏黄条/附件面板、beta.29 Shizuku waitFor 修复/性能优化/关于页等、1.0.0 关于页展开更新动画
- 目标状态：正式版 1.0.0 已发布；3 项真机验证未完成，交互观感待用户真机验收
- 文档状态：`README.md` / `STATE.md` / `progress.md` / `CHANGELOG.md` 已同步到 1.0.0；`ISSUES.md` 为 beta.7 审计历史；`HANDOVER.md` 仅本地不提交
## 已完成（累计）
- 统一单一分支，清理多 worktree 遗留
- 聊天导出拆分：只生成 Markdown + JSON，日志独立导出；导出前二次确认
- 思考 / 工具 / 联网搜索按 DSH 式有序事件保存、流式显示、可导出
- 错误双写、空助手消息、重复工具卡、流式截断修复
- 会话列表长按改显式点击菜单；置顶保留
- 高级调试入口清理（局域网配对、GitHub Actions 构建等不再暴露）
- 性能页去重复统计，接入真实请求耗时、首字延迟、工具耗时、token、上下文、内存与缓存监测
- Markdown 长文本星号修复、解析缓存、选择与外部点击清除
- 欢迎页高亮条独立扫出；输入框无效“0 字”移除
- 供应商按钮等宽；模型页 / 显示页补真实状态字段与记录预览
- 记忆插件支持时间、来源与手动新增 / 编辑 / 删除 / 清空
- Shizuku API 接入：可用工具页授权 / 刷新 / 状态；`shizuku_shell` 仅在已运行且授权后执行，未授权直接失败
- Agent 运行期前台保活服务 + 通知；任务结束 / 中断自动停止
- 后台通知权限入口；任务完成/失败与等待确认通知
- 按 endfield-ui skill：图标点击区恢复 48dp，按压反馈按 Flutter 文档重做（beta.18–beta.24），清理遗留非零圆角，常驻装饰动效移除
- 产品覆盖：完成绿 / 失败红保留
- 数字落定动画覆盖 StatRow、用量、费用、页头 meta、状态行
- 自动跟随最新输出可作为真实设置项
- 回归测试新增：Shizuku 未授权 fail-closed、工具挂载、聊天导出不产生 `.log`
- beta.5 用户反馈打不开：确认是 `ShizukuProvider` 的 `exported=false` 触发启动崩溃；beta.6 改回官方要求的 `true`（仍由 `INTERACT_ACROSS_USERS_FULL` 权限保护），并补启动回归测试
- `shizuku_shell` 同时读取 stdout/stderr，加 60 秒超时、输出上限和进程终止；补 JVM 回归测试
- 新增 MainActivity 启动冒烟测试，覆盖进程启动、主题与首个页面创建
## 早期 Beta 记录（beta.1–beta.7 摘要）
- beta.1：4.0 统一终版——日志拆分、DSH 式过程事件、错误/流式修复、真实性能监测、动画与交互收尾；移除上下文上限展示、WiFi SSID/高级调试入口；供应商等宽；长 Markdown 后台解析；欢迎页高亮条独立；去掉输入框无效“0 字”
- beta.2：真实 Shizuku 授权与 `shizuku_shell` 接入；无授权直接失败、不伪造权限；不使用 Shizuku 时保持原 App shell 路径
- beta.3：模型页补搜索/思考/工具状态字段；显示页补记录行预览；Shizuku API/provider/aidl/shared 接入，R8 缺失类修复
- beta.4：所有 StatRow 真实数字落定动画；图标按钮接黄色擦入按压反馈；清理遗留圆角；完成绿/失败红保留
- beta.5：Agent 运行期前台保活服务 + 通知；任务结束自动停止；通知权限入口；自动跟随输出成为真实设置项
- beta.6：修复 `ShizukuProvider` 的 `exported=false` 启动闪退；补启动回归测试；`shizuku_shell` 同时读 stdout/stderr + 60 秒超时 + 输出上限
- beta.7：物理 48dp 热区；设置冲突/口径修正（工具轮数统一、自动允许只读、思考强度持久化、显示页真实预览、首页真实计数、模型页编辑态）；长会话 Markdown/流式/缓存优化；后台完成/失败与等待确认通知；双击返回、自动跟随、删除会话释放运行层、登录 token 加密；移除工作区/旧调试死代码

## 最近修复（beta.17–beta.26）
- beta.17 回退；beta.18 按 Flutter 文档重做按钮按压；beta.19 曾加黑线/缩小对话框/权限框防误触
- beta.20–beta.22 统一按压：黑线去掉；点击无延迟；返回键恢复；松手 280ms 回退
- beta.23 松手后黄底继续向右滑出（左边界右移），不再向左退回（并入 beta.24 发布）
- beta.24 侧边栏退场/逐行亮起按 skill 对齐；点击立即退场，退场 240ms 播完再跳转，防连点重复跳转
- beta.25 手表 Android 8.1 输入法不再自动弹出；输入面板/消息操作行/回到底部压缩；设置选项按压统一 trace 条+右移；等高线用 skill contour 资源；显示页显示大小/字号滑杆；欢迎引导/用量页/关于页重做
- beta.26 对话页整块等高线背景、助手消息板底细线、新消息 320ms snap 入场；设置/子页 push/pop 推入返回；按钮/分段/开关/筛选块按压还原 beta.24 黄色擦入 + 280ms 向右滑出 + 点击延迟 180ms；模型页“粘贴密钥/读取模型列表”行加小号保存按钮
- beta.27 返回动画修复（目标页 360ms 渐显 + 当前页右滑出）；模型面板/对话框遮罩时序；设置页通电延后 120ms + 520ms；工具卡 320ms snap、欢迎副标题划线 420ms
- beta.28 主题切换圆形扩散（3000px/s，240–600ms，减少动画即时）；侧边栏深色命令栏按压条统一黄色；附件“+”面板三格切角按钮与展开/收起动画
- beta.29 Shizuku `waitFor` 修复（`ShizukuBridgeTest` 2 项通过）；历史消息不常驻 graphicsLayer、等高线改轻量 Canvas；用量会话切换 180ms；关于页展开更早更新；回到底部切角小方块；⋯ 菜单 180ms；账号刷新状态与提示
- 1.0.0 正式版：版本 1.0.0 / versionCode 100；关于页“查看更早更新”展开/收起加 animateItem 动画；正式 Release（非 prerelease）
## 待真机验证
1. 在有 Shizuku 的设备上授权应用，并实际调用 `shizuku_shell`
2. 平板长会话滚动与性能
3. 安装后存储占用
4. beta.23–1.0.0 的按钮按压、侧边栏、主题圆形切换、附件面板、输入法/输入面板、关于页等交互观感（等用户真机反馈）
当前环境没有已授权的在线手表/平板，以上无法由本地会话代测。
## 构建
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
Release 使用固定 debug 签名；换签名需要卸载重装并会丢会话。
## 已知事项
- 真机验证未完成前，不把当前包称为最终完成版。
- 按用户要求不截图、不跑全量测试；全量测试和新功能测试未在 1.0.0 运行（仅 ShizukuBridgeTest 2 项通过）。
- 逐页视觉审计、部分无障碍细节、P-03/P-05 等长期性能优化按用户指示延后。
- S-07 文案按用户要求不改。
- 历史记录见下方；`beta.16 阻塞` 已在 beta.18–beta.24 解决，仅作存档。

## 历史：按压反馈阻塞（beta.16 时未解决；后由 beta.18–beta.24 重做）

- 用户最新结论：**除设置页返回按钮外，其他可点控件的按压反馈全部不对/看不到**（设置行、侧边栏、按钮、开关、筛选块、分段、滑块、模型面板、对话框、对话页控件）。
- 已确认不是安装问题：Shizuku `dumpsys package com.dshlite` 显示 versionCode 78 / versionName 4.0.0-beta.16；`dshlite.xml` 中 `animations=true`；系统 `animator_duration_scale=null`（默认），transition/window scale 1.0。
- 用户录屏：`/sdcard/Pictures/Screenshots/SVID_20261228_022231_1.mp4`（41.3s，1280x800）。录屏中侧边栏 “设置” 行按下确实出现一条很细的黄色 trace 条，但用户仍认为只有返回按钮正常；说明“事件完全没触发”不是全部事实，视觉强度和动作时序仍然是问题。
- 已试过的方向（均未解决）：`LocalIndication` 移入 MaterialTheme（beta.11）、换页快门、实心黄擦入、侧边栏去黄色扫光、`rememberPressLatch` + `emitPressPulse`、设置行/侧边栏延迟 180ms、对话框按钮延迟退出、可见区眉标。
- 当前工作区已回退到 beta.16；未发布的 beta.17 尝试保存为 `scratch/press-fix-beta17-wip.patch`（给按钮/默认 clickable 加 160ms 动作延迟、主按钮反色增强等），**未构建、未验证、不要当修复**。
- 用户要求：**停止开发，把 bug 写进交接和进度**。不要再发布新包，不要未经允许查看用户屏幕。
- 下一步需要：在用户允许的前提下真机复现和录屏对照，确认按压反馈为何只有返回按钮有效；不要仅凭猜测继续改。

## 2026-12-26 设置页与全量动效（beta.8–beta.11）
- beta.8：记录行按压改 trace 色条（浅色墨 / 深色黄）+ 右移 6px，单击跳转无长按；非交互容器切角改直角（CHAT 徽标/头像保留切角）；数字动画回退 beta.6 范围；抽屉副标题去掉过期「日志」
- beta.9：按 endfield-ui skill 重做模型与接口及全部设置页（看板/方形字段/切角筛选块/模型记录行/英文眉标）；思考强度只在 DeepSeek 显示
- beta.10：补齐欢迎页字标/提示入场、页面/分区标题、看板页签、输入框、提示条动效；筛选块/分段/开关/滑块/整行开关补按压反馈；模型/工具/记忆/抽屉列表逐行亮起
- beta.11：修复 `LocalIndication` 放在 `MaterialTheme` 外被覆盖导致普通 clickable 没有按压反馈的问题

## 2026-12-28 按压中间版（beta.17，已回退）
- 曾给按钮/默认 clickable 加 160ms 动作延迟、主按钮反色增强；用户验收不通过，已回退到 beta.16，随后 beta.18 按 Flutter 文档重做

## 2026-12-28 按压/换页（beta.12，已构建）
- 根因：点击设置行/返回键/侧边栏后旧页面立即消失，按压动画被截断；默认黄色擦入是 72% 半透明覆盖层，几乎看不到。
- 已改：
  - `MainActivity.kt` 根页面、`SettingsUi.kt` 设置子页改为 360ms 推入，旧页保留到转场结束；
  - 侧边栏 `fromDrawer` 先等 140ms 显示行反馈，再关抽屉，再等 240ms 跳转；
  - `FilterChipRow` / `SegRow` / `ToggleRow` / `PageScaffold` 返回键改为底层实心黄色擦入；
  - `EfSwitch` 改为自带 InteractionSource + 实心擦入；
  - 补了 `SettingsUi.kt` 缺失的 `efPressGraphics` import。
- 状态：已 bump 到 `4.0.0-beta.12` / `versionCode 74`；`:app:compileReleaseKotlin` 通过，`:app:assembleRelease` 通过并生成 APK。
- 待用户确认：设置页仍有子页未按 skill 设计，具体页面/范围尚未给出；补齐后做 beta.13。


## 2026-12-28 按压锁存（beta.13，已构建）
- 修复用户反馈“所有动画只有长按才有”：按压动画现在直接监听 PressInteraction，并且抬起后保留 180ms；快速点击也能看到。
- 覆盖 EfPressIndication、EfButton、MiniAction、DialogOption、FeaturePill、DrawerCard、IconBtn、CircleIconButton、FilterChipRow、SegRow、ToggleRow、返回键、设置行/会话行/模型行、EfSwitch、滑动条点击脉冲。
- 侧边栏：去掉点击前 140ms 等待，点击后立即开始退出；面板 360/240ms mech，遮罩 200/160ms，行按压在退出期间保留。
- 状态：versionCode 75，release 构建成功，APK 已复制；未跑全量测试/未截图；设置子页仍待用户确认页面后按 skill 修。


## 2026-12-28 侧边栏/对话框按压收尾（beta.14，已构建）
- 侧边栏 `DrawerCard` 去掉默认黄色扫光（indication=null），只保留 trace 色条 200ms + 整行右移 6px，和设置页记录行一致；账号卡也去掉黄色覆盖。
- `AppDialog` 按钮点击后先保留 160ms 按压反馈，再按 skill 的 180ms mech 退出；实现上把 `closing` 与 `leaving` 分开，按钮动效不会被对话框立即裁掉。
- 状态：versionCode 76，release 构建成功，APK 已复制；未截图、未跑全量测试，待真机验收。
- 设置子页仍未改，等用户确认范围。


## 2026-12-28 眉标擦入 + 点击脉冲（beta.15，已构建）
- 除聊天 `// READY` 外，所有 `//` 眉标统一从左擦入：EfEyebrow（Tab/BANNER）与 EfSectionTitle 内的眉标；`// WATCH AI` 保留原字标节奏。
- 为解决点击后按压看不到：所有自绘按钮/行/开关/筛选块/分段/返回键/侧边栏/对话框按钮的 onClick 里补发 PressInteraction 脉冲（emitPressPulse），点击后至少保留 180ms 按压锁存。
- 侧边栏行按下时增加背景反馈，仍只有 trace 色条 + 右移，没有黄色扫光。
- 状态：versionCode 77，release 构建成功，APK 已复制；未截图、未跑全量测试，待真机验收。
- 设置子页仍未改，等用户确认范围。


## 2026-12-28 可见区眉标 + 行反馈延迟（beta.16，已构建）
- 修复“欢迎页 // 有动画，其他 // 没动画”：EfEyebrow / EfSectionTitle 改为进入屏幕可见区才启动 620ms 从左擦入；每次滚动到标题会触发，不再在离屏时提前播完；聊天 `// READY` 保持不动。
- 设置 HomeRow / SettingRow / 会话行点击后先等 180ms 再执行跳转；侧边栏 fromDrawer 先等 180ms 再关抽屉；确保按压反馈在旧页消失前显示。
- 设置页进场通电 420ms 缩短为 160ms，避免盖住眉标动画。
- 状态：versionCode 78，release 构建成功，APK 已复制；未截图、未跑全量测试，待真机验收。
- 设置子页仍未改，等用户确认范围。

## 2026-12-28 按压反馈按 Flutter 文档重做（beta.18）
- 严格按 endfield-ui `references/platforms/flutter.md` 按钮示例：实心黄从左擦入（按下 100ms / 抬起 280ms mech），黄底内容切 `OnSignal`，主按钮（黄底）按下叠 12% 墨色；去掉 Web/PC 的 1.5% 缩放 + 1px 下沉、移动白边亮条、`EfPressIndication` 72% 半透明覆盖。
- 保留 `rememberPressLatch`（按压事件锁存，抬起后保持 180ms）保证快速点按也能看到完整擦入；删除 `emitPressPulse`。
- 改写：`EfButton`、`EfSwitch`、`MiniAction`、`DialogOption`、`FilterChipRow`、`SegRow`、`ToggleRow`、`ModelRow`、顶栏 ≡ / 模型胶囊、思考行、回到底部、发送/停止/附件/消息图标、新对话/清空搜索/会话操作/文件预览、附件移除。
- 侧边栏、设置记录行保持 trace 色条 + 右移 6px（用户认定正确）。
- 状态：versionCode 79，release 构建成功；未跑全量测试/截图；待真机验收。

## 2026-12-28 按压扫线 + 对话框（beta.19）
- 按压擦入改成 demo 的扫线效果：填充从左推进，前沿 3dp OnSignal 墨色扫描线；黄/红（危险操作）填充；100ms 进 / 280ms mech 退。
- 对话框：背景加等高线（efContour，墨色 9%，两角）；尺寸缩小（最大宽 300dp/280dp，高 78%/86%）；点击按钮立即 180ms 退出，去掉额外 180ms 延迟。
- 权限确认对话框（工具调用审批）：不可点空白/返回取消（dismissible=false），参数文本超 600 字截断。
- 新增 `DrawScope.efPressSweep` 统一按钮填充+3dp 黑色扫描线（OnSignal）；所有按钮同时带 `efPressGraphics` 下沉/缩放。
- 设置页子页选中态改黄色：SegRow、ModelRow、会话列表行；输入栏 思考/联网搜索 与筛选块同款颜色过渡；设置返回按钮恢复 beta.16 动画。
- 对话框：等高线背景（efContour 两角）、最大宽 300/280dp、最大高 78%/86%、点按钮立即 180ms 退出；权限确认对话框不可点空白/返回取消、参数超 600 字截断。

## 2026-12-28 按钮按压统一修正（beta.20）
- 新增 `rememberEfPress`（pressed/wipe + dismiss）；`efPressSweep` 改为接收 EfPress，黑线只在按下擦入时出现、末段 10% 淡出，抬起退回不再拖回；下沉缩放固定 100ms
- 全面替换按钮/筛选块/分段/开关行/模型行/对话框按钮/附件移除/滚动到底等按压调用；设置返回/≡/模型胶囊/新对话点击后 180ms 再收起高亮并切换，避免黄块进转场或被遮罩压暗
- 返回箭头按压时切 OnSignal；思考胶囊标签固定「思考」且字重固定，不再变宽变窄；关于页更新记录补到 beta.20
- 状态：versionCode 81，release 构建中；待真机验收。

## 2026-12-28 按钮按压照抄返回键（beta.21）
- 全部按钮改用 rememberEfPress + efPressSweep：仅按下时黄底从左擦入（100ms），抬起 280ms 退回，efPressGraphics 下沉缩放 100/280；无黑线、无点击延迟
- 返回键恢复 beta.16 原样；IconBack 黄底切 OnSignal；思考胶囊固定「思考」定字重；关于页更新记录补全
- 状态：versionCode 82，release 构建成功，APK 1768143 字节 SHA 971c47fbda1564466cda7bb59630368e8219875b773a34c799a974a2d6eac668

## 2026-12-28 修复松手不退回（beta.22）
- efPressSweep 去掉 `if (!press.pressed) return`，按 wipe 绘制填充，松开 280ms 退回；所有按钮沿用返回键那套
- 状态：versionCode 83，release 成功，APK 1768143 字节 SHA 1176104f07ccdf21ea19b25f370059123441f70d32f9f567041d33a50fda43a3

## 2026-12-28 按钮松手向右滑出（beta.23）
- 松开后黄底继续向右滑出（左边界右移、右边缘不动），不再向左退回；未单独发布，已并入 beta.24
- 状态：versionCode 84，改动：`Ef.kt` / `SettingsUi.kt`（changelog）/ `app/build.gradle.kts`

## 2026-12-28 侧边栏动效（beta.24）
- 侧边栏行点击立即开始退出（去掉 180ms 预等待），抽屉 240ms mech 退场播完再跳转；加 drawerNavigating 防连点重复跳转
- 导出也走同一退出再弹确认；系统返回、点遮罩、当前行立即收起；右半屏右滑打开保持
- 逐行亮起对齐 skill：320ms snap、38ms 错开；抽屉 360/240ms、遮罩 200/160ms，减少动效时全部即时
- 保持移动端覆盖式抽屉，不做常驻侧栏/悬停/PC 端效果
- 状态：versionCode 85，release 构建成功（9m15s），APK 1768143 字节 SHA 9788d504eecc9e5d3209e226b1ad4b7962521f7a1b5be86ce22ecd9c0dd51023

## 2026-12-28 beta.25：手表输入/多页修复
- 输入法防自动弹出（efTapToFocus + 浮层清焦点 + softInputMode）；密钥框掩码；输入面板/操作行/回到底部压缩；对话框 compact 收紧
- 设置选项按压统一 trace 条+右移、点击延迟去掉；EfPanel 顶部页签静态；等高线用 skill contour 资源只放对话页
- 显示页显示大小/字号滑杆；欢迎引导重做（去三色条、副标题划线）；保存按钮保存/已保存；用量页控制台重做与会话选择去黄色
- 设置页通电在推入后开始；关于页 LazyColumn + 解析缓存
- 状态：versionCode 86，release 构建成功（6m40s），APK 1834115 字节 SHA 05ec31b051a62c2fdcced563b50efb951044ee98ae07a5aaa02cfd4837577e64

## 2026-12-28 beta.26
- 对话页整块等高线背景、助手消息板底细线、新消息 320ms snap 入场
- 设置/子页推入 360ms、通电 520ms、返回当前页向右滑出（对话框不滑入）；按钮/分段/开关/筛选块按压还原 beta.24 黄色擦入与 180ms 行延迟；记录行保持 trace
- 模型页“粘贴密钥/读取模型列表”行最右加小号保存（即存、短显已保存）；欢迎引导第二页同款，底部大保存移除
- 状态：versionCode 87，release 构建成功（4m56s），APK 1834111 字节 SHA 03e94410be4f4b902e8f2dc199e4742094ea1da25a74692beb2d3dc1315606ae

## 2026-12-28 beta.27：动画 bug 修复
- 返回动画恢复：返回时当前设置页向右滑出，目标页 360ms 渐显（不再 EnterTransition.None 直接盖住）
- 模型切换面板 360/240ms mech、遮罩 200/160ms mech；AppDialog 遮罩 200/160ms mech
- 设置页通电改为延后 120ms + 520ms（不吞标题/眉标动画）；工具卡 320ms snap；欢迎副标题划线延后 420ms
- 状态：versionCode 88，release 构建成功（5m06s），APK 1834111 字节 SHA e7aa3b3c5993afeb87c79fc0d8b4d104c55df45d9b9eac628530558cb67d5518

## 2026-12-28 beta.28
- 主题切换：内存截图旧主题 + 新主题圆形扩散揭示，原点取主题选项中心，3000px/s、240–600ms、减少动效直接切换
- 侧边栏按压条固定黄（Signal）；设置页记录行保持浅墨/深黄
- 加号附件面板改 Chip 底切角按钮（拍照/相册/文件）+ 细线，展开 360/收起 240 mech
- 注意事项已补“侧边栏为深色命令栏，按压条统一黄”
- 状态：versionCode 89，release 构建成功（6m39s），APK 1850495 字节 SHA 921d6b06c3a3aefeda7ca3789306f0b25a1558b349b6d60ffb5b38fe23fde656

## 2026-12-28 beta.29
- Shizuku collectOutput 改用阻塞 waitFor 线程+join 超时，修复 process hasn't exited；新增 ShizukuBridgeTest（已通过）
- EfMessageIn 历史消息不建 graphicsLayer，动画完成移除层；EfContour 改 skill Flutter 等价 Canvas 轻量实现，删除两个大矢量资源
- 用量会话行/选择弹窗点击后延迟 180ms 切换；附件面板展开 360/收起 240 + 三格无边框面板动作条；回到底部 34dp 可见切角方块；⋯ 等 180ms 弹菜单
- 模型页粘贴密钥/读取/保存改次级按钮；欢迎副标题改实心黄底墨字；关于页默认 5 版 + 查看更早；账号刷新改次级按钮+刷新中状态

- 状态：versionCode 90，release 构建成功（4m48s），APK 1784527 字节 SHA a77d5e97ddd67ffdf91ce527622f46f9ad10e2859cf6aff17d9449ab1a385308；ShizukuBridgeTest 2 项通过

## 2026-12-28 1.0.0 正式版
- 版本改为 1.0（versionCode 100），正式发行（非 prerelease）
- 关于页展开更多更新加 animateItem：新版本块 320ms snap 淡入、位置 240ms mech、收起 180ms mech 淡出；键控版本标题

- 状态：正式版 1.0.0（versionCode 100），release 构建成功（5m06s），APK 1784519 字节 SHA ac2763ceeb6089a14e0e9bdf6ae380d239c080976e60777df7bc1d2749440eaa；注意：关于页展开更多更新 animateItem 改动随本版
