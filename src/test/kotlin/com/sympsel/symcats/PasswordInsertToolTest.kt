package com.sympsel.symcats

import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.tool.UserSqlInput
import com.sympsel.symcats.tool.generateUserInsertSql
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.queryForObject
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PasswordInsertToolTest @Autowired constructor(
    private val jdbcTemplate: JdbcTemplate
) {
    @Test
    fun `generates bcrypt hash and executable insert sql`() {
        val result = generateUserInsertSql(
            input = UserSqlInput(
                username = "direct_user",
                nickname = "Direct User",
                phone = "13100131099",
                email = "direct@example.com",
                role = UserRole.USER
            ),
            rawPassword = "Direct@123456",
            id = 123456789L
        )

        assertTrue(result.passwordHash.startsWith("\$2"))
        assertTrue(BCryptPasswordEncoder().matches("Direct@123456", result.passwordHash))
        assertTrue(result.sql.contains("INSERT INTO sys_user"))
        assertTrue(result.sql.contains("'direct_user'"))
        assertTrue(result.sql.contains("'direct@example.com'"))
        assertFalse(result.sql.contains("Direct@123456"))

        jdbcTemplate.update(result.sql)
        val storedHash = jdbcTemplate.queryForObject<String>(
            "SELECT password_hash FROM sys_user WHERE username = 'direct_user'"
        )
        assertTrue(BCryptPasswordEncoder().matches("Direct@123456", storedHash))
    }

    @Test
    fun `rejects passwords that do not satisfy the application policy`() {
        assertThrows(IllegalArgumentException::class.java) {
            generateUserInsertSql(
                input = UserSqlInput(
                    username = "direct_user",
                    nickname = "Direct User",
                    phone = null,
                    email = null,
                    role = UserRole.USER
                ),
                rawPassword = "short"
            )
        }
    }
}
