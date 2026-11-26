# 用户 / 个人中心模块 API 文档

> 项目：校园活动发现与个人计划平台（CampusCompass）
> 模块：用户资料（User / 个人中心）
> 版本：v1.0 ｜ 日期：2026-11-19

## 1. 模块概述

负责个人中心页面的资料读取、修改与密码修改。用户资料持久化到 MySQL `users` 表，刷新页面和重启后端后仍可读取。

### 接口一览

| # | 请求方式 | 请求路径 | 说明 | 是否需要认证 |
|---|---------|---------|------|:---:|
| 1 | GET | `/api/users/me` | 获取当前登录用户资料 | 是 |
| 2 | PUT | `/api/users/me` | 修改个人资料 | 是 |
| 3 | PUT | `/api/users/me/password` | 修改密码 | 是 |

## 2. 通用约定

- **Base URL**：`http://localhost:8080`
- **统一响应体**：`{ "code": 200, "message": "success", "data": {} }`；错误码同全局约定（400/401/403/404/409/500）。
- **认证方式**：所有接口需在 Header 携带 `Authorization: Bearer <token>`，用户身份由 Token 解析得出，不接受前端传 userId。

---

## 3. 接口详情

### 3.1 获取当前用户资料

- **请求方式**：`GET`
- **请求路径**：`/api/users/me`
- **认证**：需要

#### 请求参数

无（身份由 Token 决定）。

#### 请求示例

```
GET /api/users/me
Authorization: Bearer <token>
```

#### 成功响应（code 200）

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

| 字段 | 类型 | 说明 |
|------|------|------|
| id | number | 用户主键 |
| username | string | 登录用户名（只读，不可修改） |
| nickname | string | 昵称 |
| email | string | 邮箱 |
| phone | string | 手机号 |
| college | string | 所在学院 |
| avatar | string | 头像 URL |
| createdAt | string | 注册时间，格式 `yyyy-MM-dd HH:mm:ss` |

#### 失败响应示例

```json
{ "code": 401, "message": "Token 无效或已过期", "data": null }
```

---

### 3.2 修改个人资料

- **请求方式**：`PUT`
- **请求路径**：`/api/users/me`
- **认证**：需要

#### 请求参数（Body，JSON，均为可选，传哪个改哪个）

| 参数 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| nickname | string | 否 | 昵称 |
| email | string | 否 | 邮箱，需符合邮箱格式 |
| phone | string | 否 | 手机号 |
| college | string | 否 | 所在学院 |
| avatar | string | 否 | 头像 URL |

> `username` 不允许通过本接口修改。

#### 请求示例

```json
{
  "nickname": "张三丰",
  "college": "软件学院",
  "phone": "13900000000"
}
```

#### 成功响应（code 200）

返回修改后的完整资料：

```json
{
  "code": 200,
  "message": "资料已更新",
  "data": {
    "id": 1,
    "username": "zhangsan",
    "nickname": "张三丰",
    "email": "zhangsan@example.com",
    "phone": "13900000000",
    "college": "软件学院",
    "avatar": "https://example.com/avatar/1.png",
    "createdAt": "2026-11-01 10:00:00"
  }
}
```

#### 失败响应示例

```json
{ "code": 400, "message": "邮箱格式不正确", "data": null }
```

```json
{ "code": 401, "message": "Token 无效或已过期", "data": null }
```

---

### 3.3 修改密码

- **请求方式**：`PUT`
- **请求路径**：`/api/users/me/password`
- **认证**：需要

#### 请求参数（Body，JSON）

| 参数 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| oldPassword | string | 是 | 原密码 |
| newPassword | string | 是 | 新密码，6–20 位 |

#### 请求示例

```json
{
  "oldPassword": "123456",
  "newPassword": "654321"
}
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "密码修改成功，请重新登录",
  "data": null
}
```

> 建议后端在密码修改成功后使旧 Token 失效，前端跳转登录页。

#### 失败响应示例

```json
{ "code": 400, "message": "原密码错误", "data": null }
```

```json
{ "code": 400, "message": "新密码长度须为 6-20 位", "data": null }
```

---

## 4. 附录：相关数据表

见 [auth-api.md](auth-api.md) 附录的 `users` 表结构。
