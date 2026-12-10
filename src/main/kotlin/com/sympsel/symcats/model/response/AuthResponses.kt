package com.sympsel.symcats.model.response

import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus

/**
 * 注册成功后返回的安全用户摘要，不包含密码字段。
 */
data class RegisterResponse(
    val id: String,
    val username: String,
    val nickname: String,
    val role: UserRole,
    val status: UserStatus,
    val createdAt: String
)

/**
 * 登录态中缓存在客户端的最小用户信息。
 */
data class LoginUser(
    val id: String,
    val username: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val role: UserRole
)

/**
 * 登录成功响应，包含 Token 元数据和用户摘要。
 */
data class LoginResponse(
    val tokenType: String,
    val accessToken: String,
    val expiresIn: Long,
    val user: LoginUser
)
