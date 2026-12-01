# DSH Lite 进度

## 已完成
- [x] 单 Activity + Compose，minSdk 26，圆/方屏自适应、字号随屏宽缩放
- [x] 设置页父子结构、会话列表、自动保存、新对话
- [x] OpenAI 兼容流式对话（SSE），Markdown 渲染，代码块卡片
- [x] 模型列表拉取、模型选择底部面板、思考深度四档（DeepSeek 仅 Chat/Reasoner 两档）
- [x] DeepSeek 账号登录（WebView + OAuth PKCE，x-dsh-auth-token）
- [x] 左边缘右滑抽屉、弹簧动画、release R8 压缩（1.2MB）
- [x] 朗读/复制、中断、重新回答
- [x] DeepSeek 官方接口适配（不发 tools / reasoning_effort，避免 422）

## 2026-12-02 完成（v1.6.0）
- [x] 系统提示注入当前时间、禁止自我怀疑
- [x] Markdown 行首 # 与 - 归一化，不再露记号
- [x] 联网搜索走 Anthropic 原生 web_search 工具（去掉误报提示）
- [x] 思考默认状态改为「默认收起/默认展开」二选一
- [x] 自动滚动只在靠近底部时触发（修复默认展开后不能上滑）
- [x] 账号信息进程内缓存（头像/昵称/余额 5 分钟复用）
- [x] 账号页与卡片共用缓存，头像同步
- [x] 账号页独立入口，返回回对话；设置子页返回直达对话
- [x] 删除会话二次确认
- [x] 麦克风权限请求
- [x] 语音 TTS 语速/音调设置
- [x] 「可用工具」只读页
- [x] 供应商预设：DeepSeek / OpenAI / Gemini / 自定义
- [x] 已登录账号模式隐藏 Key 与读列表入口

## 进行中
- [ ] 账号卡片（头像/用户名/余额）+ 详情页与官方页面入口
- [ ] 供应商选择（DeepSeek / 自定义 OpenAI 兼容）、温度调节
- [ ] 推理链（thinking）折叠展示，默认收起，设置可开
- [ ] 对话语言跟随系统 + 设置项
- [ ] 设置页底部重复 Key 入口、关于页版本号写死等 bug

## 待做
- [ ] 本地工具调用（file / http / 计算等），参照 dshwatch
- [ ] DeepSeek 官方联网搜索（依赖服务端能力，待确认）
- [ ] 云端构建（GitHub Actions）
- [ ] 会话搜索、导出
- [ ] 局域网配对导入 Key/登录态
- [ ] 多供应商管理（OpenAI / Gemini / 自定义）
