package com.sympsel.symcats

import com.baomidou.mybatisplus.annotation.DbType
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor
import org.mybatis.spring.annotation.MapperScan
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * SymCats 后端应用入口，并统一扫描 MyBatis Mapper。
 */
@SpringBootApplication
@MapperScan("com.sympsel.symcats.mapper")
class SymcatsApplication

/**
 * MyBatis-Plus 基础设施配置。
 */
@Configuration
class MybatisPlusConfig {
    /**
     * 注册分页和乐观锁拦截器。
     *
     * 分页上限固定为 100，避免客户端一次拉取过多数据。
     */
    @Bean
    fun mybatisPlusInterceptor(): MybatisPlusInterceptor =
        MybatisPlusInterceptor().apply {
            addInnerInterceptor(
                PaginationInnerInterceptor(DbType.MYSQL).apply {
                    maxLimit = 100
                }
            )
            addInnerInterceptor(OptimisticLockerInnerInterceptor())
        }
}

/**
 * 以 Spring Boot 约定启动应用。
 */
fun main(args: Array<String>) {
    runApplication<SymcatsApplication>(*args)
}
