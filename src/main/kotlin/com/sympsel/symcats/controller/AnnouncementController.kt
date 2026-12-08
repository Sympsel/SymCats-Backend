package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.common.api.PageResponse
import com.sympsel.symcats.model.enums.AnnouncementStatus
import com.sympsel.symcats.model.request.AnnouncementStatusUpdateRequest
import com.sympsel.symcats.model.request.CreateAnnouncementRequest
import com.sympsel.symcats.model.request.UpdateAnnouncementRequest
import com.sympsel.symcats.model.response.Announcement
import com.sympsel.symcats.service.AnnouncementService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 公告管理控制器
 *
 * @author Sympsel
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/api/v1")
class AnnouncementController(
    private val announcementService: AnnouncementService
) {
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

    @GetMapping("/announcements/{announcementId}")
    fun getPublishedAnnouncement(
        @PathVariable announcementId: String
    ): ApiResponse<Announcement> =
        ApiResponse.success(announcementService.getPublishedAnnouncement(announcementId))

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

    @GetMapping("/admin/announcements/{announcementId}")
    fun getAnyAnnouncement(
        @PathVariable announcementId: String
    ): ApiResponse<Announcement> =
        ApiResponse.success(announcementService.getAnyAnnouncement(announcementId))

    @PostMapping("/admin/announcements")
    fun createAnnouncement(
        @RequestBody request: CreateAnnouncementRequest
    ): ResponseEntity<ApiResponse<Announcement>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    announcementService.createAnnouncement(request),
                    "公告创建成功"
                )
            )

    @PutMapping("/admin/announcements/{announcementId}")
    fun updateAnnouncement(
        @PathVariable announcementId: String,
        @RequestBody request: UpdateAnnouncementRequest
    ): ApiResponse<Announcement> =
        ApiResponse.success(announcementService.updateAnnouncement(announcementId, request))

    @PatchMapping("/admin/announcements/{announcementId}")
    fun updateAnnouncementStatus(
        @PathVariable announcementId: String,
        @RequestBody request: AnnouncementStatusUpdateRequest
    ): ApiResponse<Announcement> =
        ApiResponse.success(
            announcementService.updateAnnouncementStatus(announcementId, request)
        )

    @DeleteMapping("/admin/announcements/{announcementId}")
    fun deleteAnnouncement(
        @PathVariable announcementId: String
    ): ResponseEntity<Void> {
        announcementService.deleteAnnouncement(announcementId)
        return ResponseEntity.noContent().build()
    }
}
