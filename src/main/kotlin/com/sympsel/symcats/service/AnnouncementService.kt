package com.sympsel.symcats.service

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.baomidou.mybatisplus.core.toolkit.Wrappers
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.AnnouncementMapper
import com.sympsel.symcats.model.entity.AnnouncementEntity
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.request.AnnouncementStatusUpdateRequest
import com.sympsel.symcats.model.request.CreateAnnouncementRequest
import com.sympsel.symcats.model.request.UpdateAnnouncementRequest
import com.sympsel.symcats.model.response.Announcement
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.time.LocalDateTime

/**
 * 公告领域服务，区分公开的已发布公告与管理员可见的公告管理接口。
 */
@Service
class AnnouncementService(
    private val announcementMapper: AnnouncementMapper
) {
    /**
     * 分页查询已发布且发布时间已到的公告，置顶公告优先展示。
     */
    fun listPublishedAnnouncements(
        keyword: String?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Announcement> {
        val query = Wrappers.query<AnnouncementEntity>()
            .eq("status", AnnouncementStatus.PUBLISHED.name)
            .le("published_at", LocalDateTime.now())
        addKeyword(query, keyword)
        query.orderByDesc("pinned")
        addOrder(query, sortBy, sortOrder)
        return selectPage(query, page, size)
    }

    /**
     * 获取公开公告详情；草稿和未到发布时间的公告按不存在处理。
     */
    fun getPublishedAnnouncement(announcementId: String): Announcement {
        val id = announcementId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        val announcement = announcementMapper.selectOne(
            Wrappers.lambdaQuery<AnnouncementEntity>()
                .eq(AnnouncementEntity::id, id)
                .eq(AnnouncementEntity::status, AnnouncementStatus.PUBLISHED)
                .le(AnnouncementEntity::publishedAt, LocalDateTime.now())
        ) ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        return toResponse(announcement)
    }

    /**
     * 为管理员分页查询全部公告，可按状态和关键字过滤。
     */
    fun listAllAnnouncements(
        keyword: String?,
        status: AnnouncementStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Announcement> {
        val query = Wrappers.query<AnnouncementEntity>()
        status?.let { query.eq("status", it.name) }
        addKeyword(query, keyword)
        addOrder(query, sortBy, sortOrder)
        return selectPage(query, page, size)
    }

    /**
     * 获取任意状态的公告详情，供管理端编辑流程使用。
     */
    fun getAnyAnnouncement(announcementId: String): Announcement {
        val id = announcementId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        val announcement = announcementMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        return toResponse(announcement)
    }

    /**
     * 创建草稿或立即发布的公告，并记录创建管理员。
     */
    fun createAnnouncement(
        request: CreateAnnouncementRequest,
        adminId: Long
    ): Announcement {
        validateRequest(request.title, request.summary, request.content)
        val status = request.status
        if (status !in setOf(AnnouncementStatus.DRAFT, AnnouncementStatus.PUBLISHED)) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "新建公告状态只能为 DRAFT 或 PUBLISHED")
        }
        val now = LocalDateTime.now()
        val entity = AnnouncementEntity(
            title = request.title.trim(),
            summary = request.summary,
            content = request.content,
            coverUrl = request.coverUrl,
            pinned = request.pinned,
            status = status,
            publishedAt = if (status == AnnouncementStatus.PUBLISHED) now else null,
            createdBy = adminId,
            createdAt = now,
            updatedAt = now
        )
        announcementMapper.insert(entity)
        return toResponse(
            announcementMapper.selectById(entity.id)
                ?: throw IllegalStateException("公告创建后无法读取")
        )
    }

    /**
     * 更新公告正文、摘要、封面和置顶状态，不直接修改发布状态。
     */
    fun updateAnnouncement(
        announcementId: String,
        request: UpdateAnnouncementRequest,
        adminId: Long
    ): Announcement {
        validateRequest(request.title, request.summary, request.content)
        val id = announcementId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        val current = announcementMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        current.title = request.title.trim()
        current.summary = request.summary
        current.content = request.content
        current.coverUrl = request.coverUrl
        current.pinned = request.pinned
        current.updatedBy = adminId
        current.updatedAt = LocalDateTime.now()
        announcementMapper.updateById(current)
        return toResponse(current)
    }

    /**
     * 切换公告状态；首次发布时自动补写发布时间。
     */
    fun updateAnnouncementStatus(
        announcementId: String,
        request: AnnouncementStatusUpdateRequest,
        adminId: Long
    ): Announcement {
        val id = announcementId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        val current = announcementMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        val now = LocalDateTime.now()
        current.status = request.status
        if (request.status == AnnouncementStatus.PUBLISHED && current.publishedAt == null) {
            current.publishedAt = now
        }
        current.updatedBy = adminId
        current.updatedAt = now
        announcementMapper.updateById(current)
        return toResponse(current)
    }

    /**
     * 逻辑删除指定公告。
     */
    fun deleteAnnouncement(announcementId: String) {
        val id = announcementId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        announcementMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "公告不存在")
        announcementMapper.deleteById(id)
    }

    private fun selectPage(
        query: QueryWrapper<AnnouncementEntity>,
        page: Int,
        size: Int
    ): PageResponse<Announcement> {
        val result = announcementMapper.selectPage(
            Page(page.toLong(), size.toLong()),
            query
        )
        return PageResponse(
            records = result.records.map(::toResponse),
            page = page,
            size = size,
            total = result.total,
            pages = result.pages.toInt()
        )
    }

    private fun addKeyword(
        query: QueryWrapper<AnnouncementEntity>,
        keyword: String?
    ) {
        val normalized = keyword?.trim()
        if (!normalized.isNullOrEmpty()) {
            query.and {
                it.like("title", normalized)
                    .or()
                    .like("summary", normalized)
            }
        }
    }

    private fun addOrder(
        query: QueryWrapper<AnnouncementEntity>,
        sortBy: String,
        sortOrder: String
    ) {
        val ascending = when (sortOrder.lowercase()) {
            "asc" -> true
            "desc" -> false
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortOrder 必须为 asc 或 desc"
            )
        }
        val column = when (sortBy) {
            "createdAt" -> "created_at"
            "updatedAt" -> "updated_at"
            "publishedAt" -> "published_at"
            "title" -> "title"
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortBy 参数不受支持"
            )
        }
        if (ascending) {
            query.orderByAsc(column)
        } else {
            query.orderByDesc(column)
        }
    }

    private fun toResponse(entity: AnnouncementEntity): Announcement =
        Announcement(
            id = entity.id.toString(),
            title = entity.title.orEmpty(),
            summary = entity.summary,
            content = entity.content.orEmpty(),
            coverUrl = entity.coverUrl,
            pinned = entity.pinned ?: false,
            status = entity.status ?: AnnouncementStatus.DRAFT,
            publishedAt = entity.publishedAt.toApiTime(),
            createdAt = entity.createdAt.toApiTime().orEmpty(),
            updatedAt = entity.updatedAt.toApiTime().orEmpty()
        )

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
}
