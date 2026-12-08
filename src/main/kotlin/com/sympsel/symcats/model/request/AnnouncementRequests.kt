package com.sympsel.symcats.model.request

data class CreateAnnouncementRequest(
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false,
    val status: String = "DRAFT"
)

data class UpdateAnnouncementRequest(
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false
)

data class AnnouncementStatusUpdateRequest(
    val status: String
)
