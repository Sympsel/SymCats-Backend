package com.sympsel.symcats

import com.sympsel.symcats.common.exception.MockApiException
import com.sympsel.symcats.mapper.UserMapper
import com.sympsel.symcats.model.request.LoginRequest
import com.sympsel.symcats.model.request.PasswordUpdateRequest
import com.sympsel.symcats.model.request.RegisterRequest
import com.sympsel.symcats.service.AuthService
import com.sympsel.symcats.service.UserService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PasswordHashingTest @Autowired constructor(
    private val authService: AuthService,
    private val userService: UserService,
    private val userMapper: UserMapper,
    private val passwordEncoder: PasswordEncoder
) {
    @Test
    fun `registration stores a bcrypt hash and login verifies the raw password`() {
        val rawPassword = "Pet@123456"
        authService.register(
            RegisterRequest(
                username = "bcrypt_user",
                password = rawPassword,
                nickname = "BCrypt 用户",
                phone = "13100131002",
                email = "bcrypt@example.com"
            )
        )

        val storedHash = requireNotNull(userMapper.findByAccount("bcrypt_user")?.passwordHash)
        assertTrue(storedHash.startsWith("\$2"))
        assertNotEquals(rawPassword, storedHash)
        assertTrue(passwordEncoder.matches(rawPassword, storedHash))

        val loginResponse = authService.login(LoginRequest("bcrypt_user", rawPassword))
        assertEquals("bcrypt_user", loginResponse.user.username)
    }

    @Test
    fun `changing password stores a new bcrypt hash and invalidates the old password`() {
        val oldPassword = "Pet@123456"
        val newPassword = "NewPet@654321"
        val userId = requireNotNull(userMapper.findByAccount("petlover")?.id)
        val previousHash = requireNotNull(userMapper.findByAccount("petlover")?.passwordHash)
        assertTrue(passwordEncoder.matches(oldPassword, previousHash))

        userService.updatePassword(
            PasswordUpdateRequest(oldPassword, newPassword),
            userId = userId
        )

        val updatedHash = requireNotNull(userMapper.findByAccount("petlover")?.passwordHash)
        assertNotEquals(previousHash, updatedHash)
        assertFalse(passwordEncoder.matches(oldPassword, updatedHash))
        assertTrue(passwordEncoder.matches(newPassword, updatedHash))
        assertThrows(MockApiException::class.java) {
            authService.login(LoginRequest("petlover", oldPassword))
        }
        assertEquals(
            "petlover",
            authService.login(LoginRequest("petlover", newPassword)).user.username
        )
    }
}
