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
import com.sympsel.symcats.service.CurrentUserResolver
import com.sympsel.symcats.service.UserService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 当前用户资料、账号安全和管理员用户管理接口。
 */
@RestController
@RequestMapping("/api/v1")
class UserController(
    private val userService: UserService,
    private val currentUserResolver: CurrentUserResolver
) {
    /**
     * 根据 Authorization 中的 JWT 返回当前用户资料。
     */
    @GetMapping("/users/me")
    fun getCurrentUser(
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<UserResponse> =
        ApiResponse.success(
            userService.getCurrentUser(currentUserResolver.resolveUserId(authorization))
        )

    /**
     * 增量修改当前用户的昵称、联系方式、头像、性别和个人简介。
     */
    @PatchMapping("/users/me")
    fun updateCurrentUser(
        @RequestBody request: ProfileUpdateRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<UserResponse> =
        ApiResponse.success(
            userService.updateCurrentUser(
                request = request,
                userId = currentUserResolver.resolveUserId(authorization)
            )
        )

    /**
     * 校验旧密码后修改当前用户密码。
     */
    @PutMapping("/users/me/password")
    fun updatePassword(
        @RequestBody request: PasswordUpdateRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<Any?> {
        userService.updatePassword(
            request = request,
            userId = currentUserResolver.resolveUserId(authorization)
        )
        return ApiResponse.message("密码修改成功")
    }

    /**
     * 返回当前用户个人中心的申请和咨询汇总。
     */
    @GetMapping("/users/me/overview")
    fun getCurrentUserOverview(
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<UserOverview> =
        ApiResponse.success(
            userService.getCurrentUserOverview(
                currentUserResolver.resolveUserId(authorization)
            )
        )

    /**
     * 管理员分页查询用户，支持角色、状态和关键字筛选。
     */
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

    /**
     * 管理员启用或禁用指定用户。
     */
    @PatchMapping("/admin/users/{userId}")
    fun updateUserStatus(
        @PathVariable userId: String,
        @RequestBody request: UserStatusUpdateRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<UserResponse> =
        ApiResponse.success(
            userService.updateUserStatus(
                userId,
                request,
                currentUserResolver.resolveUserId(authorization)
            )
        )
}
