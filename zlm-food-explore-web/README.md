# AI 美食探索智能体前端

这是一个基于 Vue 3 和 Vite 开发的 AI 美食探索前端应用，为后端美食探索智能体提供可视化交互界面。项目包含两个核心应用：AI 美食顾问小喵和美食地图探索 Agent。

## 功能特点

- **AI 美食顾问小喵**：围绕城市、口味、预算、忌口、用餐人数和场景需求，为用户推荐餐厅、菜品、小吃、甜品和饮品。
- **美食地图探索 Agent**：支持自主规划美食探索任务，可结合搜索、网页抓取、文件生成等工具，输出餐厅清单、美食路线和探索报告。
- **SSE 流式对话**：实时展示 AI 回复内容，提升聊天体验。
- **多页面应用**：包含首页、美食顾问页和美食探索 Agent 页。

## 技术栈

- Vue 3
- Vite
- Vue Router
- Axios
- SSE (Server-Sent Events)

## 开发说明

### 环境要求

- Node.js >= 16.0.0
- npm >= 7.0.0

### 安装依赖

```bash
npm install
```

### 启动开发服务器

```bash
npm run dev
```

### 构建项目

```bash
npm run build
```

## 后端接口

项目依赖以下后端接口：

- `/api/ai/food_explore_app/chat/sse` - AI 美食顾问小喵聊天接口
- `/api/ai/manus/chat` - 美食地图探索 Agent 聊天接口

后端服务默认运行在 `http://localhost:8123`，默认上下文路径为 `/api`。

## 页面说明

- `/`：首页，展示项目入口和核心应用卡片。
- `/food-recommender`：AI 美食顾问小喵，用于快速咨询美食推荐。
- `/food-explore`：美食地图探索 Agent，用于复杂美食探索任务和路线规划。
