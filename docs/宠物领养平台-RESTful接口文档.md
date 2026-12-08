# 宠物领养平台 RESTful API 接口文档

| 文档项 | 内容 |
| --- | --- |
| 项目名称 | 宠物领养平台 |
| 文档类型 | 前后端接口契约 |
| API 版本 | v1 |
| 文档版本 | 1.0 |
| 编写角色 | 项目经理 / 后端负责人 |
| 技术栈 | Spring Boot、MySQL、MyBatis-Plus、Vue |
| 接口风格 | RESTful |
| 数据格式 | JSON、UTF-8 |
| 默认时区 | Asia/Shanghai |

## 1. 项目说明

### 1.1 项目目标

平台面向普通用户和管理员，提供宠物信息浏览、领养申请、申请审核、公告查看、在线咨询和个人中心等功能。

- 普通用户：浏览宠物、提交领养申请、查看申请进度、浏览公告、提交留言、维护个人资料。
- 管理员：管理宠物分类、宠物信息、领养审核、公告、咨询回复和用户状态。
- 系统：统一处理身份认证、权限校验、参数校验、异常响应、分页和文件上传。

### 1.2 模块分工

| 成员 | 负责模块 | 主要接口边界 |
| --- | --- | --- |
| A | 宠物信息管理、宠物分类管理 | `/pet-categories`、`/pets`、`/admin/pets` |
| B | 领养申请、领养审核 | `/adoption-applications`、`/admin/adoption-applications` |
| C | 公告管理、留言咨询 | `/announcements`、`/consultations`、`/admin/consultations` |
| D | 登录注册、个人中心 | `/auth`、`/users/me`、`/admin/users` |
| 公共能力 | 文件上传、管理端概览 | `/files`、`/admin/dashboard` |

> 每位成员至少负责两个业务模块。公共接口由组长协调，避免多人重复实现。

### 1.3 角色定义

| 角色编码 | 名称 | 权限范围 |
| --- | --- | --- |
| `USER` | 普通用户 | 浏览公开资源，维护本人资料，提交及查看本人申请、留言 |
| `ADMIN` | 管理员 | 拥有普通用户权限，并可管理分类、宠物、审核、公告、咨询和用户状态 |

后端必须依据 JWT 中的角色或数据库中实时查询的角色鉴权，不能信任前端传入的 `role` 字段。

## 2. 接口设计规范

### 2.1 基础地址与版本

```text
开发环境：http://localhost:8080/api/v1
Vue 开发代理建议：/api -> http://localhost:8080
```

所有接口都带版本前缀 `/api/v1`。后续发生不兼容调整时新增 `/api/v2`，不要直接修改已经联调通过的 v1 接口语义。

### 2.2 RESTful 路径与方法

接口路径使用资源名词复数，动作由 HTTP 方法表达。

| 方法 | 语义 | 示例 |
| --- | --- | --- |
| `GET` | 查询资源，不修改业务数据 | `GET /pets` |
| `POST` | 创建资源或提交业务单据 | `POST /adoption-applications` |
| `PUT` | 完整替换资源 | `PUT /admin/pets/{petId}` |
| `PATCH` | 局部更新资源或执行受控状态迁移 | `PATCH /admin/adoption-applications/{id}` |
| `DELETE` | 删除资源或取消可撤销业务单据 | `DELETE /adoption-applications/{id}` |

状态变化使用 `PATCH` 更新资源的状态字段，由后端校验状态机。例如普通用户不能直接访问管理端审核接口，管理员也不能把已拒绝申请直接改成已通过。

### 2.3 请求头

| 请求头 | 是否必需 | 说明 |
| --- | --- | --- |
| `Authorization: Bearer <accessToken>` | 受保护接口需要 | 携带访问令牌；公开查询接口可不携带 |
| `Content-Type: application/json` | JSON 请求需要 | 文件上传时使用 `multipart/form-data` |
| `Accept: application/json` | 建议 | 声明期望响应格式 |

### 2.4 数据类型约定

| 类型 | 约定 |
| --- | --- |
| 主键 `id` | JSON 中使用字符串，避免 Snowflake Long 在 JavaScript 中丢失精度 |
| 时间 | `yyyy-MM-dd HH:mm:ss`，统一使用 Asia/Shanghai 时区 |
| 金额/重量 | JSON 数字，最多保留两位小数 |
| 布尔值 | `true` / `false` |
| 枚举值 | 大写英文编码，例如 `AVAILABLE` |
| 空列表 | 返回 `[]`，不要返回 `null` |
| 空对象 | 返回 `null` 或省略字段，同一接口必须保持一致 |

### 2.5 分页约定

分页接口统一使用以下查询参数：

| 参数 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `page` | integer | `1` | 页码，从 1 开始且不得小于 1 |
| `size` | integer | `10` | 每页数量，范围 1-100 |
| `sortBy` | string | `createdAt` | 排序字段，只允许接口声明的白名单字段 |
| `sortOrder` | string | `desc` | `asc` 或 `desc` |

分页响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "records": [],
    "page": 1,
    "size": 10,
    "total": 0,
    "pages": 0
  },
  "timestamp": "2026-12-05 10:30:00",
  "traceId": "b71c2f7e8a4d"
}
```

MyBatis-Plus 的 `IPage` 字段为 `current`、`size`、`total`、`records`、`pages`，Controller 返回前应转换为统一定义的 `PageResponse`，不要直接把数据库分页对象暴露给前端。

### 2.6 统一响应结构

成功响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {},
  "timestamp": "2026-12-05 10:30:00",
  "traceId": "b71c2f7e8a4d"
}
```

失败响应：

```json
{
  "code": 40902,
  "message": "该宠物已不可申请领养",
  "data": null,
  "timestamp": "2026-12-05 10:30:00",
  "traceId": "b71c2f7e8a4d"
}
```

HTTP 状态码必须表达请求结果，业务码 `code` 用于前端细化提示，禁止所有响应都固定返回 HTTP 200。

### 2.7 通用业务码

| HTTP 状态 | 业务码 | 含义 |
| --- | --- | --- |
| 200 | `0` | 查询或更新成功 |
| 201 | `0` | 创建成功 |
| 204 | 无响应体 | 删除或取消成功 |
| 400 | `40001` | 参数格式或业务规则校验失败 |
| 401 | `40101` | 未登录、令牌无效或令牌过期 |
| 403 | `40301` | 已登录但无访问权限 |
| 404 | `40401` | 资源不存在 |
| 409 | `40901` | 数据冲突，例如重复申请 |
| 409 | `40902` | 资源状态不允许当前操作 |
| 413 | `41301` | 上传文件过大 |
| 415 | `41501` | 文件类型不支持 |
| 500 | `50000` | 服务器内部错误，不向前端暴露 SQL 或堆栈信息 |

### 2.8 枚举字典

| 枚举 | 可选值 |
| --- | --- |
| 角色 | `USER`、`ADMIN` |
| 用户状态 | `ACTIVE`、`DISABLED` |
| 宠物性别 | `MALE`、`FEMALE`、`UNKNOWN` |
| 宠物健康状态 | `HEALTHY`、`OBSERVATION`、`TREATMENT` |
| 宠物发布状态 | `DRAFT`、`AVAILABLE`、`ADOPTED`、`OFFLINE` |
| 领养申请状态 | `PENDING`、`APPROVED`、`REJECTED`、`CANCELLED`、`EXPIRED` |
| 住房类型 | `OWNED`、`RENTED`、`OTHER` |
| 公告状态 | `DRAFT`、`PUBLISHED`、`OFFLINE` |
| 咨询分类 | `ADOPTION`、`PET_CARE`、`ACCOUNT`、`OTHER` |
| 咨询状态 | `PENDING`、`ANSWERED`、`CLOSED` |
| 咨询可见性 | `PUBLIC`、`PRIVATE` |

### 2.9 权限矩阵

| 功能 | 游客 | 普通用户 | 管理员 |
| --- | --- | --- | --- |
| 浏览宠物、分类、公告、公开咨询 | 允许 | 允许 | 允许 |
| 注册、登录 | 允许 | 允许 | 允许 |
| 查看和修改本人资料 | 禁止 | 允许 | 允许 |
| 提交领养申请 | 禁止 | 允许 | 允许 |
| 查看本人领养申请 | 禁止 | 允许 | 允许 |
| 审核领养申请 | 禁止 | 禁止 | 允许 |
| 管理宠物及分类 | 禁止 | 禁止 | 允许 |
| 管理公告 | 禁止 | 禁止 | 允许 |
| 回复、关闭咨询 | 禁止 | 禁止 | 允许 |
| 管理用户状态 | 禁止 | 禁止 | 允许 |

## 3. 认证与个人中心接口

### 3.1 接口清单

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | 公开 | 用户注册 |
| `POST` | `/auth/login` | 公开 | 登录并获取 JWT |
| `POST` | `/auth/logout` | 登录 | 退出登录 |
| `GET` | `/users/me` | 登录 | 获取当前用户资料 |
| `PATCH` | `/users/me` | 登录 | 修改当前用户资料 |
| `PUT` | `/users/me/password` | 登录 | 修改密码 |
| `GET` | `/users/me/overview` | 登录 | 获取个人中心统计 |
| `GET` | `/admin/users` | 管理员 | 分页查询用户 |
| `PATCH` | `/admin/users/{userId}` | 管理员 | 启用或禁用用户 |

### 3.2 用户注册

`POST /auth/register`

请求体：

```json
{
  "username": "petlover",
  "password": "Pet@123456",
  "nickname": "小爱",
  "phone": "13800138000",
  "email": "petlover@example.com"
}
```

| 字段 | 类型 | 必填 | 校验规则 |
| --- | --- | --- | --- |
| `username` | string | 是 | 4-20 位，只允许字母、数字和下划线，平台内唯一 |
| `password` | string | 是 | 8-32 位，至少包含字母和数字 |
| `nickname` | string | 是 | 1-30 位 |
| `phone` | string | 否 | 中国大陆手机号格式，平台内唯一 |
| `email` | string | 否 | 合法邮箱格式，平台内唯一 |

成功返回 `201 Created`：

```json
{
  "code": 0,
  "message": "注册成功",
  "data": {
    "id": "1839200012345678901",
    "username": "petlover",
    "nickname": "小爱",
    "role": "USER",
    "status": "ACTIVE",
    "createdAt": "2026-12-05 10:30:00"
  },
  "timestamp": "2026-12-05 10:30:00",
  "traceId": "b71c2f7e8a4d"
}
```

注册接口只能创建 `USER` 角色。密码使用 BCrypt 加盐哈希后保存，禁止明文存储或返回密码字段。

### 3.3 用户登录

`POST /auth/login`

请求体：

```json
{
  "account": "petlover",
  "password": "Pet@123456"
}
```

`account` 支持用户名、手机号或邮箱。成功返回：

```json
{
  "code": 0,
  "message": "登录成功",
  "data": {
    "tokenType": "Bearer",
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresIn": 7200,
    "user": {
      "id": "1839200012345678901",
      "username": "petlover",
      "nickname": "小爱",
      "avatarUrl": null,
      "role": "USER"
    }
  },
  "timestamp": "2026-12-05 10:30:00",
  "traceId": "b71c2f7e8a4d"
}
```

`expiresIn` 单位为秒。账号或密码错误统一返回 `401` 和“账号或密码错误”，不得提示账号是否存在。用户状态为 `DISABLED` 时拒绝登录。

### 3.4 退出登录

`POST /auth/logout`

无请求体。JWT 为无状态令牌时，前端必须删除本地令牌；若课程项目要求服务端强制失效，可使用 Redis 黑名单或用户令牌版本号，但需要新增缓存依赖或数据库字段，不能仅把令牌从 Vue 内存中清除就声称服务端失效。

### 3.5 当前用户资料

`GET /users/me`

返回当前用户的 `id`、`username`、`nickname`、`phone`、`email`、`avatarUrl`、`gender`、`bio`、`role`、`status`、`createdAt`。手机号和邮箱只返回给本人或管理员。

`PATCH /users/me`

```json
{
  "nickname": "爱宠人士",
  "phone": "13900139000",
  "email": "new-email@example.com",
  "avatarUrl": "/uploads/2026/12/uuid-avatar.jpg",
  "gender": "FEMALE",
  "bio": "有稳定住所和养宠经验"
}
```

只更新请求体中出现且非空的字段；`username`、`role`、`status` 不允许用户自行修改。

### 3.6 修改密码

`PUT /users/me/password`

```json
{
  "oldPassword": "Pet@123456",
  "newPassword": "NewPet@654321"
}
```

旧密码校验失败返回 `40001`；新密码不能与旧密码相同。修改成功后建议让当前令牌失效或要求重新登录。

### 3.7 个人中心概览

`GET /users/me/overview`

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "pendingApplicationCount": 1,
    "approvedApplicationCount": 2,
    "replyCount": 3,
    "openConsultationCount": 2
  },
  "timestamp": "2026-12-05 10:30:00",
  "traceId": "b71c2f7e8a4d"
}
```

### 3.8 管理端用户列表

`GET /admin/users`

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `keyword` | string | 否 | 按用户名、昵称、手机号模糊查询 |
| `role` | string | 否 | `USER` 或 `ADMIN` |
| `status` | string | 否 | `ACTIVE` 或 `DISABLED` |
| `page` | integer | 否 | 页码 |
| `size` | integer | 否 | 每页数量 |

返回分页用户摘要，禁止返回密码哈希、盐值或令牌。

### 3.9 修改用户状态

`PATCH /admin/users/{userId}`

```json
{
  "status": "DISABLED",
  "remark": "多次发布无效咨询"
}
```

管理员不能禁用自己，也不能通过此接口直接修改角色。角色提升应作为单独的、受审计的管理操作，避免普通资料更新接口产生越权漏洞。

## 4. 宠物分类接口

### 4.1 接口清单

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `GET` | `/pet-categories` | 公开 | 查询启用的分类 |
| `GET` | `/pet-categories/{categoryId}` | 公开 | 查询分类详情 |
| `GET` | `/admin/pet-categories` | 管理员 | 查询全部分类 |
| `GET` | `/admin/pet-categories/{categoryId}` | 管理员 | 查询任意状态分类详情 |
| `POST` | `/admin/pet-categories` | 管理员 | 新建分类 |
| `PUT` | `/admin/pet-categories/{categoryId}` | 管理员 | 完整修改分类 |
| `DELETE` | `/admin/pet-categories/{categoryId}` | 管理员 | 删除未被使用的分类 |

### 4.2 分类数据结构

```json
{
  "id": "1839200012345679001",
  "name": "猫咪",
  "description": "适合家庭饲养的猫科宠物",
  "iconUrl": "/uploads/2026/12/cat.png",
  "sortOrder": 1,
  "enabled": true,
  "petCount": 12,
  "createdAt": "2026-12-05 10:30:00",
  "updatedAt": "2026-12-05 10:30:00"
}
```

### 4.3 查询分类

`GET /pet-categories?enabled=true`

普通接口只返回 `enabled=true` 的分类，按 `sortOrder` 升序、`createdAt` 降序排列。分类数量较少时可不分页。

`GET /admin/pet-categories/{categoryId}` 允许管理员查询已停用但未删除的分类，用于后台编辑页回显。

### 4.4 新建分类

`POST /admin/pet-categories`

```json
{
  "name": "猫咪",
  "description": "适合家庭饲养的猫科宠物",
  "iconUrl": "/uploads/2026/12/cat.png",
  "sortOrder": 1,
  "enabled": true
}
```

分类名称在未删除数据中唯一。成功返回 `201`。

### 4.5 修改分类

`PUT /admin/pet-categories/{categoryId}`

请求体字段与新建一致。完整替换时必须再次校验名称唯一性和排序值范围。

### 4.6 删除分类

`DELETE /admin/pet-categories/{categoryId}`

删除前检查是否仍有关联宠物。存在关联时返回 `40901`，提示先迁移或删除关联宠物。课程项目建议使用逻辑删除字段 `deleted`，但接口层表现为资源已删除。

## 5. 宠物信息接口

### 5.1 接口清单

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `GET` | `/pets` | 公开 | 分页查询已发布宠物 |
| `GET` | `/pets/{petId}` | 公开 | 查询宠物详情 |
| `GET` | `/admin/pets` | 管理员 | 查询全部状态宠物 |
| `GET` | `/admin/pets/{petId}` | 管理员 | 查询任意发布状态宠物详情 |
| `POST` | `/admin/pets` | 管理员 | 新建宠物信息 |
| `PUT` | `/admin/pets/{petId}` | 管理员 | 完整修改宠物信息 |
| `PATCH` | `/admin/pets/{petId}` | 管理员 | 修改发布状态等局部字段 |
| `DELETE` | `/admin/pets/{petId}` | 管理员 | 逻辑删除宠物 |

### 5.2 宠物数据结构

```json
{
  "id": "1839200012345679101",
  "name": "团子",
  "category": {
    "id": "1839200012345679001",
    "name": "猫咪"
  },
  "breed": "中华田园猫",
  "gender": "FEMALE",
  "ageMonths": 10,
  "weightKg": 3.6,
  "color": "橘白",
  "healthStatus": "HEALTHY",
  "vaccinated": true,
  "sterilized": false,
  "description": "亲人、活泼，已完成基础免疫。",
  "adoptionRequirements": "有稳定住所，全家同意领养，接受回访。",
  "coverUrl": "/uploads/2026/12/pet-cover.jpg",
  "imageUrls": [
    "/uploads/2026/12/pet-1.jpg",
    "/uploads/2026/12/pet-2.jpg"
  ],
  "status": "AVAILABLE",
  "createdAt": "2026-12-05 10:30:00",
  "updatedAt": "2026-12-05 10:30:00"
}
```

### 5.3 公开宠物列表

`GET /pets`

查询参数：

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `keyword` | string | 否 | 按宠物名称、品种模糊查询 |
| `categoryId` | string | 否 | 分类 ID |
| `gender` | string | 否 | 宠物性别枚举 |
| `healthStatus` | string | 否 | 健康状态枚举 |
| `status` | string | 否 | 默认只查 `AVAILABLE` |
| `page` | integer | 否 | 页码 |
| `size` | integer | 否 | 每页数量 |
| `sortBy` | string | 否 | 只允许 `createdAt`、`name` |
| `sortOrder` | string | 否 | `asc` 或 `desc` |

公开列表不得返回 `DRAFT` 和 `OFFLINE` 状态的宠物。`ADOPTED` 宠物可以查询，但应在前端显示“已领养”。

### 5.4 宠物详情

`GET /pets/{petId}`

返回宠物完整信息。未发布宠物只能由管理员通过管理端详情接口查看；若管理员直接访问公开接口，仍按公开规则过滤，避免权限判断分散。

管理员编辑页使用 `GET /admin/pets/{petId}`，该接口可以返回 `DRAFT`、`AVAILABLE`、`ADOPTED` 和 `OFFLINE` 状态的数据。

### 5.5 新建宠物

`POST /admin/pets`

```json
{
  "name": "团子",
  "categoryId": "1839200012345679001",
  "breed": "中华田园猫",
  "gender": "FEMALE",
  "ageMonths": 10,
  "weightKg": 3.6,
  "color": "橘白",
  "healthStatus": "HEALTHY",
  "vaccinated": true,
  "sterilized": false,
  "description": "亲人、活泼，已完成基础免疫。",
  "adoptionRequirements": "有稳定住所，全家同意领养，接受回访。",
  "coverUrl": "/uploads/2026/12/pet-cover.jpg",
  "imageUrls": [
    "/uploads/2026/12/pet-1.jpg",
    "/uploads/2026/12/pet-2.jpg"
  ],
  "status": "DRAFT"
}
```

校验规则：

- `name` 必填，长度 1-50。
- `categoryId` 必须关联启用分类。
- `ageMonths` 为不小于 0 的整数。
- `weightKg` 为大于 0 的数字，最多两位小数。
- 图片最多 6 张，必须来自本系统上传接口。
- 新宠物只能创建为 `DRAFT` 或 `AVAILABLE`。

### 5.6 修改宠物

`PUT /admin/pets/{petId}`

完整修改宠物基础信息。已被领养或正在审核关联申请时，不允许修改会改变宠物身份的关键字段，避免审核依据前后不一致。可单独使用 `PATCH` 修改状态。

### 5.7 修改宠物状态

`PATCH /admin/pets/{petId}`

```json
{
  "status": "AVAILABLE"
}
```

允许的状态迁移：

| 当前状态 | 允许变为 |
| --- | --- |
| `DRAFT` | `AVAILABLE`、`OFFLINE` |
| `AVAILABLE` | `DRAFT`、`OFFLINE`、`ADOPTED` |
| `OFFLINE` | `AVAILABLE`、`DRAFT` |
| `ADOPTED` | 原则上不允许逆向修改；如需纠错，应由管理员执行独立撤销流程 |

`ADOPTED` 不应由管理员手工任意设置。正常业务中该状态由领养审核通过的事务自动产生。

### 5.8 删除宠物

`DELETE /admin/pets/{petId}`

使用 MyBatis-Plus 逻辑删除。存在 `PENDING` 或 `APPROVED` 领养申请时禁止删除并返回 `40902`。

## 6. 领养申请与审核接口

### 6.1 接口清单

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `POST` | `/adoption-applications` | 登录用户 | 提交领养申请 |
| `GET` | `/users/me/adoption-applications` | 登录用户 | 查询本人申请 |
| `GET` | `/adoption-applications/{applicationId}` | 本人或管理员 | 查询申请详情 |
| `DELETE` | `/adoption-applications/{applicationId}` | 本人 | 取消待审核申请 |
| `GET` | `/admin/adoption-applications` | 管理员 | 分页查询全部申请 |
| `PATCH` | `/admin/adoption-applications/{applicationId}` | 管理员 | 审核通过或拒绝 |

### 6.2 领养申请数据结构

```json
{
  "id": "1839200012345679201",
  "pet": {
    "id": "1839200012345679101",
    "name": "团子",
    "coverUrl": "/uploads/2026/12/pet-cover.jpg"
  },
  "applicant": {
    "id": "1839200012345678901",
    "nickname": "小爱"
  },
  "contactPhone": "13800138000",
  "occupation": "软件工程师",
  "housingType": "RENTED",
  "familyAgreed": true,
  "hasPetExperience": true,
  "currentPetDescription": "目前没有其他宠物",
  "dailyCarePlan": "工作日早晚喂食和互动，周末定期清洁。",
  "emergencyPlan": "出差时由同住家人照顾，紧急情况联系附近宠物医院。",
  "acceptHomeVisit": true,
  "acceptFollowUp": true,
  "status": "PENDING",
  "reviewRemark": null,
  "reviewer": null,
  "reviewedAt": null,
  "createdAt": "2026-12-05 10:30:00",
  "updatedAt": "2026-12-05 10:30:00"
}
```

### 6.3 提交领养申请

`POST /adoption-applications`

```json
{
  "petId": "1839200012345679101",
  "contactPhone": "13800138000",
  "occupation": "软件工程师",
  "housingType": "RENTED",
  "familyAgreed": true,
  "hasPetExperience": true,
  "currentPetDescription": "目前没有其他宠物",
  "dailyCarePlan": "工作日早晚喂食和互动，周末定期清洁。",
  "emergencyPlan": "出差时由同住家人照顾，紧急情况联系附近宠物医院。",
  "acceptHomeVisit": true,
  "acceptFollowUp": true
}
```

业务规则：

- 当前用户必须是 `ACTIVE` 状态。
- 宠物必须存在且状态为 `AVAILABLE`。
- 同一用户对同一宠物只能存在一条 `PENDING` 申请。
- 申请中的联系方式默认取用户资料，但允许为本次申请填写不同号码。
- 成功后返回 `201` 和申请详情。
- 并发提交时，Service 层需通过事务、唯一约束或加锁避免重复待审核申请。

### 6.4 查询本人申请

`GET /users/me/adoption-applications?status=PENDING&page=1&size=10`

只查询 `applicantId` 等于当前登录用户 ID 的数据，禁止前端通过额外参数指定其他用户。

### 6.5 查询申请详情

`GET /adoption-applications/{applicationId}`

普通用户只能查看本人申请，管理员可以查看全部申请。越权访问返回 `403`，而不是 `404`，便于联调定位权限问题；若项目对隐私要求更高，也可统一返回 `404` 隐藏资源是否存在。

### 6.6 取消领养申请

`DELETE /adoption-applications/{applicationId}`

仅申请人本人可操作，仅 `PENDING` 状态允许取消。服务端将状态更新为 `CANCELLED` 并返回 `204`，不是物理删除历史申请。

### 6.7 管理端申请列表

`GET /admin/adoption-applications`

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `status` | string | 否 | 领养申请状态 |
| `petId` | string | 否 | 宠物 ID |
| `applicantKeyword` | string | 否 | 申请人用户名或昵称 |
| `createdFrom` | string | 否 | 申请时间起 |
| `createdTo` | string | 否 | 申请时间止 |
| `page` | integer | 否 | 页码 |
| `size` | integer | 否 | 每页数量 |

管理员列表可以返回申请人手机号，但必须经过管理员权限校验，并避免写入普通日志。

### 6.8 审核领养申请

`PATCH /admin/adoption-applications/{applicationId}`

通过：

```json
{
  "status": "APPROVED",
  "reviewRemark": "资料完整，符合领养条件"
}
```

拒绝：

```json
{
  "status": "REJECTED",
  "reviewRemark": "当前居住条件暂不稳定"
}
```

规则：

- 审核目标状态只允许 `APPROVED` 或 `REJECTED`。
- 只有 `PENDING` 申请可以审核。
- 拒绝时 `reviewRemark` 必填，通过时可填。
- 审核人和审核时间由服务端自动记录。
- 审核通过必须在同一事务中锁定宠物记录，再次检查宠物为 `AVAILABLE`，然后：
  1. 将当前申请更新为 `APPROVED`。
  2. 将宠物更新为 `ADOPTED`。
  3. 将同一宠物的其他 `PENDING` 申请批量更新为 `EXPIRED`。
- 任一数据库操作失败时整个事务回滚。

状态迁移：

| 当前状态 | 允许变为 |
| --- | --- |
| `PENDING` | `APPROVED`、`REJECTED`、`CANCELLED`、`EXPIRED` |
| `APPROVED` | 终态，不允许直接修改 |
| `REJECTED` | 终态，不允许直接修改 |
| `CANCELLED` | 终态，不允许直接修改 |
| `EXPIRED` | 终态，不允许直接修改 |

## 7. 公告接口

### 7.1 接口清单

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `GET` | `/announcements` | 公开 | 分页查询已发布公告 |
| `GET` | `/announcements/{announcementId}` | 公开 | 查看公告详情 |
| `GET` | `/admin/announcements` | 管理员 | 查询全部状态公告 |
| `GET` | `/admin/announcements/{announcementId}` | 管理员 | 查询草稿或下线公告详情 |
| `POST` | `/admin/announcements` | 管理员 | 新建公告 |
| `PUT` | `/admin/announcements/{announcementId}` | 管理员 | 完整修改公告 |
| `PATCH` | `/admin/announcements/{announcementId}` | 管理员 | 发布或下线公告 |
| `DELETE` | `/admin/announcements/{announcementId}` | 管理员 | 删除公告 |

### 7.2 公告数据结构

```json
{
  "id": "1839200012345679301",
  "title": "冬季宠物照护提示",
  "summary": "降温期间请注意宠物保暖和饮水。",
  "content": "公告正文……",
  "coverUrl": "/uploads/2026/12/notice-cover.jpg",
  "pinned": true,
  "status": "PUBLISHED",
  "publishedAt": "2026-12-05 10:30:00",
  "createdAt": "2026-12-05 09:00:00",
  "updatedAt": "2026-12-05 10:30:00"
}
```

### 7.3 查询公告

`GET /announcements?keyword=冬季&page=1&size=10`

只返回 `status=PUBLISHED` 且 `publishedAt <= 当前时间` 的公告，置顶公告优先，其余按发布时间倒序。

管理员编辑草稿或下线公告时使用 `GET /admin/announcements/{announcementId}`，公开详情接口不得返回未发布内容。

### 7.4 管理公告

`POST /admin/announcements`

```json
{
  "title": "冬季宠物照护提示",
  "summary": "降温期间请注意宠物保暖和饮水。",
  "content": "公告正文……",
  "coverUrl": "/uploads/2026/12/notice-cover.jpg",
  "pinned": true,
  "status": "DRAFT"
}
```

`PUT /admin/announcements/{announcementId}` 修改标题、正文和封面等资源字段。

`PATCH /admin/announcements/{announcementId}` 修改状态：

```json
{
  "status": "PUBLISHED"
}
```

首次发布时由服务端写入 `publishedAt`。`DRAFT` 或 `OFFLINE` 公告不得被公开接口查询。

公告正文如果使用富文本，需要在后端进行 HTML 白名单过滤，Vue 端只渲染已净化内容，避免存储型 XSS。

## 8. 留言咨询接口

### 8.1 接口清单

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `GET` | `/consultations` | 公开 | 查询公开且已回复的咨询 |
| `POST` | `/consultations` | 登录用户 | 提交咨询 |
| `GET` | `/users/me/consultations` | 登录用户 | 查询本人咨询 |
| `GET` | `/consultations/{consultationId}` | 本人、管理员或公开可见 | 查询咨询详情和回复 |
| `POST` | `/consultations/{consultationId}/replies` | 本人 | 追加提问 |
| `GET` | `/admin/consultations` | 管理员 | 查询全部咨询 |
| `POST` | `/admin/consultations/{consultationId}/replies` | 管理员 | 回复咨询 |
| `PATCH` | `/admin/consultations/{consultationId}` | 管理员 | 修改咨询状态 |

### 8.2 咨询数据结构

```json
{
  "id": "1839200012345679401",
  "category": "ADOPTION",
  "subject": "领养后需要准备什么？",
  "content": "第一次领养猫咪，需要提前准备哪些用品？",
  "visibility": "PUBLIC",
  "status": "ANSWERED",
  "user": {
    "id": "1839200012345678901",
    "nickname": "小爱",
    "avatarUrl": null
  },
  "replyCount": 1,
  "replies": [
    {
      "id": "1839200012345679411",
      "content": "建议先准备猫砂盆、猫粮、饮水碗和航空箱。",
      "sender": {
        "id": "1839200012345678999",
        "nickname": "平台管理员",
        "role": "ADMIN"
      },
      "createdAt": "2026-12-05 11:00:00"
    }
  ],
  "lastReplyAt": "2026-12-05 11:00:00",
  "createdAt": "2026-12-05 10:30:00",
  "updatedAt": "2026-12-05 11:00:00"
}
```

### 8.3 提交咨询

`POST /consultations`

```json
{
  "category": "ADOPTION",
  "subject": "领养后需要准备什么？",
  "content": "第一次领养猫咪，需要提前准备哪些用品？",
  "visibility": "PUBLIC"
}
```

提交成功后状态为 `PENDING`。`PRIVATE` 咨询仅本人和管理员可见，公开列表不得返回。

### 8.4 查询咨询

`GET /consultations?category=ADOPTION&page=1&size=10`

只返回 `visibility=PUBLIC` 且 `status=ANSWERED` 的咨询，并隐藏用户手机号、邮箱等隐私字段。

`GET /users/me/consultations?status=PENDING`

只查询当前用户发布的咨询，可选择状态筛选。

### 8.5 追加提问

`POST /consultations/{consultationId}/replies`

```json
{
  "content": "猫砂盆应该放在什么位置？"
}
```

只有咨询发起人可追加提问；`CLOSED` 状态禁止继续回复。用户追加提问后，咨询状态从 `ANSWERED` 回到 `PENDING`。

### 8.6 管理员回复

`POST /admin/consultations/{consultationId}/replies`

```json
{
  "content": "建议放在安静、通风且远离食盆的位置。"
}
```

回复成功后：

- 新增一条回复记录。
- 咨询状态更新为 `ANSWERED`。
- 更新 `lastReplyAt`。
- 如果咨询为 `PUBLIC`，随后可出现在公开咨询列表。

### 8.7 关闭咨询

`PATCH /admin/consultations/{consultationId}`

```json
{
  "status": "CLOSED"
}
```

关闭后咨询只读。管理员如需重新处理，可先将状态改回 `PENDING` 或 `ANSWERED`，该操作应记录审计信息。

## 9. 文件上传接口

### 9.1 上传图片

`POST /files/images`

权限：登录用户。

请求类型：`multipart/form-data`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `file` | file | 是 | 图片文件 |
| `purpose` | string | 否 | `AVATAR`、`PET`、`ANNOUNCEMENT`、`CONSULTATION` |

限制：

- 允许 `jpg`、`jpeg`、`png`、`webp`。
- 单文件最大 5 MB。
- 同时校验 MIME 类型、文件扩展名和文件头，不能只相信客户端文件名。
- 服务端生成 UUID 文件名，按 `yyyy/MM` 目录保存。
- 禁止将原始文件名直接拼接为磁盘路径。

成功返回：

```json
{
  "code": 0,
  "message": "上传成功",
  "data": {
    "fileId": "1839200012345679501",
    "url": "/uploads/2026/12/5be3c0a2-53d6-4b57-b19f-40ae34a2c1e8.jpg",
    "originalName": "cat.jpg",
    "contentType": "image/jpeg",
    "size": 228145
  },
  "timestamp": "2026-12-05 10:30:00",
  "traceId": "b71c2f7e8a4d"
}
```

课程项目可以使用 Spring Boot 本地目录保存图片，并通过静态资源映射访问。生产环境应替换为对象存储，但接口响应中的 `url` 字段保持不变。

## 10. 管理端概览接口

`GET /admin/dashboard/summary`

权限：管理员。

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "availablePetCount": 18,
    "adoptedPetCount": 42,
    "pendingApplicationCount": 6,
    "pendingConsultationCount": 3,
    "activeUserCount": 126
  },
  "timestamp": "2026-12-05 10:30:00",
  "traceId": "b71c2f7e8a4d"
}
```

统计接口应使用聚合查询，不要查询全表后在 Java 中循环计数。

## 11. 核心业务流程

### 11.1 用户领养流程

1. 游客浏览宠物和公告。
2. 用户注册并登录。
3. 用户完善个人资料。
4. 用户在宠物详情页提交领养申请。
5. 申请状态为 `PENDING`。
6. 管理员查看申请材料并审核。
7. 审核拒绝：申请变为 `REJECTED`，宠物仍为 `AVAILABLE`。
8. 审核通过：当前申请变为 `APPROVED`，宠物变为 `ADOPTED`，同宠物其他待审核申请变为 `EXPIRED`。
9. 用户在个人中心查看最终结果。

### 11.2 咨询流程

1. 用户提交 `PUBLIC` 或 `PRIVATE` 咨询，状态为 `PENDING`。
2. 管理员在管理端查看并回复。
3. 咨询状态变为 `ANSWERED`。
4. 公开咨询可展示在公开问答列表。
5. 用户可继续追问，状态回到 `PENDING`。
6. 管理员处理后可关闭咨询。

## 12. Spring Boot 与 MyBatis-Plus 落地约定

### 12.1 推荐包结构

```text
com.example.petadoption
├─ common
│  ├─ api          # ApiResponse、PageResponse
│  ├─ exception    # BusinessException、GlobalExceptionHandler
│  ├─ security     # JWT、登录用户、权限校验
│  └─ config       # MyBatisPlusConfig、WebConfig、JacksonConfig
├─ auth
├─ user
├─ category
├─ pet
├─ adoption
├─ announcement
├─ consultation
├─ file
└─ dashboard
```

每个业务模块内部按 `controller`、`service`、`mapper`、`entity`、`dto`、`vo` 分层。Controller 只负责接收参数和返回统一响应，事务与状态迁移放在 Service 层。

### 12.2 DTO 与 VO

- DTO：接收前端参数，使用 Jakarta Validation 注解校验。
- Entity：映射数据库表，不直接作为 Controller 请求体或响应体。
- VO：只暴露前端需要的字段，避免泄漏密码哈希、逻辑删除标记、审核内部备注等数据。

### 12.3 MyBatis-Plus 使用原则

- 使用 `BaseMapper<T>` 和 `IService<T>` 减少单表 CRUD 重复代码。
- 分页必须注册 `MybatisPlusInterceptor` 和 `PaginationInnerInterceptor`。
- 需要并发审核的领养申请和宠物记录使用 `@Version` 乐观锁或 `SELECT ... FOR UPDATE` 悲观锁。
- 逻辑删除字段使用 `@TableLogic`，但领养申请取消不是删除，必须保留历史并更新状态。
- `createdAt`、`updatedAt` 使用 `MetaObjectHandler` 自动填充。
- 所有多条件查询必须使用 QueryWrapper/LambdaQueryWrapper 参数绑定，排序字段必须白名单校验，不能直接拼接前端传入字符串。
- 关联查询优先在 Service 层组合数据或使用明确的自定义 Mapper SQL，避免 N+1 查询。

### 12.4 审核事务原理

领养审核不是简单更新一行数据，而是跨领养申请和宠物两张表的状态变更，因此必须放在同一个事务中。通过行锁或版本号保证两个管理员同时审核时只有一个能成功，另一个得到“该宠物已不可申请领养”的业务提示。

伪代码：

```text
开启事务
锁定宠物记录
校验宠物状态为 AVAILABLE
锁定并校验当前申请状态为 PENDING
更新当前申请为 APPROVED
更新宠物为 ADOPTED
更新同一宠物的其他 PENDING 申请为 EXPIRED
提交事务
```

### 12.5 JWT 与权限

- 登录成功后签发 JWT，至少包含 `userId`、`role`、`exp`、`jti`。
- Spring Security 使用过滤器解析 JWT，并建立登录上下文。
- 管理接口使用 `@PreAuthorize("hasRole('ADMIN')")`。
- 资源归属校验必须进入 Service 层，例如申请详情只能由本人或管理员访问。
- 前端隐藏“审核”按钮不能代替后端鉴权。

### 12.6 异常处理

使用 `@RestControllerAdvice` 统一处理：

- `MethodArgumentNotValidException`：参数校验失败，返回 `40001`。
- `AccessDeniedException`：无权限，返回 `40301`。
- `BusinessException`：业务规则失败，携带业务码。
- `MaxUploadSizeExceededException`：文件过大，返回 `41301`。
- 未识别异常：记录 `traceId` 和服务器日志，返回 `50000`，不向前端返回堆栈。

## 13. Vue 端联调约定

### 13.1 Axios 基础配置

```js
const request = axios.create({
  baseURL: '/api/v1',
  timeout: 10000
})
```

请求拦截器添加：

```js
config.headers.Authorization = `Bearer ${token}`
```

响应拦截器按以下原则处理：

- HTTP `401`：清除无效令牌并跳转登录页。
- HTTP `403`：提示无权限，不反复重试。
- 业务 `code !== 0`：展示后端 `message`，不要直接把后端错误码展示给用户。
- 网络超时：提示稍后重试。

### 13.2 权限控制

前端根据登录用户角色控制菜单和按钮显示，但每个管理接口仍必须由后端鉴权。推荐在路由元信息中声明角色：

```js
meta: {
  requiresAuth: true,
  roles: ['ADMIN']
}
```

### 13.3 分页与筛选

分页从 1 开始。筛选条件变化时页码回到 1；删除当前页最后一条数据后，如果当前页大于总页数，自动请求上一页。

### 13.4 状态与文案

前端统一维护枚举映射，不要在各页面重复硬编码中文。例如：

```js
const adoptionStatusMap = {
  PENDING: '待审核',
  APPROVED: '已通过',
  REJECTED: '已拒绝',
  CANCELLED: '已取消',
  EXPIRED: '已失效'
}
```

## 14. 数据表建议与关键约束

| 数据表 | 对应资源 | 说明 |
| --- | --- | --- |
| `sys_user` | 用户 | 账号、密码哈希、角色、状态、头像 |
| `pet_category` | 宠物分类 | 名称、图标、排序、启用状态 |
| `pet` | 宠物 | 基础资料、健康状态、发布状态 |
| `pet_image` | 宠物图片 | 多图顺序与 URL |
| `adoption_application` | 领养申请 | 申请人、宠物、问卷、审核结果 |
| `announcement` | 公告 | 标题、正文、发布状态、置顶 |
| `consultation` | 咨询主题 | 分类、内容、可见性、状态 |
| `consultation_reply` | 咨询回复 | 咨询 ID、发送人、回复内容 |
| `file_record` | 上传文件 | 文件 ID、URL、类型、大小、上传人 |

关键约束和建议索引：

- `sys_user.username` 唯一。
- `sys_user.phone`、`sys_user.email` 在非空时唯一。
- `pet_category.name` 在未删除数据中唯一。
- `pet.category_id`、`pet.status`、`pet.created_at` 建立查询索引。
- `adoption_application.pet_id`、`applicant_id`、`status`、`created_at` 建立索引。
- `announcement.status`、`published_at` 建立索引。
- `consultation.user_id`、`status`、`visibility`、`created_at` 建立索引。
- 所有业务表建议包含 `created_at`、`updated_at`；需要逻辑删除的表再增加 `deleted`。

`PENDING` 申请的唯一性属于带条件的业务约束，MySQL 普通唯一索引不易直接表达。课程项目建议在事务中锁定用户和宠物后检查，再结合数据库记录校验，不能只依赖前端防重复提交。

## 15. 接口验收清单

### 15.1 公共要求

- 所有接口返回统一响应结构。
- 登录、无权限、资源不存在和业务冲突均使用正确 HTTP 状态。
- 列表接口完成分页、筛选和排序白名单。
- Controller 不直接返回 Entity。
- Service 对资源归属和状态迁移进行校验。

### 15.2 成员 A

- 分类新增、修改、删除和启用状态可正常使用。
- 宠物列表支持分类筛选、关键字搜索和分页。
- 未发布宠物不会出现在公开列表。
- 宠物图片上传和展示路径有效。

### 15.3 成员 B

- 同一用户不能重复提交同一宠物的待审核申请。
- 用户只能查看和取消自己的申请。
- 管理员可通过或拒绝待审核申请，拒绝原因必填。
- 审核通过事务能正确更新宠物和其他竞争申请。

### 15.4 成员 C

- 公告草稿、发布、下线状态正确。
- 咨询公开列表不会泄漏私密或未审核内容。
- 用户只能回复自己的咨询。
- 管理员回复后状态和最后回复时间正确。

### 15.5 成员 D

- 注册不产生管理员账号。
- 密码使用安全哈希保存。
- 被禁用用户无法登录或访问受保护接口。
- 用户不能修改角色和他人资料。

## 16. 变更记录

| 版本 | 日期 | 修改人 | 修改内容 |
| --- | --- | --- | --- |
| 1.0 | 2026-12-05 | 项目经理 | 建立 v1 RESTful 接口契约与模块分工 |
