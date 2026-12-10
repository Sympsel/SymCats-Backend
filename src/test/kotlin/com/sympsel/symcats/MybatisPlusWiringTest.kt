package com.sympsel.symcats

import com.sympsel.symcats.mapper.UserMapper
import com.sympsel.symcats.model.entity.UserEntity
import com.sympsel.symcats.model.enums.Gender
import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.model.enums.UserStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MybatisPlusWiringTest @Autowired constructor(
    private val userMapper: UserMapper
) {
    @Test
    fun `base mapper supports insert query update and logic delete`() {
        val user = UserEntity(
            username = "mapper_user",
            passwordHash = "test-hash",
            nickname = "Mapper 用户",
            phone = "13100000000",
            email = "mapper@symcats.local",
            gender = Gender.UNKNOWN,
            role = UserRole.USER,
            status = UserStatus.ACTIVE
        )

        assertEquals(1, userMapper.insert(user))
        assertNotNull(user.id)

        val inserted = userMapper.selectById(user.id)
        assertNotNull(inserted)
        assertEquals("mapper_user", inserted?.username)
        assertEquals(UserRole.USER, inserted?.role)
        assertEquals(user.id, userMapper.findByAccount("mapper_user")?.id)

        inserted!!.nickname = "Mapper 用户（已更新）"
        assertEquals(1, userMapper.updateById(inserted))
        assertEquals("Mapper 用户（已更新）", userMapper.selectById(user.id)?.nickname)

        assertEquals(1, userMapper.deleteById(user.id!!))
        assertNull(userMapper.selectById(user.id!!))
    }
}
