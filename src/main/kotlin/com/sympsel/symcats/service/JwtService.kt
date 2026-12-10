package com.sympsel.symcats.service

import com.sympsel.symcats.model.entity.UserEntity
import com.sympsel.symcats.model.enums.UserRole
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

/**
 * Jwt 认证数据
 */
data class JwtPrincipal(
    val userId: Long,
    val username: String,
    val role: UserRole
)

/**
 * Jwt 服务
 */
@Service
class JwtService(
    @Value("\${symcats.jwt.secret}")
    secret: String,
    @Value("\${symcats.jwt.issuer}")
    private val issuer: String,
    @Value("\${symcats.jwt.expiration-seconds:7200}")
    val expirationSeconds: Long
) {
    private val signingKey: SecretKey

    init {
        // 签名
        require(secret.toByteArray(StandardCharsets.UTF_8).size >= 32) {
            "symcats.jwt.secret must contain at least 32 UTF-8 bytes"
        }
        require(expirationSeconds > 0) {
            "symcats.jwt.expiration-seconds must be greater than zero"
        }
        // 创建签名密钥
        signingKey = Keys.hmacShaKeyFor(secret.toByteArray(StandardCharsets.UTF_8))
    }

    /**
     * 创建访问令牌
     */
    fun createAccessToken(user: UserEntity): String {
        val userId = requireNotNull(user.id) { "Cannot create JWT for a user without id" }
        val role = user.role ?: UserRole.USER
        val issuedAt = Instant.now()
        val expiresAt = issuedAt.plusSeconds(expirationSeconds)

        return Jwts.builder()
            .id(UUID.randomUUID().toString())
            .issuer(issuer)
            .subject(userId.toString())
            .claim("username", user.username.orEmpty())
            .claim("role", role.name)
            .issuedAt(Date.from(issuedAt))
            .expiration(Date.from(expiresAt))
            .signWith(signingKey)
            .compact()
    }

    /**
     * 解析授权令牌
     */
    fun parseBearerToken(authorization: String?): JwtPrincipal {
        val token = authorization
            ?.trim()
            ?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }
            ?.substringAfter(' ')
            ?.trim()
            ?.takeIf(String::isNotEmpty)
            ?: throw IllegalArgumentException("Missing Bearer token")

        val claims = Jwts.parser()
            .verifyWith(signingKey)
            .requireIssuer(issuer)
            .build()
            .parseSignedClaims(token)
            .payload

        val userId = claims.subject.toLongOrNull()
            ?: throw IllegalArgumentException("JWT subject is invalid")
        val username = claims["username", String::class.java]
            ?: throw IllegalArgumentException("JWT username claim is missing")
        val role = claims["role", String::class.java]
            ?.let {
                runCatching { UserRole.valueOf(it.uppercase()) }.getOrNull()
            }
            ?: throw IllegalArgumentException("JWT role claim is invalid")

        return JwtPrincipal(userId, username, role)
    }
}
