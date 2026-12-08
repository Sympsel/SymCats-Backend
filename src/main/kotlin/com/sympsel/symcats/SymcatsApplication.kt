package com.sympsel.symcats

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SymcatsApplication

/**
 * 启动类
 */
fun main(args: Array<String>) {
    runApplication<SymcatsApplication>(*args)
}
