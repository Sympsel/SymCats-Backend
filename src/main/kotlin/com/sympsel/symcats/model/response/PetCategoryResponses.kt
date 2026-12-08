package com.sympsel.symcats.model.response

/**
 * 宠物类别简要信息
 */
data class PetCategoryBrief(
    val id: String,
    val name: String
)

/**
 * 宠物类别详细信息
 */
data class PetCategory(
    val id: String,
    val name: String,
    val description: String? = null,
    val iconUrl: String? = null,
    val sortOrder: Int = 0,
    val enabled: Boolean = true,
    val petCount: Int = 0,
    val createdAt: String,
    val updatedAt: String
)
