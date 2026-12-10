package com.sympsel.symcats.model.response

import com.sympsel.symcats.model.enums.AnnouncementStatus

/**
 * 公告详情响应。
 */
data class Announcement(
    val id: String,
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false, // 是否置顶
    val status: AnnouncementStatus,
    val publishedAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)
