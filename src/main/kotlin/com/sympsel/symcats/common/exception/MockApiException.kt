package com.sympsel.symcats.common.exception

import org.springframework.http.HttpStatus

/**
 * Mock data exception
 */
class MockApiException(
    val status: HttpStatus,
    val code: Int,
    override val message: String
) : RuntimeException(message)
