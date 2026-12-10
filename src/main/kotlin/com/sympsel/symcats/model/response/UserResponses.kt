package com.sympsel.symcats.model.response

import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus

/**
 * 用户完整资料响应，手机号和邮箱只在本人或管理场景返回。
 */
data class UserResponse(
    val id: String,
    val username: String,
    val nickname: String,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val gender: Gender = Gender.UNKNOWN,
    val bio: String? = null, // biography 个人简介、签名
    val role: UserRole = UserRole.USER,
    val status: UserStatus = UserStatus.ACTIVE,
    val lastLoginAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)

/**
 * “我的”页面使用的个人业务统计。
 */
data class UserOverview(
    val pendingApplicationCount: Long,
    val approvedApplicationCount: Long,
    val replyCount: Long,
    val openConsultationCount: Long
)

/**
 * 在申请、咨询等关联对象中展示的用户摘要。
 */
data class UserBrief(
    val id: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: UserRole? = null
)
