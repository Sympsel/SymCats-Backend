package com.sympsel.symcats.service

import com.sympsel.symcats.common.api.ApiTime
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.api.toPage
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.MockDataMapper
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
import org.springframework.stereotype.Service

@Service
class UserService(
    private val mapper: MockDataMapper
) {
    fun getCurrentUser(): UserResponse = mapper.currentUser().profile

    fun updateCurrentUser(request: ProfileUpdateRequest): UserResponse {
        validateProfileUpdate(request)

        synchronized(mapper) {
            val current = mapper.currentUser().profile
            val phone = request.phone?.trim()?.takeIf(String::isNotEmpty) ?: current.phone
            val email = request.email?.trim()?.lowercase()?.takeIf(String::isNotEmpty) ?: current.email

            if (phone != current.phone &&
                mapper.users.values.any { it.profile.id != current.id && it.profile.phone == phone }
            ) {
                throw MockApiException(HttpStatus.CONFLICT, 40901, "手机号已存在")
            }
            if (email != current.email &&
                mapper.users.values.any {
                    it.profile.id != current.id &&
                        it.profile.email.equals(email, ignoreCase = true)
                }
            ) {
                throw MockApiException(HttpStatus.CONFLICT, 40901, "邮箱已存在")
            }

            val updated = current.copy(
                nickname = request.nickname?.trim()?.takeIf(String::isNotEmpty) ?: current.nickname,
                phone = phone,
                email = email,
                avatarUrl = request.avatarUrl ?: current.avatarUrl,
                gender = request.gender ?: current.gender,
                bio = request.bio ?: current.bio,
                updatedAt = ApiTime.now()
            )
            mapper.currentUser().profile = updated
            return updated
        }
    }

    fun updatePassword(request: PasswordUpdateRequest) {
        if (!request.newPassword.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,32}$"))) {
            throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "newPassword 必须为 8-32 位且同时包含字母和数字"
            )
        }
        if (request.oldPassword == request.newPassword) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "新密码不能与旧密码相同")
        }

        synchronized(mapper) {
            val account = mapper.currentUser()
            if (account.password != request.oldPassword) {
                throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "旧密码不正确")
            }
            account.password = request.newPassword
            account.profile = account.profile.copy(updatedAt = ApiTime.now())
        }
    }

    fun getCurrentUserOverview(): UserOverview {
        val applications = mapper.adoptionApplications.values
            .filter { it.applicant.id == mapper.currentUserId }
        val consultations = mapper.consultations.values
            .filter { it.user.id == mapper.currentUserId }
        val replyCount = consultations.sumOf { consultation ->
            consultation.replies.count { it.sender.role == UserRole.ADMIN }
        }

        return UserOverview(
            pendingApplicationCount = applications
                .count { it.status == AdoptionApplicationStatus.PENDING }
                .toLong(),
            approvedApplicationCount = applications
                .count { it.status == AdoptionApplicationStatus.APPROVED }
                .toLong(),
            replyCount = replyCount.toLong(),
            openConsultationCount = consultations
                .count {
                    it.status == ConsultationStatus.PENDING ||
                        it.status == ConsultationStatus.ANSWERED
                }
                .toLong()
        )
    }

    fun listUsers(
        keyword: String?,
        role: UserRole?,
        status: UserStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<UserResponse> {
        val normalizedKeyword = keyword?.trim()?.lowercase()
        var records = mapper.users.values
            .map { it.profile }
            .filter {
                normalizedKeyword.isNullOrEmpty() ||
                    it.username.lowercase().contains(normalizedKeyword) ||
                    it.nickname.lowercase().contains(normalizedKeyword) ||
                    it.phone?.contains(normalizedKeyword) == true
            }
            .filter { role == null || it.role == role }
            .filter { status == null || it.status == status }

        records = when (sortBy) {
            "createdAt" -> compareBy<UserResponse> { it.createdAt }
            "updatedAt" -> compareBy { it.updatedAt }
            "username" -> compareBy { it.username }
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortBy 参数不受支持")
        }.let { comparator ->
            if (sortOrder.equals("asc", ignoreCase = true)) {
                records.sortedWith(comparator)
            } else if (sortOrder.equals("desc", ignoreCase = true)) {
                records.sortedWith(comparator.reversed())
            } else {
                throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortOrder 必须为 asc 或 desc")
            }
        }

        return records.toPage(page, size)
    }

    fun updateUserStatus(userId: String, request: UserStatusUpdateRequest): UserResponse {
        if (userId == mapper.adminUserId && request.status == UserStatus.DISABLED) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "管理员不能禁用自己")
        }

        synchronized(mapper) {
            val account = mapper.users[userId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "用户不存在")
            account.profile = account.profile.copy(
                status = request.status,
                updatedAt = ApiTime.now()
            )
            return account.profile
        }
    }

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
