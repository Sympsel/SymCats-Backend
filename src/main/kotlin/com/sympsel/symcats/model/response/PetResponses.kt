package com.sympsel.symcats.model.response

import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetStatus

/**
 * 宠物在关联对象中使用的简要信息。
 */
data class PetBrief(
    val id: String,
    val name: String,
    val coverUrl: String? = null
)

/**
 * 公开和管理端共用的宠物详情响应。
 */
data class Pet(
    val id: String,
    val name: String,
    val category: PetCategoryBrief,
    val breed: String? = null,
    val gender: Gender = Gender.UNKNOWN,
    val ageMonths: Int = 0,
    val weightKg: Double? = null,
    val color: String? = null,
    val healthStatus: PetHealthStatus = PetHealthStatus.HEALTHY,
    val vaccinated: Boolean = false,
    val sterilized: Boolean = false,
    val description: String? = null,
    val adoptionRequirements: String? = null,
    val coverUrl: String? = null,
    val imageUrls: List<String> = emptyList(),
    val status: PetStatus = PetStatus.DRAFT,
    val createdAt: String,
    val updatedAt: String
)
