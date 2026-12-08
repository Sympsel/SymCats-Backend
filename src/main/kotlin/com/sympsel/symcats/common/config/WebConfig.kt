package com.sympsel.symcats.common.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.nio.file.Path

/**
 * Web配置
 */
@Configuration
class WebConfig(
    @Value("\${symcats.mock.upload-dir:uploads}")
    private val uploadDir: String
) : WebMvcConfigurer {
    /**
     * 资源访问规则
     */
    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/**")
            .allowedOriginPatterns("*")
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .exposedHeaders("*")
            .maxAge(3600)
    }

    /**
     * 静态资源映射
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
