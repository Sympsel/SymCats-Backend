package com.sympsel.symcats.model.request

import com.sympsel.symcats.model.enums.ConsultationCategory
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.ConsultationVisibility

/**
 * 创建咨询请求
 */
data class CreateConsultationRequest(
    val category: ConsultationCategory,
    val subject: String,
    val content: String,
    val visibility: ConsultationVisibility = ConsultationVisibility.PUBLIC
)

/**
 * 创建咨询回复请求
 */
data class CreateConsultationReplyRequest(
    val content: String
)

/**
 * 咨询状态更新请求
 */
data class ConsultationStatusUpdateRequest(
    val status: ConsultationStatus
)
