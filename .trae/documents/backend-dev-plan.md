# CampusCompass 后端开发计划（选题 A：校园活动发现与个人计划平台）

## 1. 任务概述

依据《JavaEE课程大项目要求》选题 A 的技术栈要求（Spring Boot + REST API + MySQL + MyBatis），按照 `docs/api/` 下 5 份接口文档（共 15 个接口）和 `database/init.sql`（4 张表）实现完整后端。当前 `backend/` 目录仅有 `src/main/resources/static/images/` 静态图片，其余从零搭建。

## 2. 当前状态分析

- **已有产物**：
  - `docs/api/auth-api.md`、`user-api.md`、`activity-api.md`、`registration-api.md`、`history-api.md` —— 15 个接口契约
  - `database/init.sql` —— `users`、`activities`、`user_activity`、`browse_history` 四张表 + 测试数据（测试用户密码为 MD5("123456")）
  - `backend/src/main/resources/static/images/*.jpg` —— 6 张活动封面图
- **技术决策（已与用户确认）**：
  - 数据访问：**MyBatis 注解版**（@Select/@Insert 等，无 XML）
  - 认证：**简易 Token**——登录签发 UUID，存内存 `ConcurrentHashMap<token, LoginUser>`（含过期时间，如 12 小时），拦截器解析 `Authorization: Bearer <token>`；密码用 **MD5**（与 init.sql 测试数据一致），封装 `DigestUtils` 工具
  - 不引入 Spring Security / JWT 库，保持轻量
- **统一约定（来自接口文档）**：响应体 `{code, message, data}`；分页 `{list,total,page,size}`；活动 status 由 start_time/end_time 实时计算；时间格式 `yyyy-MM-dd HH:mm:ss`。

## 3. 项目结构（待创建）

```
backend/
├── pom.xml                          # Spring Boot 3.x + web + mybatis-spring-boot-starter + mysql-connector-j + validation
└── src/main/
    ├── java/com/campuscompass/
    │   ├── CampusCompassApplication.java
    │   ├── common/
    │   │   ├── Result.java                    # 统一响应体 {code,message,data}
    │   │   ├── PageResult.java                # 分页 {list,total,page,size}
    │   │   ├── BizException.java              # 业务异常（携带 code/message）
    │   │   └── GlobalExceptionHandler.java    # @RestControllerAdvice，400/404/409/500 映射
    │   ├── config/
    │   │   ├── WebConfig.java                 # 注册拦截器 + CORS 放行（前端联调）
    │   │   └── AuthInterceptor.java           # 校验 Bearer Token，写入 ThreadLocal
    │   ├── auth/
    │   │   ├── TokenService.java              # UUID 签发/校验/注销，内存存储，12h 过期
    │   │   └── UserContext.java               # ThreadLocal<Long> 当前用户ID
    │   ├── entity/
    │   │   ├── User.java                      # 对应 users 表
    │   │   ├── Activity.java                  # 对应 activities 表
    │   │   ├── UserActivity.java              # 对应 user_activity 表
    │   │   └── BrowseHistory.java             # 对应 browse_history 表
    │   ├── dto/
    │   │   ├── RegisterRequest.java           # username/password/nickname/college/email/phone + 校验注解
    │   │   ├── LoginRequest.java
    │   │   ├── UpdateProfileRequest.java      # 全字段可选
    │   │   ├── ChangePasswordRequest.java
    │   │   ├── ActivityQuery.java             # keyword/category/college/status/sort/page/size
    │   │   └── LoginResponse.java             # token + user 摘要
    │   ├── vo/
    │   │   ├── UserVO.java                    # id/username/nickname/email/phone/college/avatar/createdAt
    │   │   ├── ActivityVO.java                # 卡片字段 + status + joinCount + joined (+description 详情, +joinedAt 我的活动)
    │   │   ├── CalendarDayVO.java             # date/count/activities[{id,title,startTime,status}]
    │   │   ├── HistoryVO.java                 # id/title/category/image/startTime/location/status/viewedAt
    │   │   └── JoinResultVO.java              # activityId/joined/joinCount
    │   ├── mapper/
    │   │   ├── UserMapper.java                # 注解 SQL
    │   │   ├── ActivityMapper.java            # 动态 SQL 用 @SelectProvider 或 <script>
    │   │   ├── UserActivityMapper.java
    │   │   └── BrowseHistoryMapper.java
    │   ├── service/
    │   │   ├── AuthService.java               # register/login/logout
    │   │   ├── UserService.java               # 资料读取/修改/改密
    │   │   ├── ActivityService.java           # 列表/详情/类别/日历，status 计算、joinCount、joined 装配
    │   │   ├── RegistrationService.java       # join/cancelJoin/我的活动（按文档判断顺序保证幂等）
    │   │   └── HistoryService.java            # 记录/列表/清空
    │   └── controller/
    │       ├── AuthController.java            # /api/auth/register|login|logout
    │       ├── UserController.java            # /api/users/me、/me/password、/me/activities、/me/history
    │       └── ActivityController.java        # /api/activities、/{id}、/categories、/calendar、/{id}/join
    └── resources/
        └── application.yml                    # 端口 8080、数据源 campus_compass、MyBatis map-underscore-to-camel-case
```

> 分层归属说明：`GET /api/users/me/activities` 与 `/api/users/me/history` 放在 `UserController`（路径以 /api/users 开头），业务分别委托 `RegistrationService` / `HistoryService`；`POST|DELETE /api/activities/{id}/join` 放在 `ActivityController`，委托 `RegistrationService`。

## 4. 各层实现要点

### 4.1 基础层（common / config / auth）

- `Result`：静态方法 `ok(data)` / `ok(msg,data)` / `error(code,msg)`；Jackson 序列化。
- `GlobalExceptionHandler`：
  - `BizException` → 其携带 code（400/401/404/409）与 message；
  - `MethodArgumentNotValidException`（@Valid 失败）→ 400，取首个校验信息；
  - 其他 `Exception` → 500「服务器内部错误」。
- `AuthInterceptor`：
  - 拦截 `/api/**`，放行 `POST /api/auth/register`、`POST /api/auth/login`、`GET /api/activities`、`GET /api/activities/{id}`、`GET /api/activities/categories`、`GET /api/activities/calendar` 及静态资源/OPTIONS 预检；
  - 对**可选认证**接口（活动列表/详情）：Token 有效则写入 UserContext，无效/缺失不报错（joined 恒 false）；
  - 对**必须认证**接口：Token 缺失或失效 → 401「Token 无效或已过期」；
  - `afterCompletion` 清理 ThreadLocal 防泄漏。
- `WebConfig`：CORS 全局放行（allowCredentials=false 时用 `*`），注册拦截器。
- `TokenService`：`ConcurrentHashMap<String, LoginUser(userId, expireAt)>`，每次访问顺延过期（12h）；`logout` 删除；改密后删除该用户所有 token。

### 4.2 entity 层

字段与 `init.sql` 一一对应（驼峰命名，MyBatis 开 `map-underscore-to-camel-case`）：
- `User`：id, username, password, nickname, email, phone, college, avatar, createdAt, updatedAt
- `Activity`：id, title, category, college, image, startTime, endTime, location, description, organizer, createdAt
- `UserActivity`：id, userId, activityId, joinedAt
- `BrowseHistory`：id, userId, activityId, viewedAt

### 4.3 dto / vo 层

- DTO 用 `spring-boot-starter-validation`：RegisterRequest 加 `@Pattern(regexp="^\\w{4,20}$")`、`@Size(min=6,max=20)` 等；校验失败信息直接采用文档中的中文提示（如「密码长度须为 6-20 位」）。
- VO 时间字段用 `@JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")`；`CalendarDayVO.date` 用 `yyyy-MM-dd`。
- `ActivityVO.status` 由 `ActivityStatusUtil`（静态方法，比较 now 与 startTime/endTime）计算，列表、详情、我的活动、日历、历史共用，保证三处状态一致。

### 4.4 mapper 层（MyBatis 注解）

- `UserMapper`：按 username 查询、按 id 查询、insert、按 id 动态 update（`<script>` + `<if>` 实现“传哪个改哪个”）、更新密码。
- `ActivityMapper`：
  - `selectById`；
  - `selectPage`（`@SelectProvider` 动态拼接 keyword LIKE、category/college 等值、状态条件用时间比较表达：upcoming→`start_time > now()`，ongoing→`now() BETWEEN start_time AND end_time`，ended→`end_time < now()`）；
  - `countPage` 同条件计数；
  - `selectCategories`：`SELECT DISTINCT category`；
  - `selectByMonth`：start_time 与 end_time 覆盖当月（`start_time <= 月末 AND end_time >= 月初`）。
  - 排序在 Provider 中处理：time_desc→`ORDER BY start_time DESC`、time_asc→ASC、hot→`ORDER BY (SELECT COUNT(*) FROM user_activity ua WHERE ua.activity_id=a.id) DESC`。
- `UserActivityMapper`：insert、delete(userId,activityId)、exists、countByActivityId、按 userId 联表 activities 分页（带 status 时间条件）、批量查询用户已报名的 activityId 集合（列表装配 joined 用，避免 N+1）。
- `BrowseHistoryMapper`：`INSERT ... ON DUPLICATE KEY UPDATE viewed_at=NOW()`、按 userId 联表查询倒序 limit、按 userId 删除。

### 4.5 service 层

- `AuthService.register`：用户名查重（409「用户名已存在」）→ MD5 加密入库 → 返回 {id,username,nickname}。
- `AuthService.login`：查用户 + MD5 比对（401「用户名或密码错误」）→ TokenService 签发 → LoginResponse。
- `UserService.updateProfile`：动态更新后返回完整 UserVO；email 非空时校验格式（400「邮箱格式不正确」）。
- `UserService.changePassword`：校验旧密码（400「原密码错误」）→ 更新 → 注销该用户全部 token。
- `ActivityService.list`：查询分页 → 批量装配 joinCount（单条 GROUP BY 查询一次性取回）与 joined（登录时批量查 user_activity）→ status 计算；status/sort 参数非法 → 400「status 取值不合法」。
- `ActivityService.detail`：不存在 → 404「活动不存在」；登录用户异步/同步写入 browse_history（upsert）。
- `ActivityService.calendar`：year/month 必填且合法（400「year/month 参数缺失或不合法」）→ 取当月活动按覆盖日期展开（跨天活动每天出现一次）→ 按日期分组排序。
- `RegistrationService.join`：严格按文档顺序——已存在记录→200 幂等返回；活动不存在→404；已结束→409「活动已结束，无法报名」；否则插入（并发撞唯一键时按幂等处理）。
- `RegistrationService.cancelJoin`：活动不存在→404；记录不存在→404「报名记录不存在」；删除后返回最新 joinCount。
- `RegistrationService.myActivities`：联表分页（status 筛选），空结果返回空分页对象。
- `HistoryService`：list（默认 20 条）、clear。

### 4.6 配置

- `pom.xml`：Spring Boot 3.3.x（Java 17），依赖：spring-boot-starter-web、spring-boot-starter-validation、mybatis-spring-boot-starter 3.x、mysql-connector-j、lombok（简化 entity/dto/vo）。
- `application.yml`：端口 8080；数据源 `jdbc:mysql://localhost:3306/campus_compass`（utf8mb4、serverTimezone=Asia/Shanghai，用户名 root，密码留占位由本地填写）；`mybatis.configuration.map-underscore-to-camel-case: true`；`spring.jackson.time-zone: GMT+8`。
- 静态图片已在 `static/images/`，Spring Boot 默认可通过 `/images/xxx.jpg` 访问，无需额外配置。

## 5. 假设与决策

- 活动状态不落库，全部实时计算（与 init.sql 注释一致）。
- Token 存内存，重启后端后需重新登录（课程项目可接受，用户已确认“易于实现不出错即可”）。
- 密码使用 MD5，与 init.sql 预置密文一致；文档已注明“若采用其他加密方式需同步替换”，不改动数据库脚本。
- joinCount 实时 COUNT(user_activity)，不引入冗余计数字段。
- 扩展接口（categories/calendar/history、hot 排序）全部实现，与文档对齐。

## 6. 实施顺序

1. pom.xml + application.yml + 启动类
2. common（Result/PageResult/异常）+ auth（TokenService/UserContext）+ config（拦截器/CORS）
3. entity → dto/vo → mapper（User 先行，跑通注册登录）
4. AuthService/UserService + AuthController/UserController（认证链路）
5. Activity mapper/service/controller（列表/详情/类别/日历）
6. Registration + History service 与接口
7. 全量验证（见下节）

## 7. 验证步骤

1. 执行 `database/init.sql` 初始化 MySQL（需本地 MySQL 8.0 运行中）。
2. `mvn spring-boot:run`（或 IDE 启动），确认 8080 启动无报错。
3. 用 curl/PowerShell 逐接口冒烟：
   - 注册新用户 → 登录拿 token（同时验证 zhangsan/123456 可登录）；
   - 无 token 访问 `GET /api/users/me` → 401；带 token → 200 回显资料；PUT 改昵称后重启后端再 GET 验证持久化；
   - `GET /api/activities?status=upcoming&sort=hot` 验证筛选/排序/joinCount；游客访问 joined=false，带 token 访问 zhangsan 已报名活动 joined=true；
   - `GET /api/activities/1` 带 token 后 `GET /api/users/me/history` 出现该活动；
   - `POST /api/activities/1/join` 重复调用均 200 且 joinCount 不重复增长；对已结束活动 join → 409；DELETE 后 joined=false；
   - `GET /api/users/me/activities` 空状态返回 `{list:[],total:0}`；
   - `GET /api/activities/calendar?year=2026&month=11` 验证跨天活动多日展开；
   - 错误路径：非法 status → 400、不存在活动 → 404。
4. 确认统一响应体格式与文档示例一致（字段名、时间格式、错误码）。
