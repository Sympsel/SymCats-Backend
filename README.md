# SymCats Backend

SymCats 是宠物领养平台的后端服务，为 Android 客户端和管理端提供统一的 REST API。系统覆盖账号认证、宠物分类、宠物档案、领养申请审核、公告发布、在线咨询和图片上传等业务流程。

## 功能模块

- 用户注册、登录、退出和 BCrypt 密码哈希存储。
- 当前用户资料、个人统计和密码修改。
- 宠物分类公开查询及管理员维护。
- 宠物公开查询、管理员新增、编辑、上下线和逻辑删除。
- 用户领养申请提交、取消、查询及管理员审核。
- 公告公开查询、草稿发布、置顶、下线和删除。
- 公开问答、用户咨询、管理员回复和状态管理。
- 管理员仪表盘统计。
- JPG、PNG、WEBP 图片上传及静态资源访问。
- 统一响应信封、分页、业务错误码和全局异常处理。

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 语言与运行时 | Kotlin 2.4、JDK 25 |
| Web 框架 | Spring Boot 4.2 |
| 数据访问 | MyBatis-Plus 3.5 |
| 数据库 | MySQL 8 |
| 密码安全 | Spring Security Crypto、BCrypt |
| JSON | Jackson |
| 构建工具 | Gradle 9、Gradle Wrapper |
| 测试 | JUnit 5、Spring Boot Test、H2 |
| 开发脚本 | PowerShell 7 |

## 系统架构

```text
Android 客户端 / Web 管理端
              |
              v
     /api/v1 REST Controller
              |
              v
       Service 业务逻辑
              |
              v
    MyBatis-Plus Mapper
              |
              v
           MySQL 8
```

后端采用 Controller、Service、Mapper 分层：

- `controller`：路由、参数接收和 HTTP 状态控制。
- `service`：业务校验、状态流转、事务和响应映射。
- `mapper`：MyBatis-Plus 数据访问。
- `model`：请求、响应、实体和枚举。
- `common`：统一响应、异常、CORS、密码编码等基础设施。

## 环境要求

| 软件 | 版本或说明 |
| --- | --- |
| JDK | 25 |
| MySQL | 8.0 及以上 |
| PowerShell | 7，推荐用于启动和打包 |
| 操作系统 | Windows 可直接使用脚本；其他系统可使用 Gradle 命令 |

数据库账号需要具备以下权限：

- 创建 `pet_adoption` 数据库。
- 创建和修改数据表。
- 对 `pet_adoption` 进行增删改查。

默认 JDBC 地址包含 `createDatabaseIfNotExist=true`，首次启动时会尝试自动创建数据库。

## 快速开始

### 1. 使用启动脚本

推荐使用项目脚本。脚本会自动查找 JDK 25，并在环境变量未设置时交互式读取 MySQL 用户名和密码：

```powershell
.\scripts\start-backend.ps1
```

仅检查 JDK 环境、不启动服务：

```powershell
.\scripts\start-backend.ps1 -CheckOnly
```

指定 JDK 25：

```powershell
.\scripts\start-backend.ps1 -JdkHome "D:\path\to\jdk-25"
```

### 2. 使用环境变量非交互启动

```powershell
$env:SYMCATS_DB_URL = "jdbc:mysql://localhost:3306/pet_adoption"
$env:SYMCATS_DB_USERNAME = "your_mysql_user"
$env:SYMCATS_DB_PASSWORD = "your_mysql_password"
$env:SYMCATS_DB_INIT_MODE = "always"
$env:SYMCATS_JWT_SECRET = "replace-with-at-least-32-random-bytes"

.\scripts\start-backend.ps1
```

### 3. 直接使用 Gradle

```powershell
$env:JAVA_HOME = "D:\path\to\jdk-25"
.\gradlew.bat bootRun
```

服务启动后默认地址：

```text
http://localhost:8080
```

API 基础路径：

```text
http://localhost:8080/api/v1
```

可用以下请求检查服务：

```powershell
Invoke-RestMethod http://localhost:8080/api/v1/pets
```

## 配置说明

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `SYMCATS_DB_URL` | `jdbc:mysql://localhost:3306/pet_adoption...` | MySQL JDBC 地址 |
| `SYMCATS_DB_USERNAME` | 空 | 数据库用户名 |
| `SYMCATS_DB_PASSWORD` | 空 | 数据库密码 |
| `SYMCATS_DB_INIT_MODE` | `always` | Spring SQL 初始化模式 |
| `SYMCATS_JAVA_HOME` | 自动查找 | 启动脚本优先使用的 JDK 25 路径 |
| `SYMCATS_JWT_SECRET` | 开发默认密钥 | JWT HMAC 签名密钥，至少 32 个 UTF-8 字节 |
| `SYMCATS_JWT_ISSUER` | `symcats-backend` | JWT 签发方 |
| `SYMCATS_JWT_EXPIRATION_SECONDS` | `7200` | JWT 有效期，单位秒 |

补充配置：

- 服务端口和监听地址位于 `src/main/resources/application.yml`。
- 上传文件保存目录由 `symcats.mock.upload-dir` 控制，默认是 `uploads`。
- `SYMCATS_DB_INIT_MODE=never` 可禁止每次启动执行 SQL 初始化。
- 启动脚本中的 `SYMCATS_DB_USERNAME` 和 `SYMCATS_DB_PASSWORD` 优先于交互输入。

## 演示账号

开发环境初始化数据包含以下账号。密码均为演示密码，部署到公开环境前必须修改或删除。

| 用户名 | 密码 | 角色 | 状态 |
| --- | --- | --- | --- |
| `petlover` | `Pet@123456` | `USER` | `ACTIVE` |
| `lindaxiao` | `Pet@123456` | `USER` | `ACTIVE` |
| `wangxm` | `Pet@123456` | `USER` | `ACTIVE` |
| `disabled_user` | `Pet@123456` | `USER` | `DISABLED` |
| `chenyu` | `Pet@123456` | `USER` | `ACTIVE` |
| `zhaolei` | `Pet@123456` | `USER` | `ACTIVE` |
| `sunwen` | `Pet@123456` | `USER` | `ACTIVE` |
| `liujing` | `Pet@123456` | `USER` | `ACTIVE` |
| `hechen` | `Pet@123456` | `USER` | `ACTIVE` |
| `guomei` | `Pet@123456` | `USER` | `ACTIVE` |
| `audit_admin` | `Admin@123456` | `ADMIN` | `ACTIVE` |
| `admin` | `Admin@123456` | `ADMIN` | `ACTIVE` |

用户密码在数据库中以 BCrypt 哈希保存，初始化 SQL 不保存明文。

## 直接数据库建号工具

管理员可以直接生成包含 BCrypt 哈希的 `sys_user` 插入 SQL，无需手工计算密码哈希：

```powershell
.\scripts\create-user.ps1 `
  -Username direct_admin `
  -Nickname "数据库管理员" `
  -Phone 13100131999 `
  -Email direct-admin@example.com `
  -Role ADMIN
```

脚本会安全提示输入密码，随后输出：

- BCrypt 密码哈希。
- 可直接在 MySQL 中执行的 `INSERT INTO sys_user ...` SQL。

账号、昵称、手机号、邮箱、密码和角色会执行与服务端一致的校验。密码不会以明文写入输出或数据库。

## 认证方式

登录接口：

```http
POST /api/v1/auth/login
Content-Type: application/json
```

请求示例：

```json
{
  "account": "petlover",
  "password": "Pet@123456"
}
```

登录成功后会返回：

```json
{
  "tokenType": "Bearer",
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxODM5MjAwMDEyMzQ1Njc4OTAxIn0.signature",
  "expiresIn": 7200,
  "user": {
    "id": "1839200012345678901",
    "username": "petlover",
    "nickname": "小爱",
    "role": "USER"
  }
}
```

需要登录态的接口通过请求头携带 Token：

```http
Authorization: Bearer <accessToken>
```

PowerShell 登录示例：

```powershell
$login = Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/v1/auth/login" `
  -ContentType "application/json" `
  -Body '{"account":"petlover","password":"Pet@123456"}'

$headers = @{
    Authorization = "Bearer $($login.data.accessToken)"
}

Invoke-RestMethod `
  -Uri "http://localhost:8080/api/v1/users/me" `
  -Headers $headers
```

JWT 使用 HMAC-SHA 签名并在服务端验证，核心 Claims 包括：

- `sub`：用户 ID。
- `username`：登录用户名。
- `role`：`USER` 或 `ADMIN`。
- `iss`：签发方。
- `iat`、`exp`：签发时间和过期时间。
- `jti`：Token 唯一标识。

用户身份接口从 JWT 的 `sub` 读取用户 ID，不再使用固定演示用户。`/api/v1/admin/**` 要求携带管理员 JWT：未登录返回 `401`，普通用户访问返回 `403`。

当前未实现 Refresh Token 和 Token 主动吊销机制。生产环境应使用高强度随机密钥，并配套密钥轮换、HTTPS 和刷新 Token 方案。

## API 约定

### 统一响应

成功响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {},
  "timestamp": "2026-12-10 17:00:00",
  "traceId": "05ce6830bce4"
}
```

失败响应：

```json
{
  "code": 40001,
  "message": "请求参数不正确",
  "data": null,
  "timestamp": "2026-12-10 17:00:00",
  "traceId": "05ce6830bce4"
}
```

`code` 为业务码，`0` 表示成功。HTTP 状态码仍用于表达请求结果。

### 分页参数

分页接口通常支持：

| 参数 | 默认值 | 说明 |
| --- | --- | --- |
| `page` | `1` | 页码，从 1 开始 |
| `size` | `10` | 每页数量，最大 100 |
| `sortBy` | 由接口决定 | 排序字段 |
| `sortOrder` | `desc` | `asc` 或 `desc` |

分页数据示例：

```json
{
  "records": [],
  "page": 1,
  "size": 10,
  "total": 0,
  "pages": 0
}
```

## 核心接口

### 认证

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `POST` | `/auth/register` | 注册普通用户 |
| `POST` | `/auth/login` | 登录并获取 Token |
| `POST` | `/auth/logout` | 退出登录响应 |

### 公开查询

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/pets` | 分页查询公开宠物 |
| `GET` | `/pets/{petId}` | 宠物公开详情 |
| `GET` | `/pet-categories` | 查询启用分类 |
| `GET` | `/pet-categories/{categoryId}` | 分类详情 |
| `GET` | `/announcements` | 查询已发布公告 |
| `GET` | `/announcements/{announcementId}` | 公告详情 |
| `GET` | `/consultations` | 查询公开问答 |
| `GET` | `/consultations/{consultationId}` | 咨询详情 |

### 当前用户

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/users/me` | 当前用户资料 |
| `PATCH` | `/users/me` | 更新个人资料 |
| `PUT` | `/users/me/password` | 修改密码 |
| `GET` | `/users/me/overview` | 个人业务统计 |
| `POST` | `/adoption-applications` | 提交领养申请 |
| `GET` | `/users/me/adoption-applications` | 我的领养申请 |
| `GET` | `/adoption-applications/{applicationId}` | 申请详情 |
| `DELETE` | `/adoption-applications/{applicationId}` | 取消待审核申请 |
| `POST` | `/consultations` | 发布咨询 |
| `GET` | `/users/me/consultations` | 我的咨询 |
| `POST` | `/consultations/{consultationId}/replies` | 用户追加回复 |
| `POST` | `/files/images` | 上传图片 |

### 管理员

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/admin/dashboard/summary` | 仪表盘统计 |
| `GET` | `/admin/pets` | 全部宠物 |
| `POST` | `/admin/pets` | 新增宠物 |
| `PUT` | `/admin/pets/{petId}` | 更新宠物 |
| `PATCH` | `/admin/pets/{petId}` | 修改宠物状态 |
| `DELETE` | `/admin/pets/{petId}` | 删除宠物 |
| `GET` | `/admin/pet-categories` | 全部分类 |
| `POST` | `/admin/pet-categories` | 新增分类 |
| `PUT` | `/admin/pet-categories/{categoryId}` | 更新分类 |
| `DELETE` | `/admin/pet-categories/{categoryId}` | 删除分类 |
| `GET` | `/admin/adoption-applications` | 全部领养申请 |
| `PATCH` | `/admin/adoption-applications/{applicationId}` | 审核申请 |
| `GET` | `/admin/announcements` | 全部公告 |
| `POST` | `/admin/announcements` | 新增公告 |
| `PUT` | `/admin/announcements/{announcementId}` | 更新公告 |
| `PATCH` | `/admin/announcements/{announcementId}` | 修改公告状态 |
| `DELETE` | `/admin/announcements/{announcementId}` | 删除公告 |
| `GET` | `/admin/consultations` | 全部咨询 |
| `POST` | `/admin/consultations/{consultationId}/replies` | 管理员回复 |
| `PATCH` | `/admin/consultations/{consultationId}` | 修改咨询状态 |
| `GET` | `/admin/users` | 用户列表 |
| `PATCH` | `/admin/users/{userId}` | 启用或禁用用户 |

完整参数和响应字段见 [RESTful 接口文档](docs/宠物领养平台-RESTful接口文档.md)。

## 图片上传

```http
POST /api/v1/files/images
Content-Type: multipart/form-data
```

表单字段：

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `file` | 是 | 图片文件 |
| `purpose` | 否 | `AVATAR`、`PET`、`ANNOUNCEMENT`、`CONSULTATION`、`OTHER` |

限制：

- 单文件最大 5 MB。
- 支持 JPG、JPEG、PNG、WEBP。
- 同时校验扩展名、Content-Type 和文件头 Magic Number。
- 文件保存至配置的 `uploads/yyyy/MM` 目录。
- 上传记录写入 `file_record` 表。

## 数据库

`data.sql` 为 8 个核心业务表各提供 12 条演示数据：

| 表 | 初始数据量 |
| --- | ---: |
| `sys_user` | 12 |
| `pet_category` | 12 |
| `pet` | 12 |
| `pet_image` | 12 |
| `adoption_application` | 12 |
| `announcement` | 12 |
| `consultation` | 12 |
| `consultation_reply` | 12 |

`file_record` 在图片上传时动态写入，不作为静态演示数据预置。

主要数据表：

| 表 | 说明 |
| --- | --- |
| `sys_user` | 用户、角色、状态和 BCrypt 密码 |
| `pet_category` | 宠物分类 |
| `pet` | 宠物档案 |
| `pet_image` | 宠物详情图 |
| `adoption_application` | 领养申请及审核结果 |
| `announcement` | 平台公告 |
| `consultation` | 在线咨询 |
| `consultation_reply` | 咨询回复 |
| `file_record` | 上传文件记录 |

初始化文件：

- `src/main/resources/schema.sql`：建表、索引和约束。
- `src/main/resources/data.sql`：演示数据。
- `src/main/resources/reset-schema.sql`：显式删除 `pet_adoption` 数据库。
- `src/test/resources/schema-test.sql`：H2 测试建表脚本。

### 清库重建

先停止后端服务，然后执行：

```powershell
.\scripts\reset-database.ps1
```

脚本会：

1. 要求输入 MySQL 用户名和密码。
2. 要求输入 `RESET` 确认破坏性操作。
3. 删除并重建 `pet_adoption` 数据库。
4. 依次导入 `schema.sql` 和 `data.sql`。
5. 输出各核心表的数据量。

MySQL 客户端路径可通过参数指定：

```powershell
.\scripts\reset-database.ps1 `
  -MysqlExe "D:\MySQL\MySQL Server 8.0\bin\mysql.exe"
```

自动化环境可同时设置 `SYMCATS_DB_USERNAME`、`MYSQL_PWD` 并使用 `-Force`。

## 运行测试

完整测试使用 H2 内存数据库，不依赖本地 MySQL：

```powershell
.\gradlew.bat test
```

仅运行接口集成测试：

```powershell
.\gradlew.bat test --tests "com.sympsel.symcats.MockApiRoutesTest"
```

清理构建产物：

```powershell
.\gradlew.bat clean
```

## 项目结构

```text
symcats/
|-- gradle/                         Gradle Wrapper
|-- scripts/
|   |-- common.ps1                  公共 PowerShell 函数
|   |-- start-backend.ps1           交互式启动后端
|   |-- reset-database.ps1          清库并重建数据库
|   |-- create-user.ps1             生成 BCrypt 用户插入 SQL
|   `-- export-source.ps1           导出纯源码压缩包
|-- src/
|   |-- main/
|   |   |-- kotlin/com/sympsel/symcats/
|   |   |   |-- common/             响应、异常、配置
|   |   |   |-- controller/         REST 控制器
|   |   |   |-- mapper/             MyBatis Mapper
|   |   |   |-- model/              实体、请求、响应、枚举
|   |   |   `-- service/            业务服务
|   |   `-- resources/
|   |       |-- application.yml     主配置
|   |       |-- schema.sql          建表脚本
|   |       |-- data.sql            演示数据
|   |       `-- reset-schema.sql    数据库重置脚本
|   `-- test/                       H2 集成测试
|-- build.gradle.kts
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- LICENSE
`-- README.md
```

## 项目文档

| 文档 | 内容 |
| --- | --- |
| [RESTful 接口文档](docs/宠物领养平台-RESTful接口文档.md) | 完整接口、参数和响应结构 |
| [后端 Mock API 指南](docs/backend-mock-api-guide.md) | 联调说明 |
| [课程任务说明](docs/lesson-request.md) | 提交物和验收要求 |
| [数据库设计](docs/schema.sql) | 数据库结构副本 |
| [数据库 ER 图](docs/database-er-diagram.md) | 实体关系、基数与关键约束 |
| [移动端界面设计](docs/pet-adoption-mobile-ui.png) | UI 参考图 |

`docs/` 仅保存开发资料，不进入纯代码提交压缩包。

## 导出提交包

```powershell
.\scripts\export-source.ps1 `
  -OutputPath "..\组号-学号-姓名-App名称-code.zip"
```

覆盖已有目标文件：

```powershell
.\scripts\export-source.ps1 `
  -OutputPath "..\组号-学号-姓名-App名称-code.zip" `
  -Force
```

导出包只包含：

- Kotlin 源代码和测试代码。
- Gradle 配置与 Wrapper。
- `application.yml`、SQL 和必要资源。
- README、许可证和脚本。

导出包自动排除：

- `.git`、`.gradle`、`.idea`、`.kotlin`
- `build`、`dist`、`node_modules`
- `uploads`、日志和本地文件
- `local.properties`、`*.iml`
- `docs` 目录

## 常见问题

### 无法连接 MySQL

检查：

1. MySQL 服务是否启动。
2. `SYMCATS_DB_URL` 的主机、端口和数据库名是否正确。
3. 用户名和密码是否具有建库、建表和数据读写权限。
4. 数据库字符集是否支持 UTF-8。

### 启动提示找不到 JDK 25

设置 `JAVA_HOME` 或 `SYMCATS_JAVA_HOME`，或通过脚本参数指定：

```powershell
.\scripts\start-backend.ps1 -JdkHome "D:\path\to\jdk-25"
```

### 8080 端口已被占用

停止占用端口的进程，或通过 Gradle 参数指定其他端口：

```powershell
.\gradlew.bat bootRun --args="--server.port=8081"
```

### 接口返回 401 或 403

- 检查是否携带 `Authorization` 请求头。
- 检查 Token 是否过期。默认有效期为 7200 秒。
- 检查账号是否处于 `ACTIVE` 状态。
- 管理员接口必须使用 `ADMIN` 角色的 JWT。

### 修改代码后接口仍返回旧结果

`bootRun` 不会自动替换已经运行的 Java 进程。停止旧服务并重新启动：

```powershell
.\scripts\start-backend.ps1
```

## 安全说明

- 生产环境必须修改全部演示账号和密码。
- 不要把数据库密码、JWT 密钥等敏感信息提交到 Git。
- 必须通过 `SYMCATS_JWT_SECRET` 配置至少 32 字节的随机签名密钥。
- JWT 当前无主动吊销能力，退出登录由客户端删除本地 Token 完成。
- 上传目录需要设置访问权限、容量限制和定期清理策略。
- 缺少验证手机号及邮箱合法性的检查，比如未使用验证码或邮件确认绑定。
- 建议在反向代理层配置 HTTPS、请求大小限制和访问日志。

## 许可证

本项目使用 [MIT License](LICENSE)。
