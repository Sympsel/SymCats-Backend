package com.sympsel.symcats.model.response

import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus

/**
 * 用户信息响应
 */
data class UserResponse(
    val id: String,
    val username: String,
    val nickname: String,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val gender: Gender = Gender.UNKNOWN,
    val bio: String? = null,
    val role: UserRole = UserRole.USER,
    val status: UserStatus = UserStatus.ACTIVE,
    val lastLoginAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)

/**
 * 用户概览
 */
data class UserOverview(
    val pendingApplicationCount: Long,
    val approvedApplicationCount: Long,
    val replyCount: Long,
    val openConsultationCount: Long
)

/**
 * 用户简要信息
 */
data class UserBrief(
    val id: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: UserRole? = null
)
