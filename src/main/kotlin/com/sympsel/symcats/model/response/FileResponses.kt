package com.sympsel.symcats.model.response

/**
 * 上传成功后的文件标识、访问 URL 和元数据。
 */
data class UploadedFile(
    val fileId: String,
    val url: String,
    val originalName: String,
    val contentType: String,
    val size: Long
)
