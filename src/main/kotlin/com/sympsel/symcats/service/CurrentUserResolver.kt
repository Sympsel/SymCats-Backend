package com.sympsel.symcats.service

/**
 * 从模拟 JWT 中解析当前请求用户 ID。
 *
 * 当前 Token 格式为 `mock-jwt.{userId}.{role}`。此函数不执行签名验证，
 * 仅用于开发阶段区分用户；无法解析时回退到演示用户 ID。
 */
internal fun resolveCurrentUserId(authorization: String?): Long {
    val token = authorization
        ?.trim()
        ?.removePrefix("Bearer ")
        ?.trim()
        .orEmpty()
    return token
        .split('.')
        .getOrNull(1)
        ?.toLongOrNull()
        ?: DatabaseIds.CURRENT_USER_ID
}
