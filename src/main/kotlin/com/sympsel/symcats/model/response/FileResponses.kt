package com.sympsel.symcats.model.response

/**
 * 文件上传响应
 */
data class UploadedFile(
    val fileId: String,
    val url: String,
    val originalName: String,
    val contentType: String,
    val size: Long
)
