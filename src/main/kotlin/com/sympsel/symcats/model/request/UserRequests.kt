package com.sympsel.symcats.model.request

/**
 * 用户信息更新请求
 */
data class ProfileUpdateRequest(
    val nickname: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val gender: String? = null,
    val bio: String? = null
)

/**
 * 密码更新请求
 */
data class PasswordUpdateRequest(
    val oldPassword: String,
    val newPassword: String
)

/**
 * 用户状态更新请求
 */
data class UserStatusUpdateRequest(
    val status: String,
    val remark: String? = null
)
