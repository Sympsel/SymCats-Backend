# 后端 Mock API 联调说明

## 当前范围

- 已按 `宠物领养平台-RESTful接口文档.md` 实现 `/api/v1` 下全部 Controller 路由。
- 当前没有数据库、MyBatis-Plus、JWT 校验和 Service 层，数据保存在进程内存中。
- 重启 Spring Boot 后，所有新增、修改、审核和删除操作都会恢复为初始 mock 数据。
- 文件上传会真实保存到后端工作目录的 `uploads/yyyy/MM`，并通过 `/uploads/**` 提供访问。

## 启动方式

```powershell
.\gradlew.bat bootRun
```

Android 模拟器使用：

```text
http://10.0.2.2:8080/api/v1/
```

宿主机或浏览器使用：

```text
http://localhost:8080/api/v1/
```

Gradle wrapper 与前端一致，使用 Gradle 9.5.1；Java toolchain 为 25。

## 测试账号

| 角色 | 账号 | 密码 | 用户 ID |
| --- | --- | --- | --- |
| 普通用户 | `petlover` | `Pet@123456` | `1839200012345678901` |
| 管理员 | `admin` | `Admin@123456` | `1839200012345678999` |

普通用户也可以使用手机号 `13800138000` 或邮箱 `petlover@example.com` 登录。

## 联调约定

- 登录接口会返回 `mock-jwt.*` 形式的 Bearer Token，供前端完整走通会话保存流程。
- 当前 Controller mock 阶段不强制校验 Token，便于先独立调试页面和数据结构。
- 所有 JSON 接口使用统一 `code`、`message`、`data`、`timestamp`、`traceId` 响应结构。
- 删除和取消成功返回 HTTP `204`，没有响应体。
- 所有业务 ID 均为字符串，时间为 `yyyy-MM-dd HH:mm:ss`，时区为 `Asia/Shanghai`。

## 已准备的数据

- 5 个用户，包含正常用户、管理员和一个禁用用户。
- 4 个宠物分类，包含一个停用分类。
- 6 个宠物，覆盖 `DRAFT`、`AVAILABLE`、`ADOPTED`。
- 5 条领养申请，覆盖 `PENDING`、`APPROVED`、`CANCELLED`。
- 4 条公告，覆盖 `DRAFT`、`PUBLISHED`。
- 4 条咨询，覆盖公开、私密、待回复、已回复和关闭状态。

## 验证

```powershell
.\gradlew.bat test
```

接口集成测试会覆盖登录、注册、分页、分类/宠物 CRUD、领养申请与审核、公告发布、咨询回复、文件上传和管理端概览。
