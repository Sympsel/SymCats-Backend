package com.sympsel.symcats.model.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus
import java.time.LocalDateTime

/**
 * `sys_user` 表的持久化实体，保存账号、认证和公开资料字段。
 */
@TableName("sys_user")
data class UserEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var username: String? = null,
    var passwordHash: String? = null,
    var nickname: String? = null,
    var phone: String? = null,
    var email: String? = null,
    var avatarUrl: String? = null,
    var gender: Gender? = null,
    var bio: String? = null,
    var role: UserRole? = null,
    var status: UserStatus? = null,
    var statusRemark: String? = null,
    var lastLoginAt: LocalDateTime? = null,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)
