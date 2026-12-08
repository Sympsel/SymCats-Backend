package com.sympsel.symcats.model.request

/**
 * 注册请求
 */
data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String,
    val phone: String? = null,
    val email: String? = null
)

/**
 * 登录请求
 */
data class LoginRequest(
    val account: String,
    val password: String
)
