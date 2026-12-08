-- ============================================================
-- 宠物领养平台 MySQL 建表脚本
-- 适用版本：MySQL 8.0+
-- 字符集：utf8mb4
-- 主键策略：由 MyBatis-Plus IdType.ASSIGN_ID 生成 BIGINT
-- 软删除字段：deleted，0 表示正常，1 表示已删除
-- 说明：本脚本只创建结构，不插入测试数据
-- ============================================================

SET NAMES utf8mb4;
SET time_zone = '+08:00';

CREATE DATABASE IF NOT EXISTS `pet_adoption`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `pet_adoption`;

-- ------------------------------------------------------------
-- 用户表
-- 用户名、手机号、邮箱通过“仅对未删除数据生效”的生成列保证唯一。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL COMMENT '用户主键，MyBatis-Plus ASSIGN_ID',
  `username` VARCHAR(20) NOT NULL COMMENT '登录用户名',
  `password_hash` VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
  `nickname` VARCHAR(30) NOT NULL COMMENT '昵称',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `avatar_url` VARCHAR(500) DEFAULT NULL COMMENT '头像地址',
  `gender` VARCHAR(16) NOT NULL DEFAULT 'UNKNOWN' COMMENT '性别枚举',
  `bio` VARCHAR(255) DEFAULT NULL COMMENT '个人简介',
  `role` VARCHAR(16) NOT NULL DEFAULT 'USER' COMMENT '角色：USER、ADMIN',
  `status` VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE、DISABLED',
  `status_remark` VARCHAR(255) DEFAULT NULL COMMENT '用户状态变更备注',
  `last_login_at` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  `active_username` VARCHAR(20)
    GENERATED ALWAYS AS (
      CASE WHEN `deleted` = 0 THEN `username` ELSE NULL END
    ) STORED COMMENT '未删除用户名的唯一性辅助列',
  `active_phone` VARCHAR(20)
    GENERATED ALWAYS AS (
      CASE WHEN `deleted` = 0 THEN `phone` ELSE NULL END
    ) STORED COMMENT '未删除手机号的唯一性辅助列',
  `active_email` VARCHAR(100)
    GENERATED ALWAYS AS (
      CASE WHEN `deleted` = 0 THEN `email` ELSE NULL END
    ) STORED COMMENT '未删除邮箱的唯一性辅助列',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_active_username` (`active_username`),
  UNIQUE KEY `uk_sys_user_active_phone` (`active_phone`),
  UNIQUE KEY `uk_sys_user_active_email` (`active_email`),
  KEY `idx_sys_user_role_status` (`role`, `status`),
  KEY `idx_sys_user_created_at` (`created_at`),
  CONSTRAINT `chk_sys_user_gender`
    CHECK (`gender` IN ('MALE', 'FEMALE', 'UNKNOWN')),
  CONSTRAINT `chk_sys_user_role`
    CHECK (`role` IN ('USER', 'ADMIN')),
  CONSTRAINT `chk_sys_user_status`
    CHECK (`status` IN ('ACTIVE', 'DISABLED')),
  CONSTRAINT `chk_sys_user_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '系统用户表';

-- ------------------------------------------------------------
-- 宠物分类表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `pet_category` (
  `id` BIGINT NOT NULL COMMENT '分类主键',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '分类说明',
  `icon_url` VARCHAR(500) DEFAULT NULL COMMENT '分类图标地址',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  `enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0 否，1 是',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  `active_name` VARCHAR(50)
    GENERATED ALWAYS AS (
      CASE WHEN `deleted` = 0 THEN `name` ELSE NULL END
    ) STORED COMMENT '未删除分类名称的唯一性辅助列',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pet_category_active_name` (`active_name`),
  KEY `idx_pet_category_enabled_sort` (`enabled`, `sort_order`),
  KEY `idx_pet_category_created_at` (`created_at`),
  CONSTRAINT `chk_pet_category_enabled`
    CHECK (`enabled` IN (0, 1)),
  CONSTRAINT `chk_pet_category_sort_order`
    CHECK (`sort_order` >= 0),
  CONSTRAINT `chk_pet_category_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '宠物分类表';

-- ------------------------------------------------------------
-- 宠物表
-- version 用于管理员并发编辑时的乐观锁。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `pet` (
  `id` BIGINT NOT NULL COMMENT '宠物主键',
  `category_id` BIGINT NOT NULL COMMENT '分类主键',
  `name` VARCHAR(50) NOT NULL COMMENT '宠物名称',
  `breed` VARCHAR(50) DEFAULT NULL COMMENT '品种',
  `gender` VARCHAR(16) NOT NULL DEFAULT 'UNKNOWN' COMMENT '性别枚举',
  `age_months` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '月龄',
  `weight_kg` DECIMAL(5, 2) DEFAULT NULL COMMENT '体重，千克',
  `color` VARCHAR(30) DEFAULT NULL COMMENT '毛色',
  `health_status` VARCHAR(24) NOT NULL DEFAULT 'HEALTHY' COMMENT '健康状态',
  `vaccinated` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已接种疫苗',
  `sterilized` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已绝育',
  `description` TEXT NULL COMMENT '宠物介绍',
  `adoption_requirements` TEXT NULL COMMENT '领养要求',
  `cover_url` VARCHAR(500) DEFAULT NULL COMMENT '封面图片地址',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '发布状态：DRAFT、AVAILABLE、ADOPTED、OFFLINE',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  PRIMARY KEY (`id`),
  KEY `idx_pet_category_status` (`category_id`, `status`, `deleted`),
  KEY `idx_pet_status_created` (`status`, `created_at`),
  KEY `idx_pet_name` (`name`),
  KEY `idx_pet_deleted` (`deleted`),
  CONSTRAINT `fk_pet_category`
    FOREIGN KEY (`category_id`) REFERENCES `pet_category` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `chk_pet_gender`
    CHECK (`gender` IN ('MALE', 'FEMALE', 'UNKNOWN')),
  CONSTRAINT `chk_pet_health_status`
    CHECK (`health_status` IN ('HEALTHY', 'OBSERVATION', 'TREATMENT')),
  CONSTRAINT `chk_pet_status`
    CHECK (`status` IN ('DRAFT', 'AVAILABLE', 'ADOPTED', 'OFFLINE')),
  CONSTRAINT `chk_pet_vaccinated`
    CHECK (`vaccinated` IN (0, 1)),
  CONSTRAINT `chk_pet_sterilized`
    CHECK (`sterilized` IN (0, 1)),
  CONSTRAINT `chk_pet_weight`
    CHECK (`weight_kg` IS NULL OR `weight_kg` > 0),
  CONSTRAINT `chk_pet_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '宠物信息表';

-- ------------------------------------------------------------
-- 宠物图片表
-- 采用逻辑删除；物理删除宠物时由外键级联清理图片记录。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `pet_image` (
  `id` BIGINT NOT NULL COMMENT '图片主键',
  `pet_id` BIGINT NOT NULL COMMENT '宠物主键',
  `image_url` VARCHAR(500) NOT NULL COMMENT '图片地址',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '图片排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  PRIMARY KEY (`id`),
  KEY `idx_pet_image_pet_sort` (`pet_id`, `sort_order`),
  CONSTRAINT `fk_pet_image_pet`
    FOREIGN KEY (`pet_id`) REFERENCES `pet` (`id`)
    ON UPDATE RESTRICT ON DELETE CASCADE,
  CONSTRAINT `chk_pet_image_sort_order`
    CHECK (`sort_order` >= 0),
  CONSTRAINT `chk_pet_image_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '宠物图片表';

-- ------------------------------------------------------------
-- 领养申请表
-- pending_pet_id + pending_applicant_id 是生成列上的唯一索引：
-- 同一用户对同一宠物最多只能有一条 PENDING 申请。
-- 其他状态以及已删除记录不会参与该唯一约束。
-- approved_pet_id 保证同一宠物最多只有一条 APPROVED 申请。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `adoption_application` (
  `id` BIGINT NOT NULL COMMENT '申请主键',
  `pet_id` BIGINT NOT NULL COMMENT '宠物主键',
  `applicant_id` BIGINT NOT NULL COMMENT '申请人用户主键',
  `contact_phone` VARCHAR(20) NOT NULL COMMENT '申请联系方式',
  `occupation` VARCHAR(50) DEFAULT NULL COMMENT '职业',
  `housing_type` VARCHAR(16) NOT NULL COMMENT '住房类型：OWNED、RENTED、OTHER',
  `family_agreed` TINYINT NOT NULL DEFAULT 0 COMMENT '全家是否同意',
  `has_pet_experience` TINYINT NOT NULL DEFAULT 0 COMMENT '是否有养宠经验',
  `current_pet_description` VARCHAR(500) DEFAULT NULL COMMENT '现有宠物情况',
  `daily_care_plan` TEXT NOT NULL COMMENT '日常照护计划',
  `emergency_plan` TEXT NOT NULL COMMENT '紧急情况预案',
  `accept_home_visit` TINYINT NOT NULL DEFAULT 0 COMMENT '是否接受家访',
  `accept_follow_up` TINYINT NOT NULL DEFAULT 0 COMMENT '是否接受回访',
  `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '申请状态',
  `review_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `reviewer_id` BIGINT DEFAULT NULL COMMENT '审核人用户主键',
  `reviewed_at` DATETIME DEFAULT NULL COMMENT '审核时间',
  `version` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  `pending_pet_id` BIGINT
    GENERATED ALWAYS AS (
      CASE WHEN `status` = 'PENDING' AND `deleted` = 0
        THEN `pet_id`
        ELSE NULL
      END
    ) STORED COMMENT '待审核申请的宠物唯一性辅助列',
  `pending_applicant_id` BIGINT
    GENERATED ALWAYS AS (
      CASE WHEN `status` = 'PENDING' AND `deleted` = 0
        THEN `applicant_id`
        ELSE NULL
      END
    ) STORED COMMENT '待审核申请的用户唯一性辅助列',
  `approved_pet_id` BIGINT
    GENERATED ALWAYS AS (
      CASE WHEN `status` = 'APPROVED' AND `deleted` = 0
        THEN `pet_id`
        ELSE NULL
      END
    ) STORED COMMENT '已通过申请的宠物唯一性辅助列',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_adoption_pending_user_pet`
    (`pending_pet_id`, `pending_applicant_id`),
  UNIQUE KEY `uk_adoption_approved_pet`
    (`approved_pet_id`),
  KEY `idx_adoption_pet_status` (`pet_id`, `status`),
  KEY `idx_adoption_applicant_status` (`applicant_id`, `status`, `created_at`),
  KEY `idx_adoption_reviewer_time` (`reviewer_id`, `reviewed_at`),
  KEY `idx_adoption_status_created` (`status`, `created_at`),
  CONSTRAINT `fk_adoption_pet`
    FOREIGN KEY (`pet_id`) REFERENCES `pet` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_adoption_applicant`
    FOREIGN KEY (`applicant_id`) REFERENCES `sys_user` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_adoption_reviewer`
    FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `chk_adoption_housing_type`
    CHECK (`housing_type` IN ('OWNED', 'RENTED', 'OTHER')),
  CONSTRAINT `chk_adoption_status`
    CHECK (`status` IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED', 'EXPIRED')),
  CONSTRAINT `chk_adoption_family_agreed`
    CHECK (`family_agreed` IN (0, 1)),
  CONSTRAINT `chk_adoption_has_experience`
    CHECK (`has_pet_experience` IN (0, 1)),
  CONSTRAINT `chk_adoption_home_visit`
    CHECK (`accept_home_visit` IN (0, 1)),
  CONSTRAINT `chk_adoption_follow_up`
    CHECK (`accept_follow_up` IN (0, 1)),
  CONSTRAINT `chk_adoption_reject_remark`
    CHECK (
      `status` <> 'REJECTED'
      OR (`review_remark` IS NOT NULL AND CHAR_LENGTH(TRIM(`review_remark`)) > 0)
    ),
  CONSTRAINT `chk_adoption_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '领养申请表';

-- ------------------------------------------------------------
-- 公告表
-- published_at 只在发布状态有意义，是否可公开访问由业务逻辑校验。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `announcement` (
  `id` BIGINT NOT NULL COMMENT '公告主键',
  `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
  `summary` VARCHAR(255) DEFAULT NULL COMMENT '公告摘要',
  `content` LONGTEXT NOT NULL COMMENT '公告正文，保存前需进行 HTML 白名单过滤',
  `cover_url` VARCHAR(500) DEFAULT NULL COMMENT '封面图片地址',
  `pinned` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '公告状态',
  `published_at` DATETIME DEFAULT NULL COMMENT '首次发布时间',
  `created_by` BIGINT NOT NULL COMMENT '创建人用户主键',
  `updated_by` BIGINT DEFAULT NULL COMMENT '最后修改人用户主键',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  PRIMARY KEY (`id`),
  KEY `idx_announcement_status_published` (`status`, `published_at`),
  KEY `idx_announcement_pinned_created` (`pinned`, `created_at`),
  KEY `idx_announcement_created_by` (`created_by`),
  CONSTRAINT `fk_announcement_creator`
    FOREIGN KEY (`created_by`) REFERENCES `sys_user` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_announcement_updater`
    FOREIGN KEY (`updated_by`) REFERENCES `sys_user` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `chk_announcement_status`
    CHECK (`status` IN ('DRAFT', 'PUBLISHED', 'OFFLINE')),
  CONSTRAINT `chk_announcement_pinned`
    CHECK (`pinned` IN (0, 1)),
  CONSTRAINT `chk_announcement_published_at`
    CHECK (`status` <> 'PUBLISHED' OR `published_at` IS NOT NULL),
  CONSTRAINT `chk_announcement_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '公告表';

-- ------------------------------------------------------------
-- 留言咨询主题表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `consultation` (
  `id` BIGINT NOT NULL COMMENT '咨询主键',
  `user_id` BIGINT NOT NULL COMMENT '发起咨询的用户主键',
  `category` VARCHAR(24) NOT NULL COMMENT '咨询分类',
  `subject` VARCHAR(100) NOT NULL COMMENT '咨询标题',
  `content` TEXT NOT NULL COMMENT '咨询内容',
  `visibility` VARCHAR(16) NOT NULL DEFAULT 'PUBLIC' COMMENT '可见性：PUBLIC、PRIVATE',
  `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '咨询状态',
  `last_reply_at` DATETIME DEFAULT NULL COMMENT '最后回复时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  PRIMARY KEY (`id`),
  KEY `idx_consultation_user_status` (`user_id`, `status`, `created_at`),
  KEY `idx_consultation_public` (`visibility`, `status`, `last_reply_at`),
  KEY `idx_consultation_status_created` (`status`, `created_at`),
  CONSTRAINT `fk_consultation_user`
    FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `chk_consultation_category`
    CHECK (`category` IN ('ADOPTION', 'PET_CARE', 'ACCOUNT', 'OTHER')),
  CONSTRAINT `chk_consultation_visibility`
    CHECK (`visibility` IN ('PUBLIC', 'PRIVATE')),
  CONSTRAINT `chk_consultation_status`
    CHECK (`status` IN ('PENDING', 'ANSWERED', 'CLOSED')),
  CONSTRAINT `chk_consultation_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '留言咨询主题表';

-- ------------------------------------------------------------
-- 咨询回复表
-- sender_role 作为回复时的角色快照保留，便于审计。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `consultation_reply` (
  `id` BIGINT NOT NULL COMMENT '回复主键',
  `consultation_id` BIGINT NOT NULL COMMENT '咨询主键',
  `sender_id` BIGINT NOT NULL COMMENT '发送人用户主键',
  `sender_role` VARCHAR(16) NOT NULL COMMENT '发送时角色：USER、ADMIN',
  `content` TEXT NOT NULL COMMENT '回复内容',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  PRIMARY KEY (`id`),
  KEY `idx_consultation_reply_topic` (`consultation_id`, `created_at`),
  KEY `idx_consultation_reply_sender` (`sender_id`, `created_at`),
  CONSTRAINT `fk_consultation_reply_topic`
    FOREIGN KEY (`consultation_id`) REFERENCES `consultation` (`id`)
    ON UPDATE RESTRICT ON DELETE CASCADE,
  CONSTRAINT `fk_consultation_reply_sender`
    FOREIGN KEY (`sender_id`) REFERENCES `sys_user` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `chk_consultation_reply_role`
    CHECK (`sender_role` IN ('USER', 'ADMIN')),
  CONSTRAINT `chk_consultation_reply_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '留言咨询回复表';

-- ------------------------------------------------------------
-- 文件上传记录表
-- uploader_id 在用户物理删除时置空，文件记录保留。
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `file_record` (
  `id` BIGINT NOT NULL COMMENT '文件记录主键',
  `uploader_id` BIGINT DEFAULT NULL COMMENT '上传人用户主键',
  `original_name` VARCHAR(255) NOT NULL COMMENT '客户端原始文件名',
  `stored_name` VARCHAR(100) NOT NULL COMMENT '服务端存储文件名',
  `url` VARCHAR(500) NOT NULL COMMENT '可访问 URL',
  `storage_path` VARCHAR(500) DEFAULT NULL COMMENT '服务端存储路径',
  `content_type` VARCHAR(100) NOT NULL COMMENT 'MIME 类型',
  `size_bytes` BIGINT UNSIGNED NOT NULL COMMENT '文件大小，字节',
  `purpose` VARCHAR(24) NOT NULL DEFAULT 'OTHER' COMMENT '文件用途',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 否，1 是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file_record_stored_name` (`stored_name`),
  KEY `idx_file_record_uploader` (`uploader_id`, `created_at`),
  KEY `idx_file_record_purpose_created` (`purpose`, `created_at`),
  CONSTRAINT `fk_file_record_uploader`
    FOREIGN KEY (`uploader_id`) REFERENCES `sys_user` (`id`)
    ON UPDATE RESTRICT ON DELETE SET NULL,
  CONSTRAINT `chk_file_record_size`
    CHECK (`size_bytes` > 0),
  CONSTRAINT `chk_file_record_deleted`
    CHECK (`deleted` IN (0, 1))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '文件上传记录表';

-- ============================================================
-- 外键与业务关系
-- pet.category_id -> pet_category.id
-- pet_image.pet_id -> pet.id
-- adoption_application.pet_id -> pet.id
-- adoption_application.applicant_id -> sys_user.id
-- adoption_application.reviewer_id -> sys_user.id
-- announcement.created_by / updated_by -> sys_user.id
-- consultation.user_id -> sys_user.id
-- consultation_reply.consultation_id -> consultation.id
-- consultation_reply.sender_id -> sys_user.id
-- file_record.uploader_id -> sys_user.id
-- ============================================================
