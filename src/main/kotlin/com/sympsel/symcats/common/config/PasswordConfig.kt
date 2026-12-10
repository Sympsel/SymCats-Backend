package com.sympsel.symcats.common.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

/**
 * 密码编码基础设施配置。
 */
@Configuration
class PasswordConfig {
    /**
     * 提供基于 BCrypt 的单向密码编码器。
     *
     * BCrypt 会自动生成随机盐，并将算法版本、成本因子和盐编码在结果中。
     */
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
}
