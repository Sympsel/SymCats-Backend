package com.sympsel.symcats.service

import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.FileRecordMapper
import com.sympsel.symcats.model.entity.FileRecordEntity
import com.sympsel.symcats.model.response.UploadedFile
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.util.UUID

/**
 * 文件存储服务，负责图片校验、磁盘落盘和文件记录持久化。
 */
@Service
class FileService(
    private val fileRecordMapper: FileRecordMapper,
    @Value($$"${symcats.mock.upload-dir:uploads}")
    private val uploadDir: String
) {
    /**
     * 校验并保存 JPG、PNG 或 WEBP 图片。
     *
     * 校验同时覆盖扩展名、声明的内容类型、文件头 Magic Number 和 5 MB 大小限制；
     * 文件按年月目录保存，并将访问 URL 与元数据写入数据库。
     *
     * @throws MockApiException 文件为空、格式不匹配、用途非法或超过大小限制时抛出。
     */
    fun uploadImage(file: MultipartFile, purpose: String, uploaderId: Long): UploadedFile {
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

        val size = bytes.size.toLong()
        val url = "/uploads/$year/$month/$storedName"
        val nowTime = LocalDateTime.now()
        val record = FileRecordEntity(
            uploaderId = uploaderId,
            originalName = originalName,
            storedName = storedName,
            url = url,
            storagePath = target.toString(),
            contentType = contentType,
            sizeBytes = size,
            purpose = purpose.uppercase(),
            createdAt = nowTime,
            updatedAt = nowTime
        )
        fileRecordMapper.insert(record)

        return UploadedFile(
            fileId = record.id.toString(),
            url = url,
            originalName = originalName,
            contentType = contentType,
            size = size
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
