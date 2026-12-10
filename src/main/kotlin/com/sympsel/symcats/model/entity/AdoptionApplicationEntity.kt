package com.sympsel.symcats.model.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.baomidou.mybatisplus.annotation.Version
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.enums.HousingType
import java.time.LocalDateTime

/**
 * `adoption_application` 表的持久化实体，保存申请材料和审核结果。
 */
@TableName("adoption_application")
data class AdoptionApplicationEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var petId: Long? = null,
    var applicantId: Long? = null,
    var contactPhone: String? = null,
    var occupation: String? = null,
    var housingType: HousingType? = null,
    var familyAgreed: Boolean? = false,
    var hasPetExperience: Boolean? = false,
    var currentPetDescription: String? = null,
    var dailyCarePlan: String? = null,
    var emergencyPlan: String? = null,
    var acceptHomeVisit: Boolean? = false,
    var acceptFollowUp: Boolean? = false,
    var status: AdoptionApplicationStatus? = null,
    var reviewRemark: String? = null,
    var reviewerId: Long? = null,
    var reviewedAt: LocalDateTime? = null,
    @Version
    var version: Int? = 0,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)
