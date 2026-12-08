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
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 咨询控制器
 *
 * @author Sympsel
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/api/v1")
class ConsultationController(
    private val consultationService: ConsultationService
) {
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

    @PostMapping("/consultations")
    fun createConsultation(
        @RequestBody request: CreateConsultationRequest
    ): ResponseEntity<ApiResponse<Consultation>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(consultationService.createConsultation(request), "咨询提交成功"))

    @GetMapping("/users/me/consultations")
    fun listMyConsultations(
        @RequestParam(required = false) status: ConsultationStatus?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<Consultation>> =
        ApiResponse.success(
            consultationService.listMyConsultations(status, page, size, sortBy, sortOrder)
        )

    @GetMapping("/consultations/{consultationId}")
    fun getConsultation(
        @PathVariable consultationId: String
    ): ApiResponse<Consultation> =
        ApiResponse.success(consultationService.getConsultation(consultationId))

    @PostMapping("/consultations/{consultationId}/replies")
    fun addUserReply(
        @PathVariable consultationId: String,
        @RequestBody request: CreateConsultationReplyRequest
    ): ResponseEntity<ApiResponse<ConsultationReply>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    consultationService.addUserReply(consultationId, request),
                    "追加提问成功"
                )
            )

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

    @PostMapping("/admin/consultations/{consultationId}/replies")
    fun addAdminReply(
        @PathVariable consultationId: String,
        @RequestBody request: CreateConsultationReplyRequest
    ): ResponseEntity<ApiResponse<ConsultationReply>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    consultationService.addAdminReply(consultationId, request),
                    "回复成功"
                )
            )

    @PatchMapping("/admin/consultations/{consultationId}")
    fun updateConsultationStatus(
        @PathVariable consultationId: String,
        @RequestBody request: ConsultationStatusUpdateRequest
    ): ApiResponse<Consultation> =
        ApiResponse.success(
            consultationService.updateConsultationStatus(consultationId, request)
        )
}
