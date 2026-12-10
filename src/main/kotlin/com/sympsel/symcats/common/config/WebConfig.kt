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
     * 将本地上传目录映射到 `/uploads/**` 访问路径。
     */
    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        val location = Path.of(uploadDir)
            .toAbsolutePath()
            .normalize()
            .toUri()
            .toString()
            .let { if (it.endsWith("/")) it else "$it/" }
        registry.addResourceHandler("/uploads/**")
            .addResourceLocations(location)
    }
}
