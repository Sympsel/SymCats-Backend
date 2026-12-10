package com.sympsel.symcats.common.config

import com.sympsel.symcats.model.enums.UserRole
import com.sympsel.symcats.service.JwtPrincipal
import com.sympsel.symcats.service.JwtService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtService: JwtService
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authorization = request.getHeader("Authorization")
        val adminRoute = request.requestURI.startsWith("/api/v1/admin/")

        if (authorization.isNullOrBlank()) {
            if (adminRoute) {
                reject(response, HttpStatus.UNAUTHORIZED, 40101, "请先登录")
                return
            }
            filterChain.doFilter(request, response)
            return
        }

        val principal = try {
            jwtService.parseBearerToken(authorization)
        } catch (_: Exception) {
            if (adminRoute) {
                reject(response, HttpStatus.UNAUTHORIZED, 40101, "登录状态已失效")
                return
            }
            filterChain.doFilter(request, response)
            return
        }

        if (adminRoute && principal.role != UserRole.ADMIN) {
            reject(response, HttpStatus.FORBIDDEN, 40301, "当前操作需要管理员权限")
            return
        }

        request.setAttribute(AUTHENTICATED_USER_ATTRIBUTE, principal)
        filterChain.doFilter(request, response)
    }

    private fun reject(
        response: HttpServletResponse,
        status: HttpStatus,
        code: Int,
        message: String
    ) {
        response.status = status.value()
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = Charsets.UTF_8.name()
        response.writer.write(
            """{"code":$code,"message":"$message","data":null}"""
        )
    }

    companion object {
        const val AUTHENTICATED_USER_ATTRIBUTE = "symcats.authenticatedUser"
    }
}
