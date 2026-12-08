package com.sympsel.symcats.model.response

data class AdoptionApplication(
    val id: String,
    val pet: PetBrief,
    val applicant: UserBrief,
    val contactPhone: String,
    val occupation: String? = null,
    val housingType: String,
    val familyAgreed: Boolean,
    val hasPetExperience: Boolean,
    val currentPetDescription: String? = null,
    val dailyCarePlan: String,
    val emergencyPlan: String,
    val acceptHomeVisit: Boolean,
    val acceptFollowUp: Boolean,
    val status: String,
    val reviewRemark: String? = null,
    val reviewer: UserBrief? = null,
    val reviewedAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)
