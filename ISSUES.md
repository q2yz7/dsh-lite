# DSH Lite 4.0.0-beta.7 问题清单

## beta.7 处理状态（2026-12-26）

- 已落地主要项：S-01~S-06、S-08~S-10（S-07 文案按要求不做）、U-01~U-07 的主要部分、P-01/P-02/P-04/P-06/P-07、F-01~F-10 的主要部分，以及工作区/旧调试死代码。
- 未完成/未验证：新增功能未写自动化测试；长会话 P-03/P-05 只做了部分优化；逐页视觉优化与最终截图、部分无障碍焦点细节、真机验收未做。
- 当前状态：开发版，`WatchUiCheckTest` 通过；全量测试未跑。

> 审计日期：2026-12-25。基线：beta.6 代码（版本号 68；release 提交 `d70bd2a`，当前 `main` 的 `920e194` 只多了验收清单）。
> 方式：只读代码 + 现有自动测试；未改业务代码。真机画面、手感和长会话耗时仍需设备验证。
> 优先级：**P0** 必须修，**P1** 应修，**P2** 清理/待确认。

## 0. 对你已指出的 5 项核对

| 你的原话 | 结论 |
|---|---|
| UI 没有逐页按 skill 审查 | **成立**。没有当前 `EfTheme` 页面的截图/逐页验收；`DesignPreviewTest` 是另一套蓝灰圆角 M3 样张（见 T-02、T-03）。 |
| 模型页、显示页只补了一点 | **成立**。显示页预览是假数据且不反映消息密度；模型页的编辑中状态不刷新；还有眉标、字号/状态显示等缺口（见 U-04、S-09）。 |
| 按压反馈没有覆盖所有控件 | **成立**，见 U-02；另外触控区小于 48dp 的控件比清单里更多（见 U-01）。 |
| 不是所有数字都有动画 | **部分成立，举例需纠正**：性能页 `StatRow` 的轮次/工具耗时/缓存目录 MB 已有 `EfScrambleText`；真正没有的是工具卡耗时、工具数/轮数、会话消息数、文件 KB、滑块标签、余额等（见 U-03）。 |
| 后台通知没做完成/失败 | **成立**，只有运行中通知（见 F-01）。 |

## 1. 设置重复、冲突与文案（S）

### S-01【P0】工具调用轮数有两套或冲突的设置
- `SettingsUi.kt:1106-1111` 性能页：`工具循环上限`，滑块 1..10。
- `SettingsUi.kt:1604-1606` 可用工具页：`最多调用轮数`，只能选 3/5/10。
- 两处写同一个 `prefs.toolMaxSteps`。滑块设到 1、2、4、7、8、9 后，可用工具页没有任何选项被选中；两处范围/文案不一致。
- 建议：只保留一个控件；统一范围；并明确“轮”到底是工具调用轮数还是模型续写轮数。

### S-02【P0】“全自动”说明与实际行为相反
- `SettingsUi.kt:1600` 写“全自动会跳过确认：写文件、屏幕操控、shell 会直接执行”。
- `ToolAccess.kt:47-53` 在 `auto` 下只自动允许 `write/device/exec/watch` 以外的组；写文件、屏幕、命令默认仍是 `ask`，仍会弹确认（除非单工具策略改为 allow）。
- 这是实际产品行为与说明的冲突。要么让“全自动”真正跳过确认（风险自担但要写清），要么把文案改成“只读工具自动允许；写文件/屏幕/命令仍需确认”，并同步改设置名（如“自动允许只读工具”）。

### S-03【P1】思考相关入口多、名称和取值不一致
- `SettingsUi.kt:542-543`“思考深度”（不思考/低/高/最高）在对话选项里；
- `SettingsUi.kt:1720` 模型面板里同样四项；
- `ChatUi.kt:781-783` 输入框“深度思考”开关：关→开永远设为 `2`，原来设为 `3（最高）`或`1（低）`时再开就丢失，变回“高”；
- 同时还有“显示思考过程”（`1043-1047`）、`思考过程`、`默认展开` 等相近名称。
- 建议：统一叫法；“深度思考”开关应保留上一次的思考强度，或在开关旁显示当前级别；把“是否显示思考块/默认是否展开/思考强度”三件事在文案上分开。

### S-04【P1】联网搜索名称和状态不一致
- 设置里叫“联网搜索”（`SettingsUi.kt:1050`），输入框胶囊叫“智能搜索”（`ChatUi.kt:1515`）；toast 又称“联网搜索仅 DeepSeek 支持”（`ChatUi.kt:786`）。
- 只有 DeepSeek 能用（`SettingsUi.kt:1049-1052`、`ChatUi.kt:784-787`），但切到其他供应商时不会清除 `webSearch`；模型页状态行（`435-441`）仍显示“搜索 开”，输入框胶囊也保持开启外观。
- 建议：统一名称；非 DeepSeek 时禁用并隐藏该胶囊/显示明确“不可用”，切换供应商时清理不可用状态。

### S-05【P1】“精简动效”是反着的表达
- `SettingsUi.kt:1087`：`ToggleRow("精简动效", !prefs.animations) { prefs.animations = !it }`。开关打开表示关闭动画，文字读起来却在说“精简”。
- 建议改成“减少动画/关闭动画”，并把系统“减少动态效果”一并考虑（见 U-06）。

### S-06【P1】上下文上限仍重复显示，且“上下文信息”算出来没展示
- 宣称“删除上下文上限展示”：`HANDOVER.md:44`；实际仍显示 `prefs.contextLimit`（固定 1,000,000）：
  - `SettingsUi.kt:1282` 用量页上下文条下方；
  - `SettingsUi.kt:1290` 用量页 `StatRow("上下文", ... / 1,000,000)`；
  - 会话/性能也有上下文估算（`SettingsUi.kt:1126`）。
- `AgentRuntime.kt:46,182` 计算了 `contextInfo`，全仓没有任何 UI 使用它。
- 用量页上下文被显示了两遍（24 段条 + 文本 + StatRow），既重复又偏向开发调试信息。建议只保留一个对用户有意义的数值，或移入调试页。

### S-07【P1】一批文案偏技术/不一致，建议统一
- `流式刷新间隔 66 ms`（`SettingsUi.kt:1106-1107`）：这是实现参数，却放在用户性能页；可改名“输出刷新速度”并加一句通俗说明，或移入开发者选项。
- `工具循环上限`（`1110-1111`）：与 S-01 统一，并说清是“一次回答最多调用工具几次”。
- `核采样`（`536`）：对普通用户过于术语化；可写“回答多样性（Top-P）”。
- `系统提示词`（`1040`）：可写“自定义指令（会附加到每次对话）”。
- “允许操作手机（读屏 / 点击 / shell）”（`1512`）与“shell 会直接执行”（`1600`）：中文里夹英文术语；可统一写“命令”。
- “无障碍已连接 / 无障碍未授权”（`1518`）和动作按钮“已授权”（`1522`）：把状态当按钮名；建议“手机操控已开启 / 去开启”“管理权限”。
- 模型页状态行“思考 0/1/2/3”（`439`）直接显示枚举数字，和设置里的“不思考/低/高/最高”不一致。
- `上下文估算 / 裁剪`（`1126`）、`tokens`/`token` 混用（`1125,1263,1288,1295`）、`API Key` 与 `接口密钥`混用（`1794` 与 `453`）：统一称呼。
- `项目工作区工具只在项目会话里自动发送，普通聊天不会带上。`（`1593`）：项目入口已移除，且 `ToolAccess.kt:15-17` 无条件排除 project 组；这句话现在是假的。
- `清空全部记忆`（`SettingsUi.kt:1226`）没有二次确认，误触会直接清空。

### S-08【P1】记忆“来源”声称支持但实际没有
- `HANDOVER.md:48`、`progress.md:22` 写“支持时间、来源”。
- `MemoryPlugin.kt:8` 的 Fact 只有 `index/text/at`；UI 只显示内容+时间（`SettingsUi.kt:1215-1216`），没有手动/自动来源，也没有来源字段。
- 建议：要么存储来源并显示，要么从文档/进度中删除。

### S-09【P2】模型页输入中的状态和按钮宽度问题
- 顶部 `// CURRENT` 当前模型、接口、搜索/思考/工具状态读的是已经保存的 `prefs`（`SettingsUi.kt:429-441`），在页面里改了供应商/模型/地址后直到离开页面才更新，编辑过程中是旧值。
- 供应商按钮只有 44dp 高（`SettingsUi.kt:357`），低于 48dp；注释写“横向可滚动”，实际是等权 Row，没有横向滚动（`342-362`）。
- 建议：用编辑中的本地值显示预览；按 U-01 统一触控；修正注释或真的改成可滚动布局。

### S-10【P2】首页计数写死、部分行没有实际摘要
- `SettingsUi.kt:1007,1012,1016` 的 4/3/1 项是硬编码；行数以后改了就会错。
- `对话选项`、`性能` 右侧 value 为空（`1009,1015`），而其他行都显示状态/模型/字号等。
- 建议：从实际行数计算，或至少用常量；空值行补上真实摘要或明确不显示“值”的语义。

## 2. UI / endfield-ui 规范（U）

### U-01【P0】大量可点控件小于 48dp，手表上还被再缩一档
- 代码里明确小于 48dp 的点击区（举主要例子）：
  - 聊天顶栏模型选择 32/48、菜单 36/48、回到底部 36/48、抽屉行 38/48（`ChatUi.kt:557,561,577,820,978`）；
  - 输入栏：附件/发送/停止 32/40、深度思考/智能搜索胶囊 26/34（`ChatUi.kt:1433,1518,1531,1535,1556`）；
  - 设置返回 32/48（`SettingsUi.kt:755`）、会话更多 32/40（`692`）、会话行 46/56（`665`）、紧凑 HomeRow/SettingRow 38（`863,1337`）、文件行 36（`1653`）、供应商 44（`357`）、记忆编辑/删除纯文字（`1218,1220`）、附件删除 30（`AttachmentUi.kt:58`）、工具策略按钮约 25 高（`SettingsUi.kt:1479-1487`）、模型/思考链/工具卡展开行只有文字高度（`ChatUi.kt:1084,1179,1317`）。
- 更严重：`MainActivity.kt:254-258` 对手表 `dpScale=0.82`；`MainActivity.kt:536` 把这个密度套给全部 Compose。代码里 38dp 在表上只有约 31dp，48dp 也只有约 39dp。只把数字改成 48 不能满足实际的 48dp 物理热区。
- 这是和“点击区至少 48dp”直接冲突的全局问题，需要决定“抬高可见行/按钮”还是“保持紧凑但接受不达标”。

### U-02【P0】按压反馈没有覆盖所有控件
- `MiniAction`、`DialogOption` 只有 `translationY` 下沉，`indication = null`，没有黄色擦入（`MainActivity.kt:363-399`）。
- `pointerInput { detectTapGestures }` 的控件完全没有按压态：回到底部（`ChatUi.kt:820`）、`MicButton`（`1702`，暂未使用）、`AccountCard`（`SettingsUi.kt:1838`）、`ModelCard`（`1742`，暂未使用）。
- `FeaturePill` 有自定义擦入但没检查 `motion.enabled`（`ChatUi.kt:1550-1555`）。
- 记录行（HomeRow/SettingRow）用左侧黄条+右移，这符合 record row 的规则；这里不应强制改成满按钮擦入，但要有统一规则。

### U-03【P1】数字动画没有全覆盖
- 已有落定的：`StatRow`（`SettingsUi.kt:1433-1436`）、用量页主数字/费用（`1262-1268`）、页头 meta（`PageScaffold` 的 `EfScrambleText`）。
- 仍为普通 `Text` 的真实数字包括：
  - 聊天工具卡里的 `durationMs`（`ChatUi.kt:1195`）；
  - 忙碌条里的工具数量（`752`）、工具组“第 N 轮 / 工具 N 次”（`1086,1136`）、工具卡展开项；
  - 会话列表消息数（`SettingsUi.kt:687`）、首页分组“N 项”（`784`）、首页写死计数；
  - 流式刷新间隔、工具轮数、语速/音调、工具数（`1106,1110,1140,1142,441,1453`）；
  - 文件 KB（`1657`）、账号余额（`1806-1810,1866`）、模型页状态行工具数（`441`）。
- 建议先明确“所有数字”的范围（见结尾待确认）；非滑块实时值统一走一个数字组件。

### U-04【P1】显示页预览/模型页元素不完整
- 显示页预览是写死的“示例消息”“No.01”“示例记录”“完成”（`SettingsUi.kt:1062-1071`）。按 skill 的“数字必须真实、模板占位要换掉”，这属于假数据；而且 `prefs.density` 只在聊天列表使用（`ChatUi.kt:615`），显示页改“消息密度”时预览不变。
- 建议用当前会话的真实标题/消息数/最新消息来预览，并把 fontScale、density、显示回答时间的效果都反映到预览里。
- 模型页当前只加了接口/搜索/思考/工具四行（`435-441`），没有把“编辑中预览、当前模型、模型列表状态、密钥/账号状态”组成完整的一页；需要一份明确的元素清单再补。

### U-05【P1】颜色和“真实数据”规则
- 黄色当文字色：会话列表选中行的“当前”“置顶”（`SettingsUi.kt:684,689`）。skill 规定强调色只做填充；应改成黄底+墨字的小标签，或改墨字。
- 预算超限用红字（`SettingsUi.kt:1321,1324`）；已确认的产品例外只有“完成绿 / 失败红”，预算告警是否也要红需要确认，默认按 skill 应使用黄块/墨线。
- 中间点 `·` 作为字段分隔符：`ChatUi.kt:1180`、`SettingsUi.kt:1122,1453` 等；skill 要求用 `│` 或 `/`。
- 多个英文眉标只有英文，没有对应中文：`MainActivity.kt:338`（CONFIRM）、`SettingsUi.kt:429`（CURRENT）、`1062`（PREVIEW）、`1803`（BALANCE）、`ChatUi.kt:635`（READY）、`1318`（THINKING）、`1471`（MESSAGE）。需要统一“英文眉标+中文标题”。
- 切角被用在不可点容器上：例如用户消息气泡 `ChatUi.kt:1287` 的 `CutButton`（消息气泡本身不可点）；skill 的规则是“切角=可点击，正文/展示/不可点容器直角”，需统一审查菜单、卡片、气泡等。

### U-06【P1】动效开关覆盖不全，系统“减少动态效果”未接入
- `LocalMotion` 只由 `prefs.animations` 生成（`MainActivity.kt:503`），没有读取系统动画缩放/减少动态效果设置。
- 以下动画没有判断 `motion.enabled`：`HomeRow` 的 bg/bar（`SettingsUi.kt:858-859`）、`SettingRow`（`1333-1334`）、抽屉行 bar（`ChatUi.kt:975`）、`FeaturePill`（`1550`）、`menuAlpha`（`ChatUi.kt:653` 附近）等。
- 与 S-05 的“精简动效”一起修：要么“减少动画”关掉这些；要么明确哪些是功能必需的。

### U-07【P1】无障碍缺口
- 实际有 `contentDescription` 的只有新会话、头像、图片（`SettingsUi.kt:637,1780,1850`、`AttachmentUi.kt:102`）。
- 返回、发送/停止、附件、更多、复制/分享/朗读、回到底部、抽屉等图标按钮没有标签；多数自定义 `clickable` 没有 `Role`。
- `EfSwitch` 只有 `Role.Switch`，没有 checked/stateDescription；`SegRow` 的选中状态没有语义；`LiteSlider` 只靠 `pointerInput`，读屏不能操作、也没有进度语义。
- 建议给所有交互元素补语义；图标按钮用“动作名称”作为读屏标签。

## 3. 长会话滚动与性能（P）

### P-01【P0】Markdown 主线程解析 + 过小缓存，直接造成滚动卡顿
- `MdText`（`ui/Md.kt:234-243`）：`text.length <= 20,000` 就在组合期同步 `MdCache.get` → `parseMdBlocks`，没有放后台。
- `MdCache`（`Md.kt:220-232`）只按条数保留 48 项；超过 48 条历史消息，往回滚会重新解析。缓存也没有按字符/内存上限限制，长文本多了反而可能占内存。
- `normalizeMarkdown`（`Md.kt:29-41`）每一行都 `line.matches(Regex(...))` 并 `replace(Regex(...))`；正则被反复编译。表格分隔行也在每格重新 `Regex(...)`（`Md.kt:110`）。长消息解析成本很高。
- `>20,000` 的文本走 `StreamingMdText`（`Md.kt:245-256`），没有解析缓存；每次 item 重新进入组合都会在 `produceState` 里重新解析；等待期间直接显示原始 Markdown。
- 这解释了“长会话浏览历史时滚动很卡”；需要优先把解析移出主线程、缓存按内容复用、去掉逐行正则编译。

### P-02【P0】流式时整个聊天屏幕每 tick 重组，且流式气泡每次都重解析全文
- `ChatUi.kt:541` 在 ChatScreen 组合作用域读取 `stream.content.length + stream.reasoning.length`，content 每 32–200ms 变一次（`ChatStream.kt:25-26`）就使整屏失效；`LaunchedEffect(streamLength, busy)` 也每 tick 重新启动。
- 流式气泡固定走 `StreamingMdText`（`ChatUi.kt:1346-1350`，`plain=true`），`produceState` 每次内容变化都重新解析整段（`Md.kt:245-256`），不是增量。
- 这会在长会话生成期间放大卡顿；建议把 stream 长度观察移到只负责滚动的 effect、用 `snapshotFlow` 读，流式过程中使用轻量文本/节流解析。

### P-03【P1】每条消息的高成本布局/选择组件
- 每个 `Bubble` 都包一层 `BoxWithConstraints`（`ChatUi.kt:1278`）；每个消息是一个 subcomposition，滚动时新进入视口都要建立。
- Markdown 渲染里每个 `TextBlock`/`CodeBlock` 都包 `SelectionContainer`（`Md.kt:188-214`）；一个多段消息会产生很多选择容器。
- 建议实测确认影响；至少可以把每个消息的宽度计算移出 `BoxWithConstraints`，并评估用消息级/按需选择替代逐块 `SelectionContainer`。

### P-04【P1】图片附件没有缩略图缓存
- `ImageAttachment` 每次进入组合都在 `produceState` 里 `decodeThumbnail` 读盘/缩放（`AttachmentUi.kt:94-95`）；滚动离开再回来会重复解码。
- 长会话含图片时会出现额外 IO/bitmap 抖动；应加内存 LRU/缩略图磁盘缓存。

### P-05【P1】会话保存/首次加载在主线程，长会话时造成夹顿
- `Store.init` 在 `MainActivity.onCreate` 同步读取全部会话并 `Session.fromJson`（`Store.kt:81-100`、`MainActivity.kt:486`）。
- `Store.save` 在调用线程序列化**所有**会话并 `replaceAll` 重写整张表（`Store.kt:112-117`、`SessionDb.kt`），而 `AgentRuntime.persist` 在发送开始/结束/停止时调用（`AgentRuntime.kt:64-68,105,137,451`）。
- 长会话、工具事件多的会话会拖慢发送/完成/切换。`Session.toJson` 同时保存 `toolCalls` 和含调用的 `events`（`Store.kt:23-34`），JSON 体积还会翻倍。
- 建议：只在 IO/后台保存、按会话增量更新；序列化前对长字段/事件去重或分表。

### P-06【P1】长会话打开用量/性能页的主线程成本
- 用量页在组合中多次调用 `ContextManager.estimateTokens(selected.messages)` 和 `Usage.stats(...)`（`SettingsUi.kt:1255,1282,1290`）；长会话会在主线程反复遍历消息。
- 性能页 `Store.current()`、`Usage.stats`、`cacheDir.walkTopDown()`（`1104-1115`）也在组合时计算；`walkTopDown` 遍历缓存目录可能很慢。

### P-07【P2】消息 ID 不持久化，重启后 LazyColumn key 全变
- `Session.toJson` 没写 `Msg.id`（`Store.kt:23-34`），`Msg.fromJson` 用默认随机 UUID（`ChatApi.kt:10-26`）。
- 重启后所有消息 key 改变，任何依赖 key 的滚动/展开状态都会丢；现在虽然滚动位置靠 index 恢复，但 key 不稳定是隐患。

## 4. 功能与细节 bug（F）

### F-01【P0】完成/失败通知缺失（用户已指出）
- `KeepAliveService.kt:19-32` 只有“正在处理任务”的前台通知；`AgentRuntime.kt:450` 结束时只 `Control.stop`，没有任何 `notify`。
- 需要：完成/失败通知、点击回会话、失败原因、并发任务通知 ID 管理、Android 13+ 通知权限处理；不能只在 App 前台才有效。
- 相关缺口：等待工具确认时如果 App 在后台也没有通知，任务会一直停在授权等待。

### F-02【P1】双击返回退出实际上做不到
- `ChatUi.kt:409-427`：第一次返回设 `backAt`、Toast“再按一次返回退出”，同时 `onSessions()` 切到会话页；ChatScreen 离开组合，`backAt` 状态丢失。会话页自己的 BackHandler 只回聊天（`SettingsUi.kt:550`）。第二次返回不会退出。
- 建议：要么第一次返回直接退出/切后台，要么把双击计时状态提升到 MainActivity 全局，并明确各页面返回层级。

### F-03【P1】关闭自动跟随设置后，发送仍会强制跟随
- `ChatUi.kt:481` 在发送成功后无条件 `autoFollow = true`；`autoFollow` 初始虽读 `prefs.autoFollow`（`350-351`），但发送后设置被忽略。
- 若“自动跟随最新输出”关闭，用户仍会被拉到底部。

### F-04【P1】删除会话不清理运行层，后台任务可能继续
- `ChatRuntimeManager` 是全局 HashMap（`AgentRuntime.kt:471-480`），`remove()` 没有任何调用点；`Store.delete`（`Store.kt:186-193）不停止 busy runtime。
- 删除正在生成的会话后：字符串/消息/状态留在内存，生成协程继续跑，完成时还可能尝试持久化已删除的会话。至少会内存泄漏；应停止任务、取消协程、移除 runtime、取消相关通知。

### F-05【P1】登录凭据落盘与其它凭据处理不一致
- `LoginActivity.kt:86` 直接把 `dsToken` 明文写 SharedPreferences；`Prefs.secretGet` 读到明文时才迁移到 `SecretBox`（`Prefs.kt:61-69`）。
- 结果是登录后到下一次读取前有一段时间明文 token 在本地；还可能出现 UI 读之前进程被杀，token 一直明文。建议统一通过 Prefs/SecretBox 写入。

### F-06【P2】账号缓存恢复后仍显示旧错误
- `AccountCache.ensure` 成功分支没有清空 `error`（`AccountCache.kt:46-55`），失败后再刷新成功，页面仍显示旧错误。

### F-07【P2】保活服务静默吞异常
- `KeepAliveService.Control.start/stop` 用 `runCatching` 丢弃异常（`KeepAliveService.kt:42,45`），后台被系统限制时用户和日志都看不到失败；至少写日志/记录状态。

### F-08【P2】OpsService 命令输出的跨线程访问
- `OpsService.kt:90-112` 读线程不断改 `StringBuilder out`，主线程同时读 `out.length` 并在结束后 `out.toString`，没有同步；极端情况下输出竞争/损坏。附件的 `reader.join(300)` 也不能保证读完器已停。

### F-09【P2】未使用的状态/数据
- `contextInfo` 计算但无 UI 使用（`AgentRuntime.kt:46,182`）。
- `smoothScrollPending`、`scrollingToBottom` 只写/只声明未使用（`ChatUi.kt:352-353,485`）。
- `Prefs.think` 完全无引用（`Prefs.kt:52-55`）；`Prefs.contextLimit` 写入固定值，无用户可配置意义。
- 这些说明“完成”的代码里仍有半成品。

### F-10【P2】`Store.init` 数据库读取失败时没有用户可见降级
- `runCatching { db?.loadAllJson() }.getOrDefault(emptyList())`（`Store.kt:86`）会把数据库读取失败当成“没有会话”，随后建空白会话；可能造成用户看到会话消失而不知道原因。建议区分“空”和“读取失败”，失败时提示/保留备份。

## 5. 测试与文档口径（T）

### T-01【P0】测试把不达标的尺寸当 PASS
- `WatchUiCheckTest.kt:229-237` 明确断言“回到底部 36×36dp”并 `Report.check(..., true, "36×36dp...")`。
- `WatchUiCheckTest.kt:328` 模型面板只断言行高 `<= 48dp`，是上限不是下限。
- 所以“51 项全过”不能证明 48dp/按压/数字/通知达标。

### T-02【P0】`DesignPreviewTest` 是旧 UI 样张，不能作为当前验收证据
- `DesignPreviewTest.kt:61-72` 自建蓝/灰/8dp 圆角 M3 色板，`206` 用 `RoundedCornerShape(rowCorner)`；`342` 把截图写到 `/sdcard/Download/DSH-Go/design-preview-m3`。
- 它渲染的不是生产 `EfTheme` 页面；如果用它看“当前界面”会被误导。应删除/改成真实 `EfTheme` 页面截图，并避免测试向用户下载目录写文件。

### T-03【P1】测试视口和系统覆盖不足
- UI 测试基本是 `w186dp-h215dp` 手表视口（`WatchUiCheckTest`、`LocalRegressionTest`、`DesignPreviewTest`）；`AppStartupTest` 只验证启动，不验证手机/平板 UI。
- 所有 Robolectric 配置都是 SDK 35；实际设备是 Android 8.1（API 27）和 Android 12（API 31），没有对应测试。
- 没有真实页面浅/深色截图、没有平板宽度布局、没有长会话性能基准。

### T-04【P1】测试没覆盖这次发现的规则
- 没有测试：重复设置/取值冲突、自动跟随关闭后发送、联网搜索切供应商、双击返回、删除运行中会话、完成/失败通知、48dp 物理热区、按压反馈、动效开关、系统减少动效、无障碍标签、长 Markdown 解析耗时。

### T-05【P0】交接/进度/应用内说明存在不实完成状态
- `HANDOVER.md:51`、`progress.md:26`：“图标触控区 48dp、按钮黄色擦入、清理遗留圆角、去掉常驻装饰动效”——48dp/擦入/动效覆盖不成立。
- `HANDOVER.md:53`、`progress.md:28`：“数字落定动画覆盖 StatRow、用量、费用、页头 meta、状态行”——未覆盖全部真实数字，且统计范围的表述过度。
- `HANDOVER.md:48`、`progress.md:22`：记忆“来源”未实现（S-08）。
- `HANDOVER.md:44`：上下文上限展示并没有删除（S-06）。
- 应用内更新说明（`SettingsUi.kt:1155`）也重复了“所有 StatRow…图标按钮…按 skill 清理…”的表述，需要随修复一起校正。
- `DEVICE-CHECK.md` 目前只列 3 项真机验证；需加入“UI 逐页审查/长会话性能/设置与文案 regression”后的验收结果。

## 6. 死代码与清理（C）

### C-01【P2】旧作品页仍随包编译
- `Vibe.kt` 无入口但仍在仓库；使用旧 M3 风格、硬编码颜色（`Color.White`、`0xFF0F0F0F` 等）、圆角，且 `-keep class com.dshlite.**` 让它仍留在 release 包。还带着 `ProjectStore`。
- 相关项目工具仍出现在 `LocalTools`/`ToolAccess` 文案里但 project 组被无条件排除（`ToolAccess.kt:15-17`、`SettingsUi.kt:1593`）。要么恢复项目入口，要么完整删除项目工具/文案。

### C-02【P2】无调用的控件/旧代码
- `MicButton`（`ChatUi.kt:1702`）无调用；`ModelCard`（`SettingsUi.kt:1742`）无调用。
- `CloudBuild.kt`、`Pairing.kt` 和高级页里的 `pairStatus`/`cloudOpen`/`buildStatus` 等变量没有对应 UI；只留下死代码/误导。
- `Exporter.toText` 和 `.txt` 文件名路径仍在，但产品说明已改成只导出 MD+JSON。
- `LocalTools` 的 `wifi_status` 仍在 `execute` 分支但不在分组/工具说明中，且 Manifest 已移除 WiFi 权限；是不可达旧代码。

## 7. 建议的修复顺序（先列，不改）

1. **先定口径**：48dp 是否在手表上按物理值严格执行；数字动画范围（滑块例外）；“全自动”到底做什么；显示页预览是否必须用真实数据；是否删除 Vibe/项目工具。
2. **修会导致“上当”的验证/文档**：T-01/T-02/T-05、S-01/S-02、S-08、F-01 这类明确的假完成/冲突项，避免后续继续基于错误清单开发。
3. **修交互硬伤**：U-01/U-02/U-06/U-07、F-02/F-03/F-04、F-05。
4. **长会话性能**：P-01/P-02 优先（Markdown 解析、缓存、流式重组），再测 P-03/P-04/P-05；每步加回归/基准。
5. **逐页 UI 重构/补齐**：用真实 `EfTheme` 页面截图（手表/手机/平板、浅/深色）逐页对照；补 U-03/U-04/U-05、S-03/S-04/S-06/S-07/S-09/S-10。
6. **清理与发版**：C-01/C-02（删除前列清单），更新文档，自动测试通过后出 beta.7，再真机验证。

## 8. 需要你确认的 5 个判断

1. 手表紧凑布局是否也要满足**物理 48dp**（可能会让设置页和输入栏变高/更依赖滚动）？
2. “所有真实数字都有动画”是否包括滑块标签/余额/版本号，还是只限统计数字（我建议滑块拖动中的实时值不落定）？
3. “全自动”是否要真正跳过写文件/屏幕/命令的确认（还是保持现在只自动读工具、改文案）？
4. 显示页预览是否改用当前会话真实数据；项目工作区/Vibe 页面是删除还是恢复？
5. 预算超限红字是否保留（目前确认的例外只有完成绿/失败红）？
