package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus
import com.sympsel.symcats.model.request.PasswordUpdateRequest
import com.sympsel.symcats.model.request.ProfileUpdateRequest
import com.sympsel.symcats.model.request.UserStatusUpdateRequest
import com.sympsel.symcats.model.response.UserOverview
import com.sympsel.symcats.model.response.UserResponse
import com.sympsel.symcats.service.UserService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 用户管理控制器
 *
 * @author Sympsel
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/api/v1")
class UserController(
    private val userService: UserService
) {
    @GetMapping("/users/me")
    fun getCurrentUser(): ApiResponse<UserResponse> =
        ApiResponse.success(userService.getCurrentUser())

    @PatchMapping("/users/me")
    fun updateCurrentUser(
        @RequestBody request: ProfileUpdateRequest
    ): ApiResponse<UserResponse> =
        ApiResponse.success(userService.updateCurrentUser(request))

    @PutMapping("/users/me/password")
    fun updatePassword(
        @RequestBody request: PasswordUpdateRequest
    ): ApiResponse<Any?> {
        userService.updatePassword(request)
        return ApiResponse.message("密码修改成功")
    }

    @GetMapping("/users/me/overview")
    fun getCurrentUserOverview(): ApiResponse<UserOverview> =
        ApiResponse.success(userService.getCurrentUserOverview())

    @GetMapping("/admin/users")
    fun listUsers(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(required = false) role: UserRole?,
        @RequestParam(required = false) status: UserStatus?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<UserResponse>> =
        ApiResponse.success(
            userService.listUsers(keyword, role, status, page, size, sortBy, sortOrder)
        )

    @PatchMapping("/admin/users/{userId}")
    fun updateUserStatus(
        @PathVariable userId: String,
        @RequestBody request: UserStatusUpdateRequest
    ): ApiResponse<UserResponse> =
        ApiResponse.success(userService.updateUserStatus(userId, request))
}
