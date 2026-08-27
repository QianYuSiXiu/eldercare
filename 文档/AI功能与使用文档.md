# AI 功能与使用文档

> 适用模块：`com.example.eldercare.ai`（Spring AI 能力层）
> 文档版本：v1.0
> 更新日期：2026-08-27
> 依赖基线：Spring Boot 4.1 + Spring AI 2.0 + MyBatis + Redis + MySQL + JWT + RBAC

---

## 一、概述

本项目在原有「普通 CRUD 养老业务系统」之上，新增 **AI 智能能力层**，使系统从传统后台升级为 **AI 智能养老社区管理系统**。

AI 模块采用独立包结构 `com.example.eldercare.ai`，与传统业务层（`api` / `admin` / `entity` / `mapper`）解耦，作为横向能力被业务复用。

AI 模块解决两类问题：

| 阶段 | 解决问题 |
| --- | --- |
| 阶段 8（AI 核心） | 系统「会不会用 AI」：稳定调用大模型、可扩展的 AI 服务架构 |
| 阶段 9（业务结合） | AI「有没有养老业务价值」：读取健康数据、生成建议/趋势/评测/提醒 |

---

## 二、环境与配置

### 2.1 依赖

- Maven 已引入 `spring-ai-starter-model-openai`（配合 BOM 2.0.0）。
- 需要网络访问大模型 API（当前配置为硅基流动 SiliconFlow）。

### 2.2 配置文件

AI 配置独立在 `src/main/resources/application-ai.yml`：

```yaml
spring:
  ai:
    openai:
      base-url: https://api.siliconflow.cn/v1      # OpenAI 兼容接口地址
      api-key: sk-xxxx                              # API Key
      chat:
        model: Qwen/Qwen2.5-7B-Instruct            # 模型名
        temperature: 0.3
```

激活方式：`application.yml` 已配置 `spring.profiles.active: ai`，启动时自动加载。

> ⚠️ **安全提示**：正式提交代码前，建议把 API Key 改为环境变量注入：
> ```yaml
> api-key: ${SILICONFLOW_API_KEY}
> ```
> 然后运行时通过 `SILICONFLOW_API_KEY=xxx java -jar ...` 传入。

### 2.3 切换模型供应商

未来切换 DeepSeek / 通义千问 / 私有模型时，只需改 `application-ai.yml` 的 `base-url`、`api-key`、`model`，业务代码零改动。

---

## 三、功能总览

| # | 功能 | 路径 | 说明 |
| --- | --- | --- | --- |
| 1 | 新建会话 | `POST /api/member/chat/sessions` | 创建 AI 对话会话 |
| 2 | 会话列表 | `GET /api/member/chat/sessions` | 当前用户的会话列表 |
| 3 | 删除会话 | `DELETE /api/member/chat/sessions/{id}` | 软删除会话 + 清上下文 |
| 4 | 历史消息 | `GET /api/member/chat/sessions/{id}/messages` | 某会话的历史消息 |
| 5 | 同步问答 | `POST /api/member/chat/messages` | 普通聊天，一次返回完整回答 |
| 6 | 流式问答 | `POST /api/member/chat/stream` | SSE 流式逐字输出 |
| 7 | 健康画像 | `GET /api/member/ai/health/profile` | 组装用户基础信息 + 最新指标 |
| 8 | 健康建议 | `POST /api/member/ai/health/advice` | AI 生成健康建议 |
| 9 | 趋势分析 | `POST /api/member/ai/health/trend-analysis` | AI 解释近 6 个月指标趋势 |
| 10 | 评测分析 | `POST /api/member/ai/assessment/{id}/analyze` | AI 评分 + 建议并回写 |
| 11 | 异常提醒 | `POST /api/member/ai/warning` | 手动触发健康异常检测 + AI 提醒 |

---

## 四、认证与通用约定

### 4.1 认证

除登录等公开接口外，AI 接口均需在请求头携带 JWT：

```
Authorization: Bearer <access_token>
```

AI 接口的角色控制：`MEMBER` 与 `ADMIN` 均可访问（`@RequireRole({MEMBER, ADMIN})`）。

### 4.2 统一响应结构

所有接口返回统一的 `Result<T>` 结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... },
  "timetamp": "2026-08-27T10:00:00"
}
```

前端约定：`code == 200` 表示成功，业务数据在 `data` 字段中。

---

## 五、接口详细说明

### 5.1 AI 对话（会话管理）

#### ① 新建会话

```
POST /api/member/chat/sessions
```

请求体：无（或空）。

响应 `data`（`AISessionVO`）：

```json
{ "id": 7, "title": "新对话", "updatedAt": "2026-08-27T10:00:00" }
```

#### ② 会话列表

```
GET /api/member/chat/sessions
```

响应 `data` 为 `AISessionVO[]`：

```json
[
  { "id": 7, "title": "新对话", "updatedAt": "2026-08-27T10:00:00" },
  { "id": 1, "title": "血压高日常注意事项", "updatedAt": "2026-08-20T09:17:00" }
]
```

#### ③ 删除会话

```
DELETE /api/member/chat/sessions/{id}
```

- 软删除会话及其消息，并清空 Redis 上下文。
- 仅允许删除本人会话，越权返回 404。

#### ④ 查询历史消息

```
GET /api/member/chat/sessions/{id}/messages
```

响应 `data` 为 `AIMessageVO[]`：

```json
[
  { "id": 1, "role": "user", "content": "我最近血压有点高，应该注意什么？", "createdAt": "2026-08-20T09:15:00" },
  { "id": 2, "role": "assistant", "content": "您好！血压偏高需要从以下几个方面注意：...", "createdAt": "2026-08-20T09:15:05" }
]
```

> `role` 固定小写：`user` / `assistant`，前端据此做气泡左右对齐。

---

### 5.2 AI 同步问答

```
POST /api/member/chat/messages
```

请求体（`AIChatRequest`）：

```json
{
  "sessionId": 7,
  "content": "老人睡眠不好怎么办？"
}
```

- `content` 必填。
- `sessionId` 可选：不传时服务端自动创建新会话并返回其 ID。

响应 `data`（`AIChatResponse`）：

```json
{
  "sessionId": 7,
  "content": "建议保持规律作息，睡前温水泡脚，避免浓茶咖啡……"
}
```

**上下文机制**：优先读 Redis 最近 20 条上下文；Redis 缺失时回退 MySQL 历史消息，保证重启后上下文仍可用。

---

### 5.3 AI 流式问答（SSE）

```
POST /api/member/chat/stream
```

请求体同同步问答（`AIChatRequest`）。

响应类型：`text/event-stream`，逐字（分片）返回 AI 生成内容。

```text
你
好
，
根
据
您
的
情
况
...
```

前端消费方式（原生 fetch 读流）：

```js
const resp = await fetch('http://127.0.0.1:8080/api/member/chat/stream', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${token}`,
  },
  body: JSON.stringify({ sessionId, content }),
})
const reader = resp.body.getReader()
const decoder = new TextDecoder()
while (true) {
  const { done, value } = await reader.read()
  if (done) break
  appendText(decoder.decode(value)) // 逐字累加渲染
}
```

> 流式问答的完整回答会在流结束后自动持久化到会话历史与 Redis 记忆。

---

### 5.4 AI 健康画像

```
GET /api/member/ai/health/profile
```

响应 `data`（`HealthProfileDTO`）：

```json
{
  "name": "张三",
  "age": 72,
  "gender": "男",
  "height": 170.0,
  "weight": 75.0,
  "bmi": 25.9,
  "systolic": 140,
  "diastolic": 90,
  "bloodSugar": 7.2,
  "heartRate": 82,
  "memo": "空腹测量，血糖偏高"
}
```

- 数据来源：`user` 表（基础信息）+ `health_record` 表（最新一条指标）。

---

### 5.5 AI 健康建议

```
POST /api/member/ai/health/advice
```

请求体：无。

响应 `data`（`AIHealthAdviceVO`）：

```json
{
  "content": "近期健康情况：\n1. 血压略高\n2. 体重增长明显\n\n建议：\n1. 控制盐摄入\n2. 增加每日运动\n3. 定期检测血压"
}
```

---

### 5.6 AI 健康趋势分析

```
POST /api/member/ai/health/trend-analysis
```

请求体：无。

响应 `data`（`AIAnalysisResponse`）：

```json
{
  "content": "近四个月血压呈升高趋势，建议加强监测……"
}
```

- 数据来源：近 6 个月健康指标统计（`health_record` 的 AVG/MAX/MIN）。
- 若无足够数据，返回业务错误「暂无足够的健康数据用于趋势分析」。

---

### 5.7 AI 评测分析

```
POST /api/member/ai/assessment/{assessmentId}/analyze
```

- `assessmentId`：`assessment_result` 表的主键，且必须属于当前用户。

响应 `data`（`AIAssessmentResultDTO`）：

```json
{
  "aiScore": 65,
  "aiSuggestion": "您的整体健康状况一般，存在血压偏高和运动量不足的问题……"
}
```

- 调用成功后，`ai_score` 与 `ai_suggestion` 会回写到 `assessment_result` 表。

---

### 5.8 AI 智能提醒（健康异常检测）

```
POST /api/member/ai/warning
```

请求体：无（对当前登录用户执行）。

响应 `data`：`true`（触发了异常提醒）/ `false`（无异常）。

**异常阈值规则**（命中任意一项即触发）：

| 指标 | 阈值 |
| --- | --- |
| 收缩压 | ≥ 140 mmHg |
| 舒张压 | ≥ 90 mmHg |
| 血糖 | ≥ 7.0 mmol/L |
| 心率 | ≥ 100 次/分 |
| BMI | ≥ 28.0 |

触发后动作：
1. AI 生成温和的提醒文案（含风险说明 + 生活建议）。
2. 通过 `MessageService` 发送站内消息（`message` 表，类型「健康提醒」）。
3. 写入一条健康指导（`health_guidance` 表，类型「数据小结」）。

> 定时任务入口：`AIWarningServiceImpl` 中 `@Scheduled` 每 30 分钟触发一次（MVP 版为占位，全量会员扫描留待后续接入会员列表）。

---

## 六、前端对接说明（已完成）

前端已完成 AI 功能的页面与接口封装，`npm run build` 通过。

### 6.1 AI 聊天（SSE 流式）

- 页面：`vue/src/views/chat/index.vue`（升级为流式逐字输出）
- 接口封装：`vue/src/api/chat.js`

| 函数 | 对应后端 |
| --- | --- |
| `createChatSession()` | `POST /chat/sessions` |
| `listChatSessions()` | `GET /chat/sessions` |
| `deleteChatSession(id)` | `DELETE /chat/sessions/{id}` |
| `getChatSessionMessages(id)` | `GET /chat/sessions/{id}/messages` |
| `sendChatMessage(data)` | `POST /chat/messages`（同步） |
| `streamChatMessage(data, onChunk)` | `POST /chat/stream`（fetch 读流） |

- 字段约定已对齐：会话用 `title` / `updatedAt`，消息用 `role` / `content` / `createdAt`。
- 流式实现：axios 无法读流式响应体，改用原生 fetch 逐段读取，并解析 SSE `data:` 事件后通过 `onChunk` 回调逐字追加到 AI 气泡。

### 6.2 AI 健康分析

- 页面：`vue/src/views/ai/health.vue`（健康画像 + 健康建议 + 趋势分析 + 异常检测）
- 接口封装：`vue/src/api/ai.js`

| 函数 | 对应后端 |
| --- | --- |
| `getHealthProfile()` | `GET /ai/health/profile` |
| `generateHealthAdvice()` | `POST /ai/health/advice` |
| `analyzeHealthTrend()` | `POST /ai/health/trend-analysis` |
| `triggerHealthWarning()` | `POST /ai/warning` |
| `analyzeAssessment(id)` | `POST /ai/assessment/{id}/analyze`（预留） |

### 6.3 路由与入口

- 会员端路由新增：`/chat`（AI 健康助手）、`/ai-health`（AI 健康分析）。
- **底部导航**：新增「AI 助手」→ `/chat`（第 3 个 tab）。
- 首页：新增醒目的「AI 健康助手」banner → `/chat`，快捷入口「AI 助手」→ `/chat`。
- 健康中心入口：新增「AI 健康分析」→ `/ai-health`。

### 6.4 评测模块（已补全）

后端已补全会员端评测接口，与前端 `assessment.js` / `assessment/index.vue` 闭环：

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/member/assessment/questionnaires` | 已发布问卷列表 |
| GET | `/api/member/assessment/questionnaires/{id}` | 问卷详情（含题目与选项） |
| POST | `/api/member/assessment/submit` | 提交评测（规则分 + 积分 + 返回 resultId） |
| GET | `/api/member/assessment/history` | 评测历史列表 |
| GET | `/api/member/assessment/history/{id}` | 评测历史详情 |

前端提交评测后，自动调用 `POST /api/member/ai/assessment/{id}/analyze`，弹出「AI 综合评分 + AI 建议」结果。规则分计算：计分题得分之和 / 问卷总分 × 100（百分制）；提交成功奖励 20 积分（与既有积分枚举 `ASSESSMENT_COMPLETE` 对齐）。

---

## 七、错误处理

AI 模块统一使用 `AiServiceException` 抛出业务异常，由 `GlobalException` 统一拦截并封装为 `Result`。

常见错误码：

| code | 含义 |
| --- | --- |
| 401 | 未登录或登录过期 |
| 403 | 无权访问 |
| 404 | 会话/评测结果不存在或无权访问 |
| 400 | 参数错误（如 content 为空、无健康数据） |
| 500 | AI 模型调用失败 / 系统异常 |

模型调用失败时接口不会崩溃，会返回友好提示文案，例如：
- 同步接口：`"AI 服务暂时不可用，请稍后再试"`
- 流式接口：流内返回 `"【AI 服务暂时不可用，请稍后再试】"`

---

## 八、快速验证示例

假设已登录获取 `access_token`，用 curl 依次验证：

```bash
# 1. 新建会话
curl -X POST http://127.0.0.1:8080/api/member/chat/sessions \
  -H "Authorization: Bearer $TOKEN"

# 2. 同步问答（用上一步返回的 sessionId）
curl -X POST http://127.0.0.1:8080/api/member/chat/messages \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"sessionId":7,"content":"老人睡眠不好怎么办？"}'

# 3. 健康建议
curl -X POST http://127.0.0.1:8080/api/member/ai/health/advice \
  -H "Authorization: Bearer $TOKEN"

# 4. 趋势分析
curl -X POST http://127.0.0.1:8080/api/member/ai/health/trend-analysis \
  -H "Authorization: Bearer $TOKEN"

# 5. 手动异常提醒
curl -X POST http://127.0.0.1:8080/api/member/ai/warning \
  -H "Authorization: Bearer $TOKEN"
```

> 数据库已内置测试数据：`ai_conversation_session` / `ai_conversation_message` 中有会员 2~6 的示例对话，`health_record` 中有会员 2~8 的健康指标，可直接用于验证 AI 分析效果。

---

## 九、注意事项

1. **模型调用延迟**：大模型生成通常需要数秒，同步接口前端应做好 loading 提示，流式接口建议配合 SSE 逐字展示。
2. **上下文长度**：单会话最多拼接最近 20 条历史消息，避免 token 无限膨胀。
3. **AI 输出边界**：Prompt 已约束「不诊断、不处方、急症建议就医」，但 AI 内容仅供健康参考，不构成医疗建议。
4. **Redis 依赖**：上下文记忆依赖 Redis，需确保 Redis 服务正常（`localhost:6379`）。
5. **评测 JSON 解析**：模型返回格式不稳定时，`AIAssessmentServiceImpl` 做了兜底（评分缺省 0，建议给默认文案），保证接口不中断。
