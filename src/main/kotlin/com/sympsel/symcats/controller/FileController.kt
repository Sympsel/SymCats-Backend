package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.model.response.UploadedFile
import com.sympsel.symcats.service.CurrentUserResolver
import com.sympsel.symcats.service.FileService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

/**
 * 图片上传接口。
 */
@RestController
@RequestMapping("/api/v1/files")
class FileController(
    private val fileService: FileService,
    private val currentUserResolver: CurrentUserResolver
) {
    /**
     * 上传头像、宠物、公告或咨询图片，成功时返回 `201 Created`。
     */
    @PostMapping("/images")
    fun uploadImage(
        @RequestParam("file") file: MultipartFile,
        @RequestParam(required = false, defaultValue = "OTHER") purpose: String,
        @RequestHeader(value = "Authorization", required = false)
        authorization: String?
    ): ResponseEntity<ApiResponse<UploadedFile>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse.success(
                    fileService.uploadImage(
                        file,
                        purpose,
                        currentUserResolver.resolveUserId(authorization)
                    ),
                    "上传成功"
                )
            )
}
