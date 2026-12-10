package com.sympsel.symcats.model.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.baomidou.mybatisplus.annotation.Version
import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.PetHealthStatus
import com.sympsel.symcats.model.enums.PetStatus
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * `pet_category` 表的持久化实体。
 */
@TableName("pet_category")
data class PetCategoryEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var name: String? = null,
    var description: String? = null,
    var iconUrl: String? = null,
    var sortOrder: Int? = 0,
    var enabled: Boolean? = true,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)

/**
 * `pet` 表的持久化实体，保存宠物基础资料和发布状态。
 */
@TableName("pet")
data class PetEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var categoryId: Long? = null,
    var name: String? = null,
    var breed: String? = null,
    var gender: Gender? = null,
    var ageMonths: Int? = 0,
    var weightKg: BigDecimal? = null,
    var color: String? = null,
    var healthStatus: PetHealthStatus? = null,
    var vaccinated: Boolean? = false,
    var sterilized: Boolean? = false,
    var description: String? = null,
    var adoptionRequirements: String? = null,
    var coverUrl: String? = null,
    var status: PetStatus? = null,
    @Version
    var version: Int? = 0,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)

/**
 * `pet_image` 表的持久化实体，保存宠物详情图及展示顺序。
 */
@TableName("pet_image")
data class PetImageEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var petId: Long? = null,
    var imageUrl: String? = null,
    var sortOrder: Int? = 0,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)
