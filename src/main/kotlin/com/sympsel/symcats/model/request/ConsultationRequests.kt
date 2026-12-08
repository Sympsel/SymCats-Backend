package com.sympsel.symcats.model.request

data class CreateConsultationRequest(
    val category: String,
    val subject: String,
    val content: String,
    val visibility: String = "PUBLIC"
)

data class CreateConsultationReplyRequest(
    val content: String
)

data class ConsultationStatusUpdateRequest(
    val status: String
)
