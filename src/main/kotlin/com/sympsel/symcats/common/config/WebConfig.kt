package com.sympsel.symcats.common.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.nio.file.Path

/**
 * Web 跨域与上传文件静态资源访问配置。
 */
@Configuration
class WebConfig(
    @Value("\${symcats.mock.upload-dir:uploads}")
    private val uploadDir: String
) : WebMvcConfigurer {
    /**
     * 开放 API 跨域访问，并允许前端使用完整的 HTTP 方法集合。
     */
    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/**")
            .allowedOriginPatterns("*")
            // PATCH: 补丁
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .exposedHeaders("*")
            .maxAge(3600)
    }

    /**
     * 静态资源处理器
     *
     * - 将本地上传目录映射到 `/uploads` 访问路径。
     */
    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        val location = Path.of(uploadDir)
            .toAbsolutePath() // 转成绝对路径（基于当前工作目录）
            .normalize() // 规范化路径，消除冗余的 .. 和 .
            .toUri() // 转成 文件 URI，即添加 `file://` 前缀
            .toString()
            .let { if (it.endsWith("/")) it else "$it/" }
        // 注册资源处理器
        registry.addResourceHandler("/uploads/**")
            .addResourceLocations(location)
    }
}
