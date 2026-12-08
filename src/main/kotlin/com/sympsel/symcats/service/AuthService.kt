package com.sympsel.symcats.service

import com.sympsel.symcats.common.api.ApiTime
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.MockDataMapper
import com.sympsel.symcats.mapper.MockUserAccount
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus
import com.sympsel.symcats.model.request.LoginRequest
import com.sympsel.symcats.model.request.RegisterRequest
import com.sympsel.symcats.model.response.LoginResponse
import com.sympsel.symcats.model.response.LoginUser
import com.sympsel.symcats.model.response.RegisterResponse
import com.sympsel.symcats.model.response.UserResponse
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val mapper: MockDataMapper
) {
    fun register(request: RegisterRequest): RegisterResponse {
        validateRegisterRequest(request)

        synchronized(mapper) {
            // Check if username, phone, or email already exists
            if (mapper.users.values.any { it.profile.username.equals(request.username, ignoreCase = true) }) {
                throw MockApiException(HttpStatus.CONFLICT, 40901, "用户名已存在")
            }
            if (!request.phone.isNullOrBlank() &&
                mapper.users.values.any { it.profile.phone == request.phone }
            ) {
                throw MockApiException(HttpStatus.CONFLICT, 40901, "手机号已存在")
            }
            if (!request.email.isNullOrBlank() &&
                mapper.users.values.any { it.profile.email.equals(request.email, ignoreCase = true) }
            ) {
                throw MockApiException(HttpStatus.CONFLICT, 40901, "邮箱已存在")
            }

            val now = ApiTime.now()
            val id = mapper.nextId()
            val profile = UserResponse(
                id = id,
                username = request.username,
                nickname = request.nickname,
                phone = request.phone?.trim()?.takeIf(String::isNotEmpty),
                email = request.email?.trim()?.lowercase()?.takeIf(String::isNotEmpty),
                role = UserRole.USER,
                status = UserStatus.ACTIVE,
                createdAt = now,
                updatedAt = now
            )
            mapper.users[id] = MockUserAccount(profile, request.password)

            return RegisterResponse(
                id = profile.id,
                username = profile.username,
                nickname = profile.nickname,
                role = profile.role,
                status = profile.status,
                createdAt = profile.createdAt
            )
        }
    }

    fun login(request: LoginRequest): LoginResponse {
        val account = mapper.findUserByAccount(request.account.trim())
            ?: throw MockApiException(HttpStatus.UNAUTHORIZED, 40101, "账号或密码错误")

        if (account.password != request.password) {
            throw MockApiException(HttpStatus.UNAUTHORIZED, 40101, "账号或密码错误")
        }
        if (account.profile.status == UserStatus.DISABLED) {
            throw MockApiException(HttpStatus.FORBIDDEN, 40301, "用户已被禁用")
        }

        synchronized(mapper) {
            val now = ApiTime.now()
            account.profile = account.profile.copy(
                lastLoginAt = now,
                updatedAt = now
            )
        }

        return LoginResponse(
            tokenType = "Bearer",
            accessToken = "mock-jwt.${account.profile.id}.${account.profile.role.name.lowercase()}",
            expiresIn = 7200,
            user = LoginUser(
                id = account.profile.id,
                username = account.profile.username,
                nickname = account.profile.nickname,
                avatarUrl = account.profile.avatarUrl,
                role = account.profile.role
            )
        )
    }

    fun logout() = Unit

    private fun validateRegisterRequest(request: RegisterRequest) {
        if (!request.username.matches(Regex("^[A-Za-z0-9_]{4,20}$"))) {
            throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "username 必须为 4-20 位字母、数字或下划线"
            )
        }
        if (!request.password.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,32}$"))) {
            throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "password 必须为 8-32 位且同时包含字母和数字"
            )
        }
        if (request.nickname.isBlank() || request.nickname.length > 30) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "nickname 长度必须为 1-30 位")
        }
        if (!request.phone.isNullOrBlank() && !request.phone.matches(Regex("^1[3-9]\\d{9}$"))) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "手机号格式不正确")
        }
        if (!request.email.isNullOrBlank() &&
            !request.email.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
        ) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "邮箱格式不正确")
        }
    }
}
