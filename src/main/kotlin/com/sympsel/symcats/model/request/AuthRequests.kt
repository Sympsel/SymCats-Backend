package com.sympsel.symcats.model.request

data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String,
    val phone: String? = null,
    val email: String? = null
)

data class LoginRequest(
    val account: String,
    val password: String
)
