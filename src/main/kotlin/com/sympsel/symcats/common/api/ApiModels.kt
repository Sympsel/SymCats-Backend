package com.sympsel.symcats.common.api

import com.sympsel.symcats.common.exception.MockApiException
import org.springframework.http.HttpStatus
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ThreadLocalRandom

/**
 * 统一 API 响应信封。
 *
 * `code == 0` 表示业务成功；HTTP 状态码仍由控制器和异常处理器决定。
 */
data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?,
    val timestamp: String,
    val traceId: String
) {
    companion object {
        /**
         * 创建携带业务数据的成功响应。
         */
        fun <T> success(data: T, message: String = "success"): ApiResponse<T> =
            create(0, message, data)

        /**
         * 创建只包含提示信息的成功响应。
         */
        fun message(message: String): ApiResponse<Any?> =
            create(0, message, null)

        /**
         * 创建无业务数据的失败响应。
         */
        fun error(code: Int, message: String): ApiResponse<Any?> =
            create(code, message, null)

        private fun <T> create(code: Int, message: String, data: T?): ApiResponse<T> =
            ApiResponse(
                code = code,
                message = message,
                data = data,
                timestamp = ApiTime.now(),
                traceId = ApiTime.traceId()
            )
    }
}

/**
 * 通用分页结果。
 */
data class PageResponse<T>(
    val records: List<T>,
    val page: Int,
    val size: Int,
    val total: Long,
    val pages: Int
)

/**
 * 对外时间格式和请求追踪 ID 工具。
 */
object ApiTime {
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val zone = ZoneId.of("Asia/Shanghai")

    /**
     * 返回上海时区下的 `yyyy-MM-dd HH:mm:ss` 时间。
     */
    fun now(): String = ZonedDateTime.now(zone).format(formatter)

    /**
     * 生成 12 位十六进制请求追踪 ID。
     */
    fun traceId(): String =
        ThreadLocalRandom.current().nextLong(0x100000000000L).toString(16).padStart(12, '0')
}

/**
 * 在内存列表中按页码和页大小切片，构建统一分页响应。
 *
 * @throws MockApiException 页码小于 1 或页大小不在 1-100 时抛出。
 */
fun <T> List<T>.toPage(page: Int, size: Int): PageResponse<T> {
    if (page < 1) {
        throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "page 必须大于等于 1")
    }
    if (size !in 1..100) {
        throw MockApiException(HttpStatus.BAD_REQUEST, 40001, "size 必须在 1-100 之间")
    }

    val total = this.size.toLong()
    val pages = if (total == 0L) 0 else ((total + size - 1) / size).toInt()
    val fromIndex = (page - 1) * size
    val records = if (fromIndex >= this.size) {
        emptyList()
    } else {
        subList(fromIndex, minOf(fromIndex + size, this.size))
    }

    return PageResponse(
        records = records,
        page = page,
        size = size,
        total = total,
        pages = pages
    )
}
