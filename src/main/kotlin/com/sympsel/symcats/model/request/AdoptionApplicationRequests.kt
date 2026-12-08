package com.sympsel.symcats.model.request

data class CreateAdoptionApplicationRequest(
    val petId: String,
    val contactPhone: String,
    val occupation: String? = null,
    val housingType: String,
    val familyAgreed: Boolean,
    val hasPetExperience: Boolean,
    val currentPetDescription: String? = null,
    val dailyCarePlan: String,
    val emergencyPlan: String,
    val acceptHomeVisit: Boolean,
    val acceptFollowUp: Boolean
)

data class ReviewAdoptionApplicationRequest(
    val status: String,
    val reviewRemark: String? = null
)
