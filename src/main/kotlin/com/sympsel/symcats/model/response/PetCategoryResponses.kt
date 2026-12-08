package com.sympsel.symcats.model.response

data class PetCategoryBrief(
    val id: String,
    val name: String
)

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
