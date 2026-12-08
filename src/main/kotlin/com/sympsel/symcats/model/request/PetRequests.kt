package com.sympsel.symcats.model.request

import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetStatus

/**
 * 创建宠物请求
 */
data class CreatePetRequest(
    val name: String,
    val categoryId: String,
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
    val status: PetStatus = PetStatus.DRAFT
)

/**
 * 更新宠物请求
 */
data class UpdatePetRequest(
    val name: String,
    val categoryId: String,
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
    val imageUrls: List<String> = emptyList()
)

/**
 * 宠物状态更新请求
 */
data class PetStatusUpdateRequest(
    val status: PetStatus
)
