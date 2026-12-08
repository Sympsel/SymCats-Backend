package com.sympsel.symcats.model.response

import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus

data class RegisterResponse(
    val id: String,
    val username: String,
    val nickname: String,
    val role: UserRole,
    val status: UserStatus,
    val createdAt: String
)

data class LoginUser(
    val id: String,
    val username: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: UserRole
)

data class LoginResponse(
    val tokenType: String,
    val accessToken: String,
    val expiresIn: Long,
    val user: LoginUser
)
