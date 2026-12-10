package com.sympsel.symcats.service

import com.sympsel.symcats.model.entity.AdoptionApplicationEntity
import com.sympsel.symcats.model.entity.PetCategoryEntity
import com.sympsel.symcats.model.entity.PetEntity
import com.sympsel.symcats.model.entity.UserEntity
import com.sympsel.symcats.model.response.PetCategory
import com.sympsel.symcats.model.response.PetCategoryBrief
import com.sympsel.symcats.model.response.UserBrief
import com.sympsel.symcats.model.response.UserResponse
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * 演示数据使用的固定用户 ID。
 */
internal object DatabaseIds {
    const val CURRENT_USER_ID = 1839200012345678901L
    const val ADMIN_USER_ID = 1839200012345678999L
}

private val apiDateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

internal fun LocalDateTime?.toApiTime(): String? =
    this?.format(apiDateTimeFormatter)

/**
 * 解析 API 时间字符串，兼容日期时间和纯日期两种输入。
 */
internal fun String?.toLocalDateTimeOrNull(): LocalDateTime? {
    if (isNullOrBlank()) return null
    val normalized = trim()
    return runCatching {
        LocalDateTime.parse(normalized, apiDateTimeFormatter)
    }.recoverCatching {
        LocalDate.parse(normalized).atTime(LocalTime.MAX)
    }.getOrNull()
}

/**
 * 将用户实体映射为对外响应，并为可空数据库字段填充安全默认值。
 */
internal fun UserEntity.toUserResponse(): UserResponse =
    UserResponse(
        id = id?.toString().orEmpty(),
        username = username.orEmpty(),
        nickname = nickname.orEmpty(),
        phone = phone,
        email = email,
        avatarUrl = avatarUrl,
        gender = gender ?: com.sympsel.symcats.model.enums.Gender.UNKNOWN,
        bio = bio,
        role = role ?: com.sympsel.symcats.model.enums.UserRole.USER,
        status = status ?: com.sympsel.symcats.model.enums.UserStatus.ACTIVE,
        lastLoginAt = lastLoginAt.toApiTime(),
        createdAt = createdAt.toApiTime().orEmpty(),
        updatedAt = updatedAt.toApiTime().orEmpty()
    )

/**
 * 将用户实体映射为只包含展示信息的摘要。
 */
internal fun UserEntity.toUserBrief(): UserBrief =
    UserBrief(
        id = id?.toString().orEmpty(),
        nickname = nickname.orEmpty(),
        avatarUrl = avatarUrl,
        role = role
    )

/**
 * 将分类实体映射为管理端响应，并附加关联宠物数量。
 */
internal fun PetCategoryEntity.toPetCategory(petCount: Int): PetCategory =
    PetCategory(
        id = id?.toString().orEmpty(),
        name = name.orEmpty(),
        description = description,
        iconUrl = iconUrl,
        sortOrder = sortOrder ?: 0,
        enabled = enabled ?: true,
        petCount = petCount,
        createdAt = createdAt.toApiTime().orEmpty(),
        updatedAt = updatedAt.toApiTime().orEmpty()
    )

/**
 * 将分类实体映射为宠物响应中使用的分类摘要。
 */
internal fun PetCategoryEntity.toPetCategoryBrief(): PetCategoryBrief =
    PetCategoryBrief(
        id = id?.toString().orEmpty(),
        name = name.orEmpty()
    )

/**
 * 将宠物实体、分类和图片列表组合为 API 响应。
 */
internal fun PetEntity.toPetResponse(
    category: PetCategoryEntity,
    imageUrls: List<String>
): com.sympsel.symcats.model.response.Pet =
    com.sympsel.symcats.model.response.Pet(
        id = id?.toString().orEmpty(),
        name = name.orEmpty(),
        category = category.toPetCategoryBrief(),
        breed = breed,
        gender = gender ?: com.sympsel.symcats.model.enums.Gender.UNKNOWN,
        ageMonths = ageMonths ?: 0,
        weightKg = weightKg?.toDouble(),
        color = color,
        healthStatus = healthStatus
            ?: com.sympsel.symcats.model.enums.PetHealthStatus.HEALTHY,
        vaccinated = vaccinated ?: false,
        sterilized = sterilized ?: false,
        description = description,
        adoptionRequirements = adoptionRequirements,
        coverUrl = coverUrl,
        imageUrls = imageUrls,
        status = status ?: com.sympsel.symcats.model.enums.PetStatus.DRAFT,
        createdAt = createdAt.toApiTime().orEmpty(),
        updatedAt = updatedAt.toApiTime().orEmpty()
    )

internal fun AdoptionApplicationEntity.ownerId(): Long? = applicantId
