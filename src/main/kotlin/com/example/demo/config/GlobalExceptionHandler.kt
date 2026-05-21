package com.example.demo.config

import com.example.demo.dto.ErrorResponse
import com.example.demo.exception.BadRequestException
import com.example.demo.exception.ConflictException
import com.example.demo.exception.ForbiddenException
import com.example.demo.exception.NotFoundException
import com.example.demo.exception.ServiceUnavailableException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException::class)
    fun handleNotFoundException(exception: NotFoundException): ResponseEntity<ErrorResponse> {
        return buildErrorResponse(exception.message ?: "Resource not found", HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequestException(exception: BadRequestException): ResponseEntity<ErrorResponse> {
        return buildErrorResponse(exception.message ?: "Invalid request", HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(ConflictException::class)
    fun handleConflictException(exception: ConflictException): ResponseEntity<ErrorResponse> {
        return buildErrorResponse(exception.message ?: "Conflict", HttpStatus.CONFLICT)
    }

    @ExceptionHandler(ForbiddenException::class)
    fun handleForbiddenException(exception: ForbiddenException): ResponseEntity<ErrorResponse> {
        return buildErrorResponse(exception.message ?: "Forbidden", HttpStatus.FORBIDDEN)
    }

    @ExceptionHandler(ServiceUnavailableException::class)
    fun handleServiceUnavailableException(exception: ServiceUnavailableException): ResponseEntity<ErrorResponse> {
        return buildErrorResponse(
            exception.message ?: "Service unavailable",
            HttpStatus.SERVICE_UNAVAILABLE
        )
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(exception: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val message = exception.bindingResult.fieldErrors.firstOrNull()?.defaultMessage ?: "Validation failed"
        return buildErrorResponse(message, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadableRequest(exception: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> {
        return buildErrorResponse("Invalid request body", HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(exception: Exception): ResponseEntity<ErrorResponse> {
        return buildErrorResponse("Unexpected server error", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    private fun buildErrorResponse(message: String, status: HttpStatus): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            message = message,
            timestamp = LocalDateTime.now(),
            status = status.value()
        )

        return ResponseEntity.status(status).body(errorResponse)
    }
}
