package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.model.request.LoginRequest
import com.sympsel.symcats.model.request.RegisterRequest
import com.sympsel.symcats.model.response.LoginResponse
import com.sympsel.symcats.model.response.RegisterResponse
import com.sympsel.symcats.service.AuthService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 注册、登录和登出接口。
 */
@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authService: AuthService
) {
    /**
     * 注册普通用户账号，成功时返回 `201 Created`。
     */
    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<ApiResponse<RegisterResponse>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(authService.register(request), "注册成功"))

    /**
     * 校验账号与密码，并返回登录用户摘要和访问 Token。
     */
    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ApiResponse<LoginResponse> =
        ApiResponse.success(authService.login(request), "登录成功")

    /**
     * 完成登出响应；当前客户端负责清除本地无状态 Token。
     */
    @PostMapping("/logout")
    fun logout(): ApiResponse<Any?> {
        authService.logout()
        return ApiResponse.message("退出成功")
    }
}
