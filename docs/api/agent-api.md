# 活动推荐 Agent / 活动问答助手模块 API 文档

> 项目：校园活动发现与个人计划平台（CampusCompass）
> 模块：活动推荐 Agent / 活动问答助手（AI Agent）
> 版本：v1.0 ｜ 日期：2026-11-26

## 1. 模块概述

接入学校大模型（ChatECNU，OpenAI 兼容格式），为用户提供活动问答与个性化推荐。用户发送一条自然语言消息，后端将**平台上未结束的活动数据 + 当前用户信息（昵称、学院）**注入提示词，调用大模型生成回答。

- 对话模式：**单轮问答**（不保存会话历史，每次请求独立）。
- 推荐依据：活动列表（标题/类别/学院/时间/地点/主办方/简介）与用户学院信息。

### 接口一览

| # | 请求方式 | 请求路径 | 说明 | 是否需要认证 |
|---|---------|---------|------|:---:|
| 1 | POST | `/api/agent/chat` | 活动问答 / 活动推荐 | 否（当前项目无认证拦截，用户身份取当前用户） |

## 2. 通用约定

- **Base URL**：`http://localhost:8080`
- **统一响应体**：`{ "code": 200, "message": "success", "data": {} }`；错误码同全局约定（400/500）。
- **大模型配置**：`application.yml` 的 `llm` 段（base-url / api-key / model / timeout-seconds），api-key 支持环境变量注入。

---

## 3. 接口详情

### 3.1 活动问答 / 活动推荐

- **请求方式**：`POST`
- **请求路径**：`/api/agent/chat`
- **认证**：否

#### 请求参数

| 字段 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| message | string | 是 | 用户的自然语言问题，不能为空 |

#### 请求示例

```
POST /api/agent/chat
Content-Type: application/json

{
  "message": "这周末有什么适合计算机学院的活动推荐？"
}
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "answer": "推荐你参加【人工智能前沿讲座】：\n- 时间：2026-11-29 14:00\n- 地点：图书馆报告厅\n- 推荐理由：与你所在的计算机学院专业相关，主题前沿……"
  }
}
```

#### 错误响应

| code | 场景 |
|:---:|------|
| 400 | `message` 为空或缺失 |
| 500 | 大模型 API Key 未配置 / 大模型服务调用失败 / 大模型返回为空 |

```json
{
  "code": 500,
  "message": "大模型服务调用失败：...",
  "data": null
}
```

## 4. 大模型接入说明

后端按 OpenAI Chat Completions 兼容格式调用学校大模型：

```
POST {llm.base-url}/chat/completions
Authorization: Bearer {llm.api-key}
Content-Type: application/json

{
  "model": "{llm.model}",
  "stream": false,
  "messages": [
    {"role": "system", "content": "平台说明 + 当前用户信息 + 未结束活动列表 + 行为要求"},
    {"role": "user", "content": "用户的问题"}
  ]
}
```

`application.yml` 配置示例：

```yaml
llm:
  base-url: https://chat.ecnu.edu.cn/open/api/v1
  api-key: ${LLM_API_KEY:}   # 建议生产环境用环境变量注入
  model: chatECNU
  timeout-seconds: 30
```
