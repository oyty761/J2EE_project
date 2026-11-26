# 认证模块 API 文档

> 项目：校园活动发现与个人计划平台（CampusCompass）
> 模块：认证（Auth）
> 版本：v1.0 ｜ 日期：2026-11-19

## 1. 模块概述

负责用户注册、登录签发 Token、退出登录使 Token 失效。

### 接口一览

| # | 请求方式 | 请求路径 | 说明 | 是否需要认证 |
|---|---------|---------|------|:---:|
| 1 | POST | `/api/auth/register` | 用户注册 | 否 |
| 2 | POST | `/api/auth/login` | 用户登录，返回 Token | 否 |
| 3 | POST | `/api/auth/logout` | 退出登录，使 Token 失效 | 是 |

## 2. 通用约定

- **Base URL**：`http://localhost:8080`
- **统一响应体**：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

| code | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误/校验失败 |
| 401 | 未认证或 Token 无效/过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 409 | 冲突（如用户名已存在） |
| 500 | 服务器内部错误 |

- **认证方式**：登录成功后，前端将返回的 `token` 存入 localStorage，后续请求在 Header 中携带：

```
Authorization: Bearer <token>
```

---

## 3. 接口详情

### 3.1 用户注册

- **请求方式**：`POST`
- **请求路径**：`/api/auth/register`
- **认证**：不需要

#### 请求参数（Body，JSON）

| 参数 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| username | string | 是 | 登录用户名，4–20 位字母/数字/下划线，全局唯一 |
| password | string | 是 | 密码，6–20 位 |
| nickname | string | 是 | 昵称/姓名 |
| college | string | 否 | 所在学院 |
| email | string | 否 | 邮箱 |
| phone | string | 否 | 手机号 |

#### 请求示例

```json
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三",
  "college": "计算机学院",
  "email": "zhangsan@example.com",
  "phone": "13800000000"
}
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "zhangsan",
    "nickname": "张三"
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | number | 用户主键 |
| username | string | 登录用户名 |
| nickname | string | 昵称 |

#### 失败响应示例

```json
{ "code": 409, "message": "用户名已存在", "data": null }
```

```json
{ "code": 400, "message": "密码长度须为 6-20 位", "data": null }
```

---

### 3.2 用户登录

- **请求方式**：`POST`
- **请求路径**：`/api/auth/login`
- **认证**：不需要

#### 请求参数（Body，JSON）

| 参数 | 类型 | 必填 | 说明 |
|------|------|:---:|------|
| username | string | 是 | 登录用户名 |
| password | string | 是 | 密码 |

#### 请求示例

```json
{
  "username": "zhangsan",
  "password": "123456"
}
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.demo-token",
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

| 字段 | 类型 | 说明 |
|------|------|------|
| token | string | 登录令牌，前端保存后随请求头携带 |
| user.id | number | 用户主键 |
| user.username | string | 登录用户名 |
| user.nickname | string | 昵称 |
| user.college | string | 所在学院 |
| user.avatar | string | 头像 URL |

#### 失败响应示例

```json
{ "code": 401, "message": "用户名或密码错误", "data": null }
```

---

### 3.3 退出登录

- **请求方式**：`POST`
- **请求路径**：`/api/auth/logout`
- **认证**：需要（Header 携带 Token）

#### 请求参数

无 Body，仅请求头：

```
Authorization: Bearer <token>
```

#### 请求示例

```
POST /api/auth/logout
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.demo-token
```

#### 成功响应（code 200）

```json
{
  "code": 200,
  "message": "已退出登录",
  "data": null
}
```

#### 失败响应示例

```json
{ "code": 401, "message": "Token 无效或已过期", "data": null }
```

---

## 4. 附录：相关数据表

### users 表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 用户主键 |
| username | VARCHAR(32) | UNIQUE, NOT NULL | 登录用户名 |
| password | VARCHAR(128) | NOT NULL | 密码（加密存储） |
| nickname | VARCHAR(32) | NOT NULL | 昵称 |
| email | VARCHAR(64) | | 邮箱 |
| phone | VARCHAR(20) | | 手机号 |
| college | VARCHAR(64) | | 所在学院 |
| avatar | VARCHAR(255) | | 头像 URL |
| created_at | DATETIME | | 创建时间 |
| updated_at | DATETIME | | 更新时间 |
