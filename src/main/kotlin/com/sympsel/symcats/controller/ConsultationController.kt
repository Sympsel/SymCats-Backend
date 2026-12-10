package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.model.enums.ConsultationCategory
import com.sympsel.symcats.model.enums.ConsultationStatus
import com.sympsel.symcats.model.enums.ConsultationVisibility
import com.sympsel.symcats.model.request.ConsultationStatusUpdateRequest
import com.sympsel.symcats.model.request.CreateConsultationReplyRequest
import com.sympsel.symcats.model.request.CreateConsultationRequest
import com.sympsel.symcats.model.response.Consultation
import com.sympsel.symcats.model.response.ConsultationReply
import com.sympsel.symcats.service.ConsultationService
import com.sympsel.symcats.service.CurrentUserResolver
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 公开问答、当前用户咨询和管理员回复接口。
 */
@RestController
@RequestMapping("/api/v1")
class ConsultationController(
    private val consultationService: ConsultationService,
    private val currentUserResolver: CurrentUserResolver
) {
    /**
     * 分页查询已回复的公开咨询。
     */
    @GetMapping("/consultations")
    fun listPublicConsultations(
        @RequestParam(required = false) category: ConsultationCategory?,
        @RequestParam(required = false) keyword: String?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "lastReplyAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<Consultation>> =
        ApiResponse.success(
            consultationService.listPublicConsultations(
                category,
                keyword,
                page,
                size,
                sortBy,
                sortOrder
            )
        )

    /**
     * 为当前用户创建一条待处理咨询。
     */
    @PostMapping("/consultations")
    fun createConsultation(
        @RequestBody request: CreateConsultationRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ResponseEntity<ApiResponse<Consultation>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    consultationService.createConsultation(
                        currentUserResolver.resolveUserId(authorization),
                        request
                    ),
                    "咨询提交成功"
                )
            )

    /**
     * 分页查询当前用户自己的咨询。
     */
    @GetMapping("/users/me/consultations")
    fun listMyConsultations(
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?,
        @RequestParam(required = false) status: ConsultationStatus?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<Consultation>> =
        ApiResponse.success(
            consultationService.listMyConsultations(
                currentUserResolver.resolveUserId(authorization),
                status,
                page,
                size,
                sortBy,
                sortOrder
            )
        )

    /**
     * 获取咨询详情及完整回复。
     */
    @GetMapping("/consultations/{consultationId}")
    fun getConsultation(
        @PathVariable consultationId: String
    ): ApiResponse<Consultation> =
        ApiResponse.success(consultationService.getConsultation(consultationId))

    /**
     * 用户对自己的咨询追加回复，并将状态恢复为待处理。
     */
    @PostMapping("/consultations/{consultationId}/replies")
    fun addUserReply(
        @PathVariable consultationId: String,
        @RequestBody request: CreateConsultationReplyRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ResponseEntity<ApiResponse<ConsultationReply>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    consultationService.addUserReply(
                        consultationId,
                        currentUserResolver.resolveUserId(authorization),
                        request
                    ),
                    "追加提问成功"
                )
            )

    /**
     * 管理员分页查询全部咨询。
     */
    @GetMapping("/admin/consultations")
    fun listAllConsultations(
        @RequestParam(required = false) status: ConsultationStatus?,
        @RequestParam(required = false) visibility: ConsultationVisibility?,
        @RequestParam(required = false) category: ConsultationCategory?,
        @RequestParam(required = false) keyword: String?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<Consultation>> =
        ApiResponse.success(
            consultationService.listAllConsultations(
                status,
                visibility,
                category,
                keyword,
                page,
                size,
                sortBy,
                sortOrder
            )
        )

    /**
     * 管理员回复咨询，并将状态更新为已回复。
     */
    @PostMapping("/admin/consultations/{consultationId}/replies")
    fun addAdminReply(
        @PathVariable consultationId: String,
        @RequestBody request: CreateConsultationReplyRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ResponseEntity<ApiResponse<ConsultationReply>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    consultationService.addAdminReply(
                        consultationId,
                        request,
                        currentUserResolver.resolveUserId(authorization)
                    ),
                    "回复成功"
                )
            )

    /**
     * 管理员修改咨询状态，例如关闭已解决的问题。
     */
    @PatchMapping("/admin/consultations/{consultationId}")
    fun updateConsultationStatus(
        @PathVariable consultationId: String,
        @RequestBody request: ConsultationStatusUpdateRequest
    ): ApiResponse<Consultation> =
        ApiResponse.success(
            consultationService.updateConsultationStatus(consultationId, request)
        )
}
