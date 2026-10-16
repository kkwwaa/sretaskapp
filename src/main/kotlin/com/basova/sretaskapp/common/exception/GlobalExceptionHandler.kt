package com.basova.sretaskapp.common.exception

import com.basova.sretaskapp.common.CATEGORY_ALREADY_EXISTS
import com.basova.sretaskapp.common.CATEGORY_CANNOT_DELETE
import com.basova.sretaskapp.common.CATEGORY_DUPLICATE_NAME
import com.basova.sretaskapp.common.CATEGORY_HAS_TASKS
import com.basova.sretaskapp.common.CATEGORY_NAME
import com.basova.sretaskapp.common.CATEGORY_NOT_FOUND
import com.basova.sretaskapp.common.DB_CONSTRAINT_VIOLATION
import com.basova.sretaskapp.common.EVENT_ACTION
import com.basova.sretaskapp.common.FK_TASKS_CATEGORY
import com.basova.sretaskapp.common.REQUEST_VIOLATES_DB
import com.basova.sretaskapp.common.TASK_NOT_FOUND
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException

@RestControllerAdvice
class GlobalExceptionHandler {
    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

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

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrityViolation(
        exception: DataIntegrityViolationException
    ): ResponseEntity<ErrorResponse> {
        val cause = exception.mostSpecificCause.message.orEmpty()

        val (action, message) = when {
            CATEGORY_NAME in cause -> CATEGORY_DUPLICATE_NAME to CATEGORY_ALREADY_EXISTS

            FK_TASKS_CATEGORY in cause -> CATEGORY_HAS_TASKS to CATEGORY_CANNOT_DELETE

            else -> DB_CONSTRAINT_VIOLATION to REQUEST_VIOLATES_DB
        }

        log.atWarn()
            .addKeyValue(EVENT_ACTION, action)
            .log(message)

        return buildResponse(
            status = HttpStatus.CONFLICT,
            message = message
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