package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.model.enums.AdoptionApplicationStatus
import com.sympsel.symcats.model.request.CreateAdoptionApplicationRequest
import com.sympsel.symcats.model.request.ReviewAdoptionApplicationRequest
import com.sympsel.symcats.model.response.AdoptionApplication
import com.sympsel.symcats.service.AdoptionApplicationService
import com.sympsel.symcats.service.CurrentUserResolver
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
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
 * 用户领养申请与管理员审核接口。
 */
@RestController
@RequestMapping("/api/v1")
class AdoptionApplicationController(
    private val adoptionApplicationService: AdoptionApplicationService,
    private val currentUserResolver: CurrentUserResolver
) {
    /**
     * 为当前用户提交一条待审核领养申请。
     */
    @PostMapping("/adoption-applications")
    fun createApplication(
        @RequestBody request: CreateAdoptionApplicationRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ResponseEntity<ApiResponse<AdoptionApplication>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    adoptionApplicationService.createApplication(
                        currentUserResolver.resolveUserId(authorization),
                        request
                    ),
                    "领养申请提交成功"
                )
            )

    /**
     * 分页查询当前用户提交的领养申请。
     */
    @GetMapping("/users/me/adoption-applications")
    fun listMyApplications(
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?,
        @RequestParam(required = false) status: AdoptionApplicationStatus?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<AdoptionApplication>> =
        ApiResponse.success(
            adoptionApplicationService.listMyApplications(
                currentUserResolver.resolveUserId(authorization),
                status,
                page,
                size,
                sortBy,
                sortOrder
            )
        )

    /**
     * 获取指定领养申请详情。
     */
    @GetMapping("/adoption-applications/{applicationId}")
    fun getApplication(
        @PathVariable applicationId: String,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<AdoptionApplication> =
        ApiResponse.success(
            adoptionApplicationService.getApplication(
                applicationId,
                currentUserResolver.resolveUserId(authorization)
            )
        )

    /**
     * 取消当前用户自己的待审核申请。
     */
    @DeleteMapping("/adoption-applications/{applicationId}")
    fun cancelApplication(
        @PathVariable applicationId: String,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ResponseEntity<Void> {
        adoptionApplicationService.cancelApplication(
            applicationId,
            currentUserResolver.resolveUserId(authorization)
        )
        return ResponseEntity.noContent().build()
    }

    /**
     * 管理员分页查询全部申请，支持多条件筛选。
     */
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

    /**
     * 审核申请；通过后会同步更新宠物及竞争申请状态。
     */
    @PatchMapping("/admin/adoption-applications/{applicationId}")
    fun reviewApplication(
        @PathVariable applicationId: String,
        @RequestBody request: ReviewAdoptionApplicationRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<AdoptionApplication> =
        ApiResponse.success(
            adoptionApplicationService.reviewApplication(
                applicationId,
                request,
                currentUserResolver.resolveUserId(authorization)
            ),
            "审核完成"
        )
}
