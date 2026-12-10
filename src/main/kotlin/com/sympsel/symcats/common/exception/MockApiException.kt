package com.sympsel.symcats.common.exception

import org.springframework.http.HttpStatus

/**
 * 可预期的业务异常。
 *
 * @property status 返回给客户端的 HTTP 状态。
 * @property code 稳定、可供客户端判断的业务错误码。
 */
class MockApiException(
    val status: HttpStatus,
    val code: Int,
    override val message: String
) : RuntimeException(message)
