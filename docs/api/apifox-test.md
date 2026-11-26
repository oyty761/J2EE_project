# CampusCompass 接口文档（Apifox 测试用）

> 依据后端源码整理，与 `backend/src/main/java/com/campuscompass/controller/` 下 4 个 Controller 完全对应。
> 版本：v2.0 ｜ 日期：2026-11-26

## 0. 通用约定（先在 Apifox 配置）

| 项 | 值 |
|---|---|
| Base URL | `http://localhost:8080` |
| Content-Type | `application/json`（POST/PUT 请求） |
| 认证 | **无需任何 Header**。Token 认证已移除，后端用全局「当前用户」概念：默认用户 id=1（zhangsan），调用登录接口后服务端切换当前用户，退出登录后恢复默认 |

### 统一响应体

```json
{ "code": 200, "message": "success", "data": {} }
```

| code | 说明 |
|---|---|
| 200 | 成功 |
| 400 | 参数校验失败 / 业务错误（如原密码错误） |
| 404 | 资源不存在（如用户不存在、活动不存在） |
| 409 | 冲突（如用户名已存在） |
| 500 | 服务器内部错误 |

### 统一分页结构（分页接口的 data）

```json
{ "list": [], "total": 100, "page": 1, "size": 10 }
```

---

## 1. 认证模块 `/api/auth`

### 1.1 注册

- **POST** `/api/auth/register`

**Body（JSON）**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:---:|---|
| username | string | 是 | 4-20 位字母/数字/下划线 |
| password | string | 是 | 6-20 位 |
| nickname | string | 是 | 最长 32 位 |
| college | string | 否 | 学院 |
| email | string | 否 | 需符合邮箱格式 |
| phone | string | 否 | 手机号 |

```json
{
  "username": "testuser",
  "password": "123456",
  "nickname": "测试用户",
  "college": "计算机学院",
  "email": "test@example.com",
  "phone": "13800000000"
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "注册成功",
  "data": { "id": 2, "username": "testuser", "nickname": "测试用户" }
}
```

**失败**：`409 用户名已存在` / `400 用户名须为 4-20 位字母/数字/下划线` 等校验信息

---

### 1.2 登录

- **POST** `/api/auth/login`
- 说明：不校验密码、不签发真实 Token；按 username 找到用户后将其设为服务端「当前用户」，返回占位 token `dev-token`。

**Body（JSON）**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:---:|---|
| username | string | 是 | 用户名 |
| password | string | 是 | 密码（不校验，但必填） |

```json
{ "username": "zhangsan", "password": "123456" }
```

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "dev-token",
    "user": {
      "id": 1,
      "username": "zhangsan",
      "nickname": "张三",
      "college": "计算机学院",
      "avatar": "https://example.com/avatar/1.png"
    }
  }
}
```

**失败**：`404 用户不存在` / `400 用户名不能为空`

> Apifox 提示：测试「我的」相关接口前，先调本接口切换身份；不测登录时默认就是 id=1 的用户。

---

### 1.3 退出登录

- **POST** `/api/auth/logout`
- 无参数、无 Body。将当前用户重置为默认用户 id=1。

**成功响应**

```json
{ "code": 200, "message": "已退出登录", "data": null }
```

---

## 2. 用户模块 `/api/users/me`

### 2.1 获取当前用户资料

- **GET** `/api/users/me`
- 无参数

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "zhangsan",
    "nickname": "张三",
    "email": "zhangsan@example.com",
    "phone": "13800000000",
    "college": "计算机学院",
    "avatar": "https://example.com/avatar/1.png",
    "createdAt": "2026-11-01 10:00:00"
  }
}
```

---

### 2.2 修改个人资料

- **PUT** `/api/users/me`

**Body（JSON，全部可选，传哪个改哪个）**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:---:|---|
| nickname | string | 否 | 最长 32 位 |
| email | string | 否 | 需符合邮箱格式 |
| phone | string | 否 | 手机号 |
| college | string | 否 | 学院 |
| avatar | string | 否 | 头像 URL |

```json
{ "nickname": "张三丰", "college": "软件学院", "phone": "13900000000" }
```

**成功响应**：返回更新后的完整资料（结构同 2.1），message 为 `资料已更新`。

**失败**：`400 邮箱格式不正确` / `400 昵称长度不能超过 32 位`

---

### 2.3 修改密码

- **PUT** `/api/users/me/password`

**Body（JSON）**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:---:|---|
| oldPassword | string | 是 | 原密码 |
| newPassword | string | 是 | 新密码，6-20 位 |

```json
{ "oldPassword": "123456", "newPassword": "654321" }
```

**成功响应**

```json
{ "code": 200, "message": "密码修改成功，请重新登录", "data": null }
```

**失败**：`400 原密码错误` / `400 新密码长度须为 6-20 位`

---

### 2.4 我的活动列表

- **GET** `/api/users/me/activities`

**Query 参数**

| 参数 | 类型 | 必填 | 默认 | 说明 |
|---|---|:---:|---|---|
| status | string | 否 | - | 筛选：upcoming / ongoing / ended |
| page | number | 否 | 1 | 页码 |
| size | number | 否 | 10 | 每页条数 |

示例：`GET /api/users/me/activities?status=upcoming&page=1&size=10`

**成功响应（分页）**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "title": "校园歌手大赛",
        "category": "文艺",
        "college": "音乐学院",
        "image": "https://example.com/a1.png",
        "startTime": "2026-12-01 18:00:00",
        "endTime": "2026-12-01 21:00:00",
        "location": "大礼堂",
        "organizer": "校学生会",
        "status": "upcoming",
        "joinCount": 35,
        "joined": true,
        "joinedAt": "2026-11-20 10:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10
  }
}
```

> 字段说明：`description` 仅详情接口返回；`joinedAt` 仅本接口返回；为 null 的字段不出现在 JSON 中。

---

### 2.5 最近浏览活动列表

- **GET** `/api/users/me/history`

**Query 参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:---:|---|
| limit | number | 否 | 返回条数上限，不传由后端默认 |

示例：`GET /api/users/me/history?limit=10`

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "校园歌手大赛",
      "category": "文艺",
      "image": "https://example.com/a1.png",
      "startTime": "2026-12-01 18:00:00",
      "location": "大礼堂",
      "status": "upcoming",
      "viewedAt": "2026-11-25 15:30:00"
    }
  ]
}
```

---

### 2.6 清空最近浏览

- **DELETE** `/api/users/me/history`
- 无参数

**成功响应**

```json
{ "code": 200, "message": "已清空最近浏览", "data": null }
```

---

## 3. 活动模块 `/api/activities`

### 3.1 活动列表

- **GET** `/api/activities`

**Query 参数**

| 参数 | 类型 | 必填 | 默认 | 说明 |
|---|---|:---:|---|---|
| keyword | string | 否 | - | 活动名称模糊搜索 |
| category | string | 否 | - | 类别筛选（取值见 3.3） |
| college | string | 否 | - | 主办学院筛选 |
| status | string | 否 | - | upcoming / ongoing / ended |
| sort | string | 否 | time_desc | time_desc / time_asc / hot |
| page | number | 否 | 1 | 页码 |
| size | number | 否 | 10 | 每页条数 |

示例：`GET /api/activities?keyword=歌手&status=upcoming&sort=hot&page=1&size=10`

**成功响应（分页）**：结构与 2.4 相同，单项字段同 ActivityVO（无 `description`、`joinedAt`）。

---

### 3.2 活动详情

- **GET** `/api/activities/{id}`

**Path 参数**

| 参数 | 类型 | 说明 |
|---|---|---|
| id | number | 活动 ID |

示例：`GET /api/activities/1`

**成功响应**：单个 ActivityVO，比列表多 `description` 字段。登录用户访问会记录最近浏览。

**失败**：`404 活动不存在`

---

### 3.3 活动类别枚举

- **GET** `/api/activities/categories`
- 无参数

**成功响应**

```json
{ "code": 200, "message": "success", "data": ["文艺", "体育", "学术", "志愿"] }
```

---

### 3.4 日历视图数据

- **GET** `/api/activities/calendar`

**Query 参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:---:|---|
| year | number | 否 | 年份，如 2026 |
| month | number | 否 | 月份，1-12 |

示例：`GET /api/activities/calendar?year=2026&month=12`

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "date": "2026-12-01",
      "count": 2,
      "activities": [
        { "id": 1, "title": "校园歌手大赛", "startTime": "2026-12-01 18:00:00", "status": "upcoming" }
      ]
    }
  ]
}
```

---

### 3.5 我要参加（幂等）

- **POST** `/api/activities/{id}/join`
- 无 Body

**Path 参数**：`id`（number）— 活动 ID

**成功响应**

```json
{
  "code": 200,
  "message": "报名成功",
  "data": { "activityId": 1, "joined": true, "joinCount": 36 }
}
```

**失败**：`404 活动不存在` 等

---

### 3.6 取消参加

- **DELETE** `/api/activities/{id}/join`

**Path 参数**：`id`（number）— 活动 ID

**成功响应**

```json
{
  "code": 200,
  "message": "已取消参加",
  "data": { "activityId": 1, "joined": false, "joinCount": 35 }
}
```

---

## 4. Agent 模块 `/api/agent`

### 4.1 活动问答 / 推荐

- **POST** `/api/agent/chat`
- 说明：单轮问答，调用学校大模型（ChatECNU），响应较慢属正常（超时 30s）

**Body（JSON）**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:---:|---|
| message | string | 是 | 用户消息，不能为空 |

```json
{ "message": "最近有什么文艺类活动推荐？" }
```

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": { "answer": "本周五晚大礼堂有校园歌手大赛……" }
}
```

**失败**：`400 message 不能为空`

---

## 5. Apifox 导入速查表

| # | 模块 | 方法 | 路径 | 参数位置 |
|---|---|---|---|---|
| 1 | 认证 | POST | `/api/auth/register` | Body |
| 2 | 认证 | POST | `/api/auth/login` | Body |
| 3 | 认证 | POST | `/api/auth/logout` | 无 |
| 4 | 用户 | GET | `/api/users/me` | 无 |
| 5 | 用户 | PUT | `/api/users/me` | Body |
| 6 | 用户 | PUT | `/api/users/me/password` | Body |
| 7 | 用户 | GET | `/api/users/me/activities` | Query |
| 8 | 用户 | GET | `/api/users/me/history` | Query |
| 9 | 用户 | DELETE | `/api/users/me/history` | 无 |
| 10 | 活动 | GET | `/api/activities` | Query |
| 11 | 活动 | GET | `/api/activities/{id}` | Path |
| 12 | 活动 | GET | `/api/activities/categories` | 无 |
| 13 | 活动 | GET | `/api/activities/calendar` | Query |
| 14 | 活动 | POST | `/api/activities/{id}/join` | Path |
| 15 | 活动 | DELETE | `/api/activities/{id}/join` | Path |
| 16 | Agent | POST | `/api/agent/chat` | Body |

### 推荐测试顺序

1. `POST /api/auth/login`（zhangsan）→ 确认当前身份
2. `GET /api/activities` → 拿一个活动 id
3. `POST /api/activities/{id}/join` → `GET /api/users/me/activities` 验证
4. `GET /api/activities/{id}` → `GET /api/users/me/history` 验证浏览记录
5. `DELETE /api/activities/{id}/join` → 再次查我的活动验证取消
6. 其余接口按需测试
