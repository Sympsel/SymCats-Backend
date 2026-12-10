package com.sympsel.symcats

import com.sympsel.symcats.mapper.UserMapper
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.service.JwtService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@ActiveProfiles("test")
class JwtServiceTest @Autowired constructor(
    private val jwtService: JwtService,
    private val userMapper: UserMapper
) {
    @Test
    fun `signed jwt contains user identity and rejects tampering`() {
        val user = requireNotNull(userMapper.findByAccount("petlover"))
        val token = jwtService.createAccessToken(user)

        assertEquals(3, token.split('.').size)
        val principal = jwtService.parseBearerToken("Bearer $token")
        assertEquals(user.id, principal.userId)
        assertEquals("petlover", principal.username)
        assertEquals(UserRole.USER, principal.role)

        val tampered = token.dropLast(1) + if (token.last() == 'a') "b" else "a"
        assertThrows(Exception::class.java) {
            jwtService.parseBearerToken("Bearer $tampered")
        }
    }
}
