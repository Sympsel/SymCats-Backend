package com.sympsel.symcats.common.exception

import com.sympsel.symcats.common.api.ApiResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.servlet.resource.NoResourceFoundException

/**
 * 将控制器和服务异常统一转换为 [ApiResponse]。
 */
@RestControllerAdvice
class GlobalExceptionHandler {
    private val logger = LoggerFactory.getLogger(javaClass)

    /**
     * 保留业务异常携带的 HTTP 状态和业务错误码。
     */
    @ExceptionHandler(MockApiException::class)
    fun handleBusinessException(exception: MockApiException): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(exception.status)
            .body(ApiResponse.error(exception.code, exception.message))

    /**
     * 将请求解析、类型转换和参数校验错误统一映射为 400。
     */
    @ExceptionHandler(
        MethodArgumentTypeMismatchException::class,
        HttpMessageNotReadableException::class,
        MissingServletRequestParameterException::class,
        IllegalArgumentException::class
    )
    fun handleBadRequest(exception: Exception): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .badRequest()
            .body(ApiResponse.error(40001, exception.message ?: "请求参数不正确"))

    /**
     * 处理不存在的静态资源或路由。
     */
    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNotFound(exception: NoResourceFoundException): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(40401, "资源不存在"))

    /**
     * 处理不支持的 HTTP 方法。
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun handleMethodNotAllowed(
        exception: HttpRequestMethodNotSupportedException
    ): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(HttpStatus.METHOD_NOT_ALLOWED)
            .body(ApiResponse.error(40001, exception.message ?: "请求方法不受支持"))

    /**
     * 将上传大小超限映射为 `413 Payload Too Large`。
     */
    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun handleFileTooLarge(exception: MaxUploadSizeExceededException): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(HttpStatus.valueOf(413))
            .body(ApiResponse.error(41301, "上传文件不能超过 5 MB"))

    /**
     * 处理不支持的请求媒体类型。
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun handleUnsupportedMediaType(
        exception: HttpMediaTypeNotSupportedException
    ): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
            .body(ApiResponse.error(41501, "文件或请求内容类型不受支持"))

    /**
     * 记录未预期异常，并向客户端隐藏内部异常堆栈和技术细节。
     */
    @ExceptionHandler(Exception::class)
    fun handleUnexpectedException(exception: Exception): ResponseEntity<ApiResponse<Any?>> {
        logger.error("Mock API request failed", exception)
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error(50000, "服务器内部错误"))
    }
}
