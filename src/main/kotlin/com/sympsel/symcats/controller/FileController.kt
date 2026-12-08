package com.sympsel.symcats.controller

import com.sympsel.symcats.common.api.ApiResponse
import com.sympsel.symcats.model.response.UploadedFile
import com.sympsel.symcats.service.FileService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

/**
 * 文件上传控制器
 *
 * @author Sympsel
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/api/v1/files")
class FileController(
    private val fileService: FileService
) {
    @PostMapping("/images")
    fun uploadImage(
        @RequestParam("file") file: MultipartFile,
        @RequestParam(required = false, defaultValue = "OTHER") purpose: String
    ): ResponseEntity<ApiResponse<UploadedFile>> =
        ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success(fileService.uploadImage(file, purpose), "上传成功"))
}
