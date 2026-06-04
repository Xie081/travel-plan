# AI 智能旅游规划专家 — 完整实现方案

## Context

基于作业选题 #5「AI 智能旅游规划专家」，新建独立项目。用户输入模糊需求（如"大理三天，预算 3000，喜欢安静不喜欢爬山"），AI 自动生成结构化行程单，支持地图可视化、预算追踪和多人协同编辑。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 3.5 + Java 21 + Spring AI + DeepSeek API |
| 数据库 | PostgreSQL 16 + Flyway 迁移 |
| 安全 | Spring Security + JWT |
| 前端 | Vue 3 + TypeScript + Vite + Pinia + Vue Router |
| 地图 | Leaflet + OpenStreetMap（免费无 Key） |
| Markdown | marked + highlight.js |
| 部署 | Docker Compose |

## 数据库设计

```sql
users (
  id BIGSERIAL PK, username VARCHAR(50) UNIQUE, password VARCHAR(255),
  email VARCHAR(100) UNIQUE, created_at TIMESTAMPTZ
)

travel_plans (
  id BIGSERIAL PK, title VARCHAR(200), destination VARCHAR(200),
  days INT, budget DECIMAL, preferences JSONB,
  raw_input TEXT, ai_response JSONB,
  user_id BIGINT FK->users, status VARCHAR(20),  -- DRAFT/COMPLETED
  created_at TIMESTAMPTZ, updated_at TIMESTAMPTZ
)

plan_days (
  id BIGSERIAL PK, plan_id BIGINT FK->travel_plans ON DELETE CASCADE,
  day_number INT, theme VARCHAR(200), notes TEXT
)

plan_items (
  id BIGSERIAL PK, day_id BIGINT FK->plan_days ON DELETE CASCADE,
  time_slot VARCHAR(20), activity VARCHAR(500),
  location_name VARCHAR(200), latitude DOUBLE, longitude DOUBLE,
  notes TEXT, estimated_cost DECIMAL, actual_cost DECIMAL,
  sort_order INT
)

plan_collaborators (
  id BIGSERIAL PK, plan_id BIGINT FK->travel_plans ON DELETE CASCADE,
  user_id BIGINT FK->users, role VARCHAR(20),  -- EDITOR/VIEWER
  joined_at TIMESTAMPTZ,
  UNIQUE(plan_id, user_id)
)
```

## 后端 API

### Auth
- `POST /api/auth/register` — 注册
- `POST /api/auth/login` — 登录，返回 JWT

### Travel Plans
- `POST /api/plans/generate` — 提交自然语言 → AI 生成结构化行程 → 存入数据库
- `GET /api/plans` — 我的计划列表（含协同的计划）
- `GET /api/plans/{id}` — 计划详情（days + items + collaborators）
- `PUT /api/plans/{id}` — 更新计划基本信息
- `DELETE /api/plans/{id}` — 删除（仅 owner）

### Plan Items（手动调整行程）
- `PUT /api/plans/{id}/days/{dayId}/items/{itemId}` — 更新条目（填实际花费、改备注）
- `POST /api/plans/{id}/days/{dayId}/items` — 手动添加活动
- `DELETE /api/plans/{id}/days/{dayId}/items/{itemId}` — 删除活动

### Collaborators
- `GET /api/plans/{id}/collaborators`
- `POST /api/plans/{id}/collaborators` — 邀请协作者（通过用户名）
- `DELETE /api/plans/{id}/collaborators/{userId}` — 移除

### Budget
- `GET /api/plans/{id}/budget` — 预算概览（estimated vs actual，按天/按类汇总）

## Prompt 设计

核心挑战：让 LLM 输出**严格 JSON 格式**的结构化行程。

**System Prompt：**
```
你是一个专业旅游规划专家。根据用户需求生成详细行程，输出严格 JSON。

规则：
1. 只输出 JSON，不要任何 Markdown 标记、解释文字
2. 每个景点必须包含精确经纬度（百度/高德坐标系均可）
3. 费用估算要合理（含门票、交通、餐饮）
4. 尊重用户偏好（预算、节奏、兴趣）
5. 每天 3-5 个活动，时间分布合理
```

**User Prompt 模板：**
```
旅行需求：{userInput}
请生成行程计划。
```

**期望 JSON 输出：**
```json
{
  "destination": "大理",
  "days": 3,
  "totalBudget": 3000,
  "schedule": [
    {
      "day": 1,
      "theme": "古城漫步，感受慢生活",
      "items": [
        {
          "timeSlot": "上午",
          "activity": "逛大理古城，感受白族建筑风格",
          "location": "大理古城",
          "latitude": 25.678,
          "longitude": 100.160,
          "estimatedCost": 0,
          "notes": "建议从南门进入，沿人民路步行"
        }
      ]
    }
  ]
}
```

后端收到 JSON 后用 `ObjectMapper` 解析，校验必填字段，存入数据库。

## 前端路由和组件

| 路由 | 组件 | 说明 |
|---|---|---|
| `/` | LandingView | 首页，展示项目介绍 |
| `/login` | LoginView | 登录 |
| `/register` | RegisterView | 注册 |
| `/app` | DashboardView | 计划列表，新建按钮 |
| `/app/plans/new` | PlanGeneratorView | AI 生成器（核心） |
| `/app/plans/:id` | PlanDetailView | 行程详情（含地图/预算/协同标签页） |

### 核心组件

**PlanGeneratorView**（AI 生成器）
- 文本输入框：自然语言描述旅行需求
- 提交后调用 `/api/plans/generate`，展示 loading 动画
- 生成成功后跳转到 PlanDetailView

**PlanDetailView**（标签页布局）
- 🗓️ 行程标签：按天展开的活动列表，可手动添加/编辑/删除条目，填写实际花费
- 🗺️ 地图标签：Leaflet 地图，标注所有景点位置，点击弹窗显示详情
- 💰 预算标签：饼图/柱状图对比 estimated vs actual
- 👥 协同标签：显示协作者列表，邀请新用户

## 体系结构（Java 包）

```
cs.sbs.web.travelplanner
├── config/          SecurityConfig, AsyncConfig, WebConfig
├── controller/      AuthController, PlanController, CollaboratorController
├── model/
│   ├── entity/      User, TravelPlan, PlanDay, PlanItem, PlanCollaborator
│   └── dto/         AuthResponse, LoginRequest, RegisterRequest, PlanGenerateRequest
├── repository/      UserRepo, TravelPlanRepo, PlanDayRepo, PlanItemRepo, CollaboratorRepo
├── security/        JwtTokenProvider, JwtAuthenticationFilter, UserDetailsServiceImpl
├── service/         UserService, TravelPlanService, AIService, CollaboratorService
└── exception/       GlobalExceptionHandler
```

## 实现顺序

### 第 1 步：项目骨架
- 用 Spring Initializr 或复用当前项目 pom.xml 结构
- 配置 application.yml（DeepSeek API、PostgreSQL）
- Flyway V1 迁移（建全部表）
- Docker Compose

### 第 2 步：认证模块
- 复用当前项目的 JWT 方案
- User 注册/登录

### 第 3 步：AI 行程生成（核心）
- TravelPlanService.generate(userInput, userId)
  → AIService.chat(systemPrompt, userPrompt)
  → 解析 JSON → 存入 travel_plans + plan_days + plan_items
- PlanController

### 第 4 步：行程管理
- 获取计划列表 / 详情
- 手动编辑/添加/删除活动
- 填写实际花费

### 第 5 步：前端
- Vite + Vue 3 项目初始化
- 路由、store、api 层
- 所有视图和组件

### 第 6 步：地图集成
- Leaflet + vue-leaflet 或直接操作 DOM
- 按天切换 marker 显示
- 路线连线（可选）

### 第 7 步：预算追踪
- BudgetService 计算预估 vs 实际
- 前端图表展示（可简单用 CSS 进度条）

### 第 8 步：协同编辑
- CollaboratorService
- 邀请/移除协作者
- 权限校验（owner 和 editor 可编辑）

## 验证方式

1. `docker compose up -d` 一键启动
2. 注册用户 → 登录
3. 输入"我想去成都玩四天，预算 4000，喜欢美食和历史文化"
4. 验证 AI 返回结构化 JSON 并正确入库
5. 前端行程标签展示分日行程
6. 地图标签显示景点标记
7. 预算标签显示预估费用汇总
8. 邀请另一个用户协同编辑
