# 报名 / 我的活动模块 API 文档

> 项目：校园活动发现与个人计划平台（CampusCompass）
> 模块：报名（Registration / 我的活动）
> 版本：v1.0 ｜ 日期：2026-11-19

## 1. 模块概述

负责"我要参加 / 取消参加"和"我的活动"页面。报名关系持久化到 MySQL `user_activity` 表，`UNIQUE(user_id, activity_id)` 唯一约束保证同一活动在同一用户的"我的活动"中只出现一条；首页、详情页、我的活动三处状态保持一致，刷新后参加状态可恢复。

### 接口一览

| # | 请求方式 | 请求路径 | 说明 | 是否需要认证 |
|---|---------|---------|------|:---:|
| 1 | POST | `/api/activities/{id}/join` | 我要参加（幂等） | 是 |
| 2 | DELETE | `/api/activities/{id}/join` | 取消参加 | 是 |
| 3 | GET | `/api/users/me/activities` | 我的活动列表 | 是 |

## 2. 通用约定

- **Base URL**：`http://localhost:8080`
- **统一响应体**：`{ "code": 200, "message": "success", "data": {} }`；错误码同全局约定（400/401/404/409/500）。
- **认证方式**：所有接口需在 Header 携带 `Authorization: Bearer <token>`，用户身份由 Token 解析得出。

---

## 3. 接口详情

### 3.1 我要参加

- **请求方式**：`POST`
- **请求路径**：`/api/activities/{id}/join`
- **认证**：需要
- **判断顺序**（后端必须按以下顺序执行，避免规则重叠）：
  1. 查询报名记录是否已存在：存在 → 直接返回 200（`joined: true`，`joinCount` 不变），保证幂等；
  2. 未报名且活动已结束（`ended`）→ 返回 409「活动已结束，无法报名」；
  3. 其他情况 → 写入 `user_activity` 并返回 200。
- 即：**已报名的用户在活动结束后重复提交，返回 200 而非 409**。

#### 路径参数

| 参数 | 类型 | 说明 |
|------|------|------|
| id | number | 活动主键 |

#### 请求示例

```
POST /api/activities/1/join
Authorization: Bearer <token>
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "报名成功",
  "data": {
    "activityId": 1,
    "joined": true,
    "joinCount": 129
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| activityId | number | 活动主键 |
| joined | boolean | 当前参加状态，成功/重复请求均为 `true` |
| joinCount | number | 该活动最新报名人数，供前端同步更新卡片 |

#### 失败响应示例

```json
{ "code": 404, "message": "活动不存在", "data": null }
```

```json
{ "code": 409, "message": "活动已结束，无法报名", "data": null }
```

```json
{ "code": 401, "message": "请先登录", "data": null }
```

---

### 3.2 取消参加

- **请求方式**：`DELETE`
- **请求路径**：`/api/activities/{id}/join`
- **认证**：需要

#### 路径参数

| 参数 | 类型 | 说明 |
|------|------|------|
| id | number | 活动主键 |

#### 请求示例

```
DELETE /api/activities/1/join
Authorization: Bearer <token>
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "已取消参加",
  "data": {
    "activityId": 1,
    "joined": false,
    "joinCount": 128
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| activityId | number | 活动主键 |
| joined | boolean | 当前参加状态，取消后为 `false` |
| joinCount | number | 该活动最新报名人数 |

#### 失败响应示例

```json
{ "code": 404, "message": "报名记录不存在", "data": null }
```

```json
{ "code": 401, "message": "请先登录", "data": null }
```

---

### 3.3 我的活动列表

- **请求方式**：`GET`
- **请求路径**：`/api/users/me/activities`
- **认证**：需要
- **说明**：返回当前用户已参加的全部活动。无记录时仍返回分页对象（`data.list` 为 `[]`、`data.total` 为 `0`），前端据此展示空状态提示与"返回首页"入口。

#### 请求参数（Query）

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|:---:|:---:|------|
| status | string | 否 | - | 按活动状态筛选：`upcoming` / `ongoing` / `ended` |
| page | number | 否 | 1 | 页码 |
| size | number | 否 | 10 | 每页条数 |

#### 请求示例

```
GET /api/users/me/activities?status=upcoming&page=1&size=10
Authorization: Bearer <token>
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "title": "校园编程马拉松",
        "category": "竞赛",
        "college": "计算机学院",
        "image": "/images/competition.jpg",
        "startTime": "2026-11-25 09:00:00",
        "endTime": "2026-11-26 18:00:00",
        "location": "创新楼 A101",
        "organizer": "计算机学院学生会",
        "status": "upcoming",
        "joinCount": 129,
        "joined": true,
        "joinedAt": "2026-11-19 20:30:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| （活动字段） | - | 与活动模块列表字段一致，`joined` 恒为 `true` |
| joinedAt | string | 报名时间，格式 `yyyy-MM-dd HH:mm:ss` |

空列表响应：

```json
{
  "code": 200,
  "message": "success",
  "data": { "list": [], "total": 0, "page": 1, "size": 10 }
}
```

#### 失败响应示例

```json
{ "code": 401, "message": "Token 无效或已过期", "data": null }
```

---

## 4. 附录：相关数据表

### user_activity 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | FOREIGN KEY → users(id), NOT NULL | 用户 |
| activity_id | BIGINT | FOREIGN KEY → activities(id), NOT NULL | 活动 |
| joined_at | DATETIME | NOT NULL | 报名时间 |

- **唯一约束**：`UNIQUE(user_id, activity_id)` —— 保证同一用户同一活动只报名一次，"我的活动"中只显示一条。
- 热门排序 / 报名人数统计通过 `SELECT activity_id, COUNT(*) FROM user_activity GROUP BY activity_id` 实现。
