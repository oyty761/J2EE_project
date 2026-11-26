# 活动模块 API 文档

> 项目：校园活动发现与个人计划平台（CampusCompass）
> 模块：活动（Activity）
> 版本：v1.0 ｜ 日期：2026-11-19

## 1. 模块概述

负责活动首页的列表展示、搜索、筛选、排序，活动详情页数据，类别枚举，以及日历/月历分布视图数据（扩展功能）。

### 接口一览

| # | 请求方式 | 请求路径 | 说明 | 是否需要认证 |
|---|---------|---------|------|:---:|
| 1 | GET | `/api/activities` | 活动列表（搜索/筛选/排序/分页） | 否（游客访问时 joined 恒为 false） |
| 2 | GET | `/api/activities/{id}` | 活动详情 | 否（登录访问时记录最近浏览） |
| 3 | GET | `/api/activities/categories` | 活动类别枚举 | 否 |
| 4 | GET | `/api/activities/calendar` | 日历视图数据（扩展） | 否 |

## 2. 通用约定

- **Base URL**：`http://localhost:8080`
- **统一响应体**：`{ "code": 200, "message": "success", "data": {} }`；错误码同全局约定（400/401/404/500）。
- **分页约定**：Query 参数 `page`（默认 1）、`size`（默认 10）；分页响应统一结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [],
    "total": 100,
    "page": 1,
    "size": 10
  }
}
```

- **活动状态枚举**（由后端按当前时间与 start_time/end_time 实时计算，不做数据库字段）：

| 值 | 含义 |
|----|------|
| upcoming | 即将开始（now < start_time） |
| ongoing | 进行中（start_time ≤ now ≤ end_time） |
| ended | 已结束（now > end_time） |

---

## 3. 接口详情

### 3.1 活动列表

- **请求方式**：`GET`
- **请求路径**：`/api/activities`
- **认证**：可选。`joined` 字段**始终返回**：游客（未携带 Token）恒为 `false`，登录用户返回其实际报名状态。

#### 请求参数（Query）

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|:---:|:---:|------|
| keyword | string | 否 | - | 活动名称模糊搜索 |
| category | string | 否 | - | 按活动类别筛选，如 `讲座`、`体育` |
| college | string | 否 | - | 按主办学院筛选 |
| status | string | 否 | - | 按状态筛选：`upcoming` / `ongoing` / `ended` |
| sort | string | 否 | time_desc | 排序：`time_desc`（时间倒序）、`time_asc`（时间正序）、`hot`（按报名人数，扩展） |
| page | number | 否 | 1 | 页码 |
| size | number | 否 | 10 | 每页条数 |

#### 请求示例

```
GET /api/activities?keyword=编程&category=竞赛&status=upcoming&sort=hot&page=1&size=10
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
        "joinCount": 128,
        "joined": true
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
| id | number | 活动主键 |
| title | string | 活动名称 |
| category | string | 活动类别 |
| college | string | 主办学院 |
| image | string | 活动封面图路径（后端静态资源相对路径，如 `/images/competition.jpg`，前端拼接 Base URL 后访问） |
| startTime | string | 开始时间 |
| endTime | string | 结束时间 |
| location | string | 活动地点 |
| organizer | string | 主办方 |
| status | string | 状态：`upcoming` / `ongoing` / `ended` |
| joinCount | number | 报名人数统计 |
| joined | boolean | 当前用户是否已参加，始终返回：游客恒为 `false`，登录用户取实际报名状态 |

#### 失败响应示例

```json
{ "code": 400, "message": "status 取值不合法", "data": null }
```

---

### 3.2 活动详情

- **请求方式**：`GET`
- **请求路径**：`/api/activities/{id}`
- **认证**：可选。`joined` 字段规则同列表接口（游客恒为 `false`）；携带有效 Token 访问时，后端同时记录一条"最近浏览"。

#### 路径参数

| 参数 | 类型 | 说明 |
|------|------|------|
| id | number | 活动主键 |

#### 请求示例

```
GET /api/activities/1
Authorization: Bearer <token>
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "校园编程马拉松",
    "category": "竞赛",
    "college": "计算机学院",
    "image": "/images/competition.jpg",
    "startTime": "2026-11-25 09:00:00",
    "endTime": "2026-11-26 18:00:00",
    "location": "创新楼 A101",
    "description": "48 小时极限编程，三人一队，现场命题，丰厚奖品……",
    "organizer": "计算机学院学生会",
    "status": "upcoming",
    "joinCount": 128,
    "joined": true
  }
}
```

字段含义同 3.1，另含 `description`（活动简介，string）。

#### 失败响应示例

```json
{ "code": 404, "message": "活动不存在", "data": null }
```

---

### 3.3 活动类别枚举

- **请求方式**：`GET`
- **请求路径**：`/api/activities/categories`
- **认证**：不需要
- **用途**：供首页筛选栏（FilterBar 组件）动态渲染类别选项。

#### 请求参数

无。

#### 请求示例

```
GET /api/activities/categories
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "success",
  "data": ["讲座", "竞赛", "体育", "文艺", "志愿服务", "社团招新"]
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| data | string[] | 当前库中存在的全部活动类别（去重） |

---

### 3.4 日历视图数据（扩展）

- **请求方式**：`GET`
- **请求路径**：`/api/activities/calendar`
- **认证**：不需要
- **用途**：以日历/月历形式展示活动分布，前端按日期格子渲染数量徽标或活动列表。

#### 请求参数（Query）

| 参数 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| year | number | 是 | 年份，如 2026 |
| month | number | 是 | 月份，1–12 |

#### 请求示例

```
GET /api/activities/calendar?year=2026&month=11
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "date": "2026-11-25",
      "count": 3,
      "activities": [
        { "id": 1, "title": "校园编程马拉松", "startTime": "2026-11-25 09:00:00", "status": "upcoming" },
        { "id": 7, "title": "秋季运动会", "startTime": "2026-11-25 08:00:00", "status": "upcoming" },
        { "id": 12, "title": "人工智能讲座", "startTime": "2026-11-25 14:00:00", "status": "upcoming" }
      ]
    },
    {
      "date": "2026-11-26",
      "count": 1,
      "activities": [
        { "id": 1, "title": "校园编程马拉松", "startTime": "2026-11-25 09:00:00", "status": "upcoming" }
      ]
    }
  ]
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| date | string | 日期，`yyyy-MM-dd` |
| count | number | 当日活动数量 |
| activities | array | 当日活动的简要信息（id/title/startTime/status） |

> 跨天活动在其覆盖的每个日期下均出现一次。无活动的日期不返回。

#### 失败响应示例

```json
{ "code": 400, "message": "year/month 参数缺失或不合法", "data": null }
```

---

## 4. 附录：相关数据表

### activities 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 活动主键 |
| title | VARCHAR(128) | NOT NULL | 活动名称 |
| category | VARCHAR(32) | NOT NULL | 活动类别 |
| college | VARCHAR(64) | | 主办学院 |
| image | VARCHAR(255) | | 封面图 URL |
| start_time | DATETIME | NOT NULL | 开始时间 |
| end_time | DATETIME | NOT NULL | 结束时间 |
| location | VARCHAR(128) | | 活动地点 |
| description | TEXT | | 活动简介 |
| organizer | VARCHAR(64) | | 主办方 |
| created_at | DATETIME | | 创建时间 |

> 状态（upcoming/ongoing/ended）由后端按当前时间与 start_time/end_time 实时计算，不落库。
