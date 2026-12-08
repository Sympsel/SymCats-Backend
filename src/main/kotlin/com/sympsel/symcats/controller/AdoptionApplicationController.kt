package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.request.CreateAdoptionApplicationRequest
import com.sympsel.symcats.model.request.ReviewAdoptionApplicationRequest
import com.sympsel.symcats.model.response.AdoptionApplication
import com.sympsel.symcats.service.AdoptionApplicationService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 领养申请控制器
 *
 * @author Sympsel
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/api/v1")
class AdoptionApplicationController(
    private val adoptionApplicationService: AdoptionApplicationService
) {
    @PostMapping("/adoption-applications")
    fun createApplication(
        @RequestBody request: CreateAdoptionApplicationRequest
    ): ResponseEntity<ApiResponse<AdoptionApplication>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    adoptionApplicationService.createApplication(request),
                    "领养申请提交成功"
                )
            )

    @GetMapping("/users/me/adoption-applications")
    fun listMyApplications(
        @RequestParam(required = false) status: AdoptionApplicationStatus?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<AdoptionApplication>> =
        ApiResponse.success(
            adoptionApplicationService.listMyApplications(status, page, size, sortBy, sortOrder)
        )

    @GetMapping("/adoption-applications/{applicationId}")
    fun getApplication(
        @PathVariable applicationId: String
    ): ApiResponse<AdoptionApplication> =
        ApiResponse.success(adoptionApplicationService.getApplication(applicationId))

    @DeleteMapping("/adoption-applications/{applicationId}")
    fun cancelApplication(
        @PathVariable applicationId: String
    ): ResponseEntity<Void> {
        adoptionApplicationService.cancelApplication(applicationId)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/admin/adoption-applications")
    fun listAllApplications(
        @RequestParam(required = false) status: AdoptionApplicationStatus?,
        @RequestParam(required = false) petId: String?,
        @RequestParam(required = false) applicantKeyword: String?,
        @RequestParam(required = false) createdFrom: String?,
        @RequestParam(required = false) createdTo: String?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<AdoptionApplication>> =
        ApiResponse.success(
            adoptionApplicationService.listAllApplications(
                status,
                petId,
                applicantKeyword,
                createdFrom,
                createdTo,
                page,
                size,
                sortBy,
                sortOrder
            )
        )

    @PatchMapping("/admin/adoption-applications/{applicationId}")
    fun reviewApplication(
        @PathVariable applicationId: String,
        @RequestBody request: ReviewAdoptionApplicationRequest
    ): ApiResponse<AdoptionApplication> =
        ApiResponse.success(
            adoptionApplicationService.reviewApplication(applicationId, request),
            "审核完成"
        )
}
