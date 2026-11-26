# 活动推荐 Agent / 活动问答助手 — 实现计划

## 1. 需求摘要

为 CampusCompass（校园活动发现与个人计划平台）新增一个 AI 对话接口：

- 用户发送一条消息（如"最近有什么适合计算机学院的活动？""这周末有讲座吗？"）。
- 后端将**当前活动数据 + 用户信息**作为上下文拼入提示词，调用**学校自研大模型（OpenAI 兼容格式）**，返回自然语言回答，包含活动问答与个性化推荐。
- **单轮问答**：不保存会话历史，每次请求独立。
- **仅后端**：交付 REST API + API 文档，无前端页面。

## 2. 当前项目状态（已调研）

- 技术栈：Spring Boot 3.3.5 + MyBatis + MySQL 8 + Lombok，Maven 构建，无 LLM 相关依赖。
- 分层：`controller / service / mapper / entity / dto / vo / config / common / auth`，统一响应体 [Result.java](file:///d:/TRAE/Trae_project/CampusCompass/backend/src/main/java/com/campuscompass/common/Result.java)，异常走 [BizException.java](file:///d:/TRAE/Trae_project/CampusCompass/backend/src/main/java/com/campuscompass/common/BizException.java) + [GlobalExceptionHandler.java](file:///d:/TRAE/Trae_project/CampusCompass/backend/src/main/java/com/campuscompass/common/GlobalExceptionHandler.java)。
- 活动数据：[Activity.java](file:///d:/TRAE/Trae_project/CampusCompass/backend/src/main/java/com/campuscompass/entity/Activity.java) 字段：id/title/category/college/image/startTime/endTime/location/description/organizer；[ActivityService.java](file:///d:/TRAE/Trae_project/CampusCompass/backend/src/main/java/com/campuscompass/service/ActivityService.java) 提供列表/详情/类别查询。
- 用户数据：[User.java](file:///d:/TRAE/Trae_project/CampusCompass/backend/src/main/java/com/campuscompass/entity/User.java) 含 nickname/college 等；当前用户通过 [UserContext.getUserId()](file:///d:/TRAE/Trae_project/CampusCompass/backend/src/main/java/com/campuscompass/auth/UserContext.java) 获取（已移除 Token 认证，默认用户 id=1）。
- 配置：[application.yml](file:///d:/TRAE/Trae_project/CampusCompass/backend/src/main/resources/application.yml) 目前只有 server/datasource/mybatis 配置。
- 文档约定：docs/api/ 下每模块一份 `xxx-api.md`，含模块概述、接口一览表、通用约定、请求/响应示例。

## 3. 需要用户提供的大模型配置信息

实现按 **OpenAI Chat Completions 兼容格式** 设计，用户需在 `application.yml` 中填写以下三项：

```yaml
llm:
  base-url: https://你的学校大模型地址/v1   # 例如 https://llm.xxx.edu.cn/v1
  api-key: ${LLM_API_KEY:}                  # 建议用环境变量注入，避免密钥入库/入仓
  model: your-school-model-name             # 学校提供的模型名称
  timeout-seconds: 30                        # 可选，默认 30
```

后端调用报文（标准 OpenAI 格式）：

```json
POST {base-url}/chat/completions
Authorization: Bearer {api-key}

{
  "model": "{model}",
  "messages": [
    {"role": "system", "content": "...平台说明+活动数据+用户信息..."},
    {"role": "user", "content": "用户的问题"}
  ],
  "temperature": 0.7
}
```

## 4. 拟新增/修改的文件

### 4.1 修改 `backend/src/main/resources/application.yml`

新增 `llm:` 配置段（见上方格式），api-key 默认走环境变量 `LLM_API_KEY`，本地调试可直接填值。

### 4.2 新增 `config/LlmProperties.java`

`@ConfigurationProperties(prefix = "llm")` 绑定 base-url / api-key / model / timeout-seconds。

### 4.3 新增 `agent` 相关类（放 `com.campuscompass.agent` 包，与现有模块平级）

| 文件 | 职责 |
|---|---|
| `agent/LlmClient.java` | 用 Spring Boot 3.2+ 内置的 `RestClient`（无需新增依赖）封装对 `{base-url}/chat/completions` 的调用；Bearer 认证；超时与异常封装为 `BizException`（LLM 不可用时返回友好错误，code 500） |
| `agent/AgentService.java` | 编排逻辑：① 校验 message 非空；② 通过 `UserContext.getUserId()` + `UserMapper` 取用户（nickname/college）；③ 通过 `ActivityMapper` 查询未来活动（按 startTime 升序取前 N 条，默认 N=20，含标题/类别/学院/时间/地点/主办方/简介）；④ 构建 system 提示词；⑤ 调 `LlmClient`；⑥ 返回回答文本 |
| `agent/dto/ChatRequest.java` | `{ "message": "..." }`，非空校验 |
| `agent/vo/ChatResponse.java` | `{ "answer": "..." }` |
| `controller/AgentController.java` | `POST /api/agent/chat`，复用统一 `Result` 响应体与全局异常处理（与其他 Controller 同包，遵循现有风格） |

### 4.4 提示词设计（写在 AgentService 内，常量形式）

System 提示词要点：
- 角色设定：CampusCompass 平台的"校园活动助手"，用中文回答，语气友好简洁。
- 数据注入：当前日期时间、用户信息（昵称、学院）、活动列表（含 id/标题/类别/学院/起止时间/地点/主办方/简介）。
- 行为约束：只基于给定活动数据回答与推荐，不编造活动；推荐时说明理由并给出活动标题+时间+地点；无匹配活动时如实告知并可给出建议。

### 4.5 新增 `docs/api/agent-api.md`

按现有文档风格（参照 docs/api/user-api.md）撰写：模块概述、接口一览、通用约定、`POST /api/agent/chat` 的请求/响应示例与错误码。

## 5. 接口定义

- **请求**：`POST /api/agent/chat`
  ```json
  { "message": "这周末有什么活动推荐给我？" }
  ```
- **成功响应**（code 200）：
  ```json
  {
    "code": 200,
    "message": "success",
    "data": { "answer": "推荐你参加【人工智能前沿讲座】，时间：11月29日 14:00，地点：图书馆报告厅。理由：与你所在计算机学院相关……" }
  }
  ```
- **错误**：400（message 为空）/ 500（大模型调用失败或未配置）。

## 6. 关键决策与假设

1. **OpenAI 兼容格式**：调用层按 Chat Completions 标准实现；若学校接口实际有差异，只需微调 `LlmClient` 一个类。
2. **单轮无状态**：不落库会话表，每次请求独立拼装上下文，实现最简。
3. **活动上下文取未来 N=20 条**：控制提示词长度；后续可调。
4. **无需新增 Maven 依赖**：`spring-boot-starter-web` 已含 `RestClient`。
5. **认证复用现状**：项目当前无 Token 拦截，接口开放访问，用户身份取 `UserContext`（默认 id=1）。

## 7. 验证步骤

1. 在 application.yml 填入学校大模型的 base-url / api-key / model 后启动后端（`mvn spring-boot:run`）。
2. `POST http://localhost:8080/api/agent/chat`，body `{"message": "最近有什么活动？"}`，确认返回自然语言回答且引用了真实活动数据。
3. 测试空 message → 400；未配置 api-key → 500 友好提示。
4. 提问"计算机学院有什么活动？"验证个性化推荐（默认用户为计算机学院 zhangsan）。
