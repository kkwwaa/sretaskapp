package com.basova.sretaskapp.common

const val ERRORS = "errors"
const val TASK_NOT_FOUND = "Task not found"
const val CATEGORY_NOT_FOUND = "Category not found"
const val SPECIALIST_NOT_FOUND = "Specialist not found"
const val SESSION_NOT_FOUND = "Session not found"
const val VALIDATION_ERROR = "Validation error"
const val REQUEST_VALIDATION_FAILED = "Request validation failed"
const val INVALID_VALUE = "Invalid value"
fun taskNotFound(id: Long) = "Task with id=$id not found"
fun categoryNotFound(id: Long) = "Category with id=$id not found"
