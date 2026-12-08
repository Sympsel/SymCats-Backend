package com.sympsel.symcats

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration
import org.springframework.boot.runApplication

// 当前数据层使用内存 MockDataMapper，接入真实数据库后再移除该排除配置
@SpringBootApplication(exclude = [DataSourceAutoConfiguration::class])
class SymcatsApplication

/**
 * 启动类
 */
fun main(args: Array<String>) {
    runApplication<SymcatsApplication>(*args)
}
