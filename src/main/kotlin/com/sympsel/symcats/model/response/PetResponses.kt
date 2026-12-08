package com.sympsel.symcats.model.response

data class PetBrief(
    val id: String,
    val name: String,
    val coverUrl: String? = null
)

data class Pet(
    val id: String,
    val name: String,
    val category: PetCategoryBrief,
    val breed: String? = null,
    val gender: String = "UNKNOWN",
    val ageMonths: Int = 0,
    val weightKg: Double? = null,
    val color: String? = null,
    val healthStatus: String = "HEALTHY",
    val vaccinated: Boolean = false,
    val sterilized: Boolean = false,
    val description: String? = null,
    val adoptionRequirements: String? = null,
    val coverUrl: String? = null,
    val imageUrls: List<String> = emptyList(),
    val status: String = "DRAFT",
    val createdAt: String,
    val updatedAt: String
)
