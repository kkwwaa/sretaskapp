package com.basova.sretaskapp.common.exception

import com.basova.sretaskapp.common.CATEGORY_NOT_FOUND
import com.basova.sretaskapp.common.TASK_NOT_FOUND
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(TaskNotFoundException::class)
    fun handleTaskNotFound(
        exception: TaskNotFoundException
    ): ResponseEntity<ErrorResponse> {
        return buildResponse(
            status = HttpStatus.NOT_FOUND,
            message = exception.message ?: TASK_NOT_FOUND,
        )
    }

    @ExceptionHandler(CategoryNotFoundException::class)
    fun handleCategoryNotFound(
        exception: CategoryNotFoundException
    ): ResponseEntity<ErrorResponse> {
        return buildResponse(
            status = HttpStatus.NOT_FOUND,
            message = exception.message ?: CATEGORY_NOT_FOUND
        )
    }

    private fun buildResponse(
        status: HttpStatus,
        message: String
    ): ResponseEntity<ErrorResponse> {
        val response = ErrorResponse(
            timestamp = LocalDateTime.now(),
            status = status.value(),
            error = status.reasonPhrase,
            message = message
        )

        return ResponseEntity
            .status(status)
            .body(response)
    }
}