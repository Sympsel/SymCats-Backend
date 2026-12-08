package com.sympsel.symcats.model.response

data class RegisterResponse(
    val id: String,
    val username: String,
    val nickname: String,
    val role: String,
    val status: String,
    val createdAt: String
)

data class LoginUser(
    val id: String,
    val username: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: String
)

data class LoginResponse(
    val tokenType: String,
    val accessToken: String,
    val expiresIn: Long,
    val user: LoginUser
)
