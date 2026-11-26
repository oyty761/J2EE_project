# 选题 A「校园活动发现与个人计划平台」前后端接口文档编写计划

## 1. 任务概述

小组选择选题 A（校园活动发现与个人计划平台），技术链路为 **Vue 3 + Vue Router + Axios → Spring Boot REST API → MySQL**。当前工作区为空项目，本阶段任务是：依据《JavaEE课程大项目要求》中的功能与数据要求，设计完整的前后端 RESTful 接口清单，并输出一份 Markdown 接口文档，作为后续前后端并行开发的契约。

## 2. 当前状态分析

* 工作区 `d:\TRAE\Trae_project\CampusCompass` 为空，无任何前后端代码。
* 需求要点（来自上传的 docx）：
  * 页面：活动首页、活动详情、注册登录、我的活动、个人中心。
  * 功能：活动卡片展示、名称搜索、类别/状态/学院筛选、我要参加/取消参加、我的活动列表、个人资料查看与修改。
  * 扩展：热门活动排序/报名人数统计、最近浏览、日历/月历分布视图、活动推荐 Agent（可选）。
  * 数据表：`users`（必做）、`activities`、`user_activity`，注意主外键。
* 已与用户确认的决策：
  * 接口范围：**核心 + 扩展**。
  * 登录态：**Token 令牌**（Axios 请求头携带 `Authorization: Bearer <token>`，后端拦截器校验）。

## 3. 接口清单设计（决策完整，直接作为文档内容）

统一约定：

* Base URL：`http://localhost:8080`，所有接口前缀 `/api`。
* 统一响应体：`{ "code": 200, "message": "success", "data": ... }`，非 200 表示业务失败。
* 需认证的接口在请求头携带 `Authorization: Bearer <token>`。
* 列表接口统一分页参数 `page`（默认 1）、`size`（默认 10）。

### 3.1 认证模块 `/api/auth`（3 个）

| # | 方法   | 路径                   | 说明                                               |
| - | ---- | -------------------- | ------------------------------------------------ |
| 1 | POST | `/api/auth/register` | 注册（username、password、nickname、college 等），用户名唯一校验 |
| 2 | POST | `/api/auth/login`    | 登录，返回 token + 用户基本信息                             |
| 3 | POST | `/api/auth/logout`   | 退出登录（使 token 失效，需认证）                             |

### 3.2 用户/个人中心模块 `/api/users`（3 个）

| # | 方法  | 路径                       | 说明                                                            |
| - | --- | ------------------------ | ------------------------------------------------------------- |
| 4 | GET | `/api/users/me`          | 获取当前登录用户资料（个人中心回显）                                            |
| 5 | PUT | `/api/users/me`          | 修改个人资料（nickname、email、phone、college、avatar），持久化到 MySQL，刷新后仍可读 |
| 6 | PUT | `/api/users/me/password` | 修改密码（旧密码校验）                                                   |

### 3.3 活动模块 `/api/activities`（4 个）

| #  | 方法  | 路径                           | 说明                                                                                                                                                        |
| -- | --- | ---------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 7  | GET | `/api/activities`            | 活动列表。Query：`keyword`（名称模糊）、`category`、`college`、`status`（upcoming/ongoing/ended）、`sort`（time\_desc/time\_asc/hot）、`page`、`size`。返回卡片字段 + 报名人数 + 当前用户是否已参加 |
| 8  | GET | `/api/activities/{id}`       | 活动详情（含简介、主办方、报名人数、是否已参加），同时记录"最近浏览"                                                                                                                       |
| 9  | GET | `/api/activities/categories` | 活动类别枚举列表（供筛选栏渲染）                                                                                                                                          |
| 10 | GET | `/api/activities/calendar`   | 日历视图数据：按月返回每日活动数量/列表。Query：`year`、`month`（扩展功能）                                                                                                           |

### 3.4 报名模块（3 个）

| #  | 方法     | 路径                          | 说明                                    |
| -- | ------ | --------------------------- | ------------------------------------- |
| 11 | POST   | `/api/activities/{id}/join` | 我要参加（写入 `user_activity`，幂等：重复参加返回已参加） |
| 12 | DELETE | `/api/activities/{id}/join` | 取消参加（删除报名记录）                          |
| 13 | GET    | `/api/users/me/activities`  | 我的活动列表（我参加的活动，含活动完整信息，支持 `status` 筛选） |

### 3.5 最近浏览模块 `/api/users/me/history`（2 个，扩展）

| #  | 方法     | 路径                      | 说明                         |
| -- | ------ | ----------------------- | -------------------------- |
| 14 | GET    | `/api/users/me/history` | 最近浏览活动列表（按浏览时间倒序，去重，限 N 条） |
| 15 | DELETE | `/api/users/me/history` | 清空最近浏览（可选）                 |

> 说明：若小组决定"最近浏览"仅存前端 localStorage，则 14、15 可裁剪，但文档中仍列出并标注"可前端实现"。

### 3.6 数据表设计（文档附录）

* `users(id PK, username UNIQUE, password, nickname, email, phone, college, avatar, created_at, updated_at)`
* `activities(id PK, title, category, college, image, start_time, end_time, location, description, organizer, created_at)`，状态由当前时间与 start\_time/end\_time 计算得出
* `user_activity(id PK, user_id FK→users.id, activity_id FK→activities.id, joined_at, UNIQUE(user_id, activity_id))` —— 唯一约束保证同一活动只显示一条
* （扩展）`browse_history(id PK, user_id FK, activity_id FK, viewed_at, UNIQUE(user_id, activity_id))`

## 4. 交付物（按模块拆分，每个模块一份独立 API 文档）

在 `docs/api/` 目录下创建 5 份 Markdown 接口文档：

| 文件 | 对应模块 | 包含接口 |
|------|---------|---------|
| `docs/api/auth-api.md` | 认证模块 | #1–3 |
| `docs/api/user-api.md` | 用户/个人中心模块 | #4–6 |
| `docs/api/activity-api.md` | 活动模块 | #7–10 |
| `docs/api/registration-api.md` | 报名/我的活动模块 | #11–13 |
| `docs/api/history-api.md` | 最近浏览模块（扩展） | #14–15 |

每份文档统一结构：

1. 模块概述与接口一览表（方法 + 路径 + 说明 + 是否需认证）。
2. 通用约定（统一响应体、错误码、Token 认证头、分页参数，在各文档中保持一致）。
3. 每个接口的完整详情小节，必须包含：
   - **请求方式**（GET/POST/PUT/DELETE）
   - **请求路径**（含路径参数说明）
   - **请求参数**（Query/Path/Body 参数表格：参数名、类型、必填、默认值、说明）
   - **请求示例**（含 Header 与 Body 的完整 JSON 示例）
   - **成功响应示例**（完整 JSON，含字段说明表格）
   - **失败响应示例**（典型错误码 + JSON 示例）
4. 模块相关的数据表结构附录（仅在与该模块强相关的文档中附上，如报名模块附 `user_activity` 建表要点）。

## 5. 假设与决策

* 认证采用无状态 Token（登录接口签发，拦截器校验），不引入 Spring Security 重型配置，适合课程项目。
* 活动"状态"（即将开始/进行中/已结束）不做数据库字段，由后端按时间实时计算，保证首页、详情、我的活动三处状态一致。
* 热门排序通过 `user_activity` 统计报名人数实现，无需额外表。
* 接口文档只定义契约，本阶段不生成任何前后端代码。

## 6. 验证步骤

1. 文档生成后通读，核对每个接口与需求功能点一一对应（搜索/筛选/报名/我的活动/资料维护/扩展项无遗漏）。
2. 检查统一响应体、错误码、认证说明在全文一致。
3. 小组成员评审接口清单，确认后进入前后端开发。
