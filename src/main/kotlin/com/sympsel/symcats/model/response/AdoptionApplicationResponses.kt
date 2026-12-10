package com.sympsel.symcats.model.response

import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.HousingType

/**
 * 领养申请详情及其关联的宠物、申请人和审核人摘要。
 */
data class AdoptionApplication(
    val id: String,
    val pet: PetBrief,
    val applicant: UserBrief,
    val contactPhone: String,
    val occupation: String? = null,
    val housingType: HousingType,
    val familyAgreed: Boolean,
    val hasPetExperience: Boolean,
    val currentPetDescription: String? = null,
    val dailyCarePlan: String,
    val emergencyPlan: String,
    val acceptHomeVisit: Boolean,
    val acceptFollowUp: Boolean,
    val status: AdoptionApplicationStatus,
    val reviewRemark: String? = null,
    val reviewer: UserBrief? = null,
    val reviewedAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)
