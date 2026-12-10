package com.sympsel.symcats.service

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper
import com.baomidou.mybatisplus.core.toolkit.Wrappers
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.ConsultationMapper
import com.sympsel.symcats.mapper.ConsultationReplyMapper
import com.sympsel.symcats.mapper.UserMapper
import com.sympsel.symcats.model.entity.ConsultationEntity
import com.sympsel.symcats.model.entity.ConsultationReplyEntity
import com.sympsel.symcats.model.enums.ConsultationCategory
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.ConsultationVisibility
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.request.ConsultationStatusUpdateRequest
import com.sympsel.symcats.model.request.CreateConsultationReplyRequest
import com.sympsel.symcats.model.request.CreateConsultationRequest
import com.sympsel.symcats.model.response.Consultation
import com.sympsel.symcats.model.response.ConsultationReply
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * 在线咨询领域服务，负责公开问答、用户追问、管理员回复和状态流转。
 */
@Service
class ConsultationService(
    private val consultationMapper: ConsultationMapper,
    private val replyMapper: ConsultationReplyMapper,
    private val userMapper: UserMapper
) {
    /**
     * 分页查询已回复的公开咨询，供所有访客浏览。
     */
    fun listPublicConsultations(
        category: ConsultationCategory?,
        keyword: String?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Consultation> {
        val query = Wrappers.lambdaQuery<ConsultationEntity>()
            .eq(ConsultationEntity::visibility, ConsultationVisibility.PUBLIC)
            .eq(ConsultationEntity::status, ConsultationStatus.ANSWERED)
        category?.let { query.eq(ConsultationEntity::category, it) }
        addKeyword(query, keyword)
        return selectPage(query, page, size, sortBy, sortOrder)
    }

    /**
     * 为当前用户创建待处理咨询。
     */
    fun createConsultation(request: CreateConsultationRequest): Consultation {
        validateCreateRequest(request)
        val now = LocalDateTime.now()
        val entity = ConsultationEntity(
            userId = DatabaseIds.CURRENT_USER_ID,
            category = request.category,
            subject = request.subject.trim(),
            content = request.content,
            visibility = request.visibility,
            status = ConsultationStatus.PENDING,
            createdAt = now,
            updatedAt = now
        )
        consultationMapper.insert(entity)
        return toResponse(
            consultationMapper.selectById(entity.id)
                ?: throw IllegalStateException("咨询创建后无法读取")
        )
    }

    /**
     * 分页查询当前用户自己的咨询，可按状态过滤。
     */
    fun listMyConsultations(
        status: ConsultationStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Consultation> {
        val query = Wrappers.lambdaQuery<ConsultationEntity>()
            .eq(ConsultationEntity::userId, DatabaseIds.CURRENT_USER_ID)
        status?.let { query.eq(ConsultationEntity::status, it) }
        return selectPage(query, page, size, sortBy, sortOrder)
    }

    /**
     * 获取咨询详情、提问用户摘要和完整回复列表。
     */
    fun getConsultation(consultationId: String): Consultation {
        val id = consultationId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
        val entity = consultationMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
        return toResponse(entity)
    }

    /**
     * 追加用户回复，并把咨询状态恢复为待管理员处理。
     *
     * 用户只能回复自己的咨询，已关闭咨询不能继续回复。
     */
    @Transactional
    fun addUserReply(
        consultationId: String,
        request: CreateConsultationReplyRequest
    ): ConsultationReply {
        if (request.content.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "回复内容不能为空")
        }
        val id = consultationId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
        val consultation = consultationMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
        if (consultation.userId != DatabaseIds.CURRENT_USER_ID) {
            throw MockApiException(HttpStatus.FORBIDDEN, 40301, "只能回复自己的咨询")
        }
        if (consultation.status == ConsultationStatus.CLOSED) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "已关闭咨询不能继续回复")
        }

        val now = LocalDateTime.now()
        val reply = ConsultationReplyEntity(
            consultationId = id,
            senderId = DatabaseIds.CURRENT_USER_ID,
            senderRole = UserRole.USER,
            content = request.content,
            createdAt = now,
            updatedAt = now
        )
        replyMapper.insert(reply)
        consultation.status = ConsultationStatus.PENDING
        consultation.lastReplyAt = now
        consultation.updatedAt = now
        consultationMapper.updateById(consultation)
        return toReplyResponse(reply)
    }

    /**
     * 为管理员分页查询全部咨询，支持状态、可见性、分类和关键字过滤。
     */
    fun listAllConsultations(
        status: ConsultationStatus?,
        visibility: ConsultationVisibility?,
        category: ConsultationCategory?,
        keyword: String?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Consultation> {
        val query = Wrappers.lambdaQuery<ConsultationEntity>()
        status?.let { query.eq(ConsultationEntity::status, it) }
        visibility?.let { query.eq(ConsultationEntity::visibility, it) }
        category?.let { query.eq(ConsultationEntity::category, it) }
        addKeyword(query, keyword)
        return selectPage(query, page, size, sortBy, sortOrder)
    }

    /**
     * 追加管理员回复，并把咨询状态更新为已回复。
     *
     * 已关闭咨询不能继续回复。
     */
    @Transactional
    fun addAdminReply(
        consultationId: String,
        request: CreateConsultationReplyRequest
    ): ConsultationReply {
        if (request.content.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "回复内容不能为空")
        }
        val id = consultationId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
        val consultation = consultationMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
        if (consultation.status == ConsultationStatus.CLOSED) {
            throw MockApiException(HttpStatus.CONFLICT, 40902, "已关闭咨询不能继续回复")
        }

        val now = LocalDateTime.now()
        val reply = ConsultationReplyEntity(
            consultationId = id,
            senderId = DatabaseIds.ADMIN_USER_ID,
            senderRole = UserRole.ADMIN,
            content = request.content,
            createdAt = now,
            updatedAt = now
        )
        replyMapper.insert(reply)
        consultation.status = ConsultationStatus.ANSWERED
        consultation.lastReplyAt = now
        consultation.updatedAt = now
        consultationMapper.updateById(consultation)
        return toReplyResponse(reply)
    }

    /**
     * 修改咨询状态，例如由管理员关闭咨询。
     */
    fun updateConsultationStatus(
        consultationId: String,
        request: ConsultationStatusUpdateRequest
    ): Consultation {
        val id = consultationId.toLongOrNull()
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
        val consultation = consultationMapper.selectById(id)
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
        consultation.status = request.status
        consultation.updatedAt = LocalDateTime.now()
        consultationMapper.updateById(consultation)
        return toResponse(consultation)
    }

    private fun selectPage(
        query: LambdaQueryWrapper<ConsultationEntity>,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Consultation> {
        val ascending = when (sortOrder.lowercase()) {
            "asc" -> true
            "desc" -> false
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortOrder 必须为 asc 或 desc"
            )
        }
        when (sortBy) {
            "createdAt" -> query.orderBy(true, ascending, ConsultationEntity::createdAt)
            "updatedAt" -> query.orderBy(true, ascending, ConsultationEntity::updatedAt)
            "lastReplyAt" -> query.orderBy(true, ascending, ConsultationEntity::lastReplyAt)
            else -> throw MockApiException(
                HttpStatus.BAD_REQUEST,
                40001,
                "sortBy 参数不受支持"
            )
        }
        val result = consultationMapper.selectPage(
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
        query: LambdaQueryWrapper<ConsultationEntity>,
        keyword: String?
    ) {
        val normalized = keyword?.trim()
        if (!normalized.isNullOrEmpty()) {
            query.and {
                it.like(ConsultationEntity::subject, normalized)
                    .or()
                    .like(ConsultationEntity::content, normalized)
            }
        }
    }

    private fun toResponse(entity: ConsultationEntity): Consultation {
        val user = userMapper.selectById(entity.userId)
            ?: throw IllegalStateException("咨询关联用户不存在")
        val replies = replyMapper.selectList(
            Wrappers.lambdaQuery<ConsultationReplyEntity>()
                .eq(ConsultationReplyEntity::consultationId, entity.id)
                .orderByAsc(ConsultationReplyEntity::createdAt)
        )
        return Consultation(
            id = entity.id.toString(),
            category = entity.category ?: ConsultationCategory.OTHER,
            subject = entity.subject.orEmpty(),
            content = entity.content.orEmpty(),
            visibility = entity.visibility ?: ConsultationVisibility.PUBLIC,
            status = entity.status ?: ConsultationStatus.PENDING,
            user = user.toUserBrief(),
            replyCount = replies.size,
            replies = replies.map(::toReplyResponse),
            lastReplyAt = entity.lastReplyAt.toApiTime(),
            createdAt = entity.createdAt.toApiTime().orEmpty(),
            updatedAt = entity.updatedAt.toApiTime().orEmpty()
        )
    }

    private fun toReplyResponse(entity: ConsultationReplyEntity): ConsultationReply {
        val sender = userMapper.selectById(entity.senderId)
            ?: throw IllegalStateException("回复关联用户不存在")
        return ConsultationReply(
            id = entity.id.toString(),
            content = entity.content.orEmpty(),
            sender = sender.toUserBrief(),
            createdAt = entity.createdAt.toApiTime().orEmpty()
        )
    }

    private fun validateCreateRequest(request: CreateConsultationRequest) {
        if (request.subject.isBlank() || request.subject.length > 100) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "咨询标题长度必须为 1-100 位")
        }
        if (request.content.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "咨询内容不能为空")
        }
    }
}
