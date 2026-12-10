package com.sympsel.symcats.service

import com.baomidou.mybatisplus.core.toolkit.Wrappers
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.AdoptionApplicationMapper
import com.sympsel.symcats.mapper.ConsultationMapper
import com.sympsel.symcats.mapper.ConsultationReplyMapper
import com.sympsel.symcats.mapper.UserMapper
import com.sympsel.symcats.model.entity.AdoptionApplicationEntity
import com.sympsel.symcats.model.entity.ConsultationEntity
import com.sympsel.symcats.model.entity.ConsultationReplyEntity
import com.sympsel.symcats.model.entity.UserEntity
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus
import com.sympsel.symcats.model.request.PasswordUpdateRequest
import com.sympsel.symcats.model.request.ProfileUpdateRequest
import com.sympsel.symcats.model.request.UserStatusUpdateRequest
import com.sympsel.symcats.model.response.UserOverview
import com.sympsel.symcats.model.response.UserResponse
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.time.LocalDateTime

/**
 * 用户资料与账号管理服务，覆盖当前用户、个人概览和管理员用户管理场景。
 */
@Service
class UserService(
    private val userMapper: UserMapper,
    private val applicationMapper: AdoptionApplicationMapper,
    private val consultationMapper: ConsultationMapper,
    private val replyMapper: ConsultationReplyMapper,
    private val passwordEncoder: PasswordEncoder
) {
    /**
     * 返回指定用户的完整资料，默认使用当前登录用户 ID。
     */
    fun getCurrentUser(
        userId: Long = DatabaseIds.CURRENT_USER_ID
    ): UserResponse =
        currentUserEntity(userId).toUserResponse()

    /**
     * 更新用户允许自行修改的资料字段，并校验手机号、邮箱的唯一性。
     *
     * @param request 只包含需要修改字段的资料请求。
     * @param userId 目标用户 ID，控制器会根据 Authorization 解析当前用户。
     * @return 更新后的用户资料。
     */
    fun updateCurrentUser(
        request: ProfileUpdateRequest,
        userId: Long = DatabaseIds.CURRENT_USER_ID
    ): UserResponse {
        validateProfileUpdate(request)
        val current = currentUserEntity(userId)
        val phone = request.phone?.trim()?.takeIf(String::isNotEmpty) ?: current.phone
        val email = request.email?.trim()?.lowercase()?.takeIf(String::isNotEmpty) ?: current.email

        if (phone != current.phone &&
            userMapper.selectCount(
                Wrappers.lambdaQuery<UserEntity>()
                    .ne(UserEntity::id, current.id)
                    .eq(UserEntity::phone, phone)
            ) > 0
        ) {
            throw MockApiException(HttpStatus.CONFLICT, 40901, "手机号已存在")
        }
        if (email != current.email &&
            userMapper.selectCount(
                Wrappers.lambdaQuery<UserEntity>()
                    .ne(UserEntity::id, current.id)
                    .eq(UserEntity::email, email)
            ) > 0
        ) {
            throw MockApiException(HttpStatus.CONFLICT, 40901, "邮箱已存在")
        }

        current.nickname =
            request.nickname?.trim()?.takeIf(String::isNotEmpty) ?: current.nickname
        current.phone = phone
        current.email = email
        current.avatarUrl = request.avatarUrl ?: current.avatarUrl
        current.gender = request.gender ?: current.gender
        current.bio = request.bio ?: current.bio
        current.updatedAt = LocalDateTime.now()
        userMapper.updateById(current)
        return current.toUserResponse()
    }

    /**
     * 校验旧密码后重新生成 BCrypt 哈希，并禁止将密码设置为当前密码。
     *
     * @throws MockApiException 新密码格式不合法、旧密码错误或新旧密码相同时抛出。
     */
    fun updatePassword(
        request: PasswordUpdateRequest,
        userId: Long = DatabaseIds.CURRENT_USER_ID
    ) {
        if (!request.newPassword.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,32}$"))) {
            throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "newPassword 必须为 8-32 位且同时包含字母和数字"
            )
        }
        val account = currentUserEntity(userId)
        val currentPasswordHash = account.passwordHash
        if (currentPasswordHash == null ||
            !passwordEncoder.matches(request.oldPassword, currentPasswordHash)
        ) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "旧密码不正确")
        }
        if (passwordEncoder.matches(request.newPassword, currentPasswordHash)) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "新密码不能与旧密码相同")
        }
        account.passwordHash = passwordEncoder.encode(request.newPassword)
        account.updatedAt = LocalDateTime.now()
        userMapper.updateById(account)
    }

    /**
     * 汇总指定用户的领养申请、平台回复和进行中咨询数量。
     */
    fun getCurrentUserOverview(
        userId: Long = DatabaseIds.CURRENT_USER_ID
    ): UserOverview {
        val pendingApplications = applicationMapper.selectCount(
            Wrappers.lambdaQuery<AdoptionApplicationEntity>()
                .eq(AdoptionApplicationEntity::applicantId, userId)
                .eq(
                    AdoptionApplicationEntity::status,
                    AdoptionApplicationStatus.PENDING
                )
        )
        val approvedApplications = applicationMapper.selectCount(
            Wrappers.lambdaQuery<AdoptionApplicationEntity>()
                .eq(AdoptionApplicationEntity::applicantId, userId)
                .eq(
                    AdoptionApplicationEntity::status,
                    AdoptionApplicationStatus.APPROVED
                )
        )
        val consultationIds = consultationMapper.selectList(
            Wrappers.lambdaQuery<ConsultationEntity>()
                .eq(ConsultationEntity::userId, userId)
        ).mapNotNull { it.id }
        val replyCount = if (consultationIds.isEmpty()) {
            0L
        } else {
            replyMapper.selectCount(
                Wrappers.lambdaQuery<ConsultationReplyEntity>()
                    .`in`(ConsultationReplyEntity::consultationId, consultationIds)
                    .eq(ConsultationReplyEntity::senderRole, UserRole.ADMIN)
            )
        }
        val openConsultations = consultationMapper.selectCount(
            Wrappers.lambdaQuery<ConsultationEntity>()
                .eq(ConsultationEntity::userId, userId)
                .`in`(
                    ConsultationEntity::status,
                    ConsultationStatus.PENDING,
                    ConsultationStatus.ANSWERED
                )
        )

        return UserOverview(
            pendingApplicationCount = pendingApplications,
            approvedApplicationCount = approvedApplications,
            replyCount = replyCount,
            openConsultationCount = openConsultations
        )
    }

    /**
     * 为管理员分页查询用户，支持关键字、角色、状态和指定字段排序。
     */
    fun listUsers(
        keyword: String?,
        role: UserRole?,
        status: UserStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<UserResponse> {
        val query = Wrappers.lambdaQuery<UserEntity>()
        val normalizedKeyword = keyword?.trim()
        if (!normalizedKeyword.isNullOrEmpty()) {
            query.and {
                it.like(UserEntity::username, normalizedKeyword)
                    .or()
                    .like(UserEntity::nickname, normalizedKeyword)
                    .or()
                    .like(UserEntity::phone, normalizedKeyword)
            }
        }
        role?.let { query.eq(UserEntity::role, it) }
        status?.let { query.eq(UserEntity::status, it) }

        val ascending = when (sortOrder.lowercase()) {
            "asc" -> true
            "desc" -> false
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortOrder 必须为 asc 或 desc"
            )
        }
        when (sortBy) {
            "createdAt" -> query.orderBy(true, ascending, UserEntity::createdAt)
            "updatedAt" -> query.orderBy(true, ascending, UserEntity::updatedAt)
            "username" -> query.orderBy(true, ascending, UserEntity::username)
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortBy 参数不受支持"
            )
        }

        val result = userMapper.selectPage(Page(page.toLong(), size.toLong()), query)
        return PageResponse(
            records = result.records.map(UserEntity::toUserResponse),
            page = page,
            size = size,
            total = result.total,
            pages = result.pages.toInt()
        )
    }

    /**
     * 修改指定用户状态。
     *
     * 管理员账号不能通过该入口禁用自身，避免管理端失去可用管理员。
     */
    fun updateUserStatus(userId: String, request: UserStatusUpdateRequest): UserResponse {
        val id = userId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "用户不存在")
        if (id == DatabaseIds.ADMIN_USER_ID && request.status == UserStatus.DISABLED) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "管理员不能禁用自己")
        }
        val account = userMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "用户不存在")
        account.status = request.status
        account.statusRemark = request.remark
        account.updatedAt = LocalDateTime.now()
        userMapper.updateById(account)
        return account.toUserResponse()
    }

    private fun currentUserEntity(userId: Long): UserEntity =
        userMapper.selectById(userId)
            ?: throw IllegalStateException("当前登录用户不存在")

    private fun validateProfileUpdate(request: ProfileUpdateRequest) {
        if (request.nickname != null && (request.nickname.isBlank() || request.nickname.length > 30)) {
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
        if (request.bio != null && request.bio.length > 255) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "bio 最多 255 个字符")
        }
    }
}
