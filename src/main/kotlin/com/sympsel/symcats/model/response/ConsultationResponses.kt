package com.sympsel.symcats.model.response

import com.sympsel.symcats.model.enums.ConsultationCategory
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.ConsultationVisibility

/**
 * 咨询回复详情及发送者摘要。
 */
data class ConsultationReply(
    val id: String,
    val content: String,
    val sender: UserBrief, // 回复者，用户简要信息
    val createdAt: String
)

/**
 * 咨询主题、可见性、状态和回复列表。
 */
data class Consultation(
    val id: String,
    val category: ConsultationCategory,
    val subject: String,
    val content: String,
    val visibility: ConsultationVisibility,
    val status: ConsultationStatus,
    val user: UserBrief,
    val replyCount: Int = 0,
    val replies: List<ConsultationReply> = emptyList(),
    val lastReplyAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)
