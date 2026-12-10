package com.sympsel.symcats.service

import com.baomidou.mybatisplus.core.toolkit.Wrappers
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.UserMapper
import com.sympsel.symcats.model.entity.UserEntity
import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus
import com.sympsel.symcats.model.request.LoginRequest
import com.sympsel.symcats.model.request.RegisterRequest
import com.sympsel.symcats.model.response.LoginResponse
import com.sympsel.symcats.model.response.LoginUser
import com.sympsel.symcats.model.response.RegisterResponse
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.time.LocalDateTime

/**
 * 认证领域服务，负责账号注册、凭据校验和登录会话信息生成。
 */
@Service
class AuthService(
    private val userMapper: UserMapper,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {
    /**
     * 校验注册信息与唯一性约束，使用 BCrypt 哈希密码后创建普通用户账号。
     *
     * @suppress 会覆盖被禁用的账号
     * @throws MockApiException 参数不合法或用户名、手机号、邮箱已存在时抛出。
     */
    fun register(request: RegisterRequest): RegisterResponse {
        validateRegisterRequest(request)

        // 1. 一次查出同名记录，区分冲突与可覆盖
        val sameName = userMapper.selectList(
            Wrappers.lambdaQuery<UserEntity>().eq(UserEntity::username, request.username)
        )
        if (sameName.any { it.status != UserStatus.DISABLED }) {
            throw MockApiException(HttpStatus.CONFLICT, 40901, "用户名已存在")
        }
        val disabled = sameName.firstOrNull { it.status == UserStatus.DISABLED }

        // 2. 唯一性校验：排除禁用账号，避免自冲突
        if (!request.phone.isNullOrBlank() && userMapper.selectCount(
                Wrappers.lambdaQuery<UserEntity>()
                    .eq(UserEntity::phone, request.phone.trim())
                    .ne(UserEntity::status, UserStatus.DISABLED)
            ) > 0
        ) throw MockApiException(HttpStatus.CONFLICT, 40901, "手机号已存在")

        if (!request.email.isNullOrBlank() && userMapper.selectCount(
                Wrappers.lambdaQuery<UserEntity>()
                    .eq(UserEntity::email, request.email.trim().lowercase())
                    .ne(UserEntity::status, UserStatus.DISABLED)
            ) > 0
        ) throw MockApiException(HttpStatus.CONFLICT, 40901, "邮箱已存在")

        val now = LocalDateTime.now()

        // 3. 覆盖或新建
        val entity = disabled?.apply {
            passwordHash = passwordEncoder.encode(request.password)
            nickname = request.nickname.trim()
            phone = request.phone?.trim()?.takeIf(String::isNotEmpty)
            email = request.email?.trim()?.lowercase()?.takeIf(String::isNotEmpty)
            gender = Gender.UNKNOWN
            role = UserRole.USER
            status = UserStatus.ACTIVE
            avatarUrl = null
            lastLoginAt = null
            createdAt = now
            updatedAt = now
        } ?: UserEntity(
            username = request.username,
            passwordHash = passwordEncoder.encode(request.password),
            nickname = request.nickname.trim(),
            phone = request.phone?.trim()?.takeIf(String::isNotEmpty),
            email = request.email?.trim()?.lowercase()?.takeIf(String::isNotEmpty),
            gender = Gender.UNKNOWN,
            role = UserRole.USER,
            status = UserStatus.ACTIVE,
            createdAt = now,
            updatedAt = now
        )

        if (disabled != null) userMapper.updateById(entity) else userMapper.insert(entity)

        val saved = userMapper.selectById(entity.id)
            ?: throw IllegalStateException("用户保存后无法读取")

        return RegisterResponse(
            id = saved.id.toString(),
            username = saved.username.orEmpty(),
            nickname = saved.nickname.orEmpty(),
            role = saved.role ?: UserRole.USER,
            status = saved.status ?: UserStatus.ACTIVE,
            createdAt = saved.createdAt.toApiTime().orEmpty()
        )
    }

    /**
     * 按用户名、手机号或邮箱定位账号，并使用 BCrypt 校验原始密码。
     *
     * 登录成功后更新最后登录时间，并返回客户端需要的用户摘要和 Token 信息。
     *
     * @throws MockApiException 凭据错误时返回 401，账号被禁用时返回 403。
     */
    fun login(request: LoginRequest): LoginResponse {
        val account = userMapper.findByAccount(request.account.trim())
            ?: throw MockApiException(HttpStatus.UNAUTHORIZED, 40101, "账号或密码错误")

        val passwordMatches = account.passwordHash
            ?.let { passwordEncoder.matches(request.password, it) }
            ?: false
        if (!passwordMatches) {
            throw MockApiException(HttpStatus.UNAUTHORIZED, 40101, "账号或密码错误")
        }
        if (account.status == UserStatus.DISABLED) {
            throw MockApiException(HttpStatus.FORBIDDEN, 40301, "用户已被禁用")
        }

        val now = LocalDateTime.now()
        account.lastLoginAt = now
        account.updatedAt = now
        userMapper.updateById(account)

        val role = account.role ?: UserRole.USER
        val accessToken = jwtService.createAccessToken(account)
        return LoginResponse(
            tokenType = "Bearer",
            accessToken = accessToken,
            expiresIn = jwtService.expirationSeconds,
            user = LoginUser(
                id = account.id.toString(),
                username = account.username.orEmpty(),
                nickname = account.nickname.orEmpty(),
                avatarUrl = account.avatarUrl,
                role = role
            )
        )
    }

    /**
     * 登出接口的占位实现。
     *
     * JWT 为无状态令牌，客户端清除本地会话即可完成登出。
     */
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
