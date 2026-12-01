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
