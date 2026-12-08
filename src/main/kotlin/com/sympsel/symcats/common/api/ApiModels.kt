package com.sympsel.symcats.common.api

import com.sympsel.symcats.common.exception.MockApiException
import org.springframework.http.HttpStatus
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ThreadLocalRandom

/**
 * API响应结果
 */
data class ApiResponse<T>(
    val code: Int, // 状态码
    val message: String, // 提示信息
    val data: T?, // 数据
    val timestamp: String, // 时间戳
    val traceId: String // 跟踪ID
) {
    companion object {
        fun <T> success(data: T, message: String = "success"): ApiResponse<T> =
            create(0, message, data)

        fun message(message: String): ApiResponse<Any?> =
            create(0, message, null)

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
 * 分页响应结果
 */
data class PageResponse<T>(
    val records: List<T>, // 数据列表
    val page: Int, // 当前页码
    val size: Int, // 每页大小
    val total: Long, // 总记录数
    val pages: Int // 总页数
)

/**
 * API时间工具
 */
object ApiTime {
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val zone = ZoneId.of("Asia/Shanghai")

    /**
     * 获取当前时间
     */
    fun now(): String = ZonedDateTime.now(zone).format(formatter)

    /**
     * 生成跟踪ID
     */
    fun traceId(): String =
        ThreadLocalRandom.current().nextLong(0x100000000000L).toString(16).padStart(12, '0')
}

/**
 * 列表转分页，构建{@PageResponse}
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
