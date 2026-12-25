# DSH Lite 进度

- 更新时间：2026-12-25
- 当前版本：4.0.0-beta.6（versionCode 68）
- 当前测试包：`/sdcard/Download/DSH-Go/dsh-lite-4.0.0-beta.6/DSH-Lite-4.0.0-beta.6-watch.apk`
- SHA-256：`47fa1a90f17ff7cfba459374c3a15b9f4be85b5792190d11964c35d0c8ead520`
- 本地状态：`LocalRegressionTest`、`SettingsNavTest`、`WatchUiCheckTest`、`DesignPreviewTest`、`AppStartupTest` 共 51 项通过；release 构建成功
- 目标状态：代码与自动测试完成；真机验证还没做，不能标为最终完成

## 已完成

- 统一单一分支，清理多 worktree 遗留
- 聊天导出拆分：只生成 Markdown + JSON，日志独立导出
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
- 后台通知权限入口
- 按 endfield-ui skill：图标点击区恢复 48dp，按钮 / 图标补黄色擦入按压反馈，清理遗留非零圆角，常驻装饰动效移除
- 产品覆盖：完成绿 / 失败红保留
- 数字落定动画覆盖 StatRow、用量、费用、页头 meta、状态行
- 自动跟随最新输出可作为真实设置项
- 回归测试新增：Shizuku 未授权 fail-closed、工具挂载、聊天导出不产生 `.log`
- beta.5 用户反馈打不开：确认是 `ShizukuProvider` 的 `exported=false` 触发启动崩溃；beta.6 改回官方要求的 `true`（仍由 `INTERACT_ACROSS_USERS_FULL` 权限保护），并补启动回归测试
- `shizuku_shell` 同时读取 stdout/stderr，加 60 秒超时、输出上限和进程终止；补 JVM 回归测试
- 新增 MainActivity 启动冒烟测试，覆盖进程启动、主题与首个页面创建

## 待真机验证

1. 在有 Shizuku 的设备上授权应用，并实际调用 `shizuku_shell`
2. 平板长会话滚动与性能
3. 安装后存储占用

当前环境 `adb devices` 只有 `emulator-5554 unauthorized`，没有在线手表或平板，因此上述三项无法由当前会话完成。

## 构建

```bash
export ANDROID_HOME=/root/android-sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64
export PATH=/usr/lib/jvm/java-17-openjdk-arm64/bin:$PATH

/root/gradle-8.9/bin/gradle :app:assembleRelease \
  --offline --no-daemon --max-workers=1 \
  -Pkotlin.compiler.execution.strategy=in-process \
  -Dorg.gradle.jvmargs="-Xmx640m -XX:+UseSerialGC -XX:MaxMetaspaceSize=384m"
```

Release 使用固定 debug 签名；换签名需要卸载重装并会丢会话。

## 已知事项

- 真机验证未完成前，不把当前包称为最终完成版。
- 剩余真机项如发现问题，按问题结果继续修。
