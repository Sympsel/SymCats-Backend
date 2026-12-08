package com.sympsel.symcats.model.request

import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.HousingType

/**
 * 创建领养申请请求
 */
data class CreateAdoptionApplicationRequest(
    val petId: String,
    val contactPhone: String,
    val occupation: String? = null,
    val housingType: HousingType,
    val familyAgreed: Boolean,
    val hasPetExperience: Boolean,
    val currentPetDescription: String? = null,
    val dailyCarePlan: String,
    val emergencyPlan: String,
    val acceptHomeVisit: Boolean,
    val acceptFollowUp: Boolean
)

/**
 * 审查领养申请请求
 */
data class ReviewAdoptionApplicationRequest(
    val status: AdoptionApplicationStatus, // 审查进度
    val reviewRemark: String? = null // 审查备注
)
