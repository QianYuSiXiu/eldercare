# 阶段 8-9：Spring AI 实现记录

> 本文件记录 `SpringAI大纲.md` 中「阶段8：AI核心能力建设」与「阶段9：AI与养老业务深度结合」的落地情况。
> 实现基线：现有 Spring Boot + MyBatis + MySQL + Redis + JWT + RBAC 项目，AI 属于横向新增能力。

---

## 一、总体结论

- 已完成阶段 8 全部 6 项能力：AI 模块结构、ChatClient 封装、AI 聊天接口、Prompt 体系、AI 上下文记忆、SSE 流式接口。
- 已完成阶段 9 全部 5 项能力：AI 读取健康数据、AI 健康建议、AI 趋势分析、AI 评测分析、AI 生成提醒内容 + 消息系统联动。
- 编译验证：`mvn clean compile` → **BUILD SUCCESS**（211 个源文件，仅一个既有文件存在 deprecation 提示，与本次改动无关）。

---

## 二、AI 模块目录结构

```
com.example.eldercare.ai
├── config
│   └── AiConfig.java                 # ChatClient Bean（不绑定默认角色，由各 Service 显式传 system）
├── controller
│   ├── AIChatController.java         # 会话管理 + 同步问答
│   ├── AIStreamController.java       # SSE 流式问答
│   ├── AIHealthController.java       # 健康画像 / 建议 / 趋势分析
│   ├── AIAssessmentController.java   # 评测 AI 评分 + 建议
│   └── AIWarningController.java      # 手动触发健康异常提醒
├── service
│   ├── AIChatService / impl
│   ├── AIHealthService / impl
│   ├── AIAssessmentService / impl
│   └── AIWarningService / impl
├── model
│   ├── AIChatRequest / AIChatResponse
│   ├── AISessionVO / AIMessageVO
│   ├── AIHealthAdviceVO / AIAnalysisResponse
│   ├── HealthProfileDTO
│   └── AIAssessmentResultDTO
├── prompt
│   ├── ChatPrompt.java               # 养老健康助手角色 + 安全约束
│   ├── HealthPrompt.java             # 健康画像 → 健康建议
│   └── AnalysisPrompt.java           # 趋势分析 / 评测分析
├── memory
│   └── AiChatMemory.java             # Redis 上下文记忆
└── exception
    └── AiServiceException.java       # AI 专用业务异常（已接入 GlobalException）
```

---

## 三、阶段 8 实现要点

1. **ChatClient 封装**（`AiConfig`）
   - 依赖 `spring-ai-starter-model-openai`（pom 已引入 BOM 2.0.0）。
   - 配置在 `application-ai.yml`：base-url 指向硅基流动，模型 `Qwen/Qwen2.5-7B-Instruct`。
   - 已在 `application.yml` 增加 `spring.profiles.active: ai` 激活该配置。

2. **AI 聊天接口**（`AIChatService` / `AIChatController`）
   - 会话 CRUD：新建 / 列表 / 删除 / 历史消息查询。
   - 同步问答 `chat`：拼接上下文 → 调模型 → 落库 + 写 Redis 记忆。
   - 路径对齐前端约定：`/api/member/chat/**`（会话 `/sessions`，消息 `/messages`）。

3. **Prompt 体系**（`prompt` 包）
   - `ChatPrompt`：固定角色「养老健康助手」+ 安全约束（不能替代诊断、不夸大风险、急症建议就医）。
   - `HealthPrompt` / `AnalysisPrompt` 为阶段 9 备用。

4. **AI 上下文记忆**（`AiChatMemory`）
   - Redis List 存储会话最近 20 条消息，TTL 7 天。
   - 与 MySQL 双写：Redis 负责高频拼接，MySQL 负责历史留痕；Redis 缺失时回退 MySQL。

5. **SSE 流式接口**（`AIStreamController`）
   - `POST /api/member/chat/stream`，`produces = text/event-stream`，返回 `Flux<String>`。
   - 流结束回调里用 `StringBuilder` 累积回答并持久化。

6. **会话持久化**（扩展既有表）
   - `ai_conversation_session` / `ai_conversation_message` 两张表原先只有 `selectById`，本次补全 insert / list / update / softDelete。

---

## 四、阶段 9 实现要点

1. **AI 健康数据读取**（`AIHealthService.buildProfile`）
   - 整合 `UserMapper` + `HealthRecordMapper`（新增 `selectLatestByUserId` / `selectRecentByUserId`）组装 `HealthProfileDTO`。

2. **AI 健康建议**（`generateAdvice`）
   - `POST /api/member/ai/health/advice`，基于健康画像生成建议。

3. **AI 趋势分析**（`analyzeTrend`）
   - 复用既有 `selectTrend`（近 6 个月指标统计），AI 输出趋势 / 原因 / 建议。
   - `POST /api/member/ai/health/trend-analysis`。

4. **AI 评测分析**（`AIAssessmentService`）
   - 读取 `assessment_result`（answers + rule_score），AI 生成 `ai_score` + `ai_suggestion` 并回写。
   - `AssessmentResultMapper` 补 `selectByUserId` / `updateAiResult`。
   - `POST /api/member/ai/assessment/{id}/analyze`。

5. **AI 智能提醒 + 消息联动**（`AIWarningService`）
   - 规则阈值检测异常（收缩压≥140 / 舒张压≥90 / 血糖≥7.0 / 心率≥100 / BMI≥28），命中后 AI 生成提醒文案。
   - 复用 `MessageService`（新增通用能力，`MessageMapper` 补 insert）发站内消息 + 写 `health_guidance`。
   - 提供定时任务入口 `@Scheduled` 与手动触发 `POST /api/member/ai/warning`。

---

## 五、新增/扩展的 Mapper

| Mapper | 变更 |
| --- | --- |
| AiConversationSessionMapper | 补 insert / selectByUserId / updateSessionName / softDelete |
| AiConversationMessageMapper | 补 insert / selectBySessionId / softDeleteBySessionId |
| HealthRecordMapper | 补 selectLatestByUserId / selectRecentByUserId |
| AssessmentResultMapper | 补 selectByUserId / updateAiResult |
| MessageMapper | 补 insert / insertList |
| HealthGuidanceMapper | 补 insert |

---

## 六、对外接口清单

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /api/member/chat/sessions | 新建会话 |
| GET | /api/member/chat/sessions | 会话列表 |
| DELETE | /api/member/chat/sessions/{id} | 删除会话 |
| GET | /api/member/chat/sessions/{id}/messages | 历史消息 |
| POST | /api/member/chat/messages | 同步问答 |
| POST | /api/member/chat/stream | SSE 流式问答 |
| GET | /api/member/ai/health/profile | 健康画像 |
| POST | /api/member/ai/health/advice | 健康建议 |
| POST | /api/member/ai/health/trend-analysis | 趋势分析 |
| POST | /api/member/ai/assessment/{id}/analyze | 评测 AI 分析 |
| POST | /api/member/ai/warning | 手动触发异常提醒 |

---

## 七、说明与后续

- 本次 AI 调用均带 try/catch 兜底，模型不可用时返回友好提示，不会击穿全局异常。
- 健康异常提醒的「全量扫描」在定时任务里保留为 MVP 占位（`checkAndWarnAll`），避免硬编码全量会员查询；单用户检测已可用。
- 前端 `vue/src/views/chat/index.vue` 与 `api/chat.js` 已预留聊天页面与接口封装，与后端 `/api/member/chat/**` 契约一致。
- 后续若要切换到 DeepSeek / 通义千问，只需改 `application-ai.yml` 的 base-url / api-key / model，业务代码无需改动。
