package com.back.global.globalExceptionHandler

import com.back.global.exception.ServiceException
import com.back.global.rsData.RsData
import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException::class)
    fun handle(ex: NoSuchElementException): ResponseEntity<RsData<Void?>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(RsData("404-1", "해당 데이터가 존재하지 않습니다."))

    @ExceptionHandler(ConstraintViolationException::class)
    fun handle(ex: ConstraintViolationException): ResponseEntity<RsData<Void?>> {
        val message = ex.constraintViolations
            .map { v ->
                val path = v.propertyPath?.toString().orEmpty()
                // "object.field" 형태일 때 field만 추출, 아니면 전체 path 사용
                val field = path.substringAfter('.', path)
                val template = v.messageTemplate.orEmpty()
                // "....<code>}" 또는 "....<code>" 형태에서 code 추출 시도
                val code = template.split('.')
                    .dropLast(1) // 보통 마지막 토큰이 "}"/마무리인 경우가 많음
                    .lastOrNull()
                    ?: template
                "$field-$code-${v.message}"
            }
            .sorted()
            .joinToString("\n")

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(RsData("400-1", message))
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handle(ex: MethodArgumentNotValidException): ResponseEntity<RsData<Void?>> {
        val message = ex.bindingResult
            .allErrors
            .filterIsInstance<FieldError>()
            .map { fe ->
                "${fe.field}-${fe.code}-${fe.defaultMessage}"
            }
            .sorted()
            .joinToString("\n")

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(RsData("400-1", message))
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handle(ex: HttpMessageNotReadableException): ResponseEntity<RsData<Void?>> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(RsData("400-1", "요청 본문이 올바르지 않습니다."))

    @ExceptionHandler(MissingRequestHeaderException::class)
    fun handle(ex: MissingRequestHeaderException): ResponseEntity<RsData<Void?>> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(RsData("400-1", "${ex.headerName}-NotBlank-${ex.localizedMessage}"))

    @ExceptionHandler(ServiceException::class)
    fun handle(ex: ServiceException): ResponseEntity<RsData<Void?>> {
        val rsData = ex.rsData
        return ResponseEntity.status(rsData.statusCode).body(rsData)
    }
}
