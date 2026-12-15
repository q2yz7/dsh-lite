# 当前状态

- 目标：一块表上能日常用的 DSH 客户端，模型能真的操作手机（无障碍读屏点击 + Android shell），不只是聊天。
- 级别：2.4.1 已完成 24 项反馈修复；本机自检 28 项（27 PASS + 1 PART），release 包已构建。
- 卡点：2.4.1 需要真机验收——自动键盘、动画与流式手感、附件选择与图片发送、工具/联网搜索真实接口调用、无障碍读屏点击/shell、MediaStore 日志落盘。
- 下一步：安装 `/sdcard/Download/DSH-Go/dsh-lite-2.4.1/DSH-Lite-2.4.1-watch.apk`（同签名覆盖 2.4.0）→ 设置→可用工具→打开「允许操作手机（读屏 / 点击 / shell）」并授权 → 让模型执行「列出 /sdcard/Download 的文件」与「读一下当前屏幕」，再按实际体验收 bug。
- 坑：
  - release 固定 debug 签名（1BE8071C），换签名只能卸载重装，会丢会话；
  - 2.4.1 的 Anthropic 工具协议只做了请求体单测，尚未用真实 Key 做真机联调；工具与联网搜索同时开启时会走该端点；
  - 旧 2.4.0 文档写的 `/sdcard/Download/DSH-Go/dsh-lite-2.4.0/` 目录在本机不存在；2.4.0 APK 仍可从 `/root/DSH软件开发/DSH-Lite-2.4.0-watch.apk` 获取；
  - 本机 5.7G 内存，release 只跑一个，-Xmx850m --max-workers=1；
  - 自检工具 `./check-ui.sh` 输出文字化界面（约 5KB），不读图；
  - 日志/导出目录已改为 Download/DSH-Lite/（旧文件仍在 DSH-Go/）。
