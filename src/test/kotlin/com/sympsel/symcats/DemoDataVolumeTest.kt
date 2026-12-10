package com.sympsel.symcats

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@ActiveProfiles("test")
class DemoDataVolumeTest @Autowired constructor(
    private val jdbcTemplate: JdbcTemplate
) {
    @Test
    fun `core demo tables contain between ten and twenty rows`() {
        val tables = listOf(
            "sys_user",
            "pet_category",
            "pet",
            "pet_image",
            "adoption_application",
            "announcement",
            "consultation",
            "consultation_reply"
        )

        tables.forEach { table ->
            val count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM $table",
                Long::class.java
            ) ?: 0L
            assertTrue(count in 10L..20L, "$table contains $count rows")
        }
    }
}
