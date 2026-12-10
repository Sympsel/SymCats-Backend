package com.sympsel.symcats.service

import com.sympsel.symcats.common.exception.MockApiException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service

/**
 * 从经过签名的 JWT 中解析当前用户身份。
 */
@Service
class CurrentUserResolver(
    private val jwtService: JwtService
) {
    fun resolve(authorization: String?): JwtPrincipal = try {
        jwtService.parseBearerToken(authorization)
    } catch (_: Exception) {
        throw MockApiException(
            HttpStatus.UNAUTHORIZED,
            40101,
            "登录状态已失效"
        )
    }

    fun resolveUserId(authorization: String?): Long =
        resolve(authorization).userId
}
