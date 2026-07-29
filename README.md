# 🌾 农晓 — 智慧农业病虫害诊断与知识服务平台

拍照识别病虫害 + AI 给出防治方案，面向农民的智慧农业诊断平台。

## 技术栈

| 模块 | 技术 |
|------|------|
| 后端 | Spring Boot 2.7 + MyBatis Plus + MySQL + Redis + RabbitMQ + JWT + WebSocket |
| AI 服务 | Python FastAPI + PyTorch (ResNet + RAG) |
| 管理后台 | Vue 3 + Element Plus + ECharts 5 |
| 小程序 | UniApp (Vue 3) |
| 大模型 | DeepSeek / 通义千问 |

## 核心功能

- **AI 病虫害诊断** — 拍照识别，50+ 作物、200+ 病虫害
- **RAG 知识问答** — 基于 DeepSeek 的农业知识问答
- **病虫害百科** — 按作物分类浏览
- **论坛社区** — 发帖/评论/点赞/收藏/积分
- **农业知识库** — 技术文章
- **数据大屏** — 诊断趋势、地域热力图

## 项目结构

```
├── 后端/           Spring Boot 后端服务
├── AI服务/         Python FastAPI AI 微服务
└── 前端(管理后台)/  Vue 3 管理后台
```

## 参赛信息

- **赛事**：中国大学生计算机设计大赛
- **类别**：B类 - 软件应用与开发
- **学校**：遵义师范学院大数据学院
