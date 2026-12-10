package com.sympsel.symcats.model.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableLogic
import com.baomidou.mybatisplus.annotation.TableName
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.enums.ConsultationCategory
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.ConsultationVisibility
import com.sympsel.symcats.model.enums.UserRole
import java.time.LocalDateTime

/**
 * `announcement` 表的持久化实体。
 */
@TableName("announcement")
data class AnnouncementEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var title: String? = null,
    var summary: String? = null,
    var content: String? = null,
    var coverUrl: String? = null,
    var pinned: Boolean? = false,
    var status: AnnouncementStatus? = null,
    var publishedAt: LocalDateTime? = null,
    var createdBy: Long? = null,
    var updatedBy: Long? = null,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)

/**
 * `consultation` 表的持久化实体。
 */
@TableName("consultation")
data class ConsultationEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var userId: Long? = null,
    var category: ConsultationCategory? = null,
    var subject: String? = null,
    var content: String? = null,
    var visibility: ConsultationVisibility? = null,
    var status: ConsultationStatus? = null,
    var lastReplyAt: LocalDateTime? = null,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)

/**
 * `consultation_reply` 表的持久化实体。
 */
@TableName("consultation_reply")
data class ConsultationReplyEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var consultationId: Long? = null,
    var senderId: Long? = null,
    var senderRole: UserRole? = null,
    var content: String? = null,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)

/**
 * `file_record` 表的持久化实体，记录上传文件的元数据和存储位置。
 */
@TableName("file_record")
data class FileRecordEntity(
    @TableId(type = IdType.ASSIGN_ID)
    var id: Long? = null,
    var uploaderId: Long? = null,
    var originalName: String? = null,
    var storedName: String? = null,
    var url: String? = null,
    var storagePath: String? = null,
    var contentType: String? = null,
    var sizeBytes: Long? = null,
    var purpose: String? = null,
    var createdAt: LocalDateTime? = null,
    var updatedAt: LocalDateTime? = null,
    @TableLogic
    var deleted: Int? = 0
)
