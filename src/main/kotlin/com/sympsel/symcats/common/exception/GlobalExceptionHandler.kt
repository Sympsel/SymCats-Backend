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
 * 全局异常处理
 */
@RestControllerAdvice
class GlobalExceptionHandler {
    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(MockApiException::class)
    fun handleBusinessException(exception: MockApiException): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(exception.status)
            .body(ApiResponse.error(exception.code, exception.message))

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

    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNotFound(exception: NoResourceFoundException): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(40401, "资源不存在"))

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun handleMethodNotAllowed(
        exception: HttpRequestMethodNotSupportedException
    ): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(HttpStatus.METHOD_NOT_ALLOWED)
            .body(ApiResponse.error(40001, exception.message ?: "请求方法不受支持"))

    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun handleFileTooLarge(exception: MaxUploadSizeExceededException): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(HttpStatus.valueOf(413))
            .body(ApiResponse.error(41301, "上传文件不能超过 5 MB"))

    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun handleUnsupportedMediaType(
        exception: HttpMediaTypeNotSupportedException
    ): ResponseEntity<ApiResponse<Any?>> =
        ResponseEntity
            .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
            .body(ApiResponse.error(41501, "文件或请求内容类型不受支持"))

    @ExceptionHandler(Exception::class)
    fun handleUnexpectedException(exception: Exception): ResponseEntity<ApiResponse<Any?>> {
        logger.error("Mock API request failed", exception)
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error(50000, "服务器内部错误"))
    }
}
