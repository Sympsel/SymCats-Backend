package com.sympsel.symcats.service

import com.sympsel.symcats.common.api.ApiTime
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.api.toPage
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.MockDataMapper
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.request.AnnouncementStatusUpdateRequest
import com.sympsel.symcats.model.request.CreateAnnouncementRequest
import com.sympsel.symcats.model.request.UpdateAnnouncementRequest
import com.sympsel.symcats.model.response.Announcement
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

@Service
class AnnouncementService(
    private val mapper: MockDataMapper
) {
    fun listPublishedAnnouncements(
        keyword: String?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Announcement> {
        val now = ApiTime.now()
        val normalizedKeyword = keyword?.trim()?.lowercase()
        val records = mapper.announcements.values
            .filter { it.status == AnnouncementStatus.PUBLISHED }
            .filter { it.publishedAt != null && it.publishedAt <= now }
            .filter {
                normalizedKeyword.isNullOrEmpty() ||
                    it.title.lowercase().contains(normalizedKeyword) ||
                    it.summary?.lowercase()?.contains(normalizedKeyword) == true
            }
            .sortedWith(publicComparator(sortBy, sortOrder))
        return records.toPage(page, size)
    }

    fun getPublishedAnnouncement(announcementId: String): Announcement {
        val now = ApiTime.now()
        return mapper.announcements[announcementId]
            ?.takeIf {
                it.status == AnnouncementStatus.PUBLISHED &&
                    it.publishedAt != null &&
                    it.publishedAt <= now
            }
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
    }

    fun listAllAnnouncements(
        keyword: String?,
        status: AnnouncementStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Announcement> {
        val normalizedKeyword = keyword?.trim()?.lowercase()
        val records = mapper.announcements.values
            .filter { status == null || it.status == status }
            .filter {
                normalizedKeyword.isNullOrEmpty() ||
                    it.title.lowercase().contains(normalizedKeyword) ||
                    it.summary?.lowercase()?.contains(normalizedKeyword) == true
            }
            .sortedWith(adminComparator(sortBy, sortOrder))
        return records.toPage(page, size)
    }

    fun getAnyAnnouncement(announcementId: String): Announcement =
        mapper.announcements[announcementId]
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")

    fun createAnnouncement(request: CreateAnnouncementRequest): Announcement {
        validateRequest(request.title, request.summary, request.content)
        val status = request.status
        if (status !in setOf(AnnouncementStatus.DRAFT, AnnouncementStatus.PUBLISHED)) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "新建公告状态只能为 DRAFT 或 PUBLISHED")
        }

        synchronized(mapper) {
            val now = ApiTime.now()
            val announcement = Announcement(
                id = mapper.nextId(),
                title = request.title.trim(),
                summary = request.summary,
                content = request.content,
                coverUrl = request.coverUrl,
                pinned = request.pinned,
                status = status,
                publishedAt = if (status == AnnouncementStatus.PUBLISHED) now else null,
                createdAt = now,
                updatedAt = now
            )
            mapper.announcements[announcement.id] = announcement
            return announcement
        }
    }

    fun updateAnnouncement(
        announcementId: String,
        request: UpdateAnnouncementRequest
    ): Announcement {
        validateRequest(request.title, request.summary, request.content)
        synchronized(mapper) {
            val current = mapper.announcements[announcementId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
            val updated = current.copy(
                title = request.title.trim(),
                summary = request.summary,
                content = request.content,
                coverUrl = request.coverUrl,
                pinned = request.pinned,
                updatedAt = ApiTime.now()
            )
            mapper.announcements[announcementId] = updated
            return updated
        }
    }

    fun updateAnnouncementStatus(
        announcementId: String,
        request: AnnouncementStatusUpdateRequest
    ): Announcement {
        val targetStatus = request.status

        synchronized(mapper) {
            val current = mapper.announcements[announcementId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
            val now = ApiTime.now()
            val updated = current.copy(
                status = targetStatus,
                publishedAt = when {
                    targetStatus == AnnouncementStatus.PUBLISHED && current.publishedAt == null -> now
                    else -> current.publishedAt
                },
                updatedAt = now
            )
            mapper.announcements[announcementId] = updated
            return updated
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        synchronized(mapper) {
            mapper.announcements.remove(announcementId)
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        }
    }

    private fun validateRequest(title: String, summary: String?, content: String) {
        if (title.isBlank() || title.length > 100) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "公告标题长度必须为 1-100 位")
        }
        if (!summary.isNullOrBlank() && summary.length > 255) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "公告摘要最多 255 个字符")
        }
        if (content.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "公告正文不能为空")
        }
    }

    private fun publicComparator(sortBy: String, sortOrder: String): Comparator<Announcement> {
        val pinnedFirst = compareByDescending<Announcement> { it.pinned }
        val fieldComparator = when (sortBy) {
            "publishedAt" -> compareBy<Announcement> { it.publishedAt ?: "" }
            "createdAt" -> compareBy { it.createdAt }
            "title" -> compareBy { it.title }
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortBy 参数不受支持")
        }
        val directional = if (sortOrder.equals("desc", ignoreCase = true)) {
            fieldComparator.reversed()
        } else if (sortOrder.equals("asc", ignoreCase = true)) {
            fieldComparator
        } else {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortOrder 必须为 asc 或 desc")
        }
        return pinnedFirst.then(directional)
    }

    private fun adminComparator(sortBy: String, sortOrder: String): Comparator<Announcement> {
        val comparator = when (sortBy) {
            "createdAt" -> compareBy<Announcement> { it.createdAt }
            "updatedAt" -> compareBy { it.updatedAt }
            "publishedAt" -> compareBy { it.publishedAt ?: "" }
            "title" -> compareBy { it.title }
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortBy 参数不受支持")
        }
        return when (sortOrder.lowercase()) {
            "asc" -> comparator
            "desc" -> comparator.reversed()
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortOrder 必须为 asc 或 desc")
        }
    }
}
