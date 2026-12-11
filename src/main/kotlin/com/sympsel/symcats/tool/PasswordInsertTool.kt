package com.sympsel.symcats.tool

import com.baomidou.mybatisplus.core.toolkit.IdWorker
import com.sympsel.symcats.model.enums.UserRole
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.system.exitProcess

internal data class UserSqlInput(
    val username: String,
    val nickname: String,
    val phone: String?,
    val email: String?,
    val role: UserRole
)

internal data class GeneratedUserSql(
    val passwordHash: String,
    val sql: String
)

internal fun generateUserInsertSql(
    input: UserSqlInput,
    rawPassword: String,
    id: Long = IdWorker.getId(),
    now: LocalDateTime = LocalDateTime.now()
): GeneratedUserSql {
    validateUserInput(input, rawPassword)

    val passwordHash = requireNotNull(BCryptPasswordEncoder().encode(rawPassword)) {
        "BCrypt encoder returned no password hash"
    }
    val timestamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
    val sql = """
        INSERT INTO sys_user
            (id, username, password_hash, nickname, phone, email, avatar_url, gender, bio,
             role, status, status_remark, last_login_at, created_at, updated_at, deleted)
        VALUES
            ($id, ${input.username.toSqlString()}, ${passwordHash.toSqlString()},
             ${input.nickname.toSqlString()}, ${input.phone.toSqlNullableString()},
             ${input.email.toSqlNullableString()}, NULL, 'UNKNOWN', NULL,
             '${input.role.name}', 'ACTIVE', NULL, NULL,
             '$timestamp', '$timestamp', 0);
    """.trimIndent()

    return GeneratedUserSql(passwordHash, sql)
}

private fun validateUserInput(input: UserSqlInput, rawPassword: String) {
    require(input.username.matches(Regex("^[A-Za-z0-9_]{4,20}$"))) {
        "username must contain 4-20 letters, digits, or underscores"
    }
    require(input.nickname.isNotBlank() && input.nickname.length <= 30) {
        "nickname must contain 1-30 characters"
    }
    require(input.phone.isNullOrBlank() || input.phone.matches(Regex("^1[3-9]\\d{9}$"))) {
        "phone format is invalid"
    }
    require(
        input.email.isNullOrBlank() ||
            input.email.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
    ) {
        "email format is invalid"
    }
    require(rawPassword.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,32}$"))) {
        "password must contain 8-32 characters and include both letters and digits"
    }
}

private fun String.toSqlString(): String = "'${replace("'", "''")}'"

private fun String?.toSqlNullableString(): String =
    takeUnless { it.isNullOrBlank() }?.trim()?.toSqlString() ?: "NULL"

/**
 * Don't run this file directly. Use it the Powershell script [scripts/create-user.ps1].
 */
fun main() {
    try {
        val input = UserSqlInput(
            username = requiredEnv("SYMCATS_USER_USERNAME").trim(),
            nickname = requiredEnv("SYMCATS_USER_NICKNAME").trim(),
            phone = System.getenv("SYMCATS_USER_PHONE")?.trim().orEmpty(),
            email = System.getenv("SYMCATS_USER_EMAIL")?.trim().orEmpty(),
            role = parseRole(System.getenv("SYMCATS_USER_ROLE"))
        )
        val password = requiredEnv("SYMCATS_USER_PASSWORD")
        val result = generateUserInsertSql(input, password)

        when (System.getenv("SYMCATS_USER_OUTPUT")?.trim()?.lowercase() ?: "both") {
            "hash" -> println(result.passwordHash)
            "sql" -> println(result.sql)
            "both" -> {
                println("-- SymCats direct-database user creation SQL")
                println("-- BCrypt hash: ${result.passwordHash}")
                println(result.sql)
            }

            else -> error("SYMCATS_USER_OUTPUT must be hash, sql, or both")
        }
    } catch (error: Exception) {
        System.err.println("Failed to generate user SQL: ${error.message}")
        exitProcess(2)
    }
}

private fun requiredEnv(name: String): String =
    System.getenv(name)?.takeIf(String::isNotBlank)
        ?: error("$name is required")

private fun parseRole(value: String?): UserRole =
    value?.trim()?.takeIf(String::isNotBlank)?.let {
        runCatching { UserRole.valueOf(it.uppercase()) }
            .getOrElse { error("SYMCATS_USER_ROLE must be USER or ADMIN") }
    } ?: UserRole.USER
