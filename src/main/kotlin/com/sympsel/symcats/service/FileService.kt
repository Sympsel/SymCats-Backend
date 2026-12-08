package com.sympsel.symcats.service

import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.MockDataMapper
import com.sympsel.symcats.model.response.UploadedFile
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.ZonedDateTime
import java.util.UUID

@Service
class FileService(
    private val mapper: MockDataMapper,
    @Value("\${symcats.mock.upload-dir:uploads}")
    private val uploadDir: String
) {
    fun uploadImage(file: MultipartFile, purpose: String): UploadedFile {
        if (file.isEmpty) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "上传文件不能为空")
        }
        if (file.size > MAX_FILE_SIZE) {
            throw MockApiException(HttpStatus.valueOf(413), 41301, "图片大小不能超过 5 MB")
        }
        if (purpose.uppercase() !in ALLOWED_PURPOSES) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "purpose 参数不正确")
        }

        val originalName = file.originalFilename?.takeIf(String::isNotBlank) ?: "image"
        val extension = originalName.substringAfterLast('.', "").lowercase()
        val contentType = file.contentType?.lowercase()
            ?: throw MockApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, 41501, "缺少文件类型")
        val bytes = file.bytes
        val expectedExtension = when (contentType) {
            "image/jpeg" -> if (extension == "jpg" || extension == "jpeg") extension else null
            "image/png" -> if (extension == "png") extension else null
            "image/webp" -> if (extension == "webp") extension else null
            else -> null
        }
        if (expectedExtension == null || !matchesMagic(bytes, contentType)) {
            throw MockApiException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                41501,
                "仅支持 jpg、jpeg、png、webp 图片"
            )
        }

        val now = ZonedDateTime.now()
        val year = now.year.toString()
        val month = now.monthValue.toString().padStart(2, '0')
        val storedName = "${UUID.randomUUID()}.$expectedExtension"
        val classpathDirectory = Path.of(uploadDir, year, month)
            .toAbsolutePath()
            .normalize()
        Files.createDirectories(classpathDirectory)
        val target = classpathDirectory.resolve(storedName).normalize()
        if (!target.startsWith(classpathDirectory)) {
            throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "文件路径不合法")
        }
        Files.copy(file.inputStream, target, StandardCopyOption.REPLACE_EXISTING)

        return UploadedFile(
            fileId = mapper.nextId(),
            url = "/uploads/$year/$month/$storedName",
            originalName = originalName,
            contentType = contentType,
            size = bytes.size.toLong()
        )
    }

    private fun matchesMagic(bytes: ByteArray, contentType: String): Boolean = when (contentType) {
        "image/jpeg" -> bytes.size >= 3 &&
            bytes[0] == 0xFF.toByte() &&
            bytes[1] == 0xD8.toByte() &&
            bytes[2] == 0xFF.toByte()

        "image/png" -> bytes.size >= 8 &&
            bytes.copyOfRange(0, 8).contentEquals(
                byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
            )

        "image/webp" -> bytes.size >= 12 &&
            String(bytes, 0, 4, Charsets.US_ASCII) == "RIFF" &&
            String(bytes, 8, 4, Charsets.US_ASCII) == "WEBP"

        else -> false
    }

    private companion object {
        const val MAX_FILE_SIZE = 5L * 1024 * 1024
        val ALLOWED_PURPOSES = setOf("AVATAR", "PET", "ANNOUNCEMENT", "CONSULTATION", "OTHER")
    }
}
