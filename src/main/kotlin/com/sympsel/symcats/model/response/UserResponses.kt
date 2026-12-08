package com.sympsel.symcats.model.response

data class UserResponse(
    val id: String,
    val username: String,
    val nickname: String,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val gender: String = "UNKNOWN",
    val bio: String? = null,
    val role: String = "USER",
    val status: String = "ACTIVE",
    val lastLoginAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)

data class UserOverview(
    val pendingApplicationCount: Long,
    val approvedApplicationCount: Long,
    val replyCount: Long,
    val openConsultationCount: Long
)

data class UserBrief(
    val id: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: String? = null
)
