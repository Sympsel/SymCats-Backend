package com.sympsel.symcats.model.response

data class UploadedFile(
    val fileId: String,
    val url: String,
    val originalName: String,
    val contentType: String,
    val size: Long
)
