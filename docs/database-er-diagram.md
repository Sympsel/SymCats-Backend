# 宠物领养平台数据库 ER 图

> 依据 [`schema.sql`](./schema.sql) 绘制，适用于 MySQL 8.0+ 的 `pet_adoption` 数据库。图中保留主键、外键和核心业务字段；完整字段、索引与检查约束以建表脚本为准。

## 图例

| 符号 | 含义 |
| --- | --- |
| `||` | 恰好一个 |
| `o|` | 零个或一个 |
| `o{` | 零个或多个 |
| `PK` | 主键 |
| `FK` | 外键 |

例如 `A ||--o{ B` 表示：一个 `A` 可以关联零个或多个 `B`，每个 `B` 恰好属于一个 `A`。

## 全局 ER 图

```mermaid
erDiagram
    SYS_USER {
        BIGINT id PK "用户主键"
        VARCHAR username "登录用户名"
        VARCHAR role "USER 或 ADMIN"
        VARCHAR status "ACTIVE 或 DISABLED"
    }

    PET_CATEGORY {
        BIGINT id PK "分类主键"
        VARCHAR name "分类名称"
        BOOLEAN enabled "是否启用"
        INT sort_order "展示顺序"
    }

    PET {
        BIGINT id PK "宠物主键"
        BIGINT category_id FK "所属分类"
        VARCHAR name "宠物名称"
        VARCHAR status "DRAFT/AVAILABLE/ADOPTED/OFFLINE"
        INT version "乐观锁版本"
    }

    PET_IMAGE {
        BIGINT id PK "图片主键"
        BIGINT pet_id FK "所属宠物"
        VARCHAR image_url "图片地址"
        INT sort_order "展示顺序"
    }

    ADOPTION_APPLICATION {
        BIGINT id PK "申请主键"
        BIGINT pet_id FK "申请领养的宠物"
        BIGINT applicant_id FK "申请人"
        BIGINT reviewer_id FK "审核人，可为空"
        VARCHAR status "申请状态"
        DATETIME reviewed_at "审核时间"
        INT version "乐观锁版本"
    }

    ANNOUNCEMENT {
        BIGINT id PK "公告主键"
        BIGINT created_by FK "创建人"
        BIGINT updated_by FK "最后修改人，可为空"
        VARCHAR title "公告标题"
        VARCHAR status "DRAFT/PUBLISHED/OFFLINE"
        BOOLEAN pinned "是否置顶"
        DATETIME published_at "首次发布时间"
    }

    CONSULTATION {
        BIGINT id PK "咨询主键"
        BIGINT user_id FK "发起人"
        VARCHAR category "咨询分类"
        VARCHAR visibility "PUBLIC 或 PRIVATE"
        VARCHAR subject "咨询标题"
        VARCHAR status "PENDING/ANSWERED/CLOSED"
        DATETIME last_reply_at "最后回复时间"
    }

    CONSULTATION_REPLY {
        BIGINT id PK "回复主键"
        BIGINT consultation_id FK "所属咨询"
        BIGINT sender_id FK "发送人"
        VARCHAR sender_role "发送时角色快照"
        TEXT content "回复内容"
    }

    FILE_RECORD {
        BIGINT id PK "文件记录主键"
        BIGINT uploader_id FK "上传人，可为空"
        VARCHAR stored_name "服务端存储名"
        VARCHAR purpose "文件用途"
        BIGINT size_bytes "文件大小"
    }

    SYS_USER ||--o{ ADOPTION_APPLICATION : "提交申请（applicant_id）"
    SYS_USER o|--o{ ADOPTION_APPLICATION : "审核申请（reviewer_id）"
    PET ||--o{ ADOPTION_APPLICATION : "收到申请（pet_id）"
    PET_CATEGORY ||--o{ PET : "包含宠物（category_id）"
    PET ||--o{ PET_IMAGE : "拥有图片（pet_id）"
    SYS_USER ||--o{ ANNOUNCEMENT : "创建公告（created_by）"
    SYS_USER o|--o{ ANNOUNCEMENT : "最后修改公告（updated_by）"
    SYS_USER ||--o{ CONSULTATION : "发起咨询（user_id）"
    CONSULTATION ||--o{ CONSULTATION_REPLY : "包含回复（consultation_id）"
    SYS_USER ||--o{ CONSULTATION_REPLY : "发送回复（sender_id）"
    SYS_USER o|--o{ FILE_RECORD : "上传文件（uploader_id）"
```

## 关系说明

| 父实体 | 子实体 | 外键 | 基数与业务含义 | 删除行为 |
| --- | --- | --- | --- | --- |
| `sys_user` | `adoption_application` | `applicant_id` | 一个用户可提交多份申请；每份申请必须有一个申请人 | `RESTRICT` |
| `sys_user` | `adoption_application` | `reviewer_id` | 一个审核人可审核多份申请；每份申请在审核前可为空 | `RESTRICT` |
| `pet` | `adoption_application` | `pet_id` | 一只宠物可拥有多份历史申请；每份申请必须指向一只宠物 | `RESTRICT` |
| `pet_category` | `pet` | `category_id` | 一个分类可包含多只宠物；每只宠物必须属于一个分类 | `RESTRICT` |
| `pet` | `pet_image` | `pet_id` | 一只宠物可拥有多张图片 | `CASCADE` |
| `sys_user` | `announcement` | `created_by` | 一个用户可创建多条公告；每条公告必须有创建人 | `RESTRICT` |
| `sys_user` | `announcement` | `updated_by` | 一个用户可修改多条公告；公告最后修改人可为空 | `RESTRICT` |
| `sys_user` | `consultation` | `user_id` | 一个用户可发起多个咨询主题 | `RESTRICT` |
| `consultation` | `consultation_reply` | `consultation_id` | 一个咨询主题可包含多条回复 | `CASCADE` |
| `sys_user` | `consultation_reply` | `sender_id` | 一个用户可发送多条回复；每条回复必须有发送人 | `RESTRICT` |
| `sys_user` | `file_record` | `uploader_id` | 一个用户可上传多个文件；上传人可因用户物理删除而置空 | `SET NULL` |

`adoption_application`、`announcement` 等表与 `sys_user` 存在多条连线，是因为同一张表承担了不同的业务角色，并不表示存在多张用户表。

## 表职责

| 表 | 核心职责 |
| --- | --- |
| `sys_user` | 保存账号、认证信息、公开资料、角色和启用状态 |
| `pet_category` | 维护宠物分类及其展示顺序 |
| `pet` | 保存待领养宠物的资料、健康信息和发布状态 |
| `pet_image` | 保存宠物详情图与图片顺序 |
| `adoption_application` | 记录领养申请材料、审核结果和审核人 |
| `announcement` | 保存后台公告及发布状态 |
| `consultation` | 保存用户咨询主题、可见性和处理状态 |
| `consultation_reply` | 保存咨询主题下用户或管理员的回复 |
| `file_record` | 保存上传文件的元数据、用途和存储位置 |

## 关键约束原理

### 逻辑删除与唯一性

所有业务表都包含 `deleted` 字段，`0` 表示正常，`1` 表示已删除。逻辑删除不会真正移除数据，因此不能直接依赖普通唯一索引保证“仅未删除记录唯一”。

`sys_user` 使用 `active_username`、`active_phone`、`active_email` 生成列；`pet_category` 使用 `active_name` 生成列。未删除记录会复制业务值参与唯一索引，已删除记录对应生成列的值为 `NULL`，从而允许重复的历史值。

### 领养申请的并发约束

`adoption_application` 通过生成列表达条件唯一性：

- `pending_pet_id + pending_applicant_id` 唯一：同一用户不能对同一宠物同时存在两条 `PENDING` 申请。
- `approved_pet_id` 唯一：同一宠物最多只能有一条 `APPROVED` 申请。

这些生成列只服务于数据库约束，不是新的实体，也不形成额外的 ER 关系。

### 外键之外的业务规则

外键只能证明“引用的用户存在”，不能证明该用户具有 `ADMIN` 角色。`reviewer_id`、`created_by`、`updated_by` 等字段是否必须由管理员操作，仍需在 Service 层结合 `sys_user.role` 校验。

`pet.status` 与 `adoption_application.status` 也不能仅靠外键保持一致。审核通过时需要在同一事务中更新申请状态和宠物状态，避免出现“申请已通过但宠物仍可领养”或反向不一致。
