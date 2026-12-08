package com.sympsel.symcats.service

import com.sympsel.symcats.common.api.ApiTime
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.common.api.toPage
import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.MockDataMapper
import com.sympsel.symcats.model.enums.ConsultationCategory
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.ConsultationVisibility
import com.sympsel.symcats.model.request.ConsultationStatusUpdateRequest
import com.sympsel.symcats.model.request.CreateConsultationReplyRequest
import com.sympsel.symcats.model.request.CreateConsultationRequest
import com.sympsel.symcats.model.response.Consultation
import com.sympsel.symcats.model.response.ConsultationReply
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

@Service
class ConsultationService(
    private val mapper: MockDataMapper
) {
    fun listPublicConsultations(
        category: ConsultationCategory?,
        keyword: String?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Consultation> {
        val normalizedKeyword = keyword?.trim()?.lowercase()
        val records = mapper.consultations.values
            .filter {
                it.visibility == ConsultationVisibility.PUBLIC &&
                    it.status == ConsultationStatus.ANSWERED
            }
            .filter { category == null || it.category == category }
            .filter {
                normalizedKeyword.isNullOrEmpty() ||
                    it.subject.lowercase().contains(normalizedKeyword) ||
                    it.content.lowercase().contains(normalizedKeyword)
            }
            .let { sortConsultations(it, sortBy, sortOrder) }
        return records.toPage(page, size)
    }

    fun createConsultation(request: CreateConsultationRequest): Consultation {
        validateCreateRequest(request)
        synchronized(mapper) {
            val now = ApiTime.now()
            val consultation = Consultation(
                id = mapper.nextId(),
                category = request.category,
                subject = request.subject.trim(),
                content = request.content,
                visibility = request.visibility,
                status = ConsultationStatus.PENDING,
                user = mapper.currentUserBrief(),
                createdAt = now,
                updatedAt = now
            )
            mapper.consultations[consultation.id] = consultation
            return consultation
        }
    }

    fun listMyConsultations(
        status: ConsultationStatus?,
        page: Int,
        size: Int,
        sortBy: String,
        sortOrder: String
    ): PageResponse<Consultation> {
        val records = sortConsultations(
            mapper.consultations.values
                .filter { it.user.id == mapper.currentUserId }
                .filter { status == null || it.status == status },
            sortBy,
            sortOrder
        )
        return records.toPage(page, size)
    }

    fun getConsultation(consultationId: String): Consultation =
        mapper.consultations[consultationId]
            ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")

    fun addUserReply(
        consultationId: String,
        request: CreateConsultationReplyRequest
    ): ConsultationReply {
        if (request.content.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "回复内容不能为空")
        }

        synchronized(mapper) {
            val consultation = mapper.consultations[consultationId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
            if (consultation.user.id != mapper.currentUserId) {
                throw MockApiException(HttpStatus.FORBIDDEN, 40301, "只能回复自己的咨询")
            }
            if (consultation.status == ConsultationStatus.CLOSED) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "已关闭咨询不能继续回复")
            }

            val now = ApiTime.now()
            val reply = ConsultationReply(
                id = mapper.nextId(),
                content = request.content,
                sender = mapper.currentUserBrief(),
                createdAt = now
            )
            val replies = consultation.replies + reply
            mapper.consultations[consultationId] = consultation.copy(
                status = ConsultationStatus.PENDING,
                replyCount = replies.size,
                replies = replies,
                lastReplyAt = now,
                updatedAt = now
            )
            return reply
        }
    }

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
        val normalizedKeyword = keyword?.trim()?.lowercase()
        val records = sortConsultations(
            mapper.consultations.values
                .filter { status == null || it.status == status }
                .filter { visibility == null || it.visibility == visibility }
                .filter { category == null || it.category == category }
                .filter {
                    normalizedKeyword.isNullOrEmpty() ||
                        it.subject.lowercase().contains(normalizedKeyword) ||
                        it.user.nickname.lowercase().contains(normalizedKeyword)
                },
            sortBy,
            sortOrder
        )
        return records.toPage(page, size)
    }

    fun addAdminReply(
        consultationId: String,
        request: CreateConsultationReplyRequest
    ): ConsultationReply {
        if (request.content.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "回复内容不能为空")
        }

        synchronized(mapper) {
            val consultation = mapper.consultations[consultationId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
            if (consultation.status == ConsultationStatus.CLOSED) {
                throw MockApiException(HttpStatus.CONFLICT, 40902, "已关闭咨询不能继续回复")
            }

            val now = ApiTime.now()
            val reply = ConsultationReply(
                id = mapper.nextId(),
                content = request.content,
                sender = mapper.adminBrief(),
                createdAt = now
            )
            val replies = consultation.replies + reply
            mapper.consultations[consultationId] = consultation.copy(
                status = ConsultationStatus.ANSWERED,
                replyCount = replies.size,
                replies = replies,
                lastReplyAt = now,
                updatedAt = now
            )
            return reply
        }
    }

    fun updateConsultationStatus(
        consultationId: String,
        request: ConsultationStatusUpdateRequest
    ): Consultation {
        synchronized(mapper) {
            val consultation = mapper.consultations[consultationId]
                ?: throw MockApiException(HttpStatus.NOT_FOUND, 40401, "咨询不存在")
            val updated = consultation.copy(
                status = request.status,
                updatedAt = ApiTime.now()
            )
            mapper.consultations[consultationId] = updated
            return updated
        }
    }

    private fun validateCreateRequest(request: CreateConsultationRequest) {
        if (request.subject.isBlank() || request.subject.length > 100) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "咨询标题长度必须为 1-100 位")
        }
        if (request.content.isBlank()) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "咨询内容不能为空")
        }
    }

    private fun sortConsultations(
        consultations: Collection<Consultation>,
        sortBy: String,
        sortOrder: String
    ): List<Consultation> {
        val comparator = when (sortBy) {
            "createdAt" -> compareBy<Consultation> { it.createdAt }
            "updatedAt" -> compareBy { it.updatedAt }
            "lastReplyAt" -> compareBy { it.lastReplyAt ?: "" }
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortBy 参数不受支持")
        }
        return when (sortOrder.lowercase()) {
            "asc" -> consultations.sortedWith(comparator)
            "desc" -> consultations.sortedWith(comparator.reversed())
            else -> throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "sortOrder 必须为 asc 或 desc")
        }
    }
}
