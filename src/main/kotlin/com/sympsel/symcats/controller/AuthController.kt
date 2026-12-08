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
 * 用户认证控制器
 *
 * @author Sympsel
 * @since 2026/12/08
 */
@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authService: AuthService
) {
    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<ApiResponse<RegisterResponse>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(authService.register(request), "注册成功"))

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ApiResponse<LoginResponse> =
        ApiResponse.success(authService.login(request), "登录成功")

    @PostMapping("/logout")
    fun logout(): ApiResponse<Any?> {
        authService.logout()
        return ApiResponse.message("退出成功")
    }
}
