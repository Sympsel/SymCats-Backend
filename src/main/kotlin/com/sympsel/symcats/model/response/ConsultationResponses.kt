package com.sympsel.symcats.model.response

data class ConsultationReply(
    val id: String,
    val content: String,
    val sender: UserBrief,
    val createdAt: String
)

data class Consultation(
    val id: String,
    val category: String,
    val subject: String,
    val content: String,
    val visibility: String,
    val status: String,
    val user: UserBrief,
    val replyCount: Int = 0,
    val replies: List<ConsultationReply> = emptyList(),
    val lastReplyAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)
