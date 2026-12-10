package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.request.AnnouncementStatusUpdateRequest
import com.sympsel.symcats.model.request.CreateAnnouncementRequest
import com.sympsel.symcats.model.request.UpdateAnnouncementRequest
import com.sympsel.symcats.model.response.Announcement
import com.sympsel.symcats.service.AnnouncementService
import com.sympsel.symcats.service.CurrentUserResolver
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 公告公开查询与管理员维护接口。
 */
@RestController
@RequestMapping("/api/v1")
class AnnouncementController(
    private val announcementService: AnnouncementService,
    private val currentUserResolver: CurrentUserResolver
) {
    /**
     * 分页查询已发布公告，置顶内容优先。
     */
    @GetMapping("/announcements")
    fun listPublishedAnnouncements(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "publishedAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<Announcement>> =
        ApiResponse.success(
            announcementService.listPublishedAnnouncements(keyword, page, size, sortBy, sortOrder)
        )

    /**
     * 获取已发布公告详情。
     */
    @GetMapping("/announcements/{announcementId}")
    fun getPublishedAnnouncement(
        @PathVariable announcementId: String
    ): ApiResponse<Announcement> =
        ApiResponse.success(announcementService.getPublishedAnnouncement(announcementId))

    /**
     * 管理员分页查询全部公告。
     */
    @GetMapping("/admin/announcements")
    fun listAllAnnouncements(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(required = false) status: AnnouncementStatus?,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "createdAt") sortBy: String,
        @RequestParam(defaultValue = "desc") sortOrder: String
    ): ApiResponse<PageResponse<Announcement>> =
        ApiResponse.success(
            announcementService.listAllAnnouncements(keyword, status, page, size, sortBy, sortOrder)
        )

    /**
     * 管理员获取任意状态公告详情。
     */
    @GetMapping("/admin/announcements/{announcementId}")
    fun getAnyAnnouncement(
        @PathVariable announcementId: String
    ): ApiResponse<Announcement> =
        ApiResponse.success(announcementService.getAnyAnnouncement(announcementId))

    /**
     * 创建草稿或已发布公告。
     */
    @PostMapping("/admin/announcements")
    fun createAnnouncement(
        @RequestBody request: CreateAnnouncementRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ResponseEntity<ApiResponse<Announcement>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    announcementService.createAnnouncement(
                        request,
                        currentUserResolver.resolveUserId(authorization)
                    ),
                    "公告创建成功"
                )
            )

    /**
     * 更新公告内容、封面和置顶状态。
     */
    @PutMapping("/admin/announcements/{announcementId}")
    fun updateAnnouncement(
        @PathVariable announcementId: String,
        @RequestBody request: UpdateAnnouncementRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<Announcement> =
        ApiResponse.success(
            announcementService.updateAnnouncement(
                announcementId,
                request,
                currentUserResolver.resolveUserId(authorization)
            )
        )

    /**
     * 发布、下线或重新切换公告状态。
     */
    @PatchMapping("/admin/announcements/{announcementId}")
    fun updateAnnouncementStatus(
        @PathVariable announcementId: String,
        @RequestBody request: AnnouncementStatusUpdateRequest,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ApiResponse<Announcement> =
        ApiResponse.success(
            announcementService.updateAnnouncementStatus(
                announcementId,
                request,
                currentUserResolver.resolveUserId(authorization)
            )
        )

    /**
     * 删除指定公告。
     */
    @DeleteMapping("/admin/announcements/{announcementId}")
    fun deleteAnnouncement(
        @PathVariable announcementId: String
    ): ResponseEntity<Void> {
        announcementService.deleteAnnouncement(announcementId)
        return ResponseEntity.noContent().build()
    }
}
