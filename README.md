# SymCats Backend

SymCats 宠物领养平台的后端服务，提供用户认证、宠物分类、宠物管理、领养申请、公告、在线咨询和文件上传等 REST API。

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 语言与运行时 | Kotlin 2.4、JDK 25 |
| Web 框架 | Spring Boot 4.2 |
| 数据访问 | MyBatis-Plus 3.5 |
| 数据库 | MySQL 8 |
| 密码安全 | BCrypt |
| 构建工具 | Gradle 9 |
| 测试 | JUnit 5、Spring Boot Test、H2 |

## 环境要求

- JDK 25
- MySQL 8
- PowerShell 7（推荐使用项目启动脚本）

## 快速开始

推荐通过脚本启动。脚本会自动查找 JDK 25，并在环境变量未设置时交互式读取数据库用户名和密码：

```powershell
.\scripts\start-backend.ps1
```

也可以预先设置连接信息，以非交互方式启动：

```powershell
$env:SYMCATS_DB_URL = "jdbc:mysql://localhost:3306/pet_adoption"
$env:SYMCATS_DB_USERNAME = "your_mysql_user"
$env:SYMCATS_DB_PASSWORD = "your_mysql_password"
.\scripts\start-backend.ps1
```

直接使用 Gradle 启动：

```powershell
.\gradlew.bat bootRun
```

应用默认监听 `http://localhost:8080`，API 前缀为 `/api/v1`。

## 配置项

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `SYMCATS_DB_URL` | `jdbc:mysql://localhost:3306/pet_adoption...` | MySQL JDBC 地址 |
| `SYMCATS_DB_USERNAME` | 空 | 数据库用户名，启动脚本会优先使用该变量 |
| `SYMCATS_DB_PASSWORD` | 空 | 数据库密码 |
| `SYMCATS_DB_INIT_MODE` | `always` | Spring SQL 初始化模式 |
| `SYMCATS_JAVA_HOME` | 自动查找 | 启动脚本优先使用的 JDK 25 路径 |

数据库初始化脚本位于：

- `src/main/resources/schema.sql`
- `src/main/resources/data.sql`

## 测试

完整测试使用 H2 内存数据库，不依赖本地 MySQL：

```powershell
.\gradlew.bat test
```

## 项目结构

```text
symcats/
|-- gradle/                  Gradle Wrapper
|-- scripts/
|   |-- start-backend.ps1    交互式启动后端
|   `-- export-source.ps1    导出纯源码压缩包
|-- src/
|   |-- main/
|   |   |-- kotlin/          控制器、服务、Mapper、实体与领域模型
|   |   `-- resources/       配置、建表脚本和演示数据
|   `-- test/                集成测试与 H2 测试配置
|-- build.gradle.kts
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- LICENSE
`-- README.md
```

`docs/` 仅保存开发说明和接口资料，不属于纯源码压缩包内容。

## 导出提交包

使用整理后的脚本生成纯代码压缩包：

```powershell
.\scripts\export-source.ps1 `
  -OutputPath "..\组号-学号-姓名-App名称-code.zip"
```

脚本只收录源码、配置、SQL、README、必要资源、Gradle Wrapper 和启动脚本，并自动排除：

- `.git`、`.gradle`、`.idea`、`.kotlin`
- `build`、`dist`、`node_modules`
- `uploads`、运行日志
- `local.properties`、`*.iml`
- `docs` 目录

如目标文件已存在，可增加 `-Force` 覆盖。

## 许可证

本项目使用 [MIT License](LICENSE)。
