# 交接文档：DSH Lite 4.0.0-beta.11

> 2026-12-26 beta.9：按 endfield-ui skill 重做设置页（模型与接口为样板，其他设置页统一看板/字段/筛选块/英文分区眉标）；思考强度只在 DeepSeek 显示；会话行 trace 按压、关于页拆块、表单 48dp、减少动画过渡一并打包。未做截图，未跑全量测试。
> 2026-12-26 beta.8：记录行改为 trace 按压条、非交互切角清理、按钮统一切角、数字动画回退到 beta.6 范围、抽屉副标题移除日志。未跑全量测试/真机验收。
> 已完成：物理 48dp 热区、主要数字动画、设置口径/重复项、显示页真实预览、首页真实计数、模型编辑态、长会话解析/流式/缓存优化、后台完成/失败与等待确认通知、双击返回/自动跟随/删除会话清理运行层、登录 token 加密保存、工作区与旧调试死代码移除。
> 未做：全量测试与新增功能测试、逐页视觉优化与最终截图、部分无障碍焦点细节和长会话剩余优化。S-07 文案按用户要求未执行。
> beta.9 APK SHA-256：`4b46df22da5c21e8245883e5be34dbb06df2949b70d0821b1ad32b903ddd057e`
> 用户偏好：下回把逐页视觉美化与截图放在最高优先级，先于其它功能和测试。
> 美术补充：以 endfield-ui 为基础，但保留/增强状态动画与动态效果；CHAT 徽标切角、聊天忙碌黄线/欢迎页标记条、英文眉标配对不必强制改。
> 以下为 beta.6 历史交接内容。

> 写于 2026-12-25。先读这页，再动代码。
> 当前是测试版，**真机验证还没完成**，不要当作最终完成版。

## 一、一句话现状

代码、回归测试（51 项）和 release 构建已完成，版本 **4.0.0-beta.6（versionCode 68）**；还差 3 项真机验证：Shizuku 实际授权调用、平板长会话流畅度、安装后存储占用。

beta.5 在用户的设备上打开即闪退，已确认原因并修复：`ShizukuProvider` 的 `android:exported` 写成了 `false`，而 Shizuku 库在 `attachInfo()` 里强制要求 `true`（官方示例也是 `true`），Android 进程启动时直接抛 `IllegalStateException`。beta.6 已改为 `true`（仍由 `INTERACT_ACROSS_USERS_FULL` 权限保护），并新增启动回归测试。

- 仓库：https://github.com/q2yz7/dsh-lite （分支 `main`）
- 当前提交：本轮 beta.6 修复提交，具体哈希见 `git log -1`
- 本地代码：`/root/workspace/projects/dsh-lite/current`
- Release：https://github.com/q2yz7/dsh-lite/releases/tag/v4.0.0-beta.6
- 进度：`progress.md`
- 真机验收清单：`DEVICE-CHECK.md`

## 二、测试包

- 文件：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.6/DSH-Lite-4.0.0-beta.6-watch.apk`
- versionName：`4.0.0-beta.6`
- versionCode：`68`
- 大小：1,788,899 字节
- SHA-256：`47fa1a90f17ff7cfba459374c3a15b9f4be85b5792190d11964c35d0c8ead520`
- APK 内 Manifest 已复核：versionCode 68、ShizukuProvider `exported=true`、签名仍是 1BE8071C
- Release 标为 prerelease

## 三、设备与约束

- OPPO Watch 2 42mm：Android 8.1（API 27）、方屏、内存小、无 root
- TicWatch Pro 3：Wear OS / 圆屏
- 用户主要在手机/平板操作，没有 PC
- Android 8.1 无法在设备本地自行启动 Shizuku；需要 ADB/root 方式启动 Shizuku 后才能测
- 当前环境 `adb devices` 只有 `emulator-5554 unauthorized`，没有已连接的真机；本轮真机项无法在当前会话完成

## 四、本轮已完成

- 日志从聊天导出拆分：会话导出只产生 `.md` + `.json`，日志独立导出
- DSH 式有序过程事件：思考 / 工具 / 联网搜索；流式显示、保存、导出一致
- 错误双写、空助手消息、重复工具卡、流式截断修复
- 会话列表长按菜单改为显式点击入口；置顶保留
- 高级调试入口清理：局域网配对、云端构建等不再暴露
- 性能页：真实耗时、首字延迟、工具耗时、token、上下文估算、内存与缓存；删除重复统计和上下文上限展示
- Markdown：长文本星号修复、解析缓存、后台解析、选择与外部点击清除
- 欢迎页高亮条独立扫出；输入框无效“0 字”移除
- 供应商按钮等宽；模型页补接口/搜索/思考/工具状态；显示页补记录预览
- 记忆插件支持时间、来源、手动新增/编辑/删除/清空
- **Shizuku**：`ShizukuBridge` + `shizuku_shell` + 可用工具页授权/刷新/状态；未授权直接失败
- **后台保活**：Agent 运行期前台服务 + 通知；结束/中断自动停止；通知权限入口
- 按 `endfield-ui` skill：图标触控区 48dp、按钮黄色擦入、清理遗留非零圆角、去掉常驻装饰动效
- 产品覆盖：完成绿 / 失败红（用户明确要求保留，偏离 skill 默认状态色）
- 数字落定动画：StatRow、用量、费用、页头 meta、状态行
- 自动跟随最新输出可作为真实设置项
- **beta.6**：修复 ShizukuProvider 导出标记导致的启动闪退，补启动回归测试；`shizuku_shell` 同时读取 stdout/stderr，加 60 秒超时与输出上限，补 JVM 测试

## 五、待做/待验证（未完成）

1. 装 beta.6，先确认能正常启动（beta.5 打不开的问题）
2. 有 Shizuku 的设备上完成授权，实际调用 `shizuku_shell`
3. 平板长会话滚动流畅度
4. 安装后存储占用
5. 以上失败时按真机结果修复；修完再出最终包

当前不能标成“全部完成”。`progress.md` 里也是同样状态。

## 六、关键实现与风险

- `ShizukuBridge.kt`：Shizuku 状态/授权/执行入口。执行使用反射调用 `rikka.shizuku.Shizuku` 的私有静态 `newProcess`；R8 已配置 keep `rikka.shizuku.**`，但**未真机验证**。shell 输出由两条线程并发读取，60 秒超时会终止进程并返回部分结果。
- **Manifest 的 ShizukuProvider 必须保持 `android:exported="true"`**：Shizuku 库的 `attachInfo()` 会检查，改成 `false` 会造成启动即闪退；普通应用访问由 `android.permission.INTERACT_ACROSS_USERS_FULL` 挡住。`LocalRegressionTest.shizukuProviderIsExportedToAvoidStartupCrash` 已覆盖。
- `KeepAliveService.kt`：`FOREGROUND_SERVICE` + `SPECIAL_USE` + 通知；Android 13+ 需要 `POST_NOTIFICATIONS`，工具页有授权入口。Android 14+ 使用 `specialUse` FGS 类型。
- `app/libs/` 已提交 Shizuku 四个 AAR：api、provider、aidl、shared；不要删除，否则 release R8 会缺 `moe.shizuku.server.*`
- 旧 `Vibe.kt` 是没有入口的遗留作品页，圆角已清理，但还没删除；不影响当前导航
- 签名固定为 debug 证书 SHA-256：`1be8071c6ea9ddcf074f422d8ff839d5bc38b4e9c7af1b5267d6d1ffeb48811d`；换签名覆盖安装会丢会话，需要先卸载
- 构建、Gradle 和测试命令见 `progress.md`
- release R8 构建很慢且吃内存，构建前先清掉 Gradle/Kotlin 进程，只跑一个 release
- 当前 `STATE.md` / `TODO.md` / 旧 CHANGELOG 里有历史内容，当前状态以本文件、`progress.md` 为准

## 七、下一步

1. 用户装 beta.6 确认能打开；如果仍打不开，先收系统版本、闪退现象/截图、`adb logcat`（没有 PC 就让用户反馈现象）
2. 让真机连上（或用户装包后反馈）并完成三项验证
3. Shizuku 失败时收集：设备系统版本、Shizuku 版本、授权页状态、`shizuku_shell` 报错、export 日志
4. 平板卡顿：记录长会话大概消息数、滚动是否掉帧、Markdown 长文本是否仍卡
5. 存储：记录系统设置/包管理里的“应用大小”和“数据大小”
6. 三项通过后，才做最终确认和最终包；在此之前不继续无意义出 beta

## 八、用户协作规则

- 中文、简短；不要反复道歉，直接说结果
- 分清“需要测试”和“确实没做完”，不要混着说
- 触发冲突时先问用户，不擅自替他决定；之前确认过的产品覆盖（完成绿/失败红）保留
- 不做完不发包；不要用 beta 当“没做完”的借口
- 用户不上 PC 时不要给需要 Android Studio 的方案
