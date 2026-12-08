package com.sympsel.symcats.model.request

import com.sympsel.symcats.model.enums.AnnouncementStatus

/**
 * 创建公告请求
 */
data class CreateAnnouncementRequest(
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false,
    val status: AnnouncementStatus = AnnouncementStatus.DRAFT
)

/**
 * 更新公告请求
 */
data class UpdateAnnouncementRequest(
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false
)
/**
 * 公告状态更新请求
 */
data class AnnouncementStatusUpdateRequest(
    val status: AnnouncementStatus
)
