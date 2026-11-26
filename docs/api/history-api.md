# 最近浏览模块 API 文档（扩展功能）

> 项目：校园活动发现与个人计划平台（CampusCompass）
> 模块：最近浏览（Browse History，扩展）
> 版本：v1.0 ｜ 日期：2026-11-19

## 1. 模块概述

记录登录用户浏览过的活动详情，支持"最近浏览"列表展示。浏览记录由后端在用户调用 `GET /api/activities/{id}`（带 Token）时自动写入，无需前端单独上报。

> 裁剪说明：若小组决定"最近浏览"仅用前端 localStorage 实现，则本模块两个接口可不开发，仅保留本文档作参考。

### 接口一览

| # | 请求方式 | 请求路径 | 说明 | 是否需要认证 |
|---|---------|---------|------|:---:|
| 1 | GET | `/api/users/me/history` | 最近浏览活动列表 | 是 |
| 2 | DELETE | `/api/users/me/history` | 清空最近浏览 | 是 |

## 2. 通用约定

- **Base URL**：`http://localhost:8080`
- **统一响应体**：`{ "code": 200, "message": "success", "data": {} }`；错误码同全局约定（400/401/500）。
- **认证方式**：所有接口需在 Header 携带 `Authorization: Bearer <token>`。

---

## 3. 接口详情

### 3.1 最近浏览活动列表

- **请求方式**：`GET`
- **请求路径**：`/api/users/me/history`
- **认证**：需要
- **说明**：按浏览时间倒序返回，同一活动去重（仅保留最近一次浏览记录），默认最多返回 20 条。

#### 请求参数（Query）

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|:---:|:---:|------|
| limit | number | 否 | 20 | 返回条数上限 |

#### 请求示例

```
GET /api/users/me/history?limit=10
Authorization: Bearer <token>
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "校园编程马拉松",
      "category": "竞赛",
      "image": "/images/competition.jpg",
      "startTime": "2026-11-25 09:00:00",
      "location": "创新楼 A101",
      "status": "upcoming",
      "viewedAt": "2026-11-19 21:05:00"
    },
    {
      "id": 7,
      "title": "秋季运动会",
      "category": "体育",
      "image": "/images/sports.jpg",
      "startTime": "2026-11-25 08:00:00",
      "location": "东区田径场",
      "status": "upcoming",
      "viewedAt": "2026-11-19 20:40:00"
    }
  ]
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | number | 活动主键 |
| title | string | 活动名称 |
| category | string | 活动类别 |
| image | string | 封面图 URL |
| startTime | string | 开始时间 |
| location | string | 活动地点 |
| status | string | 活动状态：`upcoming` / `ongoing` / `ended` |
| viewedAt | string | 最近一次浏览时间 |

空记录响应：

```json
{ "code": 200, "message": "success", "data": [] }
```

#### 失败响应示例

```json
{ "code": 401, "message": "Token 无效或已过期", "data": null }
```

---

### 3.2 清空最近浏览

- **请求方式**：`DELETE`
- **请求路径**：`/api/users/me/history`
- **认证**：需要

#### 请求参数

无。

#### 请求示例

```
DELETE /api/users/me/history
Authorization: Bearer <token>
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "已清空最近浏览",
  "data": null
}
```

#### 失败响应示例

```json
{ "code": 401, "message": "Token 无效或已过期", "data": null }
```

---

## 4. 附录：相关数据表

### browse_history 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | FOREIGN KEY → users(id), NOT NULL | 用户 |
| activity_id | BIGINT | FOREIGN KEY → activities(id), NOT NULL | 活动 |
| viewed_at | DATETIME | NOT NULL | 最近一次浏览时间 |

- **唯一约束**：`UNIQUE(user_id, activity_id)` —— 同一活动只保留一条记录，再次浏览时更新 `viewed_at`。
